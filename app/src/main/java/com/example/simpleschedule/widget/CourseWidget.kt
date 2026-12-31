package com.example.simpleschedule.widget

import com.example.simpleschedule.MainActivity
import com.example.simpleschedule.data.local.datastore.SettingsKeys
import com.example.simpleschedule.data.local.datastore.dataStore
import com.example.simpleschedule.data.local.room.*
import com.example.simpleschedule.ui.theme.*

import android.annotation.SuppressLint
import java.io.InputStream
import jxl.Workbook
import android.app.Application
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.RemoteViews
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewModelScope
import androidx.room.*
import androidx.work.*
import java.util.concurrent.TimeUnit
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.action.clickable as glanceClickable
import androidx.glance.background as glanceBackground
import androidx.glance.layout.Column as GlanceColumn
import androidx.glance.layout.Row as GlanceRow
import androidx.glance.layout.Spacer as GlanceSpacer
import androidx.glance.layout.fillMaxHeight as glanceFillMaxHeight
import androidx.glance.layout.fillMaxSize as glanceFillMaxSize
import androidx.glance.layout.fillMaxWidth as glanceFillMaxWidth
import androidx.glance.layout.height as glanceHeight
import androidx.glance.layout.padding as glancePadding
import androidx.glance.layout.width as glanceWidth
import androidx.glance.text.Text as GlanceText
import androidx.glance.text.TextStyle
import androidx.glance.text.FontWeight as GlanceFontWeight
import androidx.glance.text.TextAlign as GlanceTextAlign
import androidx.glance.unit.ColorProvider
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt
import androidx.glance.appwidget.SizeMode
import androidx.glance.LocalSize
import androidx.glance.Image as GlanceImage
import androidx.glance.ImageProvider
import androidx.glance.layout.Box as GlanceBox
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Alignment as GlanceAlignment
import android.graphics.Bitmap
import androidx.compose.ui.unit.dp

/**
 * 根据背景色亮度自动挑选高对比度前景文字色（浅底深字、深底白字）。
 */
internal fun resolveReadableTextColor(bg: Color): Color {
    val luminance = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    return if (luminance > 0.62f) Color(0xFF18181B) else Color.White
}

data class WidgetData(
    val todayCourses: List<DisplayCourse>,
    val timeNodeMap: Map<Int, TimeNode>,
    val isTranslucent: Boolean,
    val emptyImagePath: String = "",
    val isFullTransparent: Boolean = false,
    val cardColorArgb: Long = -1L
)

