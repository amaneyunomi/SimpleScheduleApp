package com.example.simpleschedule.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.view.WindowManager
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.sqrt

private const val EMPTY_IMAGE_FILE_NAME = "widget_empty_image.jpg"
private const val SAVED_MAX_DIMENSION_PX = 720
private const val SAVED_JPEG_QUALITY = 88

/**
 * 估算 Android 17 (API 37) RemoteViews Bitmap 内存上限（6 * W * H 字节）。
 * 优先通过 WindowMetrics 获取当前显示尺寸，旧版本回退到 displayMetrics。
 */
fun calculateWidgetMemoryCapBytes(context: Context): Long {
    val (width, height) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val wm = context.getSystemService(WindowManager::class.java)
        val bounds = wm?.currentWindowMetrics?.bounds
        if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
            bounds.width() to bounds.height()
        } else {
            val dm = context.resources.displayMetrics
            dm.widthPixels to dm.heightPixels
        }
    } else {
        val dm = context.resources.displayMetrics
        dm.widthPixels to dm.heightPixels
    }
    val safeW = max(1, width).toLong()
    val safeH = max(1, height).toLong()
    return 6L * safeW * safeH
}

/**
 * 将用户选中的空视图图片降采样并保存到应用私有目录，避免 content:// 权限过期或原图过大。
 * 应在后台线程调用。
 */
fun saveWidgetEmptyImage(context: Context, sourceUri: Uri): String? {
    return try {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, boundsOpts)
        }
        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        var inSampleSize = 1
        while (max(rawW / inSampleSize, rawH / inSampleSize) > SAVED_MAX_DIMENSION_PX * 2) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val decoded = resolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOpts)
        } ?: return null

        val maxSide = max(decoded.width, decoded.height)
        val finalBitmap = if (maxSide > SAVED_MAX_DIMENSION_PX) {
            val scale = SAVED_MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
            val targetW = max(1, (decoded.width * scale).toInt())
            val targetH = max(1, (decoded.height * scale).toInt())
            val scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
            if (scaled !== decoded) decoded.recycle()
            scaled
        } else {
            decoded
        }

        val destFile = File(context.filesDir, EMPTY_IMAGE_FILE_NAME)
        FileOutputStream(destFile).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, SAVED_JPEG_QUALITY, out)
        }
        finalBitmap.recycle()
        destFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

/**
 * 删除已保存的自定义空视图图片。
 */
fun deleteWidgetEmptyImage(context: Context, savedPath: String? = null) {
    try {
        if (!savedPath.isNullOrBlank()) {
            File(savedPath).takeIf { it.exists() }?.delete()
        }
        File(context.filesDir, EMPTY_IMAGE_FILE_NAME).takeIf { it.exists() }?.delete()
    } catch (_: Exception) {
    }
}

/**
 * 在 provideContent 之外解码小组件空视图图片，严格按目标 dp 尺寸和内存上限降采样（RGB_565）。
 */
fun loadWidgetEmptyBitmap(
    context: Context,
    imagePath: String,
    maxWidthDp: Int,
    maxHeightDp: Int,
    distinctImageCount: Int = 1
): Bitmap? {
    if (imagePath.isBlank()) return null
    val file = File(imagePath)
    if (!file.exists() || !file.isFile) return null

    return try {
        val density = context.resources.displayMetrics.density
        val reqWidth = max(1, (maxWidthDp * density).toInt())
        val reqHeight = max(1, (maxHeightDp * density).toInt())

        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        var inSampleSize = 1
        while ((rawW / inSampleSize) > reqWidth * 2 || (rawH / inSampleSize) > reqHeight * 2) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        var bitmap = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null

        // 按目标尺寸等比缩小
        if (bitmap.width > reqWidth || bitmap.height > reqHeight) {
            val scale = minOf(
                reqWidth.toFloat() / bitmap.width.toFloat(),
                reqHeight.toFloat() / bitmap.height.toFloat()
            )
            val tw = max(1, (bitmap.width * scale).toInt())
            val th = max(1, (bitmap.height * scale).toInt())
            val scaled = Bitmap.createScaledBitmap(bitmap, tw, th, true)
            if (scaled !== bitmap) bitmap.recycle()
            bitmap = scaled
        }

        // 再按单图内存上限兜底缩小（每像素 2 字节 RGB_565）
        val perImageCap = calculateWidgetMemoryCapBytes(context) / max(1, distinctImageCount)
        if (bitmap.allocationByteCount.toLong() > perImageCap && perImageCap > 0L) {
            val ratio = sqrt(perImageCap.toDouble() / bitmap.allocationByteCount.toDouble())
            val tw = max(1, ceil(bitmap.width * ratio).toInt() - 1)
            val th = max(1, ceil(bitmap.height * ratio).toInt() - 1)
            val scaled = Bitmap.createScaledBitmap(bitmap, tw, th, true)
            if (scaled !== bitmap) bitmap.recycle()
            bitmap = scaled
        }

        bitmap
    } catch (_: Exception) {
        null
    }
}