suspend fun loadWidgetData(context: Context): WidgetData {
    val appDao = AppDatabase.getDatabase(context).appDao()
    val prefs = context.dataStore.data.firstOrNull()
    val savedId = prefs?.get(SettingsKeys.CURRENT_SCHEDULE_ID)
    val isTranslucent = prefs?.get(SettingsKeys.WIDGET_TRANSLUCENT) ?: false
    val isFullTransparent = prefs?.get(SettingsKeys.WIDGET_FULL_TRANSPARENT) ?: false
    val cardColorArgb = prefs?.get(SettingsKeys.WIDGET_CARD_COLOR) ?: -1L
    val emptyImagePath = prefs?.get(SettingsKeys.WIDGET_EMPTY_IMAGE_PATH) ?: ""

    val scheduleGroups = appDao.getAllScheduleGroups().firstOrNull() ?: emptyList()
    val currentSchedule = scheduleGroups.find { it.id == savedId } ?: scheduleGroups.firstOrNull()

    val cal = Calendar.getInstance()
    val todayDayOfWeek = if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) 7 else cal.get(Calendar.DAY_OF_WEEK) - 1

    var currentWeek = 1
    if (currentSchedule != null && currentSchedule.startDate.isNotEmpty()) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val startCal = Calendar.getInstance().apply { time = sdf.parse(currentSchedule.startDate) ?: Date() }
            while (startCal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) startCal.add(Calendar.DAY_OF_YEAR, -1)
            val currentCalForWeek = Calendar.getInstance()
            while (currentCalForWeek.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) currentCalForWeek.add(Calendar.DAY_OF_YEAR, -1)
            val diffMillis = currentCalForWeek.timeInMillis - startCal.timeInMillis
            currentWeek = ((diffMillis / (1000 * 60 * 60 * 24)) / 7).toInt() + 1
            if (currentWeek < 1) currentWeek = 1
        } catch (e: Exception) {}
    }

    val rawCourses = if (currentSchedule != null) appDao.getCoursesBySchedule(currentSchedule.id).firstOrNull() ?: emptyList() else emptyList()
    val overrides = appDao.getAllOverrides().firstOrNull() ?: emptyList()
    val overrideMap = overrides.associateBy { it.courseId }
    val makeUpRules = if (currentSchedule != null) appDao.getMakeUpRulesBySchedule(currentSchedule.id).firstOrNull() ?: emptyList() else emptyList()

    val timeNodes = if (currentSchedule != null) appDao.getTimeNodes(currentSchedule.timetableId) else emptyList()
    val timeNodeMap = timeNodes.associateBy { it.nodeIndex }

    val currentTimeStr = String.format(Locale.getDefault(), "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))

    val todayDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    val targetRule = makeUpRules.find { it.targetDate == todayDateStr }
    val holidayRule = makeUpRules.find { it.sourceDate == todayDateStr }

    val todayCourses = if (holidayRule != null) {
        emptyList()
    } else {
        val (evalDayOfWeek, evalWeek) = if (targetRule != null && currentSchedule != null) {
            val srcInfo = com.example.simpleschedule.utils.getWeekAndDay(targetRule.sourceDate, currentSchedule.startDate)
            if (srcInfo != null) Pair(srcInfo.second, srcInfo.first)
            else Pair(todayDayOfWeek, currentWeek)
        } else Pair(todayDayOfWeek, currentWeek)

        rawCourses.mapNotNull { course ->
            val over = overrideMap[course.id]
            val effectiveDay = over?.newDayOfWeek ?: course.dayOfWeek
            val effectiveStart = over?.newStartNode ?: course.startNode
            val effectiveEnd = over?.newEndNode ?: course.endNode

            if (effectiveDay != evalDayOfWeek) return@mapNotNull null

            val weeksList = course.weeks.removeSurrounding("[", "]").split(",").mapNotNull { it.trim().toIntOrNull() }
            if (!weeksList.contains(evalWeek)) return@mapNotNull null

            val endNodeInfo = timeNodeMap[effectiveEnd]
            if (endNodeInfo != null && endNodeInfo.endTime <= currentTimeStr) {
                return@mapNotNull null
            }

            DisplayCourse(course, todayDayOfWeek, effectiveStart, effectiveEnd)
        }.sortedBy { it.displayStartNode }
    }

    return WidgetData(todayCourses, timeNodeMap, isTranslucent, emptyImagePath, isFullTransparent, cardColorArgb)
}

class CourseWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        // 在 provideContent 之外解码共享位图，严格按目标尺寸与内存上限降采样（API 37 RemoteViews 安全）
        val emptyBitmap = if (data.todayCourses.isEmpty() && data.emptyImagePath.isNotBlank()) {
            loadWidgetEmptyBitmap(context, data.emptyImagePath, maxWidthDp = 320, maxHeightDp = 180)
        } else null
        provideContent {
            CourseWidgetContent4x2(context, data.todayCourses, data.timeNodeMap, data.isTranslucent, emptyBitmap, data.isFullTransparent, data.cardColorArgb)
        }
    }
}

class CourseWidget2x2 : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        val emptyBitmap = if (data.todayCourses.isEmpty() && data.emptyImagePath.isNotBlank()) {
            loadWidgetEmptyBitmap(context, data.emptyImagePath, maxWidthDp = 180, maxHeightDp = 180)
        } else null
        provideContent {
            CourseWidgetContentNarrow(context, data.todayCourses, data.timeNodeMap, data.isTranslucent, maxShow = 2, emptyBitmap = emptyBitmap, isFullTransparent = data.isFullTransparent, cardColorArgb = data.cardColorArgb)
        }
    }
}

class CourseWidget1x2 : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        provideContent {
            CourseWidgetContent1x2(
                context = context,
                todayCourses = data.todayCourses,
                timeNodeMap = data.timeNodeMap,
                isTranslucent = data.isTranslucent,
                isFullTransparent = data.isFullTransparent,
                cardColorArgb = data.cardColorArgb
            )
        }
    }
}

class CourseWidget1x4 : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadWidgetData(context)
        provideContent {
            CourseWidgetContent1x4(
                context = context,
                todayCourses = data.todayCourses,
                timeNodeMap = data.timeNodeMap,
                isTranslucent = data.isTranslucent,
                isFullTransparent = data.isFullTransparent,
                cardColorArgb = data.cardColorArgb
            )
        }
    }
}


@Suppress("RestrictedApi")
@Composable
fun CourseWidgetContent4x2(
    context: Context,
    todayCourses: List<DisplayCourse>,
    timeNodeMap: Map<Int, TimeNode>,
    isTranslucent: Boolean,
    emptyBitmap: Bitmap? = null,
    isFullTransparent: Boolean = false,
    cardColorArgb: Long = -1L
) {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    val containerColor = when {
        isFullTransparent -> Color.Transparent
        isTranslucent -> Color(0x9918181B)
        else -> Color(0xFF18181B)
    }

    GlanceColumn(
        modifier = GlanceModifier.glanceFillMaxSize()
            .appWidgetBackground()
            .cornerRadius(16.dp)
            .glanceBackground(ColorProvider(containerColor))
            .glancePadding(16.dp)
            .glanceClickable(actionStartActivity(intent))
    ) {
        val distinctCourseCount = todayCourses.distinctBy { it.course.name }.size
        GlanceText(
            text = if (todayCourses.isEmpty()) "今天已经没有课啦，好好休息喵~" else "今日还有 $distinctCourseCount 门课要上",
            style = TextStyle(color = ColorProvider(Color.White), fontSize = 16.sp, fontWeight = GlanceFontWeight.Bold)
        )
        GlanceSpacer(modifier = GlanceModifier.glanceHeight(12.dp))

        val showCourses = todayCourses.take(4)

        showCourses.forEach { displayCourse ->
            val course = displayCourse.course
            val startNode = timeNodeMap[displayCourse.displayStartNode]
            val endNode = timeNodeMap[displayCourse.displayEndNode]
            val timeStr = "${startNode?.startTime ?: ""} - ${endNode?.endTime ?: ""}"

            val palette = getPalette(course.colorTheme, isDark = true)
            val hasCustomColor = cardColorArgb != -1L
            val baseBg = if (hasCustomColor) Color(cardColorArgb.toInt()) else palette.bg
            // 自定义配色统一采用半透明材质（alpha = 0.7f）
            val cardAlpha = if (hasCustomColor || isFullTransparent || isTranslucent) 0.7f else 1.0f
            val cardTextColor = if (hasCustomColor) resolveReadableTextColor(baseBg) else palette.text

            GlanceColumn(
                modifier = GlanceModifier
                    .glanceFillMaxWidth()
                    .cornerRadius(12.dp)
                    .glanceBackground(ColorProvider(baseBg.copy(alpha = cardAlpha)))
                    .glancePadding(12.dp)
                    .glanceClickable(actionStartActivity(intent))
            ) {
                val displayName = course.name + if (!course.credits.isNullOrBlank()) "（${course.credits}）" else ""
                GlanceText(displayName, style = TextStyle(color = ColorProvider(cardTextColor), fontSize = 14.sp, fontWeight = GlanceFontWeight.Bold))
                GlanceSpacer(modifier = GlanceModifier.glanceHeight(4.dp))
                GlanceText("$timeStr ${course.location}", style = TextStyle(color = ColorProvider(cardTextColor.copy(alpha = 0.85f)), fontSize = 11.sp))
            }
            GlanceSpacer(modifier = GlanceModifier.glanceHeight(8.dp))
        }

        if (todayCourses.size > 4) {
            GlanceText(
                text = "... 还有 ${todayCourses.size - 4} 门课被折叠了喵",
                style = TextStyle(color = ColorProvider(Color.White.copy(alpha = 0.6f)), fontSize = 12.sp)
            )
        }

        if (todayCourses.isEmpty()) {
            if (emptyBitmap != null) {
                GlanceBox(
                    modifier = GlanceModifier
                        .glanceFillMaxWidth()
                        .defaultWeight()
                        .cornerRadius(12.dp),
                    contentAlignment = GlanceAlignment.BottomCenter
                ) {
                    GlanceImage(
                        provider = ImageProvider(emptyBitmap),
                        contentDescription = "今日无课",
                        contentScale = ContentScale.Crop,
                        modifier = GlanceModifier.glanceFillMaxSize().cornerRadius(12.dp)
                    )
                    GlanceText(
                        text = "今天没有课啦~",
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 12.sp,
                            fontWeight = GlanceFontWeight.Bold,
                            textAlign = GlanceTextAlign.Center
                        ),
                        modifier = GlanceModifier
                            .glanceFillMaxWidth()
                            .glanceBackground(ColorProvider(Color(0x66000000)))
                            .glancePadding(vertical = 4.dp)
                    )
                }
            } else {
                GlanceSpacer(modifier = GlanceModifier.defaultWeight())
                GlanceText(
                    text = "(๑•̀ㅂ•́)و✧\n今天没有课啦！",
                    style = TextStyle(color = ColorProvider(Color.White.copy(alpha = 0.5f)), fontSize = 16.sp, textAlign = GlanceTextAlign.Center),
                    modifier = GlanceModifier.glanceFillMaxWidth()
                )
            }
        } else if (todayCourses.size <= 4) {
            GlanceSpacer(modifier = GlanceModifier.defaultWeight())
            GlanceText(
                text = "(ฅ´ω`ฅ) 加油喵~",
                style = TextStyle(color = ColorProvider(Color.White.copy(alpha = 0.3f)), fontSize = 14.sp, textAlign = GlanceTextAlign.Center),
                modifier = GlanceModifier.glanceFillMaxWidth().glancePadding(top = 8.dp)
            )
        }
    }
}

@Suppress("RestrictedApi")
@Composable
fun CourseWidgetContentNarrow(
    context: Context,
    todayCourses: List<DisplayCourse>,
    timeNodeMap: Map<Int, TimeNode>,
    isTranslucent: Boolean,
    maxShow: Int,
    emptyBitmap: Bitmap? = null,
    isFullTransparent: Boolean = false,
    cardColorArgb: Long = -1L
) {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    val containerColor = when {
        isFullTransparent -> Color.Transparent
        isTranslucent -> Color(0x9918181B)
        else -> Color(0xFF18181B)
    }

    GlanceColumn(
        modifier = GlanceModifier.glanceFillMaxSize()
            .appWidgetBackground()
            .cornerRadius(12.dp)
            .glanceBackground(ColorProvider(containerColor))
            .glancePadding(8.dp)
            .glanceClickable(actionStartActivity(intent))
    ) {
        val distinctCourseCount = todayCourses.distinctBy { it.course.name }.size
        GlanceText(
            text = if (todayCourses.isEmpty()) "今日无课" else "今日 $distinctCourseCount 门课",
            style = TextStyle(color = ColorProvider(Color.White), fontSize = 12.sp, fontWeight = GlanceFontWeight.Bold)
        )
        GlanceSpacer(modifier = GlanceModifier.glanceHeight(6.dp))

        val showCourses = todayCourses.take(maxShow)

        showCourses.forEach { displayCourse ->
            val course = displayCourse.course
            val startNode = timeNodeMap[displayCourse.displayStartNode]
            val startTime = startNode?.startTime ?: ""
            val cleanLocation = course.location.replace("楼", "")
            val infoText = if (cleanLocation.isNotEmpty()) "$startTime @$cleanLocation" else startTime

            val palette = getPalette(course.colorTheme, isDark = true)
            val hasCustomColor = cardColorArgb != -1L
            val baseBg = if (hasCustomColor) Color(cardColorArgb.toInt()) else palette.bg
            val cardAlpha = if (hasCustomColor || isFullTransparent || isTranslucent) 0.7f else 1.0f
            val cardTextColor = if (hasCustomColor) resolveReadableTextColor(baseBg) else palette.text

            GlanceColumn(
                modifier = GlanceModifier
                    .glanceFillMaxWidth()
                    .cornerRadius(8.dp)
                    .glanceBackground(ColorProvider(baseBg.copy(alpha = cardAlpha)))
                    .glancePadding(6.dp)
                    .glanceClickable(actionStartActivity(intent))
            ) {
                GlanceText(
                    text = course.name + if (!course.credits.isNullOrBlank()) "（${course.credits}）" else "",
                    maxLines = 1,
                    style = TextStyle(color = ColorProvider(cardTextColor), fontSize = 11.sp, fontWeight = GlanceFontWeight.Bold)
                )
                GlanceSpacer(modifier = GlanceModifier.glanceHeight(2.dp))
                GlanceText(
                    text = infoText,
                    maxLines = 1,
                    style = TextStyle(color = ColorProvider(cardTextColor.copy(alpha = 0.85f)), fontSize = 9.sp)
                )
            }
            GlanceSpacer(modifier = GlanceModifier.glanceHeight(4.dp))
        }

        if (todayCourses.size > maxShow) {
            GlanceText(
                text = "... 还有 ${todayCourses.size - maxShow} 门",
                style = TextStyle(color = ColorProvider(Color.White.copy(alpha = 0.5f)), fontSize = 9.sp)
            )
        }

        if (todayCourses.isEmpty()) {
            if (emptyBitmap != null) {
                GlanceBox(
                    modifier = GlanceModifier
                        .glanceFillMaxWidth()
                        .defaultWeight()
                        .cornerRadius(8.dp),
                    contentAlignment = GlanceAlignment.BottomCenter
                ) {
                    GlanceImage(
                        provider = ImageProvider(emptyBitmap),
                        contentDescription = "今日无课",
                        contentScale = ContentScale.Crop,
                        modifier = GlanceModifier.glanceFillMaxSize().cornerRadius(8.dp)
                    )
                    GlanceText(
                        text = "好好休息喵~",
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 10.sp,
                            fontWeight = GlanceFontWeight.Bold,
                            textAlign = GlanceTextAlign.Center
                        ),
                        modifier = GlanceModifier
                            .glanceFillMaxWidth()
                            .glanceBackground(ColorProvider(Color(0x66000000)))
                            .glancePadding(vertical = 2.dp)
                    )
                }
            } else {
                GlanceSpacer(modifier = GlanceModifier.defaultWeight())
                GlanceText(
                    text = "好好休息喵~",
                    style = TextStyle(color = ColorProvider(Color.White.copy(alpha = 0.4f)), fontSize = 11.sp, textAlign = GlanceTextAlign.Center),
                    modifier = GlanceModifier.glanceFillMaxWidth()
                )
            }
        }
    }
}

@Suppress("RestrictedApi")
@Composable
private fun SingleCourseWidgetCard(
    displayCourse: DisplayCourse,
    timeNodeMap: Map<Int, TimeNode>,
    isTranslucent: Boolean,
    isFullTransparent: Boolean,
    cardColorArgb: Long,
    showFullTimeRange: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    useSystemCornerRadius: Boolean = false,
    modifier: GlanceModifier
) {
    val hasCustomColor = cardColorArgb != -1L
    val course = displayCourse.course
    val startNode = timeNodeMap[displayCourse.displayStartNode]
    val endNode = timeNodeMap[displayCourse.displayEndNode]
    val startTime = startNode?.startTime ?: ""
    val endTime = endNode?.endTime ?: ""
    val timeText = if (showFullTimeRange && startTime.isNotEmpty() && endTime.isNotEmpty()) {
        "$startTime-$endTime"
    } else {
        startTime
    }
    val cleanLocation = course.location.replace("楼", "")
    val infoText = when {
        timeText.isNotEmpty() && cleanLocation.isNotEmpty() -> "$timeText @$cleanLocation"
        timeText.isNotEmpty() -> timeText
        cleanLocation.isNotEmpty() -> "@$cleanLocation"
        else -> ""
    }

    val palette = getPalette(course.colorTheme, isDark = true)
    val baseBg = if (hasCustomColor) Color(cardColorArgb.toInt()) else palette.bg
    val cardAlpha = if (hasCustomColor || isFullTransparent || isTranslucent) 0.7f else 1.0f
    val cardTextColor = if (hasCustomColor) resolveReadableTextColor(baseBg) else palette.text
    val displayName = course.name + if (!course.credits.isNullOrBlank()) "（${course.credits}）" else ""

    val cornerModifier = if (useSystemCornerRadius && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        modifier.cornerRadius(android.R.dimen.system_app_widget_background_radius)
    } else {
        modifier.cornerRadius(if (useSystemCornerRadius) 20.dp else 14.dp)
    }

    GlanceColumn(
        modifier = cornerModifier
            .glanceBackground(ColorProvider(baseBg.copy(alpha = cardAlpha)))
            .glancePadding(horizontal = horizontalPadding, vertical = 8.dp),
        verticalAlignment = GlanceAlignment.CenterVertically
    ) {
        GlanceText(
            text = displayName,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(cardTextColor),
                fontSize = 14.sp,
                fontWeight = GlanceFontWeight.Bold
            )
        )
        if (infoText.isNotEmpty()) {
            GlanceSpacer(modifier = GlanceModifier.glanceHeight(2.dp))
            GlanceText(
                text = infoText,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(cardTextColor.copy(alpha = 0.85f)),
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Suppress("RestrictedApi")
@Composable
fun CourseWidgetContent1x2(
    context: Context,
    todayCourses: List<DisplayCourse>,
    timeNodeMap: Map<Int, TimeNode>,
    isTranslucent: Boolean,
    isFullTransparent: Boolean = false,
    cardColorArgb: Long = -1L,
    showFullTimeRange: Boolean = false
) {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    val nextCourse = todayCourses.firstOrNull()
    if (nextCourse == null) {
        // 今天没有课程时（仅 1x2 与 1x4），不显示课程卡片
        GlanceBox(
            modifier = GlanceModifier
                .glanceFillMaxSize()
                .appWidgetBackground()
                .glanceBackground(ColorProvider(Color.Transparent))
                .glanceClickable(actionStartActivity(intent))
        ) {}
        return
    }

    SingleCourseWidgetCard(
        displayCourse = nextCourse,
        timeNodeMap = timeNodeMap,
        isTranslucent = isTranslucent,
        isFullTransparent = isFullTransparent,
        cardColorArgb = cardColorArgb,
        showFullTimeRange = showFullTimeRange,
        horizontalPadding = 12.dp,
        modifier = GlanceModifier
            .glanceFillMaxSize()
            .appWidgetBackground()
            .glanceClickable(actionStartActivity(intent))
    )
}

@Suppress("RestrictedApi")
@Composable
fun CourseWidgetContent1x4(
    context: Context,
    todayCourses: List<DisplayCourse>,
    timeNodeMap: Map<Int, TimeNode>,
    isTranslucent: Boolean,
    isFullTransparent: Boolean = false,
    cardColorArgb: Long = -1L
) {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    val firstCourse = todayCourses.getOrNull(0)
    val secondCourse = todayCourses.getOrNull(1)
    if (firstCourse == null) {
        // 今天没有课程时（仅 1x2 与 1x4），不显示课程卡片
        GlanceBox(
            modifier = GlanceModifier
                .glanceFillMaxSize()
                .glanceBackground(ColorProvider(Color.Transparent))
                .glanceClickable(actionStartActivity(intent))
        ) {}
        return
    }

    // 左右两张卡片统一采用系统小组件圆角（Android 12+），使内侧与外侧四角完全对称，
    // 呈现两个独立的圆角矩形卡片。
    GlanceRow(
        modifier = GlanceModifier
            .glanceFillMaxSize()
            .glanceBackground(ColorProvider(Color.Transparent)),
        verticalAlignment = GlanceAlignment.CenterVertically
    ) {
        // 左边：距离上课时间最近的一节课程
        SingleCourseWidgetCard(
            displayCourse = firstCourse,
            timeNodeMap = timeNodeMap,
            isTranslucent = isTranslucent,
            isFullTransparent = isFullTransparent,
            cardColorArgb = cardColorArgb,
            showFullTimeRange = true,
            horizontalPadding = 14.dp,
            useSystemCornerRadius = true,
            modifier = GlanceModifier
                .defaultWeight()
                .glanceFillMaxHeight()
                .glanceClickable(actionStartActivity(intent))
        )
        GlanceSpacer(modifier = GlanceModifier.glanceWidth(12.dp))
        // 右边：接下来的第二节课程（若今日仅剩 1 节则右侧留空不显示卡片）
        if (secondCourse != null) {
            SingleCourseWidgetCard(
                displayCourse = secondCourse,
                timeNodeMap = timeNodeMap,
                isTranslucent = isTranslucent,
                isFullTransparent = isFullTransparent,
                cardColorArgb = cardColorArgb,
                showFullTimeRange = true,
                horizontalPadding = 14.dp,
                useSystemCornerRadius = true,
                modifier = GlanceModifier
                    .defaultWeight()
                    .glanceFillMaxHeight()
                    .glanceClickable(actionStartActivity(intent))
            )
        } else {
            GlanceBox(
                modifier = GlanceModifier
                    .defaultWeight()
                    .glanceFillMaxHeight()
            ) {}
        }
    }
}

class CourseWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CourseWidget()
}

class CourseWidget2x2Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CourseWidget2x2()
}

class CourseWidget1x2Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CourseWidget1x2()
}

class CourseWidget1x4Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CourseWidget1x4()
}


// --- 9. 后台守护任务 (WorkManager) ---

