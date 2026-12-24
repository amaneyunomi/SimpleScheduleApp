package com.example.simpleschedule.ui.screens

import com.example.simpleschedule.data.local.datastore.SettingsKeys
import com.example.simpleschedule.data.local.datastore.dataStore
import com.example.simpleschedule.data.local.room.*
import com.example.simpleschedule.ui.theme.*
import com.example.simpleschedule.utils.*
import com.example.simpleschedule.viewmodel.ScheduleViewModel
import com.example.simpleschedule.receiver.ReminderEngine
import com.example.simpleschedule.receiver.CourseAlarmService
import com.example.simpleschedule.receiver.CourseAlarmReceiver
import com.example.simpleschedule.receiver.buildCourseNotification
import com.example.simpleschedule.receiver.NotificationState
import com.example.simpleschedule.widget.CourseWidgetReceiver
import com.example.simpleschedule.widget.CourseWidget2x2Receiver
import com.example.simpleschedule.widget.CourseWidget1x2Receiver
import com.example.simpleschedule.widget.CourseWidget1x4Receiver
import com.example.simpleschedule.widget.CourseWeekWidgetReceiver
import com.example.simpleschedule.widget.loadWidgetEmptyBitmap
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale

// Miuix（小米风格）组件 —— 使用别名导入，避免与 material3 / foundation 的同名组件冲突
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar as MiuixFloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem as MiuixFloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.FloatingActionButton as MiuixFloatingActionButton
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.preference.SwitchPreference as MiuixSwitchPreference
import top.yukonga.miuix.kmp.preference.ArrowPreference as MiuixArrowPreference
import top.yukonga.miuix.kmp.window.WindowBottomSheet as MiuixWindowBottomSheet
import top.yukonga.miuix.kmp.theme.miuixShape
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.DpSize
// Miuix 官方背景采样与模糊（miuix-blur），用于悬浮底栏的液态玻璃
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.blur.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.example.simpleschedule.ui.miuix.LocalUseMiuix
import com.example.simpleschedule.ui.miuix.UI_STYLE_MIUIX
import com.example.simpleschedule.ui.miuix.PopupMenuEntry
import com.example.simpleschedule.ui.miuix.StyleAlertDialog
import com.example.simpleschedule.ui.miuix.StyleDialog
import com.example.simpleschedule.ui.miuix.StyleDropdownMenu
import com.example.simpleschedule.ui.miuix.materialMenuBackground

import android.annotation.SuppressLint
import java.io.File
import java.io.InputStream
import kotlinx.coroutines.launch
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
import android.window.BackEvent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import com.example.simpleschedule.ui.components.*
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
import androidx.glance.layout.fillMaxSize as glanceFillMaxSize
import androidx.glance.layout.fillMaxWidth as glanceFillMaxWidth
import androidx.glance.layout.height as glanceHeight
import androidx.glance.layout.padding as glancePadding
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

@Composable
fun AppBackHandler(enabled: Boolean, onBack: () -> Unit): Modifier {
    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        var scale by remember { mutableStateOf(1f) }
        var translateX by remember { mutableStateOf(0f) }
        var cornerRadius by remember { mutableStateOf(0.dp) }

        PredictiveBackHandler { progress ->
            try {
                progress.collect { event ->
                    scale = 1f - (event.progress * 0.08f)
                    translateX = if (event.swipeEdge == BackEvent.EDGE_LEFT) {
                        event.progress * 56f
                    } else {
                        -event.progress * 56f
                    }
                    cornerRadius = (event.progress * 24).dp
                }
                onBack()
                scale = 1f
                translateX = 0f
                cornerRadius = 0.dp
            } catch (e: Exception) {
                scale = 1f
                translateX = 0f
                cornerRadius = 0.dp
            }
        }

        return Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = translateX
                if (cornerRadius > 0.dp) {
                    clip = true
                    shape = RoundedCornerShape(cornerRadius)
                }
            }
    } else {
        BackHandler(enabled = true, onBack = onBack)
        return Modifier
    }
}

@Composable
fun DotMatrixBackground(isDark: Boolean) {
    val dotColor = if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.06f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val spacing = 16.dp.toPx()
        val dotRadius = 1.dp.toPx()
        var x = 0f
        while (x < size.width) {
            var y = 0f
            while (y < size.height) {
                drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                y += spacing
            }
            x += spacing
        }
    }
}

/**
 * Miuix 官方 `FloatingNavigationBar` 的默认圆角（`FloatingToolbarDefaults.CornerRadius` = 50.dp）。
 * 玻璃层必须沿用同一个值，否则开启玻璃后圆角会与关闭时不一致。
 */
private val MIUIX_FLOATING_NAV_BAR_CORNER_RADIUS = 50.dp

/**
 * 液态玻璃底栏外观 —— 基于 Miuix 官方 `miuix-blur` 的 backdrop 采样实现。
 *
 * 官方文档：https://compose-miuix-ui.github.io/miuix/zh_CN/guide/blur
 *
 * 做法：
 *  - [backdrop] 由调用方（MainActivity）用 `rememberLayerBackdrop()` 创建，
 *    并通过 `Modifier.layerBackdrop` 记录 **底栏背后的内容**（NavHost 区域）。
 *    底栏本身必须放在采样层之外，否则会自采样。
 *  - 底栏用官方 `Modifier.textureBlur` 采样并模糊背后内容，再叠加官方
 *    `BlurColors` / `BlendColorEntry` 做着色，得到真正的背景模糊玻璃质感。
 *
 * 运行时能力（来自 `miuix-blur` 0.9.0 的 `Platform.android.kt`）：
 *  - `isRenderEffectSupported()` => API 31+
 *  - `isRuntimeShaderSupported()` => API 33+（模糊与混合均依赖 RuntimeShader）
 *
 * 因此本函数在 **API < 33** 时不启用官方模糊，回退为 [fallbackGlassBar]
 * （半透明 + 高光 + 描边 + 阴影），保证 minSdk 24 不崩溃、观感也不突兀。
 *
 * @param backdrop 底栏背后的内容采样；为 null 或系统不支持时自动走回退实现。
 */
private fun Modifier.miuixLiquidGlassBar(
    backdrop: LayerBackdrop?,
    shape: androidx.compose.ui.graphics.Shape,
    isDark: Boolean,
    blurRadiusPx: Float
): Modifier {
    if (backdrop == null || !isRuntimeShaderSupported()) {
        return this.fallbackGlassBar(shape, isDark)
    }
    return this.textureBlur(
        backdrop = backdrop,
        shape = shape,
        blurRadius = blurRadiusPx,
        noiseCoefficient = BlurDefaults.NoiseCoefficient,
        colors = BlurColors(
            blendColors = listOf(
                // 一层很淡的提亮，模拟玻璃的通透感
                BlendColorEntry(
                    color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.28f),
                    mode = BlurBlendMode.SrcOver
                )
            ),
            brightness = 0f,
            contrast = 1f,
            saturation = 1.15f
        )
    )
        .border(
            width = 0.75.dp,
            color = if (isDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.85f),
            shape = shape
        )
}

/**
 * 回退玻璃外观：不依赖任何 backdrop / RuntimeShader，全 API 级别可用。
 * 半透明填充 + 顶部高光渐变 + 细描边 + 柔和阴影。
 */
private fun Modifier.fallbackGlassBar(
    shape: androidx.compose.ui.graphics.Shape,
    isDark: Boolean
): Modifier {
    val baseFill = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.42f)
    val topHighlight = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.70f)
    val bottomShade = if (isDark) Color.Black.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.10f)
    val strokeColor = if (isDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.85f)
    val shadowColor = if (isDark) Color.Black.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.18f)
    return this
        .shadow(elevation = 18.dp, shape = shape, ambientColor = shadowColor, spotColor = shadowColor)
        .clip(shape)
        .background(baseFill)
        .background(
            Brush.verticalGradient(
                0f to topHighlight,
                0.45f to Color.Transparent,
                1f to bottomShade
            )
        )
        .border(0.75.dp, strokeColor, shape)
}

@Composable
fun BottomNavBar(
    isDark: Boolean,
    isFloating: Boolean = false,
    liquidGlass: Boolean = false,
    backdrop: LayerBackdrop? = null,
    currentTab: Int,
    onTabSelected: (Int) -> Unit
) {
    // 液态玻璃仅在「悬浮底栏」开启时才有意义；未开启悬浮底栏时保持零回归
    val glassOn = isFloating && liquidGlass
    // 官方 textureBlur 的 blurRadius 单位是像素（0.9.0 的 MaxBlurRadius = 400f）
    val blurRadiusPx = with(LocalDensity.current) { 24.dp.toPx() }
    // Miuix 路径：使用 Miuix NavigationBar / FloatingNavigationBar
    val useMiuix = LocalUseMiuix.current
    if (useMiuix) {
        // 官方 FloatingNavigationBar / NavigationBar 的 item 宽度由内容决定（内部没有 weight），
        // 且没有任何「指示器位置 / animationSpec」参数 —— 即使传 mode = IconAndText 也拿不到
        // 「三个 item 等宽 + 图标在上文字在下 + 选中胶囊平滑滑动」的效果。
        // 因此这里自绘容器与 item：图标/文字仍用 Miuix 官方 Icon / Text，配色取 MiuixTheme.colorScheme，
        // 外形（圆角 / 阴影 / 玻璃模糊）沿用 Miuix 官方取值，与开启玻璃时保持一致。
        val barShape = RoundedCornerShape(MIUIX_FLOATING_NAV_BAR_CORNER_RADIUS)
        val barColor = if (glassOn) Color.Transparent else MiuixTheme.colorScheme.surfaceContainer
        val pillColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.07f)
        val onSurfaceContainer = MiuixTheme.colorScheme.onSurfaceContainer
        val navItems = listOf(
            Icons.Rounded.DateRange to "TIMETABLE",
            Icons.Rounded.Settings to "SETTINGS",
            Icons.Rounded.Person to "ABOUT"
        )

        @Composable
        fun miuixItem(index: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
            val selected = currentTab == index
            val scale by animateFloatAsState(
                targetValue = if (selected) 1f else 0.9f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "miuix_nav_item_scale"
            )
            val contentAlpha by animateFloatAsState(
                targetValue = if (selected) 1f else 0.72f,
                animationSpec = tween(durationMillis = 250),
                label = "miuix_nav_item_alpha"
            )
            val tint by animateColorAsState(
                targetValue = if (selected) onSurfaceContainer else onSurfaceContainer.copy(alpha = 0.4f),
                animationSpec = tween(durationMillis = 250),
                label = "miuix_nav_item_tint"
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        alpha = contentAlpha
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onTabSelected(index) }
                    )
            ) {
                MiuixIcon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(24.dp),
                    tint = tint
                )
                Spacer(modifier = Modifier.height(3.dp))
                MiuixText(
                    text = label,
                    color = tint,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // 三个 item 等宽；指示胶囊用 animateDpAsState 平滑滑动到目标 item（与 MD3E 一致），
        // 宽度由 BoxWithConstraints 的 maxWidth 推导，避免写死宽度导致第 3 个 item 错位 / 溢出。
        @Composable
        fun miuixBarContent(itemHeight: androidx.compose.ui.unit.Dp) {
            BoxWithConstraints {
                val itemWidth = maxWidth / 3
                val indicatorOffset by animateDpAsState(
                    targetValue = itemWidth * currentTab.coerceIn(0, 2),
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                    label = "miuix_nav_indicator"
                )
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset + 4.dp, y = 2.dp)
                        .size(itemWidth - 8.dp, itemHeight - 4.dp)
                        .background(pillColor, RoundedCornerShape(24.dp))
                )
                Row(
                    modifier = Modifier.width(itemWidth * 3),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEachIndexed { index, item ->
                        Box(
                            modifier = Modifier.width(itemWidth).height(itemHeight),
                            contentAlignment = Alignment.Center
                        ) {
                            miuixItem(index, item.first, item.second)
                        }
                    }
                }
            }
        }

        if (isFloating) {
            // 与官方 FloatingNavigationBar 相同的底部间距算法，保证位置不回归
            val navBarBottom = WindowInsets.navigationBars
                .only(WindowInsetsSides.Bottom)
                .asPaddingValues()
                .calculateBottomPadding()
            val bottomPaddingValue = if (navBarBottom != 0.dp) 8.dp + navBarBottom else 36.dp
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = bottomPaddingValue)
                        .then(if (glassOn) Modifier else Modifier.shadow(1.dp, barShape))
                        .then(
                            if (glassOn) Modifier.miuixLiquidGlassBar(
                                backdrop = backdrop,
                                shape = barShape,
                                isDark = isDark,
                                blurRadiusPx = blurRadiusPx
                            ) else Modifier.background(barColor, barShape)
                        )
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    miuixBarContent(56.dp)
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().background(barColor)) {
                MiuixHorizontalDivider()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(vertical = 6.dp)
                ) {
                    miuixBarContent(64.dp)
                }
            }
        }
        return
    }

    val borderColor = if (isDark) BorderDark else BorderLight
    val accent = LocalAccentColor.current
    val activeColor = accent ?: if (isDark) Color.White else Color.Black
    val inactiveColor = if (isDark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.4f)
    val indicatorColor = accent?.copy(alpha = 0.12f)
        ?: if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)

    @Composable
    fun Item(index: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
        NavBarItem(
            icon = icon,
            label = label,
            isActive = currentTab == index,
            color = if (currentTab == index) activeColor else inactiveColor,
            onClick = { onTabSelected(index) }
        )
    }

    if (isFloating) {
        Box(modifier = Modifier.wrapContentSize().padding(bottom = 20.dp), contentAlignment = Alignment.BottomCenter) {
            val floatingShape = RoundedCornerShape(32.dp)
            Surface(
                color = if (glassOn) Color.Transparent
                else if (isDark) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.2f),
                shape = floatingShape,
                border = if (glassOn) null else BorderStroke(0.5.dp, borderColor.copy(alpha = 0.3f)),
                shadowElevation = if (glassOn) 0.dp else 10.dp,
                tonalElevation = 0.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 24.dp)
                    .then(
                        if (glassOn) Modifier.miuixLiquidGlassBar(
                            backdrop = backdrop,
                            shape = floatingShape,
                            isDark = isDark,
                            blurRadiusPx = blurRadiusPx
                        ) else Modifier
                    )
            ) {
                // 底栏内容宽度必须由外层可用宽度推导：Surface 有 horizontal padding、
                // 内层 Box 还有 padding，若写死 itemWidth*3 会超出可用宽度，
                // 导致第 3 个 item 被挤压、指示器按绝对 offset 溢出到底栏外。
                BoxWithConstraints(modifier = Modifier.padding(6.dp)) {
                    val itemWidth = maxWidth / 3
                    val indicatorOffset by animateDpAsState(
                        targetValue = itemWidth * currentTab.coerceIn(0, 2),
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                        label = "nav_indicator"
                    )
                    Box(
                        modifier = Modifier.offset(x = indicatorOffset).size(itemWidth, 48.dp)
                            .background(indicatorColor, RoundedCornerShape(24.dp))
                    )
                    Row(modifier = Modifier.width(itemWidth * 3), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.width(itemWidth).height(48.dp), contentAlignment = Alignment.Center) {
                            Item(0, Icons.Rounded.DateRange, "TIMETABLE")
                        }
                        Box(modifier = Modifier.width(itemWidth).height(48.dp), contentAlignment = Alignment.Center) {
                            Item(1, Icons.Rounded.Settings, "SETTINGS")
                        }
                        Box(modifier = Modifier.width(itemWidth).height(48.dp), contentAlignment = Alignment.Center) {
                            Item(2, Icons.Rounded.Person, "ABOUT")
                        }
                    }
                }
            }
        }
    } else {
        Surface(
            color = if (isDark) BgDark.copy(alpha = 0.85f) else BgLight.copy(alpha = 0.85f),
            border = BorderStroke(0.5.dp, borderColor),
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Item(0, Icons.Rounded.DateRange, "TIMETABLE")
                Item(1, Icons.Rounded.Settings, "SETTINGS")
                Item(2, Icons.Rounded.Person, "ABOUT")
            }
        }
    }
}

@Composable
fun NavBarItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    val animatedColor by animateColorAsState(targetValue = color, label = "nav_item_color")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    ) {
        Icon(icon, contentDescription = label, tint = animatedColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal, color = animatedColor, letterSpacing = 1.sp)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    viewModel: ScheduleViewModel, courses: List<DisplayCourse>, timeNodes: List<TimeNode>, currentWeek: Int, totalWeeks: Int, scheduleGroups: List<ScheduleGroup>, currentScheduleId: String, isDark: Boolean,
    onAddClick: () -> Unit, onManageCoursesClick: () -> Unit, onManageTimetablesClick: () -> Unit, onScheduleSettingsClick: () -> Unit,
    onEditCourse: (Course) -> Unit, onWebViewImportClick: () -> Unit, onCsvImportClick: () -> Unit, onShareCodeClick: () -> Unit, onCreateScheduleClick: () -> Unit
) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedCourseWithWeek by remember { mutableStateOf<Pair<DisplayCourse, Int>?>(null) }
    var showAddMenu by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var scheduleIdToDelete by remember { mutableStateOf<String?>(null) }
    var scheduleNameToDelete by remember { mutableStateOf<String?>(null) }
    val makeUpRules by viewModel.makeUpRules.collectAsState()
    var showMakeUpManagerSheet by remember { mutableStateOf(false) }
    var quickMakeUpTargetDate by remember { mutableStateOf<String?>(null) }
    var showMakeUpGuideDialog by remember { mutableStateOf(false) }

    val currentSchedule = scheduleGroups.find { it.id == currentScheduleId }
    val currentScheduleName = currentSchedule?.name ?: "课表"
    val startDate = currentSchedule?.startDate ?: ""
    val pagerState = rememberPagerState(initialPage = (currentWeek - 1).coerceAtLeast(0), pageCount = { totalWeeks.coerceAtLeast(1) })

    val showNotThisWeek by viewModel.showNotThisWeek.collectAsState()
    val bottomBlank by viewModel.bottomBlank.collectAsState()
    val materialYou by viewModel.materialYou.collectAsState()
    val useMiuix = LocalUseMiuix.current

    @Composable
    fun AddDropdownMenu() {
        StyleDropdownMenu(
            expanded = showAddMenu,
            onDismissRequest = { showAddMenu = false },
            menuModifier = Modifier.materialMenuBackground(isDark, borderColor),
            materialTextColor = textColor,
            materialDividerColor = borderColor,
            entries = listOf(
                PopupMenuEntry("手动添加课程", icon = Icons.Rounded.Edit, onClick = { showAddMenu = false; onAddClick() }),
                PopupMenuEntry("从教务导入课表/考试", icon = Icons.Rounded.School, dividerBefore = true, onClick = { showAddMenu = false; onWebViewImportClick() }),
                PopupMenuEntry("从 CSV 文件导入", icon = Icons.Rounded.FileUpload, onClick = { showAddMenu = false; onCsvImportClick() }),
                PopupMenuEntry("分享口令导入", icon = Icons.Rounded.Share, onClick = { showAddMenu = false; onShareCodeClick() }),
                PopupMenuEntry("调休快捷换课", icon = Icons.Rounded.SwapHoriz, dividerBefore = true, onClick = {
                    showAddMenu = false
                    showMakeUpManagerSheet = true
                }),
            ),
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (useMiuix) {
            // Miuix 路径：Miuix TopAppBar
            MiuixTopAppBar(
                title = currentScheduleName,
                subtitle = "第 ${pagerState.currentPage + 1} 周",
                navigationIcon = {
                    MiuixIconButton(onClick = { showMoreSheet = true }) {
                        MiuixIcon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Menu")
                    }
                },
                actions = {
                    Box {
                        MiuixIconButton(onClick = { showAddMenu = true }) {
                            MiuixIcon(Icons.Rounded.Add, contentDescription = "Add")
                        }
                        AddDropdownMenu()
                    }
                    MiuixIconButton(onClick = { showMoreSheet = true }) {
                        MiuixIcon(Icons.Rounded.MoreVert, contentDescription = "More")
                    }
                }
            )
        } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Column(modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = { showMoreSheet = true })) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(currentScheduleName, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Menu", tint = textColor)
                    }
                    Text("第 ${pagerState.currentPage + 1} 周", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.6f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box {
                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = textColor, modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { showAddMenu = true })
                    AddDropdownMenu()
                }
                Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = textColor, modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { showMoreSheet = true })
            }
        }
        }

        LaunchedEffect(currentWeek) {
            val safePage = (currentWeek - 1).coerceIn(0, totalWeeks - 1)
            if (pagerState.currentPage != safePage) pagerState.animateScrollToPage(safePage)
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            val weekForThisPage = page + 1
            val coursesForThisPage = remember(courses, weekForThisPage, showNotThisWeek, makeUpRules, startDate) {
                val occupiedSlots = mutableSetOf<String>()

                val currentCourses = mutableListOf<Pair<DisplayCourse, Boolean>>()
                for (day in 1..7) {
                    val dayDate = getDateByWeekAndDay(weekForThisPage, day, startDate) ?: ""
                    val targetRule = makeUpRules.find { it.targetDate.isNotEmpty() && it.targetDate == dayDate }
                    val holidayRule = makeUpRules.find { it.sourceDate.isNotEmpty() && it.sourceDate == dayDate }

                    if (targetRule != null) {
                        // 目标上课日：显示从 sourceDate 调过来的课
                        val srcInfo = getWeekAndDay(targetRule.sourceDate, startDate)
                        if (srcInfo != null) {
                            val (srcWeek, srcDay) = srcInfo
                            val sourceCourses = courses.filter { dc ->
                                val weeksList = dc.course.weeks.removeSurrounding("[", "]").split(",").mapNotNull { it.trim().toIntOrNull() }
                                weeksList.contains(srcWeek) && dc.displayDay == srcDay
                            }
                            sourceCourses.forEach { sc ->
                                val mapped = sc.copy(displayDay = day)
                                for (node in mapped.displayStartNode..mapped.displayEndNode) {
                                    occupiedSlots.add("${mapped.displayDay}_$node")
                                }
                                currentCourses.add(Pair(mapped, false))
                            }
                        }
                    } else if (holidayRule != null) {
                        // 被调走的放假日：原课已被移走，不显示排课
                    } else {
                        // 正常日：正常排本周当天的课
                        val normalCourses = courses.filter { dc ->
                            val weeksList = dc.course.weeks.removeSurrounding("[", "]").split(",").mapNotNull { it.trim().toIntOrNull() }
                            weeksList.contains(weekForThisPage) && dc.displayDay == day
                        }
                        normalCourses.forEach { nc ->
                            for (node in nc.displayStartNode..nc.displayEndNode) {
                                occupiedSlots.add("${nc.displayDay}_$node")
                            }
                            currentCourses.add(Pair(nc, false))
                        }
                    }
                }

                val futureCourses = mutableListOf<Pair<DisplayCourse, Boolean>>()
                if (showNotThisWeek) {
                    val potentialFutures = courses.mapNotNull { dc ->
                        val weeksList = dc.course.weeks.removeSurrounding("[", "]").split(",").mapNotNull { it.trim().toIntOrNull() }
                        if (!weeksList.contains(weekForThisPage)) {
                            val futureWeeks = weeksList.filter { it > weekForThisPage }.sorted()
                            if (futureWeeks.isNotEmpty() && (futureWeeks.first() - weekForThisPage <= 3)) {
                                return@mapNotNull Pair(dc, futureWeeks.first())
                            }
                        }
                        null
                    }.sortedBy { it.second }

                    for ((dc, _) in potentialFutures) {
                        var hasConflict = false
                        for (node in dc.displayStartNode..dc.displayEndNode) {
                            if (occupiedSlots.contains("${dc.displayDay}_$node")) {
                                hasConflict = true
                                break
                            }
                        }
                        if (!hasConflict) {
                            for (node in dc.displayStartNode..dc.displayEndNode) {
                                occupiedSlots.add("${dc.displayDay}_$node")
                            }
                            futureCourses.add(Pair(dc, true))
                        }
                    }
                }
                currentCourses + futureCourses
            }

            val makeUpDayMap = remember(makeUpRules, weekForThisPage, startDate) {
                val map = mutableMapOf<Int, MakeUpRule>()
                for (day in 1..7) {
                    val dayDate = getDateByWeekAndDay(weekForThisPage, day, startDate) ?: ""
                    val rule = makeUpRules.find { it.targetDate.isNotEmpty() && it.targetDate == dayDate }
                    if (rule != null) map[day] = rule
                }
                map
            }

            val holidayDayMap = remember(makeUpRules, weekForThisPage, startDate) {
                val map = mutableMapOf<Int, MakeUpRule>()
                for (day in 1..7) {
                    val dayDate = getDateByWeekAndDay(weekForThisPage, day, startDate) ?: ""
                    val rule = makeUpRules.find { it.sourceDate.isNotEmpty() && it.sourceDate == dayDate }
                    if (rule != null) map[day] = rule
                }
                map
            }

            TimetableGrid(
                viewModel = viewModel,
                coursesForThisPage = coursesForThisPage,
                timeNodes = timeNodes,
                isDark = isDark,
                bottomBlank = bottomBlank,
                startDate = startDate,
                displayedWeek = weekForThisPage,
                materialYou = materialYou,
                makeUpDayMap = makeUpDayMap,
                holidayDayMap = holidayDayMap,
                onDayLongPress = { _, dateStr -> quickMakeUpTargetDate = dateStr },
                onCourseClick = { course, isFuture -> selectedCourseWithWeek = Pair(course, if (isFuture) 0 else weekForThisPage) }
            )
        }
    }

    if (selectedCourseWithWeek != null) {
        val (course, clickedWeek) = selectedCourseWithWeek!!
        CourseDetailDialog(
            displayCourse = course,
            clickedWeek = clickedWeek,
            isDark = isDark,
            materialYou = materialYou,
            viewModel = viewModel,
            onDismiss = { selectedCourseWithWeek = null },
            onDelete = { viewModel.deleteCourse(course.course.id); selectedCourseWithWeek = null },
            onEdit = {
                selectedCourseWithWeek = null
                onEditCourse(
                    course.course.copy(
                        dayOfWeek = course.displayDay,
                        startNode = course.displayStartNode,
                        endNode = course.displayEndNode
                    )
                )
            }
        )
    }

    if (scheduleIdToDelete != null) {
        DeleteScheduleDialog(
            isDark = isDark,
            scheduleName = scheduleNameToDelete ?: "课表",
            onDismiss = { scheduleIdToDelete = null; scheduleNameToDelete = null },
            onConfirm = {
                val targetId = scheduleIdToDelete!!
                if (scheduleGroups.size <= 1) {
                    Toast.makeText(context, "必须至少保留一个课表喵！", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.deleteSchedule(targetId)
                }
                scheduleIdToDelete = null; scheduleNameToDelete = null
            }
        )
    }

    if (quickMakeUpTargetDate != null) {
        val targetDate = quickMakeUpTargetDate!!
        val existingTargetRule = makeUpRules.find { it.targetDate == targetDate }
        val existingSourceRule = makeUpRules.find { it.sourceDate == targetDate }

        QuickMakeUpDialog(
            isDark = isDark,
            dateStr = targetDate,
            existingTargetRule = existingTargetRule,
            existingSourceRule = existingSourceRule,
            onDismiss = { quickMakeUpTargetDate = null },
            onSaveRule = { sourceDate, tDate ->
                viewModel.addMakeUpRule(sourceDate, tDate)
                quickMakeUpTargetDate = null
            },
            onDeleteRule = { ruleId ->
                viewModel.deleteMakeUpRule(ruleId)
                quickMakeUpTargetDate = null
            },
            onOpenFullManager = {
                showMakeUpManagerSheet = true
            }
        )
    }

    if (showMakeUpManagerSheet) {
        MakeUpManagerBottomSheet(
            isDark = isDark,
            makeUpRules = makeUpRules,
            onDismiss = { showMakeUpManagerSheet = false },
            onAddRule = { sourceDate, targetDate ->
                viewModel.addMakeUpRule(sourceDate, targetDate)
            },
            onDeleteRule = { ruleId ->
                viewModel.deleteMakeUpRule(ruleId)
            },
            onShowGuide = {
                showMakeUpGuideDialog = true
            }
        )
    }

    if (showMakeUpGuideDialog) {
        MakeUpFeatureGuideDialog(
            isDark = isDark,
            onDismiss = {
                viewModel.markMakeUpGuideSeen()
                showMakeUpGuideDialog = false
            }
        )
    }

    if (showMoreSheet) {
        MoreMenuBottomSheet(
            isDark = isDark,
            currentPagerWeek = pagerState.currentPage + 1,
            totalWeeks = totalWeeks,
            scheduleGroups = scheduleGroups,
            currentScheduleId = currentScheduleId,
            onBrowseWeek = { targetWeek -> coroutineScope.launch { pagerState.animateScrollToPage(targetWeek - 1) } },
            onSwitchSchedule = { viewModel.switchSchedule(it); showMoreSheet = false },
            onCreateScheduleClick = { showMoreSheet = false; onCreateScheduleClick() },
            onDismiss = { showMoreSheet = false },
            onManageCoursesClick = onManageCoursesClick,
            onTimetableManageClick = onManageTimetablesClick,
            onScheduleSettingsClick = onScheduleSettingsClick,
            onDeleteScheduleClick = { id, name -> scheduleIdToDelete = id; scheduleNameToDelete = name }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@SuppressLint("MissingPermission")
@Composable
fun TimetableGrid(
    viewModel: ScheduleViewModel,
    coursesForThisPage: List<Pair<DisplayCourse, Boolean>>,
    timeNodes: List<TimeNode>,
    isDark: Boolean,
    bottomBlank: Boolean,
    startDate: String,
    displayedWeek: Int,
    materialYou: Boolean,
    makeUpDayMap: Map<Int, MakeUpRule> = emptyMap(),
    holidayDayMap: Map<Int, MakeUpRule> = emptyMap(),
    onDayLongPress: (Int, String) -> Unit = { _, _ -> },
    onCourseClick: (DisplayCourse, Boolean) -> Unit
) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val context = LocalContext.current
    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    val showSat by viewModel.showSat.collectAsState()
    val showSun by viewModel.showSun.collectAsState()
    val cellHeightDp by viewModel.cellHeight.collectAsState()
    val cornerRadiusDp by viewModel.cornerRadius.collectAsState()
    val hideTime by viewModel.hideTime.collectAsState()
    val vibration by viewModel.vibration.collectAsState()
    val courseColorPool by viewModel.courseColorPool.collectAsState()

    val allDays = remember { listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN") }

    val visualColMap = remember(showSat, showSun) {
        mutableMapOf<Int, Int>().apply {
            var colIdx = 0
            for (day in 1..7) {
                if ((day == 6 && !showSat) || (day == 7 && !showSun)) continue
                put(day, colIdx++)
            }
        }
    }
    val daysCount = remember(visualColMap) { visualColMap.size.coerceAtLeast(1) }

    val timeColWidthDp = 45.dp
    val maxRow = timeNodes.size.coerceAtLeast(1)
    val scrollState = rememberScrollState()
    var draggingCourseId by remember { mutableStateOf<String?>(null) }

    val (dateList, currentMonth) = remember(startDate, displayedWeek) {
        val dates = mutableListOf<Int>()
        var monthVal = 1
        val calendar = Calendar.getInstance()
        try {
            if (startDate.isNotEmpty()) {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                calendar.time = sdf.parse(startDate) ?: Date()
                while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
                    calendar.add(Calendar.DAY_OF_YEAR, -1)
                }
                calendar.add(Calendar.DAY_OF_YEAR, (displayedWeek - 1) * 7)
                monthVal = calendar.get(Calendar.MONTH) + 1
                for (i in 0..6) {
                    dates.add(calendar.get(Calendar.DAY_OF_MONTH))
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            } else {
                repeat(7) { dates.add(1) }
            }
        } catch (e: Exception) {
            dates.clear()
            repeat(7) { dates.add(1) }
        }
        Pair(dates, monthVal)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.width(timeColWidthDp).padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("$currentMonth\n月", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = textColor.copy(alpha = 0.6f), textAlign = TextAlign.Center)
            }

            for (day in 1..7) {
                if (visualColMap.containsKey(day)) {
                    val isMakeUp = makeUpDayMap.containsKey(day)
                    val isHoliday = holidayDayMap.containsKey(day)
                    val dayDateStr = getDateByWeekAndDay(displayedWeek, day, startDate) ?: ""

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    if (dayDateStr.isNotEmpty()) {
                                        if (vibration) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                try { vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)) } catch (e: Exception) {}
                                            } else {
                                                @Suppress("DEPRECATION")
                                                try { vibrator.vibrate(50) } catch (e: Exception) {}
                                            }
                                        }
                                        onDayLongPress(day, dayDateStr)
                                    }
                                }
                            )
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(allDays[day-1], fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.4f))
                        Spacer(modifier = Modifier.height(2.dp))
                        val displayDate = if (dateList.size == 7) dateList[day-1].toString() else "-"
                        Text(displayDate, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.8f))
                        if (isMakeUp) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Text(
                                    text = "调休",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        } else if (isHoliday) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                color = (if (isDark) Color(0xFFEF4444) else Color(0xFFDC2626)).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(0.5.dp, if (isDark) Color(0xFFEF4444) else Color(0xFFDC2626))
                            ) {
                                Text(
                                    text = "放假",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        val totalHeight = cellHeightDp.dp * maxRow + if (bottomBlank) 150.dp else 0.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState, enabled = draggingCourseId == null)
        ) {
            Column {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(totalHeight).padding(end = 12.dp)) {
                    val colWidthDp = (maxWidth - timeColWidthDp) / daysCount
                    val cellHeightPx = with(LocalDensity.current) { cellHeightDp.dp.toPx() }
                    val colWidthPx = with(LocalDensity.current) { colWidthDp.toPx() }

                    for (i in 1..maxRow) {
                        Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).offset(y = cellHeightDp.dp * i).background(borderColor))
                    }
                    for (i in 1..daysCount) {
                        Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).offset(x = timeColWidthDp + colWidthDp * i).background(borderColor))
                    }

                    // 调休高亮细线框住整天及淡底色强调
                    makeUpDayMap.keys.forEach { makeUpDay ->
                        val mappedCol = visualColMap[makeUpDay]
                        if (mappedCol != null) {
                            val colX = timeColWidthDp + colWidthDp * mappedCol
                            Box(
                                modifier = Modifier
                                    .offset(x = colX, y = 0.dp)
                                    .size(width = colWidthDp, height = cellHeightDp.dp * maxRow)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.04f), RoundedCornerShape(cornerRadiusDp.dp))
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(cornerRadiusDp.dp)
                                    )
                            )
                        }
                    }

                    timeNodes.forEachIndexed { index, node ->
                        Column(
                            modifier = Modifier.width(timeColWidthDp).height(cellHeightDp.dp).offset(y = cellHeightDp.dp * index).padding(top = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("${node.nodeIndex}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f))
                            if (!hideTime) {
                                Text("${node.startTime}\n${node.endTime}", fontSize = 8.sp, color = textColor.copy(alpha = 0.4f), textAlign = TextAlign.Center, lineHeight = 10.sp)
                            }
                        }
                    }

                    coursesForThisPage.forEach { (displayCourse, isFuture) ->
                        val mappedCol = visualColMap[displayCourse.displayDay]
                        if (mappedCol != null) {
                            val course = displayCourse.course
                            val palette = getCoursePalette(course.colorTheme, isDark, materialYou, course.name, courseColorPool)
                            var dragOffset by remember { mutableStateOf(Offset.Zero) }
                            var isDragging by remember { mutableStateOf(false) }

                            val baseOffsetX = timeColWidthDp + colWidthDp * mappedCol
                            val baseOffsetY = cellHeightDp.dp * (displayCourse.displayStartNode - 1)
                            val cardHeight = cellHeightDp.dp * (displayCourse.displayEndNode - displayCourse.displayStartNode + 1)

                            var isVisible by remember { mutableStateOf(false) }
                            LaunchedEffect(displayCourse.course.id) { isVisible = true }
                            val alphaAnim by animateFloatAsState(targetValue = if (isVisible) 1f else 0f, animationSpec = tween(400), label = "alpha")
                            val scaleAnim by animateFloatAsState(targetValue = if (isVisible) 1f else 0.8f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "scale")

                            Box(
                                modifier = Modifier
                                    .offset {
                                        if (isDragging) {
                                            IntOffset((baseOffsetX.toPx() + dragOffset.x).roundToInt(), (baseOffsetY.toPx() + dragOffset.y).roundToInt())
                                        } else {
                                            IntOffset(baseOffsetX.toPx().roundToInt(), baseOffsetY.toPx().roundToInt())
                                        }
                                    }
                                    .size(width = colWidthDp, height = cardHeight)
                                    .graphicsLayer {
                                        alpha = alphaAnim
                                        scaleX = scaleAnim
                                        scaleY = scaleAnim
                                    }
                                    .padding(2.5.dp)
                                    .let { if (isDragging) it.shadow(12.dp, RoundedCornerShape(cornerRadiusDp.dp)) else it }
                                    .pointerInput(course.id) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                isDragging = true
                                                draggingCourseId = course.id
                                                if (vibration && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                    try { vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)) } catch (e: Exception) {}
                                                }
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffset += dragAmount
                                            },
                                            onDragEnd = {
                                                isDragging = false
                                                draggingCourseId = null
                                                val deltaCols = (dragOffset.x / colWidthPx).roundToInt()
                                                val deltaRows = (dragOffset.y / cellHeightPx).roundToInt()
                                                if (deltaCols != 0 || deltaRows != 0) {
                                                    val targetCol = (mappedCol + deltaCols).coerceIn(0, daysCount - 1)
                                                    val newDay = visualColMap.entries.find { it.value == targetCol }?.key ?: course.dayOfWeek
                                                    viewModel.updateCoursePosition(course.id, newDay - displayCourse.displayDay, deltaRows, course)
                                                }
                                                dragOffset = Offset.Zero
                                            },
                                            onDragCancel = {
                                                isDragging = false
                                                draggingCourseId = null
                                                dragOffset = Offset.Zero
                                            }
                                        )
                                    }
                                    .clickable { if (!isDragging) onCourseClick(displayCourse, isFuture) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(cornerRadiusDp.dp))
                                        .background(if (isFuture) Color.Transparent else palette.bg)
                                        .border(
                                            width = if (isFuture) 1.dp else 0.5.dp,
                                            color = palette.border,
                                            shape = RoundedCornerShape(cornerRadiusDp.dp)
                                        )
                                ) {
                                    if (!isFuture) {
                                        Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(palette.accent))
                                    }
                                    Column(modifier = Modifier.fillMaxSize().padding(start = 6.dp, top = 4.dp, end = 4.dp, bottom = 4.dp)) {
                                        val weeksList = course.weeks.removeSurrounding("[", "]").split(",").mapNotNull { it.trim().toIntOrNull() }
                                        if (isFuture) {
                                            val isOddOnly = weeksList.isNotEmpty() && weeksList.all { it % 2 != 0 } && weeksList.size > 1
                                            val isEvenOnly = weeksList.isNotEmpty() && weeksList.all { it % 2 == 0 } && weeksList.size > 1
                                            val badgeText = if (isOddOnly) "[非本周(单)]" else if (isEvenOnly) "[非本周(双)]" else "[非本周]"
                                            Text(badgeText, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 2.dp))
                                        }
                                        Text(
                                            text = course.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isFuture) textColor.copy(alpha = 0.5f) else palette.text,
                                            lineHeight = 14.sp,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp).heightIn(max = cardHeight * 0.5f)
                                        ) {
                                            Icon(Icons.Rounded.LocationOn, contentDescription = "Loc", tint = if (isFuture) textColor.copy(alpha = 0.4f) else palette.text.copy(alpha = 0.7f), modifier = Modifier.size(10.dp).padding(top = 1.dp))
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = course.location.replace("楼", ""),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (isFuture) textColor.copy(alpha = 0.4f) else palette.text.copy(alpha = 0.7f),
                                                lineHeight = 11.sp,
                                                maxLines = 4,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // 为网格底部增加手势条沉浸留白
                val bottomNavHeight = 96.dp 
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                Spacer(modifier = Modifier.height(bottomNavHeight))
            }
        }
    }
}

@Composable
fun ScheduleSettingsScreen(
    viewModel: ScheduleViewModel, scheduleGroups: List<ScheduleGroup>, currentScheduleId: String, currentWeek: Int, timeNodeCount: Int, totalWeeks: Int, isDark: Boolean,
    onBack: () -> Unit, onRenameSchedule: (String, String) -> Unit, onWeekChange: (Int) -> Unit, onStartDateChange: (String) -> Unit, onTotalWeeksChange: (Int) -> Unit,
    onManageTimetableClick: () -> Unit, onManageCoursesClick: () -> Unit, onMoreAppearanceClick: () -> Unit
) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)
    val context = LocalContext.current

    val currentSchedule = scheduleGroups.find { it.id == currentScheduleId }
    var scheduleName by remember(currentScheduleId) { mutableStateOf(currentSchedule?.name ?: "") }
    var showChangeWeekDialog by remember { mutableStateOf(false) }
    var showTotalWeeksDialog by remember { mutableStateOf(false) }

    val showSat by viewModel.showSat.collectAsState()
    val showSun by viewModel.showSun.collectAsState()
    val showNotThisWeek by viewModel.showNotThisWeek.collectAsState()
    val cellHeightDp by viewModel.cellHeight.collectAsState()
    val cornerRadiusDp by viewModel.cornerRadius.collectAsState()

    val predictiveBackEnabled by viewModel.predictiveBackEnabled.collectAsState()
    val backModifier = AppBackHandler(predictiveBackEnabled) { onBack() }
    val useMiuix = LocalUseMiuix.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(backModifier)
            .then(if (useMiuix) Modifier.background(MiuixTheme.colorScheme.surface) else Modifier)
    ) {
        if (useMiuix) {
            MiuixTopAppBar(
                title = "课表设置",
                navigationIcon = {
                    MiuixIconButton(onClick = onBack) {
                        MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = textColor, modifier = Modifier.clickable { onBack() }.padding(8.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("课表设置", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            item {
                if (useMiuix) {
                    MiuixCard(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiuixText("课表名称", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                            MiuixTextField(
                                value = scheduleName,
                                onValueChange = { scheduleName = it; onRenameSchedule(currentScheduleId, it) },
                                singleLine = true,
                                modifier = Modifier.width(170.dp),
                                insideMargin = DpSize(12.dp, 8.dp),
                                textStyle = MiuixTheme.textStyles.main.copy(
                                    textAlign = TextAlign.End,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp).background(surfaceColor, RoundedCornerShape(12.dp)).border(0.5.dp, borderColor, RoundedCornerShape(12.dp))) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("课表名称", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                            OutlinedTextField(
                                value = scheduleName,
                                onValueChange = { scheduleName = it; onRenameSchedule(currentScheduleId, it) },
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.6f)),
                                singleLine = true,
                                modifier = Modifier.width(150.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor.copy(alpha = 0.6f),
                                    cursorColor = textColor
                                )
                            )
                        }
                    }
                }
            }
            item {
                if (useMiuix) {
                    MiuixSmallTitle(text = "课表数据")
                } else {
                    Text("课表数据", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp, start = 4.dp))
                }
                SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                    SettingValueItem(title = "上课时间", value = "点击此处更改", textColor = textColor, borderColor = borderColor, onClick = onManageTimetableClick)
                    SettingValueItem(title = "第一周的第一天", value = formatDateForDisplay(currentSchedule?.startDate ?: ""), textColor = textColor, borderColor = borderColor, onClick = {
                        showDatePicker(context, currentSchedule?.startDate ?: "") { newDate ->
                            onStartDateChange(newDate)
                        }
                    })
                    SettingValueItem(title = "当前周", value = "第 $currentWeek 周", textColor = textColor, borderColor = borderColor, onClick = { showChangeWeekDialog = true })
                    SettingValueItem(title = "一天课程节数", value = "$timeNodeCount 节", textColor = textColor, borderColor = borderColor)
                    SettingValueItem(title = "学期周数", value = "$totalWeeks 周", textColor = textColor, borderColor = borderColor, onClick = { showTotalWeeksDialog = true })
                    SettingValueItem(title = "管理已添加课程", value = "", showBottomBorder = false, textColor = textColor, borderColor = borderColor, onClick = onManageCoursesClick)
                }
                Spacer(modifier = Modifier.height(if (useMiuix) 20.dp else 32.dp))
            }
            item {
                if (useMiuix) {
                    MiuixSmallTitle(text = "课表外观")
                } else {
                    Text("课表外观", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp, start = 4.dp))
                }
                SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                    SettingCheckboxItem(title = "显示周六", checked = showSat, onCheckedChange = { viewModel.updateSetting(SettingsKeys.SHOW_SAT, it) }, textColor = textColor, borderColor = borderColor, isDark = isDark)
                    SettingCheckboxItem(title = "显示周日", checked = showSun, onCheckedChange = { viewModel.updateSetting(SettingsKeys.SHOW_SUN, it) }, textColor = textColor, borderColor = borderColor, isDark = isDark)
                    SettingCheckboxItem(title = "显示非本周课程", checked = showNotThisWeek, onCheckedChange = { viewModel.updateSetting(SettingsKeys.SHOW_NOT_THIS_WEEK, it) }, textColor = textColor, borderColor = borderColor, isDark = isDark)
                    SettingValueItem(title = "课程格子高度", value = "${cellHeightDp.roundToInt()} dp", textColor = textColor, borderColor = borderColor)
                    SettingValueItem(title = "格子圆角半径", value = "${cornerRadiusDp.roundToInt()} dp", textColor = textColor, borderColor = borderColor)
                    SettingItemWithSubtext(
                        title = "更多外观设置",
                        subtext = "背景、文字颜色和大小、不透明度等",
                        showBottomBorder = false,
                        textColor = textColor,
                        borderColor = borderColor,
                        onClick = onMoreAppearanceClick
                    )
                }
                Spacer(modifier = Modifier.height(if (useMiuix) 20.dp else 32.dp))
            }
            item {
                if (useMiuix) {
                    MiuixCard(
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(16.dp),
                        colors = MiuixCardDefaults.defaultColors(
                            color = if (isDark) Color(0xFF1C1228) else Color(0xFFFAF5FF)
                        ),
                        onClick = { Toast.makeText(context, "已设为默认配置", Toast.LENGTH_SHORT).show() }
                    ) {
                        MiuixText("将此课表配置用作默认配置", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFFD8B4FE) else Color(0xFF581C87))
                        Spacer(modifier = Modifier.height(6.dp))
                        MiuixText("应用此项后，新建的课表会使用此课表中除了上课时间、课表名称、开学日期以外的配置，后续对该课表的修改并不会同步到新的课表中。", fontSize = 11.sp, color = if (isDark) Color(0xFFD8B4FE).copy(alpha = 0.75f) else Color(0xFF581C87).copy(alpha = 0.75f), lineHeight = 16.sp)
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth().clickable {
                        Toast.makeText(context, "已设为默认配置", Toast.LENGTH_SHORT).show()
                    }.background(if (isDark) Color(0xFF1C1228) else Color(0xFFFAF5FF), RoundedCornerShape(12.dp)).border(0.5.dp, if (isDark) Color(0xFF581C87) else Color(0xFFD8B4FE), RoundedCornerShape(12.dp)).padding(16.dp)) {
                        Column {
                            Text("将此课表配置用作默认配置", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFFD8B4FE) else Color(0xFF581C87))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("应用此项后，新建的课表会使用此课表中除了上课时间、课表名称、开学日期以外的配置，后续对该课表的修改并不会同步到新的课表中。", fontSize = 10.sp, color = if (isDark) Color(0xFFD8B4FE).copy(alpha = 0.7f) else Color(0xFF581C87).copy(alpha = 0.7f), lineHeight = 14.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(48.dp).navigationBarsPadding())
            }
        }
    }

    if (showChangeWeekDialog) {
        ChangeWeekDialog(isDark = isDark, title = "设置当前周", currentValue = currentWeek, maxValue = totalWeeks, onDismiss = { showChangeWeekDialog = false }, onConfirm = { onWeekChange(it); showChangeWeekDialog = false })
    }
    if (showTotalWeeksDialog) {
        ChangeWeekDialog(isDark = isDark, title = "设置学期周数", currentValue = totalWeeks, maxValue = 30, onDismiss = { showTotalWeeksDialog = false }, onConfirm = { onTotalWeeksChange(it); showTotalWeeksDialog = false })
    }
}

@Composable
fun ReminderSettingsContent(viewModel: ScheduleViewModel, isDark: Boolean) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)
    val context = LocalContext.current

    val reminderEnabled by viewModel.reminderEnabled.collectAsState()
    val reminderNotifyEnabled by viewModel.reminderNotifyEnabled.collectAsState()
    val reminderVoiceEnabled by viewModel.reminderVoiceEnabled.collectAsState()
    val reminderAdvanceMins by viewModel.reminderAdvanceMins.collectAsState()
    val dynamicIslandEnabled by viewModel.dynamicIslandEnabled.collectAsState()
    val notificationMode by viewModel.notificationMode.collectAsState()
    val islandContentConfig by viewModel.islandContentConfig.collectAsState()

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var hasNotificationPermission by remember { mutableStateOf(true) }
    var hasExactAlarmPermission by remember { mutableStateOf(true) }
    var hasBatteryExemption by remember { mutableStateOf(true) }
    var hasPromotionPermission by remember { mutableStateOf(true) }

    val checkAllPermissions = {
        hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.areNotificationsEnabled()
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        hasExactAlarmPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        hasBatteryExemption = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            powerManager.isIgnoringBatteryOptimizations(context.packageName)
        } else {
            true
        }

        hasPromotionPermission = if (Build.VERSION.SDK_INT >= 36) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.canPostPromotedNotifications()
        } else {
            true
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                checkAllPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val useMiuix = LocalUseMiuix.current

    Column(modifier = Modifier.fillMaxWidth()) {
        SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                        SettingCheckboxItemWithSubtext(
                            title = "启用上课提醒",
                            subtext = "在系统后台自动计算下一节课的时间，并在上课前通过闹钟准时触发提醒。需确保已授予后台允许及精确闹钟权限",
                            checked = reminderEnabled,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                                        try {
                                            val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                data = android.net.Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                            Toast.makeText(context, "请先授予精确闹钟权限喵！", Toast.LENGTH_SHORT).show()
                                        } catch (e: Exception) {
                                            val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                            context.startActivity(intent)
                                        }
                                        return@SettingCheckboxItemWithSubtext
                                    }
                                }
                                viewModel.updateSetting(SettingsKeys.REMINDER_ENABLED, checked)
                            },
                            textColor = textColor,
                            borderColor = borderColor,
                            isDark = isDark,
                            showBottomBorder = reminderEnabled
                        )

                        AnimatedVisibility(
                            visible = reminderEnabled,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                Column(modifier = Modifier.padding(16.dp).background(if(isDark) Color(0xFF27272A) else Color(0xFFE4E4E7), RoundedCornerShape(8.dp)).padding(16.dp)) {
                                    Text("提前提醒时间: $reminderAdvanceMins 分钟", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                                    Slider(
                                        value = reminderAdvanceMins.toFloat(),
                                        onValueChange = { viewModel.updateSetting(SettingsKeys.REMINDER_ADVANCE_MINS, it.roundToInt()) },
                                        valueRange = 1f..30f,
                                        steps = 28,
                                        colors = SliderDefaults.colors(thumbColor = textColor, activeTrackColor = textColor, inactiveTrackColor = textColor.copy(alpha = 0.2f))
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "提示：如果遇到上一门课上完了而接下来还有课，且课间休息短于您设置的提前时间，系统将在上节课刚下课时立刻为您播报",
                                        fontSize = 10.sp,
                                        color = textColor.copy(alpha = 0.6f),
                                        lineHeight = 14.sp
                                    )
                                }

                                SettingCheckboxItem(
                                    title = "显示通知栏提醒",
                                    checked = reminderNotifyEnabled,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                                            val isGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                            } else {
                                                notificationManager.areNotificationsEnabled()
                                            }
                                            
                                            if (!isGranted) {
                                                try {
                                                    val intent = Intent().apply {
                                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                            action = android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                                            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                        } else {
                                                            action = "android.settings.APP_NOTIFICATION_SETTINGS"
                                                            putExtra("app_package", context.packageName)
                                                            putExtra("app_uid", context.applicationInfo.uid)
                                                        }
                                                    }
                                                    context.startActivity(intent)
                                                    Toast.makeText(context, "请先授予通知权限喵！", Toast.LENGTH_SHORT).show()
                                                } catch (e: Exception) {
                                                    val intent = Intent(android.provider.Settings.ACTION_SETTINGS)
                                                    context.startActivity(intent)
                                                }
                                                return@SettingCheckboxItem
                                            }
                                        }
                                        viewModel.updateSetting(SettingsKeys.REMINDER_NOTIFY_ENABLED, checked)
                                    },
                                    textColor = textColor,
                                    borderColor = borderColor,
                                    isDark = isDark,
                                    showBottomBorder = true
                                )

                                AnimatedVisibility(
                                    visible = reminderNotifyEnabled,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                            .background(if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7), RoundedCornerShape(8.dp))
                                    ) {
                                        Column {
                                            // 通知方式选择：标准通知 / 实时活动通知 / 小米超级岛通知
                                            var showModeMenu by remember { mutableStateOf(false) }
                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                SettingValueItem(
                                                    title = "通知方式",
                                                    value = HyperOsIslandSupport.modeLabel(notificationMode),
                                                    textColor = textColor,
                                                    borderColor = borderColor,
                                                    onClick = { showModeMenu = true }
                                                )
                                                Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) {
                                                    StyleDropdownMenu(
                                                        expanded = showModeMenu,
                                                        onDismissRequest = { showModeMenu = false },
                                                        menuModifier = Modifier.materialMenuBackground(isDark, borderColor),
                                                        materialTextColor = textColor,
                                                        entries = HyperOsIslandSupport.NotificationMode.entries.map { mode ->
                                                            PopupMenuEntry(
                                                                text = HyperOsIslandSupport.modeLabel(mode),
                                                                selected = mode == notificationMode,
                                                                onClick = {
                                                                    viewModel.updateSetting(SettingsKeys.NOTIFICATION_MODE, mode.name)
                                                                    showModeMenu = false
                                                                }
                                                            )
                                                        },
                                                    )
                                                }
                                            }

                                            Text(
                                                HyperOsIslandSupport.modeDescription(notificationMode),
                                                fontSize = 10.sp,
                                                color = textColor.copy(alpha = 0.6f),
                                                lineHeight = 14.sp,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                            )

                                            // 选中「小米超级岛通知」时提示需要自行绕过白名单
                                            if (notificationMode == HyperOsIslandSupport.NotificationMode.XIAOMI_ISLAND) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                                        .fillMaxWidth()
                                                        .background(if (isDark) Color(0xFF291E1A) else Color(0xFFFFF7ED), RoundedCornerShape(8.dp))
                                                        .border(0.5.dp, if (isDark) Color(0xFF78350F) else Color(0xFFFED7AA), RoundedCornerShape(8.dp))
                                                        .padding(12.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.Top) {
                                                        Icon(
                                                            Icons.Rounded.Warning,
                                                            contentDescription = null,
                                                            tint = if (isDark) Color(0xFFFDBA74) else Color(0xFFEA580C),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            HyperOsIslandSupport.XIAOMI_WHITELIST_WARNING,
                                                            fontSize = 10.sp,
                                                            color = if (isDark) Color(0xFFFDBA74) else Color(0xFF9A3412),
                                                            lineHeight = 14.sp
                                                        )
                                                    }
                                                }

                                                // 超级岛大岛左侧三个文本槽位的内容类型自定义
                                                var openSlotMenu by remember { mutableStateOf<String?>(null) }
                                                listOf<Triple<String, HyperOsIslandSupport.IslandField, (HyperOsIslandSupport.IslandField) -> HyperOsIslandSupport.IslandContentConfig>>(
                                                    Triple("标题上方小字", islandContentConfig.frontTitle) { field ->
                                                        islandContentConfig.copy(frontTitle = field)
                                                    },
                                                    Triple("主标题", islandContentConfig.title) { field ->
                                                        islandContentConfig.copy(title = field)
                                                    },
                                                    Triple("副标题", islandContentConfig.content) { field ->
                                                        islandContentConfig.copy(content = field)
                                                    }
                                                ).forEach { (slotTitle, currentField, buildConfig) ->
                                                    Box(modifier = Modifier.fillMaxWidth()) {
                                                        SettingValueItem(
                                                            title = slotTitle,
                                                            value = HyperOsIslandSupport.islandFieldLabel(currentField),
                                                            textColor = textColor,
                                                            borderColor = borderColor,
                                                            onClick = { openSlotMenu = slotTitle }
                                                        )
                                                        Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) {
                                                            StyleDropdownMenu(
                                                                expanded = openSlotMenu == slotTitle,
                                                                onDismissRequest = { openSlotMenu = null },
                                                                menuModifier = Modifier.materialMenuBackground(isDark, borderColor),
                                                                materialTextColor = textColor,
                                                                entries = HyperOsIslandSupport.IslandField.entries.map { field ->
                                                                    PopupMenuEntry(
                                                                        text = HyperOsIslandSupport.islandFieldLabel(field),
                                                                        selected = field == currentField,
                                                                        onClick = {
                                                                            viewModel.updateSetting(
                                                                                SettingsKeys.ISLAND_CONTENT_CONFIG,
                                                                                HyperOsIslandSupport.encodeIslandContentConfig(buildConfig(field))
                                                                            )
                                                                            openSlotMenu = null
                                                                        }
                                                                    )
                                                                },
                                                            )
                                                        }
                                                    }
                                                }

                                                Text(
                                                    "说明：以上三个文本槽位均位于超级岛大岛左侧区域。右侧区域按小米官方文档仅支持图标（picInfo），暂时无法显示文字；小岛同样仅支持图标。",
                                                    fontSize = 10.sp,
                                                    color = textColor.copy(alpha = 0.6f),
                                                    lineHeight = 14.sp,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                SettingCheckboxItem(
                                    title = "开启语音播报",
                                    checked = reminderVoiceEnabled,
                                    onCheckedChange = { viewModel.updateSetting(SettingsKeys.REMINDER_VOICE_ENABLED, it) },
                                    textColor = textColor,
                                    borderColor = borderColor,
                                    isDark = isDark,
                                    showBottomBorder = true
                                )

                                SettingValueItem(title = "发送一条测试提醒", value = "10秒后触发", showBottomBorder = false, textColor = textColor, borderColor = borderColor, onClick = {
                                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                                    
                                    // 1. 检测精确闹钟权限
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                                        context.startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                                        Toast.makeText(context, "请先允许精确闹钟权限喵", Toast.LENGTH_SHORT).show()
                                        return@SettingValueItem
                                    }

                                    // 3. 设置测试提醒 (5秒后触发 即将上课，25秒后切换为 正在上课，60秒后下课自动清理)
                                    val triggerTime = System.currentTimeMillis() + 5000
                                    val classStartTime = triggerTime + 20000
                                    val classEndTime = classStartTime + 35000
                                    ReminderEngine.scheduleAlarmByParams(
                                        context,
                                        "【测试】课A",
                                        "地球",
                                        "测试",
                                        triggerTime,
                                        classStartTime,
                                        classEndTime,
                                        reminderNotifyEnabled,
                                        reminderVoiceEnabled,
                                        "slate"
                                    )
                                    Toast.makeText(context, "已设置测试提醒：5秒后触发，25秒后上课，60秒后下课。请锁定屏幕或退回桌面测试喵！", Toast.LENGTH_LONG).show()
                                })
                            }
                        }
                }

                // 2. 权限自检与后台兼容卡片
                Spacer(modifier = Modifier.height(24.dp))
                if (useMiuix) {
                    MiuixSmallTitle(text = "权限自检与后台兼容")
                } else {
                    Text("权限自检与后台兼容", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp, start = 4.dp))
                }
                SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                        // 1. 通知权限
                        PermissionCheckRow(
                            title = "通知栏通知权限",
                            description = "接收上课课程详情通知的必要前提",
                            granted = hasNotificationPermission,
                            isDark = isDark,
                            textColor = textColor,
                            borderColor = borderColor,
                            onGrantClick = {
                                try {
                                    val intent = Intent().apply {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            action = android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        } else {
                                            action = "android.settings.APP_NOTIFICATION_SETTINGS"
                                            putExtra("app_package", context.packageName)
                                            putExtra("app_uid", context.applicationInfo.uid)
                                        }
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    val intent = Intent(android.provider.Settings.ACTION_SETTINGS)
                                    context.startActivity(intent)
                                }
                            }
                        )
                        
                        // 2. 精确闹钟权限
                        PermissionCheckRow(
                            title = "精确闹钟权限",
                            description = "允许系统后台计算闹钟并准时发出课前通知",
                            granted = hasExactAlarmPermission,
                            isDark = isDark,
                            textColor = textColor,
                            borderColor = borderColor,
                            onGrantClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    try {
                                        val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = android.net.Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                        context.startActivity(intent)
                                    }
                                }
                            }
                        )

                        // 3. 忽略电池优化
                        PermissionCheckRow(
                            title = "忽略电池优化 (防杀后台)",
                            description = "避免系统因休眠清理后台进程导致提醒失效",
                            granted = hasBatteryExemption,
                            isDark = isDark,
                            textColor = textColor,
                            borderColor = borderColor,
                            showBottomBorder = Build.VERSION.SDK_INT >= 36,
                            onGrantClick = {
                                try {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        val intent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                            data = android.net.Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    }
                                } catch (e: Exception) {
                                    try {
                                        val intent = Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                        context.startActivity(intent)
                                    } catch (ex: Exception) {
                                        Toast.makeText(context, "无法打开电池优化设置", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )

                        // 4. 实况通知权限 (仅 Android 16+)
                        if (Build.VERSION.SDK_INT >= 36) {
                            PermissionCheckRow(
                                title = "实况通知权限 (安卓16+)",
                                description = "允许在状态栏展示实时通知/Live Update倒计时",
                                granted = hasPromotionPermission,
                                isDark = isDark,
                                textColor = textColor,
                                borderColor = borderColor,
                                showBottomBorder = false,
                                onGrantClick = {
                                    try {
                                        val intent = Intent("android.settings.APP_NOTIFICATION_PROMOTION_SETTINGS").apply {
                                            putExtra("android.provider.extra.APP_PACKAGE", context.packageName)
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "无法打开实况通知设置，请前往系统通知设置手动开启", Toast.LENGTH_LONG).show()
                                    }
                                }
                            )
                        }
                }
                
                // 国产系统后台兼容提示
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isDark) Color(0xFF291E1A) else Color(0xFFFFF7ED), RoundedCornerShape(12.dp))
                        .border(0.5.dp, if (isDark) Color(0xFF78350F) else Color(0xFFFED7AA), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Info,
                                contentDescription = "OEM Tips",
                                tint = if (isDark) Color(0xFFFDBA74) else Color(0xFFEA580C),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "后台兼容与实时通知适配建议",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFFDBA74) else Color(0xFFC2410C)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "【重要提醒】\n" +
                            "部分系统（如 ColorOS、OriginOS、HyperOS、HarmonyOS）在执行「一键清理/优化内存」时会强制注销本应用的所有后台提醒闹钟。若想保证提醒 100% 准时，请务必在「最近任务/多任务卡片」页面对本应用卡片下拉加锁，并确保开启「自启动」与电池「无限制」权限喵！\n" +
                            "课前提醒使用「小米超级岛通知」时请你自己想办法绕过焦点通知白名单，并授予本应用焦点通知权限喵。",
                            fontSize = 11.sp,
                            color = textColor.copy(alpha = 0.85f),
                            lineHeight = 16.sp
                        )
                    }
                }
    }
}

@Composable
fun PermissionCheckRow(
    title: String,
    description: String,
    granted: Boolean,
    isDark: Boolean,
    textColor: Color,
    borderColor: Color,
    showBottomBorder: Boolean = true,
    onGrantClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            if (LocalUseMiuix.current) {
                MiuixText(text = title)
                MiuixText(text = description)
            } else {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, fontSize = 11.sp, color = textColor.copy(alpha = 0.5f), lineHeight = 14.sp)
            }
        }
        
        if (LocalUseMiuix.current) {
            // Miuix 路径：Miuix Button + Miuix Text
            MiuixButton(
                onClick = { if (!granted) onGrantClick() },
                modifier = Modifier.height(32.dp),
                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                MiuixText(text = if (granted) "已授予" else "去授予")
            }
        } else {
        Button(
            onClick = { if (!granted) onGrantClick() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (granted) {
                    if (isDark) Color(0xFF065F46) else Color(0xFFD1FAE5)
                } else {
                    if (isDark) Color(0xFF991B1B) else Color(0xFFFEE2E2)
                },
                contentColor = if (granted) {
                    if (isDark) Color(0xFF34D399) else Color(0xFF065F46)
                } else {
                    if (isDark) Color(0xFFF87171) else Color(0xFF991B1B)
                }
            ),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.height(32.dp)
        ) {
            Text(
                text = if (granted) "已授予" else "去授予",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        }
    }
    if (showBottomBorder) {
        if (LocalUseMiuix.current) {
            MiuixHorizontalDivider()
        } else {
            Divider(color = borderColor, thickness = 0.5.dp)
        }
    }
}

// ===== 设置页搜索（四分类）相关声明 =====

// android.window.BackEvent.EDGE_LEFT 的字面量副本（API 34），
// 仅在 SDK >= 34 的预测式返回分支中读取，避免在低 minSdk 下产生 API 级别警告。
private const val EDGE_LEFT = 0

private data class SettingsSearchEntry(val title: String, val keywords: String = "")

private fun SettingsSearchEntry.matches(q: String): Boolean =
    title.lowercase().contains(q) || keywords.lowercase().contains(q)

private val UI_STYLE_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("界面风格", "Miuix MD3E")
)

private val THEME_MODE_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("亮暗模式切换", "深色 浅色 亮暗 主题 模式 Light Dark 白天 夜间")
)

private val MORE_APPEARANCE_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("更多外观设置", "外观 自定义 全局主色调 课程颜色分配池 网格属性 格子高度 圆角 隐藏时间")
)

private val WIDGET_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("将课表添加到桌面", "有日视图和周视图可选哦 桌面小组件"),
    SettingsSearchEntry("桌面小部件半透明/毛玻璃化", "开启后小部件背景将变为半透明 毛玻璃模糊"),
    SettingsSearchEntry("桌面小部件背景全透明", "全透明 透明背景 课程卡片半透明 桌面小组件"),
    SettingsSearchEntry("小部件课程卡片配色", "自定义 卡片 背景色 半透明 配色 小组件"),
    SettingsSearchEntry("自定义空视图图片", "没有课的时候显示的图片 小组件")
)

private val APPEARANCE_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("根据桌面壁纸更改主题色", "主题色 壁纸 Material You"),
    SettingsSearchEntry("预测式返回效果", "在支持的 Android 14+ 设备上侧滑返回将有缩放预览效果"),
    SettingsSearchEntry("悬浮底栏样式", "开启后底栏将变为圆角悬浮样式"),
    SettingsSearchEntry("模糊底栏", "模糊底栏 液态玻璃 悬浮底栏 玻璃 毛玻璃 半透明 高光"),
    SettingsSearchEntry("页面切换动画", "左右滑动 淡入淡出"),
    SettingsSearchEntry("课表下方增加留白区域", "开启后，课表下方会多出一段空白区域"),
    SettingsSearchEntry("振动反馈", "点击、滑动等操作时有振动反馈")
)

private val COURSE_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("设置当前课表", "课表"),
    SettingsSearchEntry("日期之间调课", "将某天的课移动到另一天")
)

private val MISC_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("允许后台运行和自启", "点击后，一般在「耗电管理」或者跟电池相关的选项中进行设置"),
    SettingsSearchEntry("忽略电池优化", "忽略后，桌面小部件的刷新也许会更稳定一些，课前提醒也能更准时"),
    SettingsSearchEntry("自动检查更新", "更新 版本"),
    SettingsSearchEntry("清除内置浏览器缓存", "缓存")
)

private val REMINDER_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("启用上课提醒", "在系统后台自动计算下一节课的时间，并在上课前通过闹钟准时触发提醒"),
    SettingsSearchEntry("提前提醒时间", "分钟 课间休息"),
    SettingsSearchEntry("显示通知栏提醒", "通知栏 通知权限"),
    SettingsSearchEntry("通知方式", "标准通知 实时活动通知 小米超级岛通知"),
    SettingsSearchEntry("开启语音播报", "语音"),
    SettingsSearchEntry("发送一条测试提醒", "测试 10秒后触发"),
    SettingsSearchEntry("权限自检与后台兼容", "权限 自检 后台兼容"),
    SettingsSearchEntry("通知栏通知权限", "接收上课课程详情通知的必要前提"),
    SettingsSearchEntry("精确闹钟权限", "允许系统后台计算闹钟并准时发出课前通知"),
    SettingsSearchEntry("忽略电池优化 (防杀后台)", "避免系统因休眠清理后台进程导致提醒失效"),
    SettingsSearchEntry("实况通知权限 (安卓16+)", "允许在状态栏展示实时通知/Live Update倒计时"),
)

private val DATA_SEARCH_ENTRIES = listOf(
    SettingsSearchEntry("本地数据备份与恢复", "备份 恢复 本地"),
    SettingsSearchEntry("本地导出 JSON", "导出全量备份 仅导出当前课表"),
    SettingsSearchEntry("本地导入 JSON", "选择本地 JSON 文件恢复"),
    SettingsSearchEntry("云端备份与同步", "云存储设置 上次云备份"),
    SettingsSearchEntry("WebDAV", "服务器地址 云端文件保存路径 用户名 密码 授权码 测试连接 云端备份 云端恢复"),
    SettingsSearchEntry("SMB 局域网", "服务器 IP 主机名 端口 共享文件夹 文件路径 域名 工作组 SMB 备份 恢复"),
    SettingsSearchEntry("选择数据恢复方式", "全量覆盖恢复 增量合并导入")
)

/** 设置分类（一级列表项）：id / 标题 / 副标题 / 图标 / 该分类下的搜索条目。 */
private data class SettingsCategoryInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val entries: List<SettingsSearchEntry>
)

private val SETTINGS_CATEGORIES: List<SettingsCategoryInfo> = listOf(
    SettingsCategoryInfo(
        id = "appearance",
        title = "外观与界面",
        subtitle = "主题色、底栏样式、动画与振动反馈",
        icon = Icons.Rounded.Palette,
        entries = UI_STYLE_SEARCH_ENTRIES + THEME_MODE_SEARCH_ENTRIES + APPEARANCE_SEARCH_ENTRIES + MORE_APPEARANCE_SEARCH_ENTRIES
    ),
    SettingsCategoryInfo(
        id = "widget",
        title = "桌面小部件",
        subtitle = "桌面小组件的添加与外观",
        icon = Icons.Rounded.Widgets,
        entries = WIDGET_SEARCH_ENTRIES
    ),
    SettingsCategoryInfo(
        id = "course",
        title = "课表",
        subtitle = "当前课表与调课",
        icon = Icons.Rounded.School,
        entries = COURSE_SEARCH_ENTRIES
    ),
    SettingsCategoryInfo(
        id = "notification",
        title = "通知与提醒",
        subtitle = "上课提醒、通知方式与权限自检",
        icon = Icons.Rounded.Notifications,
        entries = REMINDER_SEARCH_ENTRIES
    ),
    SettingsCategoryInfo(
        id = "data",
        title = "数据管理",
        subtitle = "本地与云端备份恢复",
        icon = Icons.Rounded.Storage,
        entries = DATA_SEARCH_ENTRIES
    ),
    SettingsCategoryInfo(
        id = "misc",
        title = "其他",
        subtitle = "后台运行、更新与缓存",
        icon = Icons.Rounded.Tune,
        entries = MISC_SEARCH_ENTRIES
    )
)

/** 当前搜索词（空串表示不过滤）。 */
private val LocalSettingsSearchQuery = compositionLocalOf { "" }

/** 当前所在分类标题，用于「分类标题命中则整组显示」。 */
private val LocalSettingsCategoryTitle = compositionLocalOf { "" }

/** 条目级门控：query 为空、分类标题命中、或标题/说明命中时渲染 content。 */
@Composable
private fun SettingsSearchGate(title: String, keywords: String = "", content: @Composable () -> Unit) {
    val query = LocalSettingsSearchQuery.current
    if (query.isEmpty()) {
        content()
        return
    }
    val q = query.lowercase()
    val category = LocalSettingsCategoryTitle.current
    if (category.lowercase().contains(q) || SettingsSearchEntry(title, keywords).matches(q)) {
        content()
    }
}

/** 分组级门控：组内任意条目命中（或分类标题命中）时才渲染该分组容器。 */
@Composable
private fun SettingsGroupGate(entries: List<SettingsSearchEntry>, content: @Composable () -> Unit) {
    val query = LocalSettingsSearchQuery.current
    if (query.isEmpty()) {
        content()
        return
    }
    val q = query.lowercase()
    val category = LocalSettingsCategoryTitle.current
    if (category.lowercase().contains(q) || entries.any { it.matches(q) }) {
        content()
    }
}

/** 分类级门控：分类标题命中或组内任意条目命中时才渲染整个分类。 */
@Composable
private fun SettingsCategoryGate(title: String, entries: List<SettingsSearchEntry>, content: @Composable () -> Unit) {
    val query = LocalSettingsSearchQuery.current
    if (query.isEmpty()) {
        CompositionLocalProvider(LocalSettingsCategoryTitle provides title) { content() }
        return
    }
    val q = query.lowercase()
    if (title.lowercase().contains(q) || entries.any { it.matches(q) }) {
        CompositionLocalProvider(LocalSettingsCategoryTitle provides title) { content() }
    }
}

/**
 * 「全局配置」页的层级 / 搜索状态。
 *
 * 必须由调用方在 **MiuixThemeIf 之上** 创建并传入：切换 UI 风格时
 * `MiuixThemeIf` 的 if/else 两个分支是不同的组合，会整体拆掉并重建其下的
 * 整棵子树，普通的 `remember` 状态（包括 `rememberSaveable`）都会随之丢失，
 * 导致在「外观与界面」二级页切换风格后被弹回一级页。
 */
@Stable
class SettingsLevelState {
    var searchQuery by mutableStateOf("")
    var selectedCategoryId by mutableStateOf<String?>(null)

    /** 回到一级页并清空搜索词（与「全局配置」页离开组合时的原有行为一致）。 */
    fun reset() {
        searchQuery = ""
        selectedCategoryId = null
    }
}

@Composable
fun GlobalSettingsScreen(
    viewModel: ScheduleViewModel,
    isDark: Boolean,
    onAdjustCourseClick: () -> Unit,
    onMoreAppearanceClick: () -> Unit = {},
    levelState: SettingsLevelState = remember { SettingsLevelState() }
) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)
    val context = LocalContext.current

    val bottomBlank by viewModel.bottomBlank.collectAsState()
    val vibration by viewModel.vibration.collectAsState()
    val materialYou by viewModel.materialYou.collectAsState()
    val warnTimetableError by viewModel.warnTimetableError.collectAsState()
    val autoUpdate by viewModel.autoUpdate.collectAsState()
    val widgetTranslucent by viewModel.widgetTranslucent.collectAsState()
    val widgetFullTransparent by viewModel.widgetFullTransparent.collectAsState()
    val widgetCardColor by viewModel.widgetCardColor.collectAsState()
    val floatingBottomBar by viewModel.floatingBottomBar.collectAsState()
    val floatingBarLiquidGlass by viewModel.floatingBarLiquidGlass.collectAsState()
    val tabAnimationType by viewModel.tabAnimationType.collectAsState()
    val predictiveBackEnabled by viewModel.predictiveBackEnabled.collectAsState()
    val uiStyle by viewModel.uiStyle.collectAsState()
    val useMiuix = LocalUseMiuix.current

    var searchQuery by levelState::searchQuery
    var selectedCategoryId by levelState::selectedCategoryId
    val trimmedQuery = searchQuery.trim()
    val matchedEntries = remember(trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else {
            val q = trimmedQuery.lowercase()
            SETTINGS_CATEGORIES.flatMap { category ->
                category.entries.filter { it.matches(q) }.map { it to category }
            }
        }
    }
    val matchedCategories = remember(trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else {
            val q = trimmedQuery.lowercase()
            SETTINGS_CATEGORIES.filter { it.title.lowercase().contains(q) }
        }
    }
    val categoryTitleMatched = matchedCategories.isNotEmpty()
    val hasAnyMatch = trimmedQuery.isEmpty() || matchedEntries.isNotEmpty() || categoryTitleMatched
    val selectedCategory = SETTINGS_CATEGORIES.firstOrNull { it.id == selectedCategoryId }

    // 二级页跟随系统返回手势的预览进度（> 0 表示正在侧滑预览）
    var backProgress by remember { mutableFloatStateOf(0f) }

    // 触发返回的手势方向（EDGE_LEFT = 从左边缘侧滑，手指向右滑；反之亦然）
    var backSwipeEdge by remember { mutableIntStateOf(EDGE_LEFT) }
    // 给 AnimatedContent.transitionSpec 读取的普通（非快照）持有者：
    // [0] == true 表示本次返回由「从左边缘侧滑」触发，二级页应向右退出；
    // 程序化返回（点击返回箭头 / 普通 BackHandler）保持默认 false（向左退出，与旧行为一致）。
    val exitToRightHolder = remember { booleanArrayOf(false) }

    // 动画风格跟随「页面切换动画」设置
    val fadeSpec = tween<Float>(300)
    val offsetSpec = tween<IntOffset>(300)

    // 预测式返回：仅在「预测式返回效果」开关打开且系统支持时生效
    val predictiveBackActive = predictiveBackEnabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
    // 二级页跟随系统返回手势的预览变换（手势进行中跟随 BackEvent.progress 缩放 / 位移 / 圆角）
    // 位移方向跟随手指滑动方向：从左边缘侧滑 → 向右位移；从右边缘侧滑 → 向左位移。
    val detailGestureModifier = Modifier.graphicsLayer {
        val p = backProgress.coerceIn(0f, 1f)
        scaleX = 1f - p * 0.08f
        scaleY = 1f - p * 0.08f
        translationX = if (backSwipeEdge == EDGE_LEFT) p * 56f else -p * 56f
        if (p > 0f) {
            clip = true
            shape = RoundedCornerShape((p * 24).dp)
        }
    }

    // 只在二级页拦截系统返回键；一级页不拦截，保留底部 tab 的返回行为
    if (predictiveBackActive) {
        if (selectedCategory != null) {
            PredictiveBackHandler { progress ->
                try {
                    progress.collect { event ->
                        backSwipeEdge = event.swipeEdge
                        exitToRightHolder[0] = event.swipeEdge == EDGE_LEFT
                        backProgress = event.progress
                    }
                    backProgress = 0f
                    backSwipeEdge = EDGE_LEFT
                    selectedCategoryId = null
                } catch (e: Exception) {
                    // 手势取消：复位预览与方向
                    backProgress = 0f
                    backSwipeEdge = EDGE_LEFT
                    exitToRightHolder[0] = false
                }
            }
        }
    } else {
        BackHandler(enabled = selectedCategory != null) {
            backProgress = 0f
            backSwipeEdge = EDGE_LEFT
            exitToRightHolder[0] = false
            selectedCategoryId = null
        }
    }

    AnimatedContent(
        targetState = selectedCategory,
        transitionSpec = {
            val isEnteringDetail = targetState != null
            if (tabAnimationType == "Slide") {
                if (isEnteringDetail) {
                    // 一级 → 二级：二级页向右推入（与 NavHost enterTransition 同向）
                    // 复位上一次手势留下的退出方向，避免下一次程序化返回沿用旧方向
                    exitToRightHolder[0] = false
                    (fadeIn(fadeSpec) + slideInHorizontally(offsetSpec) { it }) togetherWith
                        (fadeOut(fadeSpec) + slideOutHorizontally(offsetSpec) { -it / 4 })
                } else {
                    // 二级 → 一级：退出方向与触发返回的手势方向一致
                    // 从左边缘侧滑（手指向右）→ 二级页向右退出；从右边缘侧滑 → 二级页向左退出
                    val sign = if (exitToRightHolder[0]) 1 else -1
                    (fadeIn(fadeSpec) + slideInHorizontally(offsetSpec) { -sign * it / 4 }) togetherWith
                        (fadeOut(fadeSpec) + slideOutHorizontally(offsetSpec) { sign * it })
                }
            } else {
                fadeIn(fadeSpec) togetherWith fadeOut(fadeSpec)
            }
        },
        modifier = Modifier.fillMaxSize(),
        label = "GlobalSettingsLevels"
    ) { category ->
    if (category == null) {
        // ================= 一级页：标题 + 搜索 + 分类列表 =================
        Column(modifier = Modifier.fillMaxSize()) {
        if (useMiuix) {
            MiuixTopAppBar(title = "全局配置")
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("全局配置", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
            }
        }

        // ===== 搜索框（MD3E / Miuix 双风格） =====
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp)) {
            if (useMiuix) {
                MiuixTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = "搜索设置项",
                    useLabelAsPlaceholder = true,
                    singleLine = true,
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            MiuixIconButton(onClick = { searchQuery = "" }) {
                                MiuixIcon(Icons.Rounded.Close, contentDescription = "清除")
                            }
                        }
                    }
                )
            } else {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("搜索设置项", color = textColor.copy(alpha = 0.5f)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = textColor.copy(alpha = 0.6f)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "清除", tint = textColor.copy(alpha = 0.6f))
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = textColor.copy(alpha = 0.6f),
                        unfocusedBorderColor = borderColor,
                        cursorColor = textColor
                    )
                )
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            item {
                // 搜索结果反馈 / 空态
                if (trimmedQuery.isNotEmpty()) {
                    if (!hasAnyMatch) {
                        if (useMiuix) {
                            MiuixText(
                                text = "没有找到相关设置项",
                                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                modifier = Modifier.padding(vertical = 24.dp, horizontal = 4.dp)
                            )
                        } else {
                            Text(
                                "没有找到相关设置项",
                                fontSize = 14.sp,
                                color = textColor.copy(alpha = 0.6f),
                                modifier = Modifier.padding(vertical = 24.dp, horizontal = 4.dp)
                            )
                        }
                    } else {
                        if (useMiuix) {
                            MiuixText(
                                text = if (matchedEntries.isEmpty()) "已显示匹配的分类" else "找到 ${matchedEntries.size} 个相关设置项",
                                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                            )
                        } else {
                            Text(
                                if (matchedEntries.isEmpty()) "已显示匹配的分类" else "找到 ${matchedEntries.size} 个相关设置项",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor.copy(alpha = 0.5f),
                                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                            )
                        }
                    }
                }
            }

            if (trimmedQuery.isEmpty()) {
                // 分类列表
                item {
                    SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                        SETTINGS_CATEGORIES.forEachIndexed { index, category ->
                            SettingsCategoryRow(
                                category = category,
                                showBottomBorder = index != SETTINGS_CATEGORIES.lastIndex,
                                textColor = textColor,
                                borderColor = borderColor,
                                onClick = { selectedCategoryId = category.id }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(100.dp).navigationBarsPadding())
                }
            } else if (matchedEntries.isNotEmpty()) {
                // 匹配的设置项条目（点击进入所属二级页，并保留搜索词）
                item {
                    SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                        matchedEntries.forEachIndexed { index, pair ->
                            SettingsSearchResultRow(
                                title = pair.first.title,
                                categoryTitle = pair.second.title,
                                showBottomBorder = index != matchedEntries.lastIndex,
                                textColor = textColor,
                                borderColor = borderColor,
                                onClick = { selectedCategoryId = pair.second.id }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(100.dp).navigationBarsPadding())
                }
            } else if (matchedCategories.isNotEmpty()) {
                // 仅分类标题命中
                item {
                    SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                        matchedCategories.forEachIndexed { index, category ->
                            SettingsCategoryRow(
                                category = category,
                                showBottomBorder = index != matchedCategories.lastIndex,
                                textColor = textColor,
                                borderColor = borderColor,
                                onClick = { selectedCategoryId = category.id }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(100.dp).navigationBarsPadding())
                }
            }
        }
        } // end Column（一级页）
    } else {
        // ================= 二级页：返回 + 分类标题 + 该分类设置 =================
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(detailGestureModifier)
                .then(if (useMiuix) Modifier.background(MiuixTheme.colorScheme.surface) else Modifier)
        ) {
        if (useMiuix) {
            MiuixTopAppBar(
                title = category.title,
                navigationIcon = {
                    MiuixIconButton(onClick = { selectedCategoryId = null }) {
                        MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedCategoryId = null }) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "返回", tint = textColor)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(category.title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
            }
        }

        CompositionLocalProvider(LocalSettingsSearchQuery provides trimmedQuery) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            item {
                SettingsCategoryGate(title = category.title, entries = category.entries) {
                    when (category.id) {
                        "appearance" -> {
                    // 界面风格选择（在两种风格下都必须可见，否则无法从默认 MD3E 切换走）
                    SettingsGroupGate(entries = UI_STYLE_SEARCH_ENTRIES) {
                        SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                            SettingsSearchGate(title = "界面风格", keywords = "Miuix MD3E") {
                        var showUiStyleMenu by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SettingValueItem(
                                title = "界面风格",
                                value = if (uiStyle == UI_STYLE_MIUIX) "Miuix" else "MD3E",
                                textColor = textColor,
                                borderColor = borderColor,
                                onClick = { showUiStyleMenu = true }
                            )
                            Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) {
                                StyleDropdownMenu(
                                    expanded = showUiStyleMenu,
                                    onDismissRequest = { showUiStyleMenu = false },
                                    menuModifier = Modifier.materialMenuBackground(isDark, borderColor),
                                    materialTextColor = textColor,
                                    entries = listOf(
                                        PopupMenuEntry(
                                            text = "MD3E",
                                            selected = uiStyle != UI_STYLE_MIUIX,
                                            onClick = {
                                                viewModel.updateSetting(SettingsKeys.UI_STYLE, "MD3E")
                                                showUiStyleMenu = false
                                            }
                                        ),
                                        PopupMenuEntry(
                                            text = "Miuix",
                                            selected = uiStyle == UI_STYLE_MIUIX,
                                            onClick = {
                                                viewModel.updateSetting(SettingsKeys.UI_STYLE, UI_STYLE_MIUIX)
                                                showUiStyleMenu = false
                                            }
                                        ),
                                    ),
                                )
                            }
                        }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    // 亮暗模式切换（从「管理」页迁移至此）
                    SettingsGroupGate(entries = THEME_MODE_SEARCH_ENTRIES) {
                        SettingsSearchGate(title = "亮暗模式切换", keywords = "深色 浅色 亮暗 主题 模式 Light Dark 白天 夜间") {
                            val modeButtonShape = RoundedCornerShape(12.dp)
                            if (useMiuix) {
                                MiuixSmallTitle(text = "亮暗模式切换(默认跟随系统)")
                            } else {
                                Text(
                                    "亮暗模式切换(默认跟随系统)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            if (useMiuix) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    MiuixButton(
                                        onClick = { viewModel.toggleTheme(false) },
                                        modifier = Modifier.weight(1f),
                                        enabled = true,
                                        colors = if (!isDark) MiuixButtonDefaults.buttonColorsPrimary() else MiuixButtonDefaults.buttonColors(),
                                        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 13.dp)
                                    ) {
                                        MiuixText(text = "Light", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                    MiuixButton(
                                        onClick = { viewModel.toggleTheme(true) },
                                        modifier = Modifier.weight(1f),
                                        enabled = true,
                                        colors = if (isDark) MiuixButtonDefaults.buttonColorsPrimary() else MiuixButtonDefaults.buttonColors(),
                                        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 13.dp)
                                    ) {
                                        MiuixText(text = "Dark", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(modeButtonShape)
                                            .background(if (!isDark) textColor else Color.Transparent)
                                            .border(0.5.dp, if (!isDark) Color.Transparent else borderColor, modeButtonShape)
                                            .clickable { viewModel.toggleTheme(false) }
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Light", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (!isDark) BgLight else textColor)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(modeButtonShape)
                                            .background(if (isDark) textColor else Color.Transparent)
                                            .border(0.5.dp, if (isDark) Color.Transparent else borderColor, modeButtonShape)
                                            .clickable { viewModel.toggleTheme(true) }
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Dark", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isDark) BgDark else textColor)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    SettingsGroupGate(entries = APPEARANCE_SEARCH_ENTRIES) {
                        SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                            SettingsSearchGate(title = "根据桌面壁纸更改主题色", keywords = "主题色 壁纸 Material You") {
                                SettingCheckboxItem(title = "根据桌面壁纸更改主题色", checked = materialYou, onCheckedChange = { viewModel.updateSetting(SettingsKeys.MATERIAL_YOU, it) }, textColor = textColor, borderColor = borderColor, isDark = isDark)
                            }
                            SettingsSearchGate(title = "预测式返回效果", keywords = "在支持的 Android 14+ 设备上侧滑返回将有缩放预览效果") {
                                SettingCheckboxItemWithSubtext(
                                    title = "预测式返回效果",
                                    subtext = "在支持的 Android 14+ 设备上侧滑返回将有缩放预览效果",
                                    checked = predictiveBackEnabled,
                                    onCheckedChange = { viewModel.updateSetting(SettingsKeys.PREDICTIVE_BACK_ENABLED, it) },
                                    textColor = textColor, borderColor = borderColor, isDark = isDark
                                )
                            }
                            SettingsSearchGate(title = "悬浮底栏样式", keywords = "开启后底栏将变为圆角悬浮样式") {
                                SettingCheckboxItemWithSubtext(
                                    title = "悬浮底栏样式",
                                    subtext = "开启后底栏将变为圆角悬浮样式",
                                    checked = floatingBottomBar,
                                    onCheckedChange = { viewModel.updateSetting(SettingsKeys.FLOATING_BOTTOM_BAR, it) },
                                    textColor = textColor, borderColor = borderColor, isDark = isDark
                                )
                            }
                            // 模糊底栏：仅在「悬浮底栏样式」开启后才显示该子选项
                            AnimatedVisibility(visible = floatingBottomBar) {
                                SettingsSearchGate(title = "模糊底栏", keywords = "模糊底栏 液态玻璃 悬浮底栏 玻璃 毛玻璃 半透明 高光") {
                                    SettingCheckboxItemWithSubtext(
                                        title = "模糊底栏",
                                        subtext = "为悬浮底栏加上背景模糊：实时模糊底栏背后的内容并叠加着色",
                                        checked = floatingBarLiquidGlass,
                                        onCheckedChange = { viewModel.updateSetting(SettingsKeys.FLOATING_BAR_LIQUID_GLASS, it) },
                                        textColor = textColor, borderColor = borderColor, isDark = isDark
                                    )
                                }
                            }

                            SettingsSearchGate(title = "页面切换动画", keywords = "左右滑动 淡入淡出") {
                        // 页面切换动画选择框
                        var showAnimMenu by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SettingValueItem(
                                title = "页面切换动画",
                                value = if (tabAnimationType == "Slide") "左右滑动" else "淡入淡出",
                                textColor = textColor,
                                borderColor = borderColor,
                                onClick = { showAnimMenu = true }
                            )
                            // 将下拉菜单锚定在右侧
                            Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) {
                                StyleDropdownMenu(
                                    expanded = showAnimMenu,
                                    onDismissRequest = { showAnimMenu = false },
                                    menuModifier = Modifier.materialMenuBackground(isDark, borderColor),
                                    materialTextColor = textColor,
                                    entries = listOf(
                                        PopupMenuEntry(
                                            text = "左右滑动",
                                            selected = tabAnimationType == "Slide",
                                            onClick = {
                                                viewModel.updateSetting(SettingsKeys.TAB_ANIMATION_TYPE, "Slide")
                                                showAnimMenu = false
                                            }
                                        ),
                                        PopupMenuEntry(
                                            text = "淡入淡出",
                                            selected = tabAnimationType != "Slide",
                                            onClick = {
                                                viewModel.updateSetting(SettingsKeys.TAB_ANIMATION_TYPE, "Fade")
                                                showAnimMenu = false
                                            }
                                        ),
                                    ),
                                )
                            }
                        }
                            }

                            SettingsSearchGate(title = "课表下方增加留白区域", keywords = "开启后，课表下方会多出一段空白区域") {
                                SettingCheckboxItemWithSubtext(title = "课表下方增加留白区域", subtext = "开启后，课表下方会多出一段空白区域，便于将底部的课程滑动至屏幕中间查看", checked = bottomBlank, onCheckedChange = { viewModel.updateSetting(SettingsKeys.BOTTOM_BLANK, it) }, textColor = textColor, borderColor = borderColor, isDark = isDark)
                            }
                            SettingsSearchGate(title = "振动反馈", keywords = "点击、滑动等操作时有振动反馈") {
                                SettingCheckboxItemWithSubtext(title = "振动反馈", subtext = "点击、滑动等操作时有振动反馈", checked = vibration, onCheckedChange = { viewModel.updateSetting(SettingsKeys.VIBRATION, it) }, textColor = textColor, borderColor = borderColor, isDark = isDark)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    // 更多外观设置（全局主色调 / 课程颜色分配池 / 网格属性）
                    SettingsGroupGate(entries = MORE_APPEARANCE_SEARCH_ENTRIES) {
                        SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                            SettingsSearchGate(title = "更多外观设置", keywords = "外观 自定义 全局主色调 课程颜色分配池 网格属性 格子高度 圆角 隐藏时间") {
                                SettingItemWithSubtext(
                                    title = "更多外观设置",
                                    subtext = "全局主色调、课程颜色分配池与课表网格属性",
                                    showBottomBorder = false,
                                    textColor = textColor,
                                    borderColor = borderColor,
                                    onClick = onMoreAppearanceClick
                                )
                            }
                        }
                    }
                        } // end appearance
                        "widget" -> {
                    val widgetEmptyImagePath by viewModel.widgetEmptyImagePath.collectAsState()
                    var showPinWidgetDialog by remember { mutableStateOf(false) }
                    var showCardColorDialog by remember { mutableStateOf(false) }
                    var showClearEmptyImageDialog by remember { mutableStateOf(false) }

                    val emptyImagePicker = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.PickVisualMedia()
                    ) { uri ->
                        if (uri != null) {
                            viewModel.setWidgetEmptyImage(uri) { success ->
                                Toast.makeText(
                                    context,
                                    if (success) "已设置小组件空视图图片喵~" else "读取图片失败，请重试",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }

                    val previewBitmap = remember(widgetEmptyImagePath) {
                        if (widgetEmptyImagePath.isNotBlank()) {
                            loadWidgetEmptyBitmap(context, widgetEmptyImagePath, maxWidthDp = 56, maxHeightDp = 56)?.asImageBitmap()
                        } else null
                    }

                    val requestPinWidget: (Class<*>) -> Unit = { receiverClass ->
                        showPinWidgetDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val mgr = AppWidgetManager.getInstance(context)
                            if (mgr.isRequestPinAppWidgetSupported) {
                                val provider = ComponentName(context, receiverClass)
                                val ok = mgr.requestPinAppWidget(provider, null, null)
                                Toast.makeText(
                                    context,
                                    if (ok) "已向桌面发起添加请求，请查看桌面弹窗或左右滑动查找" else "当前桌面未能完成添加，请前往桌面手动添加",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(context, "当前桌面暂不支持一键添加，请长按桌面空白处手动添加", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            Toast.makeText(context, "当前系统版本暂不支持一键添加，请长按桌面空白处手动添加", Toast.LENGTH_LONG).show()
                        }
                    }

                    SettingsGroupGate(entries = WIDGET_SEARCH_ENTRIES) {
                        SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                            SettingsSearchGate(title = "将课表添加到桌面", keywords = "有日视图和周视图可选哦 桌面小组件") {
                                SettingItemWithSubtext(
                                    title = "将课表添加到桌面",
                                    subtext = "有日视图和周视图可选哦，能否添加成功取决于系统，如果添加不了可以去桌面手动添加。添加成功后，可以左右滑动桌面看看系统把课表放到哪一页了",
                                    textColor = textColor,
                                    borderColor = borderColor,
                                    onClick = { showPinWidgetDialog = true }
                                )
                            }
                            SettingsSearchGate(title = "桌面小部件半透明/毛玻璃化", keywords = "开启后小部件背景将变为半透明 毛玻璃模糊") {
                                SettingCheckboxItemWithSubtext(
                                    title = "桌面小部件半透明/毛玻璃化",
                                    subtext = "开启后小部件背景将变为半透明（具体的毛玻璃模糊效果取决于系统桌面启动器支持）",
                                    checked = widgetTranslucent,
                                    onCheckedChange = {
                                        viewModel.updateSetting(SettingsKeys.WIDGET_TRANSLUCENT, it)
                                        if (it && widgetFullTransparent) {
                                            viewModel.updateSetting(SettingsKeys.WIDGET_FULL_TRANSPARENT, false)
                                        }
                                        viewModel.notifyWidgetUpdate()
                                    },
                                    textColor = textColor, borderColor = borderColor, isDark = isDark
                                )
                            }
                            SettingsSearchGate(title = "桌面小部件背景全透明", keywords = "全透明 透明背景 课程卡片半透明 桌面小组件") {
                                SettingCheckboxItemWithSubtext(
                                    title = "桌面小部件背景全透明",
                                    subtext = "开启后小部件背景完全透明，课程卡片显示为半透明",
                                    checked = widgetFullTransparent,
                                    onCheckedChange = {
                                        viewModel.updateSetting(SettingsKeys.WIDGET_FULL_TRANSPARENT, it)
                                        if (it && widgetTranslucent) {
                                            viewModel.updateSetting(SettingsKeys.WIDGET_TRANSLUCENT, false)
                                        }
                                        viewModel.notifyWidgetUpdate()
                                    },
                                    textColor = textColor, borderColor = borderColor, isDark = isDark
                                )
                            }
                            SettingsSearchGate(title = "小部件课程卡片配色", keywords = "自定义 卡片 背景色 半透明 配色 小组件") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showCardColorDialog = true }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                        if (useMiuix) {
                                            MiuixText(
                                                text = "小部件课程卡片配色",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MiuixTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            MiuixText(
                                                text = if (widgetCardColor == -1L) "默认（跟随课程颜色）" else "自定义半透明配色",
                                                fontSize = 13.sp,
                                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                            )
                                        } else {
                                            Text(
                                                text = "小部件课程卡片配色",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textColor
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (widgetCardColor == -1L) "默认（跟随课程颜色）" else "自定义半透明配色",
                                                fontSize = 10.sp,
                                                color = textColor.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                    if (widgetCardColor != -1L) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(androidx.compose.foundation.shape.CircleShape)
                                                .background(Color(widgetCardColor.toInt()).copy(alpha = 0.7f))
                                                .border(1.dp, borderColor, androidx.compose.foundation.shape.CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Icon(
                                        Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = if (useMiuix) MiuixTheme.colorScheme.onSurfaceVariantSummary else textColor.copy(alpha = 0.4f)
                                    )
                                }
                                if (!useMiuix) {
                                    HorizontalDivider(color = borderColor, thickness = 0.5.dp)
                                }
                            }
                            SettingsSearchGate(title = "自定义空视图图片", keywords = "没有课的时候显示的图片 小组件") {
                                val emptySubtext = if (widgetEmptyImagePath.isNotBlank()) {
                                    "已设置自定义空视图图片，点击可更换，长按可关闭~"
                                } else {
                                    "这个是空视图图片！就是没有课的时候显示的图片！目前仅在日视图小组件和周视图小组件生效。长按可以关闭~"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = {
                                                emptyImagePicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            onLongClick = {
                                                if (widgetEmptyImagePath.isNotBlank()) {
                                                    showClearEmptyImageDialog = true
                                                } else {
                                                    Toast.makeText(context, "当前未设置自定义空视图图片", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        )
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                        if (useMiuix) {
                                            MiuixText(
                                                text = "自定义空视图图片",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MiuixTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            MiuixText(
                                                text = emptySubtext,
                                                fontSize = 13.sp,
                                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                                lineHeight = 17.sp
                                            )
                                        } else {
                                            Text(
                                                text = "自定义空视图图片",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textColor
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = emptySubtext,
                                                fontSize = 10.sp,
                                                color = textColor.copy(alpha = 0.5f),
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                    if (previewBitmap != null) {
                                        Image(
                                            bitmap = previewBitmap,
                                            contentDescription = "空视图预览",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(if (useMiuix) miuixShape(10.dp) else RoundedCornerShape(8.dp))
                                                .border(
                                                    width = if (useMiuix) 0.dp else 0.5.dp,
                                                    color = if (useMiuix) Color.Transparent else borderColor,
                                                    shape = if (useMiuix) miuixShape(10.dp) else RoundedCornerShape(8.dp)
                                                )
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = if (useMiuix) MiuixTheme.colorScheme.onSurfaceVariantSummary else textColor.copy(alpha = 0.4f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 选择要添加到桌面的小组件类型
                    StyleDialog(
                        show = showPinWidgetDialog,
                        onDismissRequest = { showPinWidgetDialog = false },
                        title = "将课表添加到桌面",
                        summary = "请选择要添加的小组件样式（也可长按桌面手动添加）：",
                        materialShape = RoundedCornerShape(20.dp),
                        materialColor = if (isDark) Color(0xFF18181B) else Color.White,
                        materialContentPadding = 20.dp,
                    ) { renderTitle ->
                        if (renderTitle) {
                            Text("将课表添加到桌面", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("请选择要添加的小组件样式（也可长按桌面手动添加）：", fontSize = 12.sp, color = textColor.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        val widgetOptions = listOf(
                            Triple("今日课表（4×2 日视图）", "显示今日待上课程列表与教室时间", CourseWidgetReceiver::class.java),
                            Triple("今日课表（2×2 小卡片）", "紧凑展示今日最近 2 门课程", CourseWidget2x2Receiver::class.java),
                            Triple("今日单卡（1×2 仅卡片）", "课程名 + 上课时间与地点", CourseWidget1x2Receiver::class.java),
                            Triple("今日横条（1×4 仅卡片）", "课程名 + 完整上下课时间与地点", CourseWidget1x4Receiver::class.java),
                            Triple("全周课程表（4×4 周视图）", "总览本周每天的课程分布", CourseWeekWidgetReceiver::class.java)
                        )
                        Column(
                            modifier = Modifier
                                .heightIn(max = 380.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            widgetOptions.forEach { (wTitle, wDesc, receiverCls) ->
                                if (useMiuix) {
                                    MiuixCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                        colors = MiuixCardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer),
                                        onClick = { requestPinWidget(receiverCls) }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                MiuixText(wTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                MiuixText(wDesc, fontSize = 12.sp, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                                            }
                                            MiuixIcon(Icons.Rounded.Add, contentDescription = null, tint = MiuixTheme.colorScheme.primary)
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = surfaceColor,
                                        border = BorderStroke(0.5.dp, borderColor),
                                        modifier = Modifier.fillMaxWidth().clickable { requestPinWidget(receiverCls) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(wTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textColor)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(wDesc, fontSize = 11.sp, color = textColor.copy(alpha = 0.6f))
                                            }
                                            Icon(Icons.Rounded.Add, contentDescription = null, tint = textColor)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (useMiuix) {
                                MiuixTextButton(
                                    text = "取消",
                                    onClick = { showPinWidgetDialog = false }
                                )
                            } else {
                                TextButton(onClick = { showPinWidgetDialog = false }) {
                                    Text("取消", color = textColor.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }

                    // 清除自定义空视图图片确认弹窗
                    StyleAlertDialog(
                        show = showClearEmptyImageDialog,
                        onDismissRequest = { showClearEmptyImageDialog = false },
                        title = "关闭自定义空视图图片",
                        text = "确定要清除当前自定义空视图图片，并恢复默认文字提示吗？",
                        confirmText = "清除",
                        confirmColor = Color(0xFFDC2626),
                        onConfirm = {
                            showClearEmptyImageDialog = false
                            viewModel.clearWidgetEmptyImage {
                                Toast.makeText(context, "已恢复默认空视图提示", Toast.LENGTH_SHORT).show()
                            }
                        },
                        dismissText = "取消",
                        onDismissButton = { showClearEmptyImageDialog = false },
                        materialTitleColor = textColor,
                        materialTextColor = textColor,
                    )

                    // 小部件课程卡片半透明配色选择器（Miuix / MD3E 双风格）
                    StyleDialog(
                        show = showCardColorDialog,
                        onDismissRequest = { showCardColorDialog = false },
                        title = "小部件课程卡片配色",
                        summary = "自定义配色将统一应用为半透明材质（支持日视图和周视图）",
                        materialShape = RoundedCornerShape(20.dp),
                        materialColor = if (isDark) Color(0xFF18181B) else Color.White,
                        materialContentPadding = 20.dp,
                    ) { renderTitle ->
                        var tempColor by remember(widgetCardColor) { mutableLongStateOf(widgetCardColor) }
                        var showCustomGamut by remember { mutableStateOf(false) }

                        if (renderTitle) {
                            Text("小部件课程卡片配色", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("自定义配色将统一应用为半透明材质（支持日视图和周视图）", fontSize = 12.sp, color = textColor.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // 实时半透明材质预览卡片
                        val previewBg = if (tempColor == -1L) Color(0xFF3B82F6) else Color(tempColor.toInt())
                        val previewLuminance = 0.299f * previewBg.red + 0.587f * previewBg.green + 0.114f * previewBg.blue
                        val previewFg = if (previewLuminance > 0.62f) Color(0xFF18181B) else Color.White
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(if (useMiuix) miuixShape(14.dp) else RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF334155), Color(0xFF0F172A))
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(if (useMiuix) miuixShape(12.dp) else RoundedCornerShape(10.dp))
                                    .background(previewBg.copy(alpha = 0.7f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = if (tempColor == -1L) "高等数学（跟随课程色预览）" else "高等数学（半透明材质预览）",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = previewFg
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "08:00 - 09:35  教 A-201",
                                    fontSize = 11.sp,
                                    color = previewFg.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val cardPresets = listOf(
                            -1L to Color.Transparent,
                            0xFF64748B to Color(0xFF64748B),
                            0xFF3B82F6 to Color(0xFF3B82F6),
                            0xFFEC4899 to Color(0xFFEC4899),
                            0xFF10B981 to Color(0xFF10B981),
                            0xFF8B5CF6 to Color(0xFF8B5CF6),
                            0xFFF59E0B to Color(0xFFF59E0B),
                            0xFFF4F4F5 to Color(0xFFF4F4F5),
                            0xFF18181B to Color(0xFF18181B)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            cardPresets.chunked(5).forEach { rowPresets ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    rowPresets.forEach { (value, color) ->
                                        val isSelected = tempColor == value
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(androidx.compose.foundation.shape.CircleShape)
                                                .background(
                                                    if (value == -1L) (if (useMiuix) MiuixTheme.colorScheme.secondaryContainer else surfaceColor)
                                                    else color.copy(alpha = 0.78f)
                                                )
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 0.8.dp,
                                                    color = if (isSelected) (if (useMiuix) MiuixTheme.colorScheme.primary else textColor) else borderColor,
                                                    shape = androidx.compose.foundation.shape.CircleShape
                                                )
                                                .clickable { tempColor = value },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (value == -1L) {
                                                Text(
                                                    text = "默认",
                                                    fontSize = 10.sp,
                                                    color = if (useMiuix) MiuixTheme.colorScheme.onSurface else textColor
                                                )
                                            }
                                        }
                                    }
                                    if (rowPresets.size < 5) {
                                        Box(
                                            modifier = Modifier
                                                .height(38.dp)
                                                .clip(RoundedCornerShape(19.dp))
                                                .background(if (useMiuix) MiuixTheme.colorScheme.secondaryContainer else surfaceColor)
                                                .border(
                                                    width = if (showCustomGamut) 1.5.dp else 0.8.dp,
                                                    color = if (showCustomGamut) (if (useMiuix) MiuixTheme.colorScheme.primary else textColor) else borderColor,
                                                    shape = RoundedCornerShape(19.dp)
                                                )
                                                .clickable { showCustomGamut = !showCustomGamut }
                                                .padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "色盘",
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                color = if (useMiuix) MiuixTheme.colorScheme.onSurface else textColor
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showCustomGamut) {
                            Spacer(modifier = Modifier.height(12.dp))
                            SingleColorGamutSelector(isDark = isDark) { picked ->
                                tempColor = (picked.value.toLong() shr 32) or 0xFF000000L
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                        ) {
                            if (useMiuix) {
                                if (tempColor != -1L) {
                                    MiuixTextButton(
                                        text = "恢复默认",
                                        onClick = { tempColor = -1L }
                                    )
                                }
                                MiuixTextButton(
                                    text = "取消",
                                    onClick = { showCardColorDialog = false }
                                )
                                MiuixTextButton(
                                    text = "完成",
                                    colors = MiuixButtonDefaults.textButtonColorsPrimary(),
                                    onClick = {
                                        showCardColorDialog = false
                                        viewModel.updateSetting(SettingsKeys.WIDGET_CARD_COLOR, tempColor)
                                        viewModel.notifyWidgetUpdate()
                                    }
                                )
                            } else {
                                if (tempColor != -1L) {
                                    TextButton(onClick = { tempColor = -1L }) {
                                        Text("恢复默认", color = textColor.copy(alpha = 0.7f))
                                    }
                                }
                                TextButton(onClick = { showCardColorDialog = false }) {
                                    Text("取消", color = textColor.copy(alpha = 0.6f))
                                }
                                TextButton(onClick = {
                                    showCardColorDialog = false
                                    viewModel.updateSetting(SettingsKeys.WIDGET_CARD_COLOR, tempColor)
                                    viewModel.notifyWidgetUpdate()
                                }) {
                                    Text("完成", fontWeight = FontWeight.Bold, color = textColor)
                                }
                            }
                        }
                    }
                        } // end widget
                        "course" -> {
                    SettingsGroupGate(entries = COURSE_SEARCH_ENTRIES) {
                        SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                            SettingsSearchGate(title = "设置当前课表", keywords = "课表") {
                                SettingValueItem(title = "设置当前课表", value = "", textColor = textColor, borderColor = borderColor, onClick = { /* Navigate to schedule selection if needed */ })
                            }
                            SettingsSearchGate(title = "日期之间调课", keywords = "将某天的课移动到另一天") {
                                SettingItemWithSubtext(title = "日期之间调课", subtext = "将某天的课移动到另一天", showBottomBorder = false, textColor = textColor, borderColor = borderColor, onClick = onAdjustCourseClick)
                            }
                        }
                    }
                        } // end course
                        "notification" -> {
                            ReminderSettingsContent(viewModel = viewModel, isDark = isDark)
                        }
                        "data" -> {
                            DataManagementContent(viewModel = viewModel, isDark = isDark)
                        }
                        else -> {
                    SettingsGroupGate(entries = MISC_SEARCH_ENTRIES) {
                        SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
                            SettingsSearchGate(title = "允许后台运行和自启", keywords = "点击后，一般在「耗电管理」或者跟电池相关的选项中进行设置") {
                                SettingItemWithSubtext(title = "允许后台运行和自启", subtext = "点击后，一般在「耗电管理」或者跟电池相关的选项中进行设置", textColor = textColor, borderColor = borderColor, onClick = {
                                    try {
                                        val intent = Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "无法打开系统设置", Toast.LENGTH_SHORT).show()
                                    }
                                })
                            }
                            SettingsSearchGate(title = "忽略电池优化", keywords = "忽略后，桌面小部件的刷新也许会更稳定一些哦，课前提醒也能更准时") {
                                SettingItemWithSubtext(title = "忽略电池优化", subtext = "忽略后，桌面小部件的刷新也许会更稳定一些哦，课前提醒也能更准时", textColor = textColor, borderColor = borderColor, onClick = {
                                    try {
                                        val powerManager = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                            if (powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
                                                Toast.makeText(context, "已经忽略电池优化啦", Toast.LENGTH_SHORT).show()
                                            } else {
                                                val intent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply { data = android.net.Uri.parse("package:${context.packageName}") }
                                                context.startActivity(intent)
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "无法请求电池优化权限", Toast.LENGTH_SHORT).show()
                                    }
                                })
                            }
                            SettingsSearchGate(title = "自动检查更新", keywords = "更新 版本") {
                                SettingCheckboxItem(title = "自动检查更新", checked = autoUpdate, onCheckedChange = { viewModel.updateSetting(SettingsKeys.AUTO_UPDATE, it) }, textColor = textColor, borderColor = borderColor, isDark = isDark)
                            }
                            SettingsSearchGate(title = "清除内置浏览器缓存", keywords = "缓存") {
                                SettingValueItem(title = "清除内置浏览器缓存", value = "", showBottomBorder = false, textColor = textColor, borderColor = borderColor, onClick = { Toast.makeText(context, "缓存已清除", Toast.LENGTH_SHORT).show() })
                            }
                        }
                    }
                        } // end misc
                    } // end when
                    Spacer(modifier = Modifier.height(100.dp).navigationBarsPadding())
                }
            }
        } // end LazyColumn
        } // end CompositionLocalProvider
        } // end Column（二级页，跟随预测式返回手势）
    } // end if/else
    } // end AnimatedContent content
}

@Composable
private fun SettingsCategoryRow(
    category: SettingsCategoryInfo,
    showBottomBorder: Boolean,
    textColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    if (LocalUseMiuix.current) {
        // Miuix：整组由 SettingsGroupContainer 的 MiuixCard 包裹，行内改用官方 ArrowPreference
        // （自带 Miuix 箭头、标题 / 摘要排版与按压反馈），不再画手工分隔线
        MiuixArrowPreference(
            title = category.title,
            summary = category.subtitle,
            startAction = { MiuixIcon(category.icon, contentDescription = null) },
            onClick = onClick
        )
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(category.icon, contentDescription = null, tint = textColor.copy(alpha = 0.8f))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(category.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(category.subtitle, fontSize = 11.sp, color = textColor.copy(alpha = 0.5f), lineHeight = 14.sp)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = textColor.copy(alpha = 0.4f))
    }
    if (showBottomBorder) {
        Divider(color = borderColor, thickness = 0.5.dp)
    }
}

@Composable
private fun SettingsSearchResultRow(
    title: String,
    categoryTitle: String,
    showBottomBorder: Boolean,
    textColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    if (LocalUseMiuix.current) {
        // Miuix：与分类行一致，使用官方 ArrowPreference（标题 + 「在 X 中」摘要 + Miuix 箭头）
        MiuixArrowPreference(
            title = title,
            summary = "在「$categoryTitle」中",
            onClick = onClick
        )
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text("在「$categoryTitle」中", fontSize = 11.sp, color = textColor.copy(alpha = 0.5f), lineHeight = 14.sp)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = textColor.copy(alpha = 0.4f))
    }
    if (showBottomBorder) {
        Divider(color = borderColor, thickness = 0.5.dp)
    }
}

@Composable
fun SettingValueItem(title: String, value: String, showBottomBorder: Boolean = true, textColor: Color, borderColor: Color, onClick: () -> Unit = {}) {
    if (LocalUseMiuix.current) {
        MiuixArrowPreference(
            title = title,
            summary = if (value.isNotEmpty()) value else null,
            onClick = onClick
        )
        return
    }
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        if (value.isNotEmpty()) {
            Text(value, fontSize = 12.sp, color = textColor.copy(alpha = 0.6f))
        } else {
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = textColor.copy(alpha = 0.4f))
        }
    }
    if (showBottomBorder) Divider(color = borderColor, thickness = 0.5.dp)
}

@Composable
fun SettingCheckboxItem(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, showBottomBorder: Boolean = true, textColor: Color, borderColor: Color, isDark: Boolean) {
    if (LocalUseMiuix.current) {
        MiuixSwitchPreference(checked = checked, onCheckedChange = onCheckedChange, title = title)
        return
    }
    Row(modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        val accent = com.example.simpleschedule.ui.theme.LocalAccentColor.current ?: textColor
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, colors = CheckboxDefaults.colors(checkedColor = accent, uncheckedColor = textColor.copy(alpha = 0.4f), checkmarkColor = if (isDark) BgDark else BgLight))
    }
    if (showBottomBorder) Divider(color = borderColor, thickness = 0.5.dp)
}

@Composable
fun SettingItemWithSubtext(title: String, subtext: String, showBottomBorder: Boolean = true, textColor: Color, borderColor: Color, onClick: () -> Unit = {}) {
    if (LocalUseMiuix.current) {
        MiuixArrowPreference(title = title, summary = subtext, onClick = onClick)
        return
    }
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtext, fontSize = 10.sp, color = textColor.copy(alpha = 0.5f), lineHeight = 14.sp)
        }
    }
    if (showBottomBorder) Divider(color = borderColor, thickness = 0.5.dp)
}

@Composable
fun SettingCheckboxItemWithSubtext(title: String, subtext: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, showBottomBorder: Boolean = true, textColor: Color, borderColor: Color, isDark: Boolean) {
    if (LocalUseMiuix.current) {
        MiuixSwitchPreference(checked = checked, onCheckedChange = onCheckedChange, title = title, summary = subtext)
        return
    }
    Row(modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtext, fontSize = 10.sp, color = textColor.copy(alpha = 0.5f), lineHeight = 14.sp)
        }
        val accent = com.example.simpleschedule.ui.theme.LocalAccentColor.current ?: textColor
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, colors = CheckboxDefaults.colors(checkedColor = accent, uncheckedColor = textColor.copy(alpha = 0.4f), checkmarkColor = if (isDark) BgDark else BgLight))
    }
    if (showBottomBorder) Divider(color = borderColor, thickness = 0.5.dp)
}

/**
 * 设置分组容器：Miuix 路径使用 Miuix Card，MD3E 路径保持原有的
 * 圆角背景 + 0.5dp 边框 Box 样式（默认行为完全不变）。
 */
@Composable
fun SettingsGroupContainer(
    surfaceColor: Color,
    borderColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    if (LocalUseMiuix.current) {
        MiuixCard(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp), content = content)
    } else {
        Box(modifier = Modifier.fillMaxWidth().background(surfaceColor, RoundedCornerShape(12.dp)).border(0.5.dp, borderColor, RoundedCornerShape(12.dp))) {
            Column(content = content)
        }
    }
}

@Composable
fun DeleteScheduleDialog(isDark: Boolean, scheduleName: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val bgColor = if (isDark) Color(0xFF18181B) else Color.White
    val textColor = if (isDark) Color.White else Color.Black

    StyleDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = "删除课表",
        materialShape = RoundedCornerShape(12.dp),
        materialColor = bgColor,
        materialOuterModifier = Modifier.padding(16.dp),
        materialContentPadding = 24.dp,
    ) { renderTitle ->
                if (renderTitle) {
                    Text("删除课表", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Text("确定要删除「$scheduleName」吗？此操作无法恢复。", fontSize = 14.sp, color = textColor.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消", color = textColor.copy(alpha = 0.5f)) }
                    Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White), shape = RoundedCornerShape(4.dp)) {
                        Text("删除")
                    }
                }
    }
}

@Composable
fun ShareCodeDialog(isDark: Boolean, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val bgColor = if (isDark) Color(0xFF18181B) else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    var code by remember { mutableStateOf("") }

    StyleDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = "分享口令导入",
        materialShape = RoundedCornerShape(8.dp),
        materialColor = bgColor,
        materialOuterModifier = Modifier.padding(16.dp),
        materialContentPadding = 24.dp,
    ) { renderTitle ->
                if (renderTitle) {
                    Text("分享口令导入", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("在此粘贴口令", color = textColor.copy(alpha = 0.6f)) },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = textColor,
                        unfocusedBorderColor = textColor.copy(alpha = 0.5f),
                        cursorColor = textColor
                    )
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消", color = textColor.copy(alpha = 0.5f)) }
                    Button(onClick = { if(code.isNotBlank()) onConfirm(code) }, colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = bgColor), shape = RoundedCornerShape(4.dp)) {
                        Text("导入")
                    }
                }
    }
}

data class School(
    val name: String,
    val type: String, // "zf"(正方) / "qg"(青果) / "qz"(强智)
    val initial: String, // "A"-"Z"
    val url: String
)

fun loadSchoolsFromAssets(context: Context): List<School> {
    return try {
        val jsonStr = context.assets.open("schools.json").bufferedReader().use { it.readText() }
        val jsonArray = org.json.JSONArray(jsonStr)
        val list = mutableListOf<School>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                School(
                    name = obj.getString("name"),
                    type = obj.getString("type"),
                    initial = obj.getString("initial"),
                    url = obj.optString("url", "")
                )
            )
        }
        list
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }
}

enum class ImportStage {
    SELECT_MODE,
    WEB_IMPORT,
    XLS_IMPORT,
    CSV_IMPORT
}

private const val CSV_TEMPLATE_URL = "https://www.lingflame.cn/download.php?type=template"

@Composable
fun SystemCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    val useMiuix = LocalUseMiuix.current
    val cardShape = if (useMiuix) miuixShape(16.dp) else RoundedCornerShape(16.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        shape = cardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = if (useMiuix) 0.dp else 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Brush.linearGradient(gradientColors))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
fun SchoolItem(
    school: School,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val useMiuix = LocalUseMiuix.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .then(if (useMiuix) Modifier else Modifier.border(width = 0.5.dp, color = borderColor.copy(alpha = 0.3f)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (useMiuix) {
                MiuixText(
                    text = school.name,
                    color = MiuixTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            } else {
                Text(
                    text = school.name,
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            val badgeColor = when (school.type) {
                "zf" -> Color(0xFF3B82F6)
                "qg" -> Color(0xFFD97706)
                "qz" -> Color(0xFF10B981)
                else -> Color(0xFF6B7280)
            }
            val badgeBg = badgeColor.copy(alpha = 0.15f)
            val badgeText = badgeColor
            val badgeLabel = when (school.type) {
                "zf" -> "正方"
                "qg" -> "青果"
                "qz" -> "强智"
                else -> school.type
            }

            Box(
                modifier = Modifier
                    .background(badgeBg, if (useMiuix) miuixShape(8.dp) else RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeLabel,
                    color = badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (useMiuix) {
            MiuixHorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

fun executeZhengfangImportJs(loadUrl: String, webViewRef: WebView?, syncCredits: Boolean) {
    val jsCode = if (loadUrl.contains("gxstnu")) {
        // 强智科技（qzdatasoft）新版课表页：/jsxsd/framework/xsMainV.jsp
        //
        // 课程块里的文本是固定五段（见页面实际渲染）：
        //   大学英语1
        //   教师：李彩梅讲师（高校）
        //   01~03小节
        //   [3-16周] 星期一
        //   科教楼西1-302
        //
        // 星期和节次都直接写在文本里，因此不依赖表格行列位置，
        // 用「包含小节的段落」作为锚点定位一个课程块，
        // 再用「[周次] 星期」段落反推 dayOfWeek。
        """
        javascript:(function() {
            try {
                var courses = [];
                var colorList = ['blue', 'pink', 'purple', 'slate', 'indigo', 'rose'];
                var WEEK_DAY = { '一': 1, '二': 2, '三': 3, '四': 4, '五': 5, '六': 6, '日': 7, '天': 7 };

                // 强智新版把课表放在 iframe 里（xsMainV.jsp 只是个壳，
                // 真正的内容在 xsMainV_new.htmlx），所以要先收集顶层 + 所有同源 iframe 的文档。
                function collectDocs() {
                    var docs = [];
                    function push(win, depth) {
                        if (depth > 2) return;
                        try { if (win.document && win.document.body) docs.push(win.document); } catch (e) { return; }
                        try {
                            for (var i = 0; i < win.frames.length; i++) push(win.frames[i], depth + 1);
                        } catch (e) { }
                    }
                    push(window, 0);
                    return docs;
                }

                // 强智新版每个课程是 <li class="courselists-item">，
                // 内部：.qz-hasCourse-title = 课程名，
                //       .qz-hasCourse-detailitem = 每行详情（教师 / xx~xx小节 / [周] 星期X / 地点）。
                // 老版是 .kbcontent。先试已知选择器，找不到就通用扫描。
                function findCourseNodes(doc) {
                    var known = doc.querySelectorAll('.courselists-item, .kbcontent, .kbcontent1, .kb-item, .course-item, [data-kb]');
                    if (known.length > 0) return Array.prototype.slice.call(known);

                    var all = doc.querySelectorAll('div, li, a, section, article');
                    var hits = [];
                    for (var i = 0; i < all.length; i++) {
                        var el = all[i];
                        var t = el.innerText || el.textContent || '';
                        if (!/\d+\s*[~-]\s*\d+\s*小节/.test(t)) continue;
                        if (!/周/.test(t)) continue;
                        var deeper = false;
                        for (var j = 0; j < el.children.length; j++) {
                            var ct = el.children[j].innerText || el.children[j].textContent || '';
                            if (/\d+\s*[~-]\s*\d+\s*小节/.test(ct)) { deeper = true; break; }
                        }
                        if (!deeper) hits.push(el);
                    }

                    // 命中的可能是卡片内部的「小节+周次」小容器，往上爬到整张卡片：
                    // 只要父元素里仍只有 1 个「小节」且行数不多，就继续往上。
                    // 但不能爬过头把左侧节次列（「第一大节」「08:20~09:45」）包进来。
                    var sectionLabelRe = /(第[一二三四五六七八九十]+大节|^节次|\d{1,2}:\d{2}\s*[~-]\s*\d{1,2}:\d{2})/m;
                    return hits.map(function(el) {
                        var cur = el;
                        while (cur.parentElement && cur.parentElement !== doc.body) {
                            var pt = cur.parentElement.innerText || cur.parentElement.textContent || '';
                            var m = pt.match(/\d+\s*[~-]\s*\d+\s*小节/g);
                            if (!m || m.length !== 1) break;
                            if (sectionLabelRe.test(pt)) break;
                            var lineCount = pt.split('\n').filter(function(l) { return l.trim() !== ''; }).length;
                            if (lineCount > 12) break;
                            cur = cur.parentElement;
                        }
                        return cur;
                    });
                }

                var nodes = [];
                collectDocs().forEach(function(doc) {
                    nodes = nodes.concat(findCourseNodes(doc));
                });

                if (nodes.length === 0) {
                    window.Android.passData("ERROR:未找到课程节点，请确保已进入课表页面且已显示课表！");
                    return;
                }

                // 强智一个单元格可能放多门课（单双周/冲突），用 <hr> 拆开
                function expandBlocks(node) {
                    var html = node.innerHTML || '';
                    if (/<hr/i.test(html)) {
                        return html.split(/<hr[^>]*>/i).map(function(part) {
                            var d = document.createElement('div');
                            d.innerHTML = part;
                            return d;
                        }).filter(function(d) { return (d.innerText || d.textContent || '').trim() !== ''; });
                    }
                    return [node];
                }

                function parseBlock(block, dayFromColumn) {
                    // 取纯文本，避免 font/span 嵌套干扰分段
                    var text = (block.innerText || block.textContent || '')
                        .replace(/\u00a0/g, ' ')
                        .replace(/\r/g, '');
                    var lines = text.split('\n')
                        .map(function(l) { return l.trim(); })
                        .filter(function(l) { return l !== ''; });
                    if (lines.length === 0) return null;

                    // 锚点：包含「小节」或「~」+「周」的那一行
                    var secIdx = -1;
                    for (var i = 0; i < lines.length; i++) {
                        if (/\d+\s*[~-]\s*\d+\s*小节/.test(lines[i]) || /\d+\s*[~-]\s*\d+\s*节/.test(lines[i])) {
                            secIdx = i;
                            break;
                        }
                    }
                    if (secIdx === -1) return null;

                    // 课程名：取第一个不是「节次/时间/教师/周次」的行
                    var name = '';
                    for (var ni = 0; ni < lines.length; ni++) {
                        var candName = lines[ni];
                        if (ni === secIdx) break;
                        if (/^(第[一二三四五六七八九十]+大节|节次|教师[:：])/.test(candName)) continue;
                        if (/^\d{1,2}:\d{2}/.test(candName)) continue;
                        if (/\d+\s*[~-]\s*\d+\s*小节/.test(candName)) continue;
                        if (/星期[一二三四五六日天]/.test(candName) && /周/.test(candName)) continue;
                        name = candName;
                        break;
                    }
                    if (!name) return null;

                    var teacher = '';
                    for (var j = 1; j < secIdx; j++) {
                        if (/^教师[:：]/.test(lines[j])) {
                            teacher = lines[j].replace(/^教师[:：]/, '').trim();
                            break;
                        }
                    }

                    // 节次：01~03小节 -> start=1, end=3
                    var secMatch = lines[secIdx].match(/(\d+)\s*[~-]\s*(\d+)/);
                    var startNode = secMatch ? parseInt(secMatch[1], 10) : 1;
                    var endNode = secMatch ? parseInt(secMatch[2], 10) : 2;

                    // 周次与星期：[3-16周] 星期一 / [16周] 星期二 / [1-8,10-16周] 星期一
                    // 注意：不能只判断含「周」字，否则「教师：周老师」会被误当成周次行。
                    // 要求同时出现「数字+周」或「星期X」。
                    var weekLine = '';
                    var dayOfWeek = dayFromColumn || 0;
                    var weekLineRe = /(\d+\s*[-~]?\s*\d*\s*周|星期[一二三四五六日天])/;
                    for (var k = 0; k < lines.length; k++) {
                        if (weekLineRe.test(lines[k])) {
                            weekLine = lines[k];
                            break;
                        }
                    }
                    if (!weekLine) {
                        for (var k2 = 0; k2 < lines.length; k2++) {
                            if (/\[.*\d+.*周.*\]/.test(lines[k2])) { weekLine = lines[k2]; break; }
                        }
                    }
                    if (weekLine) {
                        var dayMatch = weekLine.match(/星期([一二三四五六日天])/);
                        if (dayMatch) {
                            dayOfWeek = WEEK_DAY[dayMatch[1]] || dayOfWeek;
                        }
                    }
                    if (!dayOfWeek) return null;

                    // 周次：方括号里的内容（没有方括号就整行）
                    var weekStr = weekLine;
                    var bracketMatch = weekLine.match(/\[([^\]]+)\]/);
                    if (bracketMatch) weekStr = bracketMatch[1];
                    weekStr = weekStr.replace(/星期[一二三四五六日天]/g, '').replace(/周/g, '');

                    var weeksArr = [];
                    weekStr.split(/[,，、]+/).forEach(function(p) {
                        p = p.trim();
                        if (!p) return;
                        var isOdd = p.indexOf('单') !== -1;
                        var isEven = p.indexOf('双') !== -1;
                        var rangeMatch = p.match(/(\d+)\s*[-~]\s*(\d+)/);
                        if (rangeMatch) {
                            for (var w = parseInt(rangeMatch[1], 10); w <= parseInt(rangeMatch[2], 10); w++) {
                                if (isOdd && w % 2 === 0) continue;
                                if (isEven && w % 2 !== 0) continue;
                                weeksArr.push(w);
                            }
                        } else {
                            var singleMatch = p.match(/(\d+)/);
                            if (singleMatch) {
                                var wNum = parseInt(singleMatch[1], 10);
                                if (!(isOdd && wNum % 2 === 0) && !(isEven && wNum % 2 !== 0)) {
                                    weeksArr.push(wNum);
                                }
                            }
                        }
                    });
                    if (weeksArr.length === 0) return null;

                    // 地点：周次行之后的第一段非空文本
                    var location = '未排地点';
                    var weekIdx = lines.indexOf(weekLine);
                    for (var m = weekIdx + 1; m < lines.length; m++) {
                        var cand = lines[m].trim();
                        if (!cand) continue;
                        if (/^教师[:：]/.test(cand)) continue;
                        location = cand;
                        break;
                    }
                    // 有时服务端会把同一地点拼两遍（「A（来）A（来）」），去重
                    if (location.length % 2 === 0 && location.length > 0) {
                        var half = location.slice(0, location.length / 2);
                        if (half === location.slice(location.length / 2)) location = half;
                    }

                    var nameHash = 0;
                    for (var h = 0; h < name.length; h++) nameHash += name.charCodeAt(h);
                    var colorTheme = colorList[nameHash % colorList.length];

                    var credits = '';
                    if ($syncCredits) {
                        for (var c = 0; c < lines.length; c++) {
                            if (/学分/.test(lines[c])) {
                                var cm = lines[c].match(/([0-9]+(?:\.[0-9]+)?)/);
                                if (cm) { credits = cm[1]; break; }
                            }
                        }
                    }

                    return {
                        name: name,
                        location: location,
                        teacher: teacher,
                        dayOfWeek: dayOfWeek,
                        startNode: startNode,
                        endNode: endNode,
                        weeks: JSON.stringify(weeksArr),
                        colorTheme: colorTheme,
                        credits: credits
                    };
                }

                nodes.forEach(function(node) {
                    // 优先用列位置反推星期（表格布局），解析不出来时再从文本里取
                    var dayFromColumn = 0;
                    var cell = node.closest('td');
                    if (cell && cell.cellIndex > 0) {
                        dayFromColumn = cell.cellIndex;
                    }

                    expandBlocks(node).forEach(function(block) {
                        var parsed = parseBlock(block, dayFromColumn);
                        if (parsed) courses.push(parsed);
                    });
                });

                if (courses.length === 0) {
                    window.Android.passData("ERROR:未解析到课程，请确认课表已加载完成（能看到课程块）后重试！");
                    return;
                }

                var uniqueCourses = [];
                var seen = new Set();
                courses.forEach(function(c) {
                    var key = c.name + c.dayOfWeek + c.startNode + c.endNode + c.weeks;
                    if (!seen.has(key)) {
                        seen.add(key);
                        uniqueCourses.push(c);
                    }
                });

                window.Android.passData(JSON.stringify(uniqueCourses));
            } catch (e) {
                window.Android.passData("ERROR:提取异常:" + e.message);
            }
        })();
        """.trimIndent()
    } else if (loadUrl.contains("lzjtu")) {
        """
        javascript:(function() {
            try {
                var courses = [];
                var colorList = ['blue', 'pink', 'purple', 'slate', 'indigo', 'rose'];
                var nodes = document.querySelectorAll('.kbcontent, .kbcontent1');

                if (nodes.length === 0) {
                    window.Android.passData("ERROR:未找到课程节点，请确保已进入课表页面！");
                    return;
                }

                nodes.forEach(function(node) {
                    var idStr = node.id;
                    if (!idStr) return;
                    var parts = idStr.split('-');
                    if (parts.length < 3) return;

                    var nameNode = node.querySelector('a');
                    if (!nameNode) return;
                    var name = nameNode.innerText.trim();
                    if (!name) return;

                    var teacherNode = node.querySelector('font[title="教师"]');
                    var teacher = teacherNode ? teacherNode.innerText.trim() : '';

                    var locationNode = node.querySelector('font[title="教室"]');
                    var location = locationNode ? locationNode.innerText.trim() : '未排地点';

                    var timeNode = node.querySelector('font[title="周次(节次)"]');
                    if (!timeNode) return;
                    var timeText = timeNode.innerText.trim();

                    var weekStr = timeText.split('(周)')[0];
                    var sectionStr = timeText.match(/\[(\d+)-(\d+)节\]/);
                    var startNode = 1, endNode = 2;
                    if (sectionStr) {
                        startNode = parseInt(sectionStr[1], 10);
                        endNode = parseInt(sectionStr[2], 10);
                    } else {
                        var tr = node.closest('tr');
                        if(tr) {
                            var th = tr.querySelector('th');
                            if(th && th.innerText.match(/\((\d+),(\d+)小节\)/)) {
                                var m = th.innerText.match(/\((\d+),(\d+)小节\)/);
                                startNode = parseInt(m[1], 10);
                                endNode = parseInt(m[2], 10);
                            }
                        }
                    }
                    
                    var dayOfWeek = parseInt(parts[1], 10);

                    var weeksArr = [];
                    var weekParts = weekStr.split(',');
                    weekParts.forEach(function(p) {
                        var rangeMatch = p.match(/(\d+)-(\d+)/);
                        if (rangeMatch) {
                            for(var i = parseInt(rangeMatch[1], 10); i <= parseInt(rangeMatch[2], 10); i++) {
                                weeksArr.push(i);
                            }
                        } else {
                            var singleMatch = p.match(/(\d+)/);
                            if (singleMatch) {
                                weeksArr.push(parseInt(singleMatch[1], 10));
                            }
                        }
                    });

                    if (weeksArr.length === 0) return;

                    var nameHash = 0;
                    for(var i=0; i<name.length; i++) nameHash += name.charCodeAt(i);
                    var colorTheme = colorList[nameHash % colorList.length];

                    var credits = "";
                    if ($syncCredits) {
                        var creditsNode = node.querySelector('font[title="学分"]');
                        credits = creditsNode ? creditsNode.innerText.trim() : '';
                    }

                    courses.push({
                        name: name,
                        location: location,
                        teacher: teacher,
                        dayOfWeek: dayOfWeek,
                        startNode: startNode,
                        endNode: endNode,
                        weeks: JSON.stringify(weeksArr),
                        colorTheme: colorTheme,
                        credits: credits
                    });
                });

                var uniqueCourses = [];
                var seen = new Set();
                courses.forEach(function(c) {
                    var key = c.name + c.dayOfWeek + c.startNode + c.endNode + c.weeks;
                    if(!seen.has(key)) {
                        seen.add(key);
                        uniqueCourses.push(c);
                    }
                });

                window.Android.passData(JSON.stringify(uniqueCourses));
            } catch (e) {
                window.Android.passData("ERROR:提取异常:" + e.message);
            }
        })();
        """.trimIndent()
    } else {
        """
        javascript:(function() {
            try {
                var courses = [];
                var colorList = ['blue', 'pink', 'purple', 'slate', 'indigo', 'rose'];
                var nodes = document.querySelectorAll('.kbcontent, .timetable_con');
                
                if (nodes.length === 0) {
                    window.Android.passData("ERROR:未找到课程节点，请确保已进入「个人课表查询」页面且已显示课表！");
                    return;
                }

                nodes.forEach(function(node) {
                    var td = node.closest('td');
                    if (!td || !td.id) return;
                    var dayOfWeek = parseInt(td.id.split('-')[0]);
                    
                    var htmlBlocks = node.innerHTML.split(/<hr[^>]*>/i);
                    
                    htmlBlocks.forEach(function(html) {
                        var tempDiv = document.createElement('div');
                        tempDiv.innerHTML = html;
                        
                        var textContent = tempDiv.innerText.trim();
                        if (!textContent) return;
                        
                        var titleNode = tempDiv.querySelector('.title font, font[title="课程"], font.color-font');
                        var name = titleNode ? titleNode.innerText.replace(/[★○●◇]/g, '').trim() : '';
                        if (!name) {
                             var lines = textContent.split('\n').filter(l => l.trim() !== '');
                             if(lines.length > 0) name = lines[0].replace(/[★○●◇]/g, '').trim();
                        }
                        
                        var timeText = '', location = '未排地点', teacher = '';
                        var credits = '';
                        if ($syncCredits) {
                            var creditsNode = tempDiv.querySelector('font[title="学分"], [title="学分"]');
                            credits = creditsNode ? creditsNode.innerText.trim() : '';
                            if (!credits) {
                                var xfMatch = textContent.match(/学分[:：]\s*([0-9.]+)/) || textContent.match(/([0-9.]+)\s*学分/);
                                if (xfMatch) credits = xfMatch[1];
                            }
                        }
                        
                        var ps = tempDiv.querySelectorAll('p, font, span');
                        if (ps.length > 0) {
                            ps.forEach(function(p) {
                                var text = p.innerText.trim();
                                if (text.includes('节/周') || text.includes('节)') || text.match(/\d+-\d+节/)) timeText = text;
                                if (text.includes('校区') || text.includes('楼') || text.includes('教室') || p.getAttribute('title') === '教室') location = text;
                                if ($syncCredits && (p.getAttribute('title') === '学分' || text.includes('学分'))) {
                                    credits = text.replace('学分：', '').replace('学分', '').trim();
                                }
                                if (p.getAttribute('title') === '老师' || text.match(/[\u4e00-\u9fa5]{2,4}/)) {
                                    if(!teacher && text !== name && !text.includes('周') && !text.includes('楼') && !text.includes('学分') && !text.match(/^([0-9](\.[0-9])?)$/)) {
                                        teacher = text;
                                    }
                                }
                            });
                        } else {
                            var lines = textContent.split('\n').map(l => l.trim()).filter(l => l !== '');
                            lines.forEach(function(line) {
                                if (line.match(/\d+-\d+节/)) timeText = line;
                                else if (line.match(/楼|教室|校区/)) location = line;
                                else if ($syncCredits && line.match(/^([0-9](\.[0-9])?)$/) && !credits) credits = line;
                            });
                        }
                        
                        var startNode = 1, endNode = 2;
                        var weeksArr = [];
                        
                        var timeMatch = timeText.match(/\((\d+)-(\d+)节\)(.*)/) || timeText.match(/(\d+)-(\d+)节(.*)/);
                        if (timeMatch) {
                            startNode = parseInt(timeMatch[1]);
                            endNode = parseInt(timeMatch[2]);
                            var weekStr = timeMatch[3].replace(/\s+/g, '');
                            
                            var parts = weekStr.split(/[,，、]+/);
                            parts.forEach(function(p) {
                                var isOdd = p.indexOf('单') !== -1;
                                var isEven = p.indexOf('双') !== -1;
                                var rangeMatch = p.match(/(\d+)-(\d+)/);
                                if (rangeMatch) {
                                    for(var i = parseInt(rangeMatch[1]); i <= parseInt(rangeMatch[2]); i++) {
                                        if (isOdd && i % 2 === 0) continue;
                                        if (isEven && i % 2 !== 0) continue;
                                        weeksArr.push(i);
                                    }
                                } else {
                                    var singleMatch = p.match(/(\d+)/);
                                    if (singleMatch) {
                                        var wNum = parseInt(singleMatch[1]);
                                        if (isOdd && wNum % 2 === 0) return;
                                        if (isEven && wNum % 2 !== 0) return;
                                        weeksArr.push(wNum);
                                    }
                                }
                            });
                        }
                        
                        if (!name || weeksArr.length === 0) return;
                        
                        var nameHash = 0;
                        for(var i=0; i<name.length; i++) nameHash += name.charCodeAt(i);
                        var colorTheme = colorList[nameHash % colorList.length];
                        
                        courses.push({
                            name: name,
                            location: location.replace('上课地点：', '').trim(),
                            teacher: teacher.replace('教师：', '').trim(),
                            dayOfWeek: dayOfWeek,
                            startNode: startNode,
                            endNode: endNode,
                            weeks: JSON.stringify(weeksArr),
                            colorTheme: colorTheme,
                            credits: credits
                        });
                    });
                });
                
                var uniqueCourses = [];
                var seen = new Set();
                courses.forEach(function(c) {
                    var key = c.name + c.dayOfWeek + c.startNode + c.endNode + c.weeks;
                    if(!seen.has(key)) {
                        seen.add(key);
                        uniqueCourses.push(c);
                    }
                });
                
                window.Android.passData(JSON.stringify(uniqueCourses));
            } catch (e) {
                window.Android.passData("ERROR:提取异常:" + e.message);
            }
        })();
        """.trimIndent()
    }
    webViewRef?.evaluateJavascript(jsCode, null)
}

fun executeZhengfangExamJs(loadUrl: String, webViewRef: WebView?) {
    if (loadUrl.contains("gxstnu")) {
        executeQiangzhiExamJs(webViewRef)
        return
    }
    val jsCode = """
    javascript:(function() {
        try {
            var grid = document.getElementById("tabGrid") || document.querySelector("table.ui-jqgrid-btable");
            if (!grid) {
                window.Android.passData("ERROR:未找到考试数据表格，请确保已进入「考试信息查询」页面且已加载完成！");
                return;
            }
            window.Android.passExamData(grid.outerHTML);
        } catch (e) {
            window.Android.passData("ERROR:提取异常:" + e.message);
        }
    })();
    """.trimIndent()
    webViewRef?.evaluateJavascript(jsCode, null)
}

/**
 * 强智科技（qzdatasoft）考试安排提取。
 *
 * 考试页是 /jsxsd/xsks/xsksap_query，课表页里用 kjcdShow('考试安排查询', ...) 打开，
 * 表格是 layui 渲染的 .layui-table-view[lay-id="dataTable"]，
 * 数据接口为 POST /jsxsd/xsks/xsksap_list，需要先点一次「查询」才会加载。
 *
 * 所以这里：若还没在考试页，就自动调用 kjcdShow 打开；若表为空就自动点一次「查询」，
 * 然后轮询等待数据出现，最后把表格 outerHTML 交给 Kotlin 侧的 parseQiangzhiExamHtml 解析。
 */
fun executeQiangzhiExamJs(webViewRef: WebView?) {
    val jsCode = """
    javascript:(function() {
        try {
            var MAX_WAIT = 15000;
            var start = Date.now();
            var clickedQuery = false;
            var navigated = false;

            function collectDocs() {
                var docs = [];
                function push(win, depth) {
                    if (depth > 2) return;
                    try { if (win.document && win.document.body) docs.push(win.document); } catch (e) { return; }
                    try {
                        for (var i = 0; i < win.frames.length; i++) push(win.frames[i], depth + 1);
                    } catch (e) { }
                }
                push(window, 0);
                return docs;
            }

            function findExamView() {
                var docs = collectDocs();
                for (var i = 0; i < docs.length; i++) {
                    var d = docs[i];
                    var view = d.querySelector('.layui-table-view[lay-id="dataTable"]');
                    if (view) {
                        var bodyRows = view.querySelectorAll('.layui-table-body tbody tr');
                        var noneEl = view.querySelector('.layui-none');
                        if (bodyRows.length > 0 || noneEl) {
                            return { doc: d, view: view, rows: bodyRows.length };
                        }
                    }
                    var old = d.getElementById('dataList');
                    if (old) {
                        return { doc: d, view: old, rows: Math.max(0, old.querySelectorAll('tr').length - 1) };
                    }
                }
                return null;
            }

            function clickQuery(found) {
                if (clickedQuery) return;
                clickedQuery = true;
                var btns = found.doc.querySelectorAll('.layui-btn, button, input[type=button], input[type=submit]');
                for (var i = 0; i < btns.length; i++) {
                    var t = (btns[i].innerText || btns[i].value || '').trim();
                    if (t === '查询') { btns[i].click(); return; }
                }
            }

            function tryNavigateToExam() {
                if (navigated) return;
                navigated = true;
                var docs = collectDocs();
                for (var i = 0; i < docs.length; i++) {
                    try {
                        var w = docs[i].defaultView;
                        if (w && typeof w.kjcdShow === 'function') {
                            w.kjcdShow('考试安排查询', '/xsks/xsksap_query', 'NEW_XSD_KSBM_WDKS_KSAPCX');
                            return;
                        }
                    } catch (e) { }
                }
            }

            var timer = setInterval(function() {
                try {
                    var found = findExamView();
                    if (found) {
                        if (found.rows > 0) {
                            clearInterval(timer);
                            window.Android.passQiangzhiExamData(found.view.outerHTML);
                            return;
                        }
                        if (!clickedQuery) { clickQuery(found); return; }
                    } else if (!navigated) {
                        tryNavigateToExam();
                    }
                    if (Date.now() - start > MAX_WAIT) {
                        clearInterval(timer);
                        var f2 = findExamView();
                        if (f2) {
                            window.Android.passQiangzhiExamData(f2.view.outerHTML);
                        } else {
                            window.Android.passData("ERROR:未找到考试安排页面，请先进入「考试安排查询」并点击查询！");
                        }
                    }
                } catch (e) {
                    clearInterval(timer);
                    window.Android.passData("ERROR:提取异常:" + e.message);
                }
            }, 500);
        } catch (e) {
            window.Android.passData("ERROR:提取异常:" + e.message);
        }
    })();
    """.trimIndent()
    webViewRef?.evaluateJavascript(jsCode, null)
}

@Composable
fun WebViewImportScreen(
    isDark: Boolean,
    activeTimeNodes: List<TimeNode>,
    startDate: String,
    hasCourses: Boolean,
    predictiveBackEnabled: Boolean,
    initialStage: ImportStage = ImportStage.SELECT_MODE,
    onBack: () -> Unit,
    onImport: (String) -> Unit,
    onCsvImportCurrent: (String) -> Unit,
    onCreateScheduleAndImport: (String) -> Unit
) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var stage by remember { mutableStateOf(initialStage) }
    var selectedSchool by remember { mutableStateOf<School?>(null) }
    var selectedSystem by remember { mutableStateOf<String?>(null) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: 按教务分类, 1: 按学校
    var searchQuery by remember { mutableStateOf("") }

    var url by remember { mutableStateOf("https://jwxt.cjlu.edu.cn/") }
    var loadUrl by remember { mutableStateOf("https://jwxt.cjlu.edu.cn/") }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var desktopModeEnabled by remember { mutableStateOf(false) }

    fun normalizeWebUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return when {
            trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.isEmpty() -> "https://jwxt.cjlu.edu.cn/"
            else -> "https://$trimmed"
        }
    }
    
    var showBlockDialog by remember { mutableStateOf(false) }
    var showSyncCreditsDialog by remember { mutableStateOf(false) }
    var showConfirmExamDialog by remember { mutableStateOf(false) }
    var pendingCsvJson by remember { mutableStateOf<String?>(null) }

    val schools = remember { loadSchoolsFromAssets(context) }
    val listState = rememberLazyListState()

    val xlsPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val jsonData = parseQingGuoXls(inputStream)
                    if (jsonData != null && jsonData != "[]") {
                        onImport(jsonData)
                    } else {
                        Toast.makeText(context, "未提取到课程，请检查XLS文件格式", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "读取或解析文件失败: ${e.message}", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            }
        }
    }

    val csvPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val jsonData = parseCourseCsv(inputStream)
                    if (jsonData != null) {
                        pendingCsvJson = jsonData
                    } else {
                        Toast.makeText(context, "未提取到课程，请检查 CSV 是否符合模板格式", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "读取或解析 CSV 失败: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val navigateBack = {
        if (stage == ImportStage.CSV_IMPORT && initialStage == ImportStage.CSV_IMPORT) {
            onBack()
        } else if (stage != ImportStage.SELECT_MODE) {
            stage = ImportStage.SELECT_MODE
        } else if (selectedSystem != null) {
            selectedSystem = null
        } else {
            onBack()
        }
    }

    val backModifier = AppBackHandler(predictiveBackEnabled, navigateBack)

    val filteredSchools = remember(schools, searchQuery, activeTab, selectedSystem) {
        val filtered = schools.filter { school ->
            val matchesSearch = school.name.contains(searchQuery, ignoreCase = true)
            val matchesTab = if (activeTab == 0) {
                if (selectedSystem != null) school.type == selectedSystem else false
            } else {
                true
            }
            matchesSearch && matchesTab
        }
        filtered.sortedWith(compareBy({ it.initial }, { it.name }))
    }

    val listItems = remember(filteredSchools) {
        val items = mutableListOf<Any>()
        filteredSchools.groupBy { it.initial }.forEach { (initial, schoolsForInitial) ->
            items.add(initial)
            items.addAll(schoolsForInitial)
        }
        items
    }

    val letterToFirstIndex = remember(listItems) {
        val map = mutableMapOf<Char, Int>()
        listItems.forEachIndexed { index, item ->
            if (item is String && item.length == 1) {
                val char = item[0].uppercaseChar()
                if (!map.containsKey(char)) {
                    map[char] = index
                }
            }
        }
        map
    }

    val alphabet = ('A'..'Z').toList()

    val useMiuix = LocalUseMiuix.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(if (useMiuix) Modifier.background(MiuixTheme.colorScheme.surface) else Modifier)
            .imePadding()
            .then(backModifier)
    ) {
        when (stage) {
            ImportStage.SELECT_MODE -> {
                val selectTitle = when (selectedSystem) {
                    "zf" -> "正方教务学校"
                    "qg" -> "青果教务学校"
                    "qz" -> "强智教务学校"
                    else -> "选择导入方式"
                }
                if (useMiuix) {
                    MiuixTopAppBar(
                        title = selectTitle,
                        navigationIcon = {
                            MiuixIconButton(
                                onClick = {
                                    if (selectedSystem != null) {
                                        selectedSystem = null
                                    } else {
                                        onBack()
                                    }
                                }
                            ) {
                                MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = textColor,
                            modifier = Modifier
                                .clickable {
                                    if (selectedSystem != null) {
                                        selectedSystem = null
                                    } else {
                                        onBack()
                                    }
                                }
                                .padding(8.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = selectTitle,
                            color = textColor,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (selectedSystem == null) {
                    if (useMiuix) {
                        MiuixSmallTitle(
                            text = "常用学校",
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    } else {
                        Text(
                            text = "常用学校",
                            color = textColor.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val commonSchoolsList = listOf(
                            School("中国计量大学", "zf", "Z", "https://jwxt.cjlu.edu.cn/"),
                            School("湖州师范大学", "zf", "H", "https://www.huznu.edu.cn/"),
                            School("兰州交通大学", "qg", "L", "")
                        )
                        commonSchoolsList.forEach { s ->
                            val onCommonClick = {
                                selectedSchool = s
                                if (s.type == "qg") {
                                    stage = ImportStage.XLS_IMPORT
                                } else {
                                    url = s.url
                                    loadUrl = s.url
                                    stage = ImportStage.WEB_IMPORT
                                }
                            }
                            if (useMiuix) {
                                MiuixButton(
                                    onClick = onCommonClick,
                                    modifier = Modifier.weight(1f).height(40.dp),
                                    cornerRadius = 12.dp,
                                    insideMargin = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    MiuixText(
                                        text = s.name.replace("大学", ""),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Button(
                                    onClick = onCommonClick,
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
                                        contentColor = textColor
                                    )
                                ) {
                                    Text(
                                        text = s.name.replace("大学", ""),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (useMiuix) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
                            MiuixTabRowWithContour(
                                tabs = listOf("按教务分类", "按学校"),
                                selectedTabIndex = activeTab,
                                onTabSelected = { activeTab = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                                .background(if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7), RoundedCornerShape(12.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf("按教务分类", "按学校").forEachIndexed { index, title ->
                                val selected = activeTab == index
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) {
                                                if (isDark) Color(0xFF2C2C2E) else Color.White
                                            } else Color.Transparent
                                        )
                                        .clickable { activeTab = index }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        color = if (selected) textColor else textColor.copy(alpha = 0.6f),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (activeTab == 0 && selectedSystem == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 24.dp)
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(if (useMiuix) 12.dp else 16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(if (useMiuix) 8.dp else 16.dp))
                        SystemCard(
                            title = "正方教务系统",
                            description = "最常见的教务系统，支持在线登录并直接提取课表与考试安排。",
                            icon = Icons.Rounded.Language,
                            gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
                            onClick = { selectedSystem = "zf" }
                        )
                        SystemCard(
                            title = "青果教务系统",
                            description = "青果系统暂不支持网页端一键提取，统一通过在电脑端导出为 .xls 格式文件后导入。",
                            icon = Icons.Rounded.Description,
                            gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
                            onClick = {
                                selectedSchool = School("青果教务", "qg", "Q", "")
                                stage = ImportStage.XLS_IMPORT
                            }
                        )
                        SystemCard(
                            title = "强智教务系统",
                            description = "湖南强智科技（jsxsd）教务系统，支持在线登录并直接提取课表。",
                            icon = Icons.Rounded.School,
                            gradientColors = listOf(Color(0xFF10B981), Color(0xFF059669)),
                            onClick = { selectedSystem = "qz" }
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (activeTab == 0 && (selectedSystem == "zf" || selectedSystem == "qz")) {
                            val manualLabel = if (selectedSystem == "qz") "手动输入强智教务网址：" else "手动输入正方教务网址："
                            val onEnterUrl = {
                                val targetUrl = normalizeWebUrl(url)
                                url = targetUrl
                                loadUrl = targetUrl
                                selectedSchool = null
                                stage = ImportStage.WEB_IMPORT
                            }
                            if (useMiuix) {
                                MiuixCard(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                    insideMargin = PaddingValues(16.dp)
                                ) {
                                    MiuixText(manualLabel, color = MiuixTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MiuixTextField(
                                            value = url,
                                            onValueChange = { url = it },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            label = "https://...",
                                            useLabelAsPlaceholder = true,
                                            insideMargin = DpSize(12.dp, 10.dp),
                                            textStyle = MiuixTheme.textStyles.main.copy(fontSize = 13.sp)
                                        )
                                        MiuixButton(
                                            onClick = onEnterUrl,
                                            colors = MiuixButtonDefaults.buttonColorsPrimary(),
                                            cornerRadius = 12.dp,
                                            minHeight = 42.dp,
                                            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                        ) {
                                            MiuixText("进入", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = manualLabel,
                                            color = textColor,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = url,
                                                onValueChange = { url = it },
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                singleLine = true,
                                                placeholder = { Text("https://...", fontSize = 13.sp) },
                                                textStyle = androidx.compose.ui.text.TextStyle(color = textColor, fontSize = 13.sp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = borderColor,
                                                    unfocusedBorderColor = borderColor.copy(alpha = 0.5f),
                                                    focusedTextColor = textColor,
                                                    unfocusedTextColor = textColor
                                                )
                                            )
                                            Button(
                                                onClick = onEnterUrl,
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = if (isDark) BgDark else BgLight),
                                                contentPadding = PaddingValues(horizontal = 16.dp),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("进入", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (useMiuix) {
                            MiuixTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                label = "搜索学校名称...",
                                useLabelAsPlaceholder = true,
                                singleLine = true,
                                leadingIcon = {
                                    MiuixIcon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.padding(start = 12.dp, end = 4.dp), tint = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        MiuixIconButton(onClick = { searchQuery = "" }) {
                                            MiuixIcon(Icons.Rounded.Clear, contentDescription = null, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                                        }
                                    }
                                }
                            )
                        } else {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                placeholder = { Text("搜索学校名称...", color = textColor.copy(alpha = 0.5f)) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = textColor.copy(alpha = 0.5f)) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Rounded.Clear, contentDescription = null, tint = textColor.copy(alpha = 0.5f))
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = borderColor,
                                    unfocusedBorderColor = borderColor.copy(alpha = 0.5f),
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    cursorColor = textColor
                                )
                            )
                        }

                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                items(listItems) { item ->
                                    if (item is String && item.length == 1) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (useMiuix) MiuixTheme.colorScheme.surfaceContainer else if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7))
                                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                        ) {
                                            if (useMiuix) {
                                                MiuixText(
                                                    text = item,
                                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                            } else {
                                                Text(
                                                    text = item,
                                                    color = textColor,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                            }
                                        }
                                    } else if (item is School) {
                                        SchoolItem(
                                            school = item,
                                            isDark = isDark,
                                            onClick = {
                                                selectedSchool = item
                                                if (item.type == "qg") {
                                                    stage = ImportStage.XLS_IMPORT
                                                } else {
                                                    if (item.url.isNotEmpty()) {
                                                        url = normalizeWebUrl(item.url)
                                                        loadUrl = normalizeWebUrl(item.url)
                                                    } else {
                                                        val query = android.net.Uri.encode("${item.name}教务系统")
                                                        val searchUrl = "https://m.baidu.com/s?word=$query"
                                                        url = searchUrl
                                                        loadUrl = searchUrl
                                                        Toast.makeText(context, "已自动搜索该校教务系统链接，请在页面中点击进入", Toast.LENGTH_LONG).show()
                                                    }
                                                    stage = ImportStage.WEB_IMPORT
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            var alphabetHeight by remember { mutableStateOf(1) }
                            Column(
                                modifier = Modifier
                                    .width(28.dp)
                                    .fillMaxHeight()
                                    .padding(vertical = 8.dp)
                                    .onGloballyPositioned { coordinates ->
                                        alphabetHeight = coordinates.size.height
                                    }
                                    .pointerInput(letterToFirstIndex) {
                                        detectDragGestures { change, _ ->
                                            val y = change.position.y
                                            val index = ((y / alphabetHeight) * alphabet.size).toInt().coerceIn(0, alphabet.size - 1)
                                            val letter = alphabet[index]
                                            val targetIndex = alphabet.filter { it >= letter }.mapNotNull { letterToFirstIndex[it] }.firstOrNull()
                                            if (targetIndex != null) {
                                                coroutineScope.launch { listState.scrollToItem(targetIndex) }
                                            }
                                        }
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                alphabet.forEach { letter ->
                                    val hasSchools = letterToFirstIndex.containsKey(letter)
                                    Text(
                                        text = letter.toString(),
                                        color = if (hasSchools) textColor else textColor.copy(alpha = 0.25f),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clickable(enabled = hasSchools) {
                                                letterToFirstIndex[letter]?.let { index ->
                                                    coroutineScope.launch { listState.scrollToItem(index) }
                                                }
                                            }
                                            .padding(vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ImportStage.WEB_IMPORT -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (useMiuix) {
                        MiuixIconButton(onClick = navigateBack) {
                            MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        MiuixTextField(
                            value = url,
                            onValueChange = { url = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            insideMargin = DpSize(12.dp, 10.dp),
                            textStyle = MiuixTheme.textStyles.main.copy(fontSize = 13.sp)
                        )
                        MiuixTextButton(
                            text = "访问",
                            onClick = {
                                val targetUrl = normalizeWebUrl(url)
                                url = targetUrl
                                loadUrl = targetUrl
                            },
                            colors = MiuixButtonDefaults.textButtonColorsPrimary(),
                            minHeight = 38.dp,
                            insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        )
                    } else {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = textColor,
                            modifier = Modifier
                                .clickable { navigateBack() }
                                .padding(8.dp)
                        )
                        OutlinedTextField(
                            value = url,
                            onValueChange = { url = it },
                            modifier = Modifier.weight(1f).height(50.dp),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = textColor),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = borderColor,
                                unfocusedBorderColor = borderColor,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor,
                                cursorColor = textColor
                            )
                        )
                        TextButton(onClick = {
                            val targetUrl = normalizeWebUrl(url)
                            url = targetUrl
                            loadUrl = targetUrl
                        }) {
                            Text("访问", color = textColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickButtons = listOf(
                        "计量大学" to {
                            url = "https://jwxt.cjlu.edu.cn/"
                            loadUrl = url
                        },
                        "湖州师范" to {
                            url = "https://www.huznu.edu.cn/"
                            loadUrl = url
                        },
                        "兰州交大" to {
                            stage = ImportStage.XLS_IMPORT
                        }
                    )
                    quickButtons.forEach { (label, action) ->
                        if (useMiuix) {
                            MiuixButton(
                                onClick = action,
                                cornerRadius = 10.dp,
                                minHeight = 34.dp,
                                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                MiuixText(label, fontSize = 12.sp)
                            }
                        } else {
                            OutlinedButton(
                                onClick = action,
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text(label, fontSize = 12.sp, color = textColor)
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth().navigationBarsPadding()) {
                    AndroidView(
                        factory = { ctx ->
                            object : WebView(ctx) {
                                private var downX = 0f
                                private var downY = 0f
                                private var lastX = 0f
                                private var horizontalDragging = false
                                private val touchSlop = android.view.ViewConfiguration.get(ctx).scaledTouchSlop

                                override fun onTouchEvent(event: android.view.MotionEvent): Boolean {
                                    when (event.actionMasked) {
                                        android.view.MotionEvent.ACTION_DOWN -> {
                                            downX = event.x
                                            downY = event.y
                                            lastX = event.x
                                            horizontalDragging = false
                                            parent?.requestDisallowInterceptTouchEvent(true)
                                        }

                                        android.view.MotionEvent.ACTION_MOVE -> {
                                            val dx = event.x - downX
                                            val dy = event.y - downY
                                            if (!horizontalDragging &&
                                                kotlin.math.abs(dx) > touchSlop &&
                                                kotlin.math.abs(dx) > kotlin.math.abs(dy)
                                            ) {
                                                horizontalDragging = true
                                                parent?.requestDisallowInterceptTouchEvent(true)
                                            }
                                            if (horizontalDragging) {
                                                // WebView 在部分旧版正方页面上不会把横向触摸手势转换为 scrollX，
                                                // 这里直接按手指位移滚动内容，保证左右拖动可用。
                                                val deltaX = (lastX - event.x).toInt()
                                                if (deltaX != 0) {
                                                    scrollBy(deltaX, 0)
                                                }
                                                lastX = event.x
                                                return true
                                            }
                                        }

                                        android.view.MotionEvent.ACTION_UP,
                                        android.view.MotionEvent.ACTION_CANCEL -> {
                                            parent?.requestDisallowInterceptTouchEvent(false)
                                            if (horizontalDragging && event.actionMasked == android.view.MotionEvent.ACTION_UP) {
                                                performClick()
                                                horizontalDragging = false
                                                return true
                                            }
                                            horizontalDragging = false
                                        }
                                    }
                                    return super.onTouchEvent(event)
                                }

                                override fun performClick(): Boolean {
                                    super.performClick()
                                    return true
                                }
                            }.apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.databaseEnabled = true
                                // 旧版正方首页依赖桌面端布局；移动 UA 会让它进入不完整的移动分支。
                                settings.userAgentString =
                                    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 " +
                                        "(KHTML, like Gecko) Chrome/149.0.0.0 Safari/537.36"
                                // 教务系统按桌面端页面布局，启用 WebView 的宽视口但不自动缩放。
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = false
                                settings.setSupportZoom(true)
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                settings.allowContentAccess = true
                                settings.allowFileAccess = false
                                isVerticalScrollBarEnabled = true
                                isHorizontalScrollBarEnabled = true
                                isScrollbarFadingEnabled = false
                                scrollBarStyle = WebView.SCROLLBARS_INSIDE_OVERLAY
                                overScrollMode = WebView.OVER_SCROLL_ALWAYS
                                isNestedScrollingEnabled = false
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                }
                                android.webkit.CookieManager.getInstance().setAcceptCookie(true)
                                android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                                // 强智科技（qzdatasoft）旧版教务登录页（/jsxsd/）适配。
                                //
                                // 该页桌面端 CSS 全部写死像素：.layui-form 宽 480px、输入框/按钮宽 400px、
                                // .form-container 用 right:10.42% 定位。而它又没有任何 viewport meta，
                                // 在手机 WebView 上（useWideViewPort=true, loadWithOverviewMode=false）
                                // 宽视口下视口宽度约 980px，表单会被推到 x≈505px、总宽到 985px，
                                // 直接溢出屏幕右侧，看起来就像「排版错乱 / 登录框跑出屏幕外」。
                                //
                                // 这里把它改成居中的响应式卡片：
                                //  - 背景图 / logo / 页脚保持铺满（原来绝对定位在 1100px 宽下）
                                //  - 登录卡片取消绝对定位，宽度自适应并水平居中
                                //  - 二维码登录、温馨提示、备案号在小屏上隐藏（登录表单本身不受影响）
                                //
                                // 之前这里注入过 `html, body { min-width: 1100px }` 的「桌面宽度」样式，
                                // 那是造成表单溢出屏幕的直接原因，已移除。
                                val applyGxstnuLoginLayoutJs = """
                                    (function() {
                                        try {
                                            // 关键：该页没有 viewport meta，而 WebView 设了 useWideViewPort=true、
                                            // loadWithOverviewMode=false。于是布局视口被撑成 980px 且按 1:1 显示，
                                            // 手机屏幕（如 360dp）只能看到最左侧 360px。
                                            // 注入 viewport meta 让布局视口回到设备宽度，响应式样式才能真正生效。
                                            if (!document.querySelector('meta[name="viewport"]')) {
                                                var meta = document.createElement('meta');
                                                meta.name = 'viewport';
                                                meta.content = 'width=device-width, initial-scale=1.0';
                                                document.head.appendChild(meta);
                                            }
                                            var styleId = '__simple_schedule_qz_login__';
                                            if (document.getElementById(styleId) || !document.head) return;
                                            var style = document.createElement('style');
                                            style.id = styleId;
                                            style.textContent =
                                                '.form-container { position: static !important; left: auto !important; right: auto !important; top: auto !important; width: 100% !important; display: flex !important; justify-content: center !important; box-sizing: border-box !important; padding: 72px 12px 12px 12px !important; }' +
                                                '.form-container .layui-form { width: 100% !important; max-width: 480px !important; height: auto !important; min-height: 0 !important; padding: 0 24px 24px 24px !important; overflow: visible !important; box-sizing: border-box !important; }' +
                                                '.form-container .layui-form .title { margin-top: 32px !important; }' +
                                                '.form-container .layui-form .layui-input-wrap > input,' +
                                                '.form-container .layui-form .rail,' +
                                                '.form-container .layui-form .btn { width: 100% !important; box-sizing: border-box !important; }' +
                                                '.form-container .layui-form .rail .sidler { left: -100% !important; }' +
                                                '.form-container .qc-code-box, .form-container .tips, .form-container .bmtsdiv { display: none !important; }' +
                                                '.logo { left: 16px !important; top: 16px !important; width: 128px !important; height: 37px !important; }' +
                                                '.login { height: auto !important; min-height: 0 !important; padding-bottom: 16px !important; box-sizing: border-box !important; }' +
                                                '.footer { position: static !important; margin-top: 8px !important; }';
                                            document.head.appendChild(style);
                                        } catch (e) {
                                            console.error('SimpleSchedule qz login layout error: ' + e);
                                        }
                                    })();
                                """.trimIndent()

                                val applyDesktopPageLayoutJs = """
                                    (function() {
                                        try {
                                            var isFramework = location.pathname.indexOf('/framework/') >= 0;
                                            var frameInfo = [];
                                            for (var i = 0; i < window.frames.length; i++) {
                                                try {
                                                    var frameWindow = window.frames[i];
                                                    var frameDocument = frameWindow.document;
                                                    var frameBody = frameDocument.body;
                                                    frameInfo.push(i + ':' + frameWindow.location.href +
                                                        ' body=' + (frameBody ? frameBody.scrollWidth + 'x' + frameBody.scrollHeight : 'none') +
                                                        ' ready=' + frameDocument.readyState);
                                                } catch (e) {
                                                    frameInfo.push(i + ':<unavailable>');
                                                }
                                            }
                                            console.log('SimpleSchedule layout=' + (isFramework ? 'framework' : 'login') +
                                                ' body=' + document.body.scrollWidth + 'x' + document.body.scrollHeight +
                                                ' viewport=' + window.innerWidth + 'x' + window.innerHeight +
                                                ' frames=[' + frameInfo.join('|') + ']');
                                        } catch (e) {
                                            console.error('SimpleSchedule layout diagnostic error: ' + e);
                                        }
                                    })();
                                """.trimIndent()

                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                        super.onPageStarted(view, url, favicon)
                                        android.util.Log.d(
                                            "SimpleScheduleWebView",
                                            "onPageStarted: $url cookies=${android.webkit.CookieManager.getInstance().getCookie(url)}"
                                        )
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        android.util.Log.d("SimpleScheduleWebView", "onPageFinished: $url")
                                        android.webkit.CookieManager.getInstance().flush()
                                        android.util.Log.d(
                                            "SimpleScheduleWebView",
                                            "cookies: ${android.webkit.CookieManager.getInstance().getCookie(url)}"
                                        )
                                        val isLegacyLogin = url?.endsWith("/jsxsd/", ignoreCase = true) == true
                                        val isGxstnuLegacyPage = try {
                                            android.net.Uri.parse(url).host.equals("jw.gxstnu.edu.cn", ignoreCase = true)
                                        } catch (_: Exception) {
                                            false
                                        }
                                        if (isGxstnuLegacyPage && isLegacyLogin && !desktopModeEnabled) {
                                            view?.evaluateJavascript(applyGxstnuLoginLayoutJs, null)
                                            // 页面脚本可能在 onPageFinished 之后才跑完，再补一次
                                            view?.postDelayed({
                                                view.evaluateJavascript(applyGxstnuLoginLayoutJs, null)
                                            }, 300)
                                        }
                                        view?.evaluateJavascript(applyDesktopPageLayoutJs, null)
                                        view?.postDelayed({
                                            view.evaluateJavascript(applyDesktopPageLayoutJs, null)
                                        }, 800)
                                    }

                                    override fun shouldInterceptRequest(
                                        view: WebView?,
                                        request: android.webkit.WebResourceRequest?
                                    ): android.webkit.WebResourceResponse? {
                                        val requestUri = request?.url
                                        val isGxstnuNav3 = requestUri?.scheme.equals("https", ignoreCase = true) &&
                                            requestUri?.host.equals("jw.gxstnu.edu.cn", ignoreCase = true) &&
                                            requestUri?.path.equals("/assets_newL/images/index/nav3.png", ignoreCase = true)
                                        if (isGxstnuNav3) {
                                            android.util.Log.w(
                                                "SimpleScheduleWebView",
                                                "Using local fallback for incompatible HTTPS resource: ${requestUri?.toString().orEmpty()}"
                                            )
                                            // nav3.png 仅用于导航图标。服务器对此资源的 TLS 握手与 Android WebView 不兼容，
                                            // 使用透明占位图避免该单个资源失败破坏旧版首页布局。
                                            val transparentPng = byteArrayOf(
                                                0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                                                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
                                                0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
                                                0x08, 0x06, 0x00, 0x00, 0x00, 0x1F, 0x15, 0xC4.toByte(),
                                                0x89.toByte(), 0x00, 0x00, 0x00, 0x0A, 0x49, 0x44, 0x41,
                                                0x54, 0x78, 0x9C.toByte(), 0x63, 0x60, 0x00, 0x00,
                                                0x00, 0x02, 0x00, 0x01, 0xE5.toByte(), 0x27, 0xD4.toByte(),
                                                0xA2.toByte(), 0x00, 0x00, 0x00, 0x00, 0x49, 0x45, 0x4E,
                                                0x44, 0xAE.toByte(), 0x42, 0x60, 0x82.toByte()
                                            )
                                            return android.webkit.WebResourceResponse(
                                                "image/png",
                                                null,
                                                java.io.ByteArrayInputStream(transparentPng)
                                            )
                                        }
                                        return super.shouldInterceptRequest(view, request)
                                    }

                                    @Deprecated("Deprecated in Java")
                                    override fun shouldInterceptRequest(
                                        view: WebView?,
                                        url: String?
                                    ): android.webkit.WebResourceResponse? {
                                        val requestUri = url?.let { android.net.Uri.parse(it) }
                                        val isGxstnuNav3 = requestUri?.scheme.equals("https", ignoreCase = true) &&
                                            requestUri?.host.equals("jw.gxstnu.edu.cn", ignoreCase = true) &&
                                            requestUri?.path.equals("/assets_newL/images/index/nav3.png", ignoreCase = true)
                                        if (isGxstnuNav3) {
                                            android.util.Log.w(
                                                "SimpleScheduleWebView",
                                                "Using local fallback for incompatible HTTPS resource: $url"
                                            )
                                            val transparentPng = byteArrayOf(
                                                0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                                                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
                                                0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
                                                0x08, 0x06, 0x00, 0x00, 0x00, 0x1F, 0x15, 0xC4.toByte(),
                                                0x89.toByte(), 0x00, 0x00, 0x00, 0x0A, 0x49, 0x44, 0x41,
                                                0x54, 0x78, 0x9C.toByte(), 0x63, 0x60, 0x00, 0x00,
                                                0x00, 0x02, 0x00, 0x01, 0xE5.toByte(), 0x27, 0xD4.toByte(),
                                                0xA2.toByte(), 0x00, 0x00, 0x00, 0x00, 0x49, 0x45, 0x4E,
                                                0x44, 0xAE.toByte(), 0x42, 0x60, 0x82.toByte()
                                            )
                                            return android.webkit.WebResourceResponse(
                                                "image/png",
                                                null,
                                                java.io.ByteArrayInputStream(transparentPng)
                                            )
                                        }
                                        return super.shouldInterceptRequest(view, url)
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: android.webkit.WebResourceRequest?
                                    ): Boolean = false

                                    @Deprecated("Deprecated in Java")
                                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean = false

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: android.webkit.WebResourceRequest?,
                                        error: android.webkit.WebResourceError?
                                    ) {
                                        super.onReceivedError(view, request, error)
                                        if (request?.isForMainFrame == true) {
                                            android.util.Log.e(
                                                "SimpleScheduleWebView",
                                                "main frame error: url=${request.url}, code=${error?.errorCode}, description=${error?.description}"
                                            )
                                            (ctx as? ComponentActivity)?.runOnUiThread {
                                                Toast.makeText(
                                                    ctx,
                                                    "教务系统加载失败：${error?.description ?: "未知错误"}",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                    }

                                    override fun onReceivedHttpError(
                                        view: WebView?,
                                        request: android.webkit.WebResourceRequest?,
                                        errorResponse: android.webkit.WebResourceResponse?
                                    ) {
                                        super.onReceivedHttpError(view, request, errorResponse)
                                        if (request?.isForMainFrame == true) {
                                            android.util.Log.e(
                                                "SimpleScheduleWebView",
                                                "main frame HTTP error: url=${request.url}, status=${errorResponse?.statusCode}, reason=${errorResponse?.reasonPhrase}"
                                            )
                                        }
                                    }
                                }
                                webChromeClient = object : android.webkit.WebChromeClient() {
                                    override fun onConsoleMessage(message: android.webkit.ConsoleMessage): Boolean {
                                        android.util.Log.d(
                                            "SimpleScheduleWebView",
                                            "console: ${message.message()} @ ${message.sourceId()}:${message.lineNumber()}"
                                        )
                                        return true
                                    }
                                }
                                addJavascriptInterface(object : Any() {
                                    @JavascriptInterface
                                    fun passData(data: String) {
                                        if (data.startsWith("ERROR:")) {
                                            (ctx as? ComponentActivity)?.runOnUiThread {
                                                Toast.makeText(ctx, data.removePrefix("ERROR:"), Toast.LENGTH_LONG).show()
                                            }
                                        } else {
                                            onImport(data)
                                        }
                                    }

                                    @JavascriptInterface
                                    fun passExamData(html: String) {
                                        (ctx as? ComponentActivity)?.runOnUiThread {
                                            val (jsonData, errorMsg) = parseZhengfangExamHtml(
                                                html.byteInputStream(),
                                                activeTimeNodes,
                                                startDate
                                            )
                                            if (errorMsg != null) {
                                                Toast.makeText(ctx, errorMsg, Toast.LENGTH_LONG).show()
                                            } else if (jsonData != null && jsonData != "[]") {
                                                onImport(jsonData)
                                            } else {
                                                Toast.makeText(ctx, "未提取到任何有效的考试安排", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }

                                    @JavascriptInterface
                                    fun passQiangzhiExamData(html: String) {
                                        (ctx as? ComponentActivity)?.runOnUiThread {
                                            val (jsonData, errorMsg) = parseQiangzhiExamHtml(
                                                html.byteInputStream(),
                                                activeTimeNodes,
                                                startDate
                                            )
                                            if (errorMsg != null) {
                                                Toast.makeText(ctx, errorMsg, Toast.LENGTH_LONG).show()
                                            } else if (jsonData != null && jsonData != "[]") {
                                                onImport(jsonData)
                                            } else {
                                                Toast.makeText(ctx, "未提取到任何有效的考试安排", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }, "Android")
                                webViewRef = this
                                tag = loadUrl
                                loadUrl(loadUrl)
                            }
                        },
                        update = { webView ->
                            if (webView.tag != loadUrl) {
                                webView.tag = loadUrl
                                webView.loadUrl(loadUrl)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val onExtractCourses = {
                        if (hasCourses) {
                            showBlockDialog = true
                        } else {
                            showSyncCreditsDialog = true
                        }
                    }
                    val onExtractExams = {
                        if (hasCourses) {
                            showConfirmExamDialog = true
                        } else {
                            executeZhengfangExamJs(loadUrl, webViewRef)
                        }
                    }
                    val onToggleDesktop = {
                        val webView = webViewRef
                        if (webView == null) {
                            Toast.makeText(context, "网页尚未加载完成", Toast.LENGTH_SHORT).show()
                        } else {
                            desktopModeEnabled = true
                            webView.settings.userAgentString =
                                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 " +
                                    "(KHTML, like Gecko) Chrome/149.0.0.0 Safari/537.36"
                            webView.settings.useWideViewPort = true
                            webView.settings.loadWithOverviewMode = false
                            webView.settings.textZoom = 100
                            webView.settings.setSupportZoom(true)
                            webView.settings.builtInZoomControls = true
                            webView.settings.displayZoomControls = false
                            webView.evaluateJavascript(
                                """(function(){var s=document.getElementById('__simple_schedule_legacy_width__');if(s)s.remove();document.documentElement.style.minWidth='';document.body.style.minWidth='';})()""",
                                null
                            )
                            webView.reload()
                            Toast.makeText(context, "已切换到桌面模式", Toast.LENGTH_SHORT).show()
                        }
                    }

                    if (useMiuix) {
                        MiuixButton(
                            onClick = onExtractCourses,
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = MiuixButtonDefaults.buttonColorsPrimary(),
                            insideMargin = PaddingValues(horizontal = 4.dp)
                        ) {
                            MiuixText("提取课表", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        MiuixButton(
                            onClick = onExtractExams,
                            modifier = Modifier.weight(1f).height(48.dp),
                            insideMargin = PaddingValues(horizontal = 4.dp)
                        ) {
                            MiuixText("提取考试", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        MiuixButton(
                            onClick = onToggleDesktop,
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = if (desktopModeEnabled) MiuixButtonDefaults.buttonColorsPrimary() else MiuixButtonDefaults.buttonColors(),
                            insideMargin = PaddingValues(horizontal = 4.dp)
                        ) {
                            MiuixText("桌面模式", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    } else {
                        Button(
                            onClick = onExtractCourses,
                            modifier = Modifier.weight(1f).height(50.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = if (isDark) BgDark else BgLight)
                        ) {
                            Text("提取课表", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = onExtractExams,
                            modifier = Modifier.weight(1f).height(50.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) Color(0xFF1F2937) else Color(0xFFF3F4F6),
                                contentColor = textColor
                            ),
                            border = BorderStroke(1.dp, borderColor)
                        ) {
                            Text("提取考试", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = onToggleDesktop,
                            modifier = Modifier.weight(1f).height(50.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (desktopModeEnabled) textColor else borderColor),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
                        ) {
                            Text("桌面模式", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            ImportStage.XLS_IMPORT -> {
                val xlsTitle = if (selectedSchool != null) "${selectedSchool!!.name}导入" else "本地 XLS 导入"
                if (useMiuix) {
                    MiuixTopAppBar(
                        title = xlsTitle,
                        navigationIcon = {
                            MiuixIconButton(onClick = navigateBack) {
                                MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = textColor,
                            modifier = Modifier
                                .clickable { navigateBack() }
                                .padding(8.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = xlsTitle,
                            color = textColor,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(if (useMiuix) 24.dp else 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val promptText = if (selectedSchool != null) {
                        "由于「${selectedSchool!!.name}」使用的是青果教务系统，受环境限制，请先在电脑端或浏览器中导出课表为 .xls 文件，发送到手机后点击下方按钮导入。"
                    } else {
                        "由于该校教务系统环境限制，请在电脑端或浏览器自行导出课表为 .xls 文件，发送到手机后通过下方按钮导入。"
                    }
                    if (useMiuix) {
                        MiuixCard(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                            insideMargin = PaddingValues(20.dp)
                        ) {
                            MiuixText(
                                text = promptText,
                                color = MiuixTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 22.sp
                            )
                        }
                        MiuixButton(
                            onClick = {
                                if (hasCourses) {
                                    showBlockDialog = true
                                } else {
                                    xlsPickerLauncher.launch("application/vnd.ms-excel")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = MiuixButtonDefaults.buttonColorsPrimary()
                        ) {
                            MiuixText("选择 XLS 文件并导入", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = promptText,
                            color = textColor,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(bottom = 24.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 22.sp
                        )
                        Button(
                            onClick = {
                                if (hasCourses) {
                                    showBlockDialog = true
                                } else {
                                    xlsPickerLauncher.launch("application/vnd.ms-excel")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = if (isDark) BgDark else BgLight)
                        ) {
                            Text("选择 XLS 文件并导入", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            ImportStage.CSV_IMPORT -> {
                val uriHandler = LocalUriHandler.current
                val context = LocalContext.current
                val coroutineScope = rememberCoroutineScope()
                var hasReadCsvInstructions by remember { mutableStateOf(false) }
                var isDownloadingTemplate by remember { mutableStateOf(false) }
                var showDownloadSuccessDialog by remember { mutableStateOf(false) }
                var downloadedTemplateFile by remember { mutableStateOf<File?>(null) }

                val startDownload: () -> Unit = {
                    if (!isDownloadingTemplate) {
                        isDownloadingTemplate = true
                        coroutineScope.launch {
                            val file = downloadCsvTemplate(context, CSV_TEMPLATE_URL)
                            isDownloadingTemplate = false
                            if (file != null && file.exists()) {
                                downloadedTemplateFile = file
                                showDownloadSuccessDialog = true
                            } else {
                                Toast.makeText(context, "直接下载未成功，已为您转至浏览器下载", Toast.LENGTH_SHORT).show()
                                uriHandler.openUri(CSV_TEMPLATE_URL)
                            }
                        }
                    }
                }

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) {
                    startDownload()
                }

                if (useMiuix) {
                    MiuixTopAppBar(
                        title = "从 CSV 文件导入",
                        navigationIcon = {
                            MiuixIconButton(onClick = navigateBack) {
                                MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = textColor,
                            modifier = Modifier
                                .clickable { navigateBack() }
                                .padding(8.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("从 CSV 文件导入", color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }

                val onDownloadTemplate = {
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                        ContextCompat.checkSelfPermission(context, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    } else {
                        startDownload()
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = if (useMiuix) 24.dp else 48.dp, vertical = if (useMiuix) 20.dp else 40.dp)
                        .padding(bottom = 24.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(if (useMiuix) 16.dp else 24.dp)
                ) {
                    if (useMiuix) {
                        MiuixCard(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(20.dp)) {
                            MiuixText(
                                "请直接在模板的基础上修改，不要自己新建。应填的内容一定不能为空，如果没有该字段的内容，则填“无”。",
                                color = MiuixTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                lineHeight = 24.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            MiuixText(
                                "为了增加导入的成功率，现在要求选择的是 CSV 文件，在电脑上把 Excel 转 CSV 也十分简单，只需要另存为 -> 选择 CSV 格式，保存即可。关于周数可能会变为日期的问题已经特殊处理过了，可以正常导入的。",
                                color = MiuixTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                lineHeight = 24.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            MiuixText(
                                "有任何问题请先点击下方的获取模板按钮。",
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                fontSize = 14.sp,
                                lineHeight = 22.sp
                            )
                        }
                        MiuixCard(
                            modifier = Modifier.fillMaxWidth(),
                            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            onClick = { hasReadCsvInstructions = !hasReadCsvInstructions }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                MiuixCheckbox(
                                    state = if (hasReadCsvInstructions) ToggleableState.On else ToggleableState.Off,
                                    onClick = { hasReadCsvInstructions = !hasReadCsvInstructions }
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                MiuixText("我已经仔细阅读过上面的说明", color = MiuixTheme.colorScheme.onSurface, fontSize = 15.sp)
                            }
                        }
                        MiuixButton(
                            onClick = onDownloadTemplate,
                            enabled = !isDownloadingTemplate,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = MiuixButtonDefaults.buttonColors()
                        ) {
                            if (isDownloadingTemplate) {
                                MiuixCircularProgressIndicator(size = 20.dp, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                MiuixText("正在下载模板...", fontSize = 16.sp)
                            } else {
                                MiuixText("点击此处获取模板", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        MiuixButton(
                            onClick = { csvPickerLauncher.launch("*/*") },
                            enabled = hasReadCsvInstructions,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = MiuixButtonDefaults.buttonColorsPrimary()
                        ) {
                            MiuixText("选择 CSV 文件", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            "请直接在模板的基础上修改，不要自己新建。应填的内容一定不能为空，如果没有该字段的内容，则填“无”。",
                            color = Color(0xFF9A5264),
                            fontSize = 16.sp,
                            lineHeight = 28.sp
                        )
                        Text(
                            "为了增加导入的成功率，现在要求选择的是 CSV 文件，在电脑上把 Excel 转 CSV 也十分简单，只需要另存为 -> 选择 CSV 格式，保存即可。关于周数可能会变为日期的问题已经特殊处理过了，可以正常导入的。",
                            color = Color(0xFF9A5264),
                            fontSize = 16.sp,
                            lineHeight = 28.sp
                        )
                        Text(
                            "有任何问题请先点击下方的获取模板按钮。",
                            color = Color(0xFF9A5264),
                            fontSize = 16.sp,
                            lineHeight = 28.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { hasReadCsvInstructions = !hasReadCsvInstructions },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Checkbox(
                                checked = hasReadCsvInstructions,
                                onCheckedChange = { hasReadCsvInstructions = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = com.example.simpleschedule.ui.theme.LocalAccentColor.current ?: Color(0xFF9A5264),
                                    checkmarkColor = Color.White
                                )
                            )
                            Text("我已经仔细阅读过上面的说明", color = textColor, fontSize = 16.sp)
                        }
                        Button(
                            onClick = onDownloadTemplate,
                            enabled = !isDownloadingTemplate,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9A5264),
                                contentColor = Color.White
                            )
                        ) {
                            if (isDownloadingTemplate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("正在下载模板...", fontSize = 16.sp)
                            } else {
                                Text("点击此处获取模板", fontSize = 16.sp)
                            }
                        }
                        Button(
                            onClick = {
                                csvPickerLauncher.launch("*/*")
                            },
                            enabled = hasReadCsvInstructions,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9A5264),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF9A5264).copy(alpha = 0.35f),
                                disabledContentColor = Color.White.copy(alpha = 0.75f)
                            )
                        ) {
                            Text("选择 CSV 文件", fontSize = 16.sp)
                        }
                    }
                }

                StyleDialog(
                    show = showDownloadSuccessDialog,
                    onDismissRequest = { showDownloadSuccessDialog = false },
                    title = "课表模板下载完成",
                    summary = "课表模板已成功保存至手机系统「下载」目录：",
                    materialShape = RoundedCornerShape(24.dp),
                    materialColor = if (isDark) Color(0xFF18181B) else Color.White,
                    materialOuterModifier = Modifier,
                    materialContentPadding = 24.dp,
                ) { renderTitle ->
                    if (renderTitle) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("课表模板下载完成", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textColor, textAlign = TextAlign.Center)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("课表模板已成功保存至手机系统「下载」目录：", fontSize = 14.sp, color = textColor.copy(alpha = 0.8f))
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Surface(
                        shape = if (useMiuix) miuixShape(12.dp) else RoundedCornerShape(12.dp),
                        color = if (useMiuix) MiuixTheme.colorScheme.secondaryContainer else if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Description,
                                contentDescription = null,
                                tint = if (useMiuix) MiuixTheme.colorScheme.primary else Color(0xFF9A5264),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("课表模板.csv", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (useMiuix) MiuixTheme.colorScheme.onSurface else textColor)
                                Text("存储路径: Download/课表模板.csv", fontSize = 12.sp, color = if (useMiuix) MiuixTheme.colorScheme.onSurfaceVariantSummary else textColor.copy(alpha = 0.5f))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "是否立即前往系统文件管理器查看此文件？\n您可以对其进行编辑、重命名或分享发送给同学。",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = if (useMiuix) MiuixTheme.colorScheme.onSurfaceVariantSummary else textColor.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                    ) {
                        if (useMiuix) {
                            MiuixTextButton(
                                text = "稍后再说",
                                onClick = { showDownloadSuccessDialog = false }
                            )
                            MiuixTextButton(
                                text = "前往文件管理器",
                                colors = MiuixButtonDefaults.textButtonColorsPrimary(),
                                onClick = {
                                    showDownloadSuccessDialog = false
                                    openFileManagerForFile(context, downloadedTemplateFile)
                                }
                            )
                        } else {
                            TextButton(onClick = { showDownloadSuccessDialog = false }) {
                                Text("稍后再说", color = textColor.copy(alpha = 0.6f))
                            }
                            Button(
                                onClick = {
                                    showDownloadSuccessDialog = false
                                    openFileManagerForFile(context, downloadedTemplateFile)
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF9A5264),
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("前往文件管理器", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        StyleAlertDialog(
            show = showBlockDialog,
            onDismissRequest = { showBlockDialog = false },
            title = "无法导入",
            text = "当前课表中已经有数据啦！\n为了避免数据混乱叠加在一起，请先去【新建一个空白的课表】，然后再进行教务导入哦喵！",
            confirmText = "知道啦",
            onConfirm = { showBlockDialog = false },
            materialContainerColor = if (isDark) Color(0xFF18181B) else Color.White,
            materialTitleColor = textColor,
            materialTextColor = textColor.copy(alpha = 0.8f),
        )

        // 三个按钮（覆盖 / 新建 / 取消），Miuix 路径用 WindowDialog 自定义按钮行
        StyleDialog(
            show = pendingCsvJson != null,
            onDismissRequest = { pendingCsvJson = null },
            title = "请选择导入课表的方式",
            summary = "新建再导入，点击首页“...”找到新导入的课表",
            materialShape = RoundedCornerShape(24.dp),
            materialColor = if (isDark) Color(0xFF18181B) else Color.White,
            materialOuterModifier = Modifier,
            materialContentPadding = 24.dp,
        ) { renderTitle ->
            if (renderTitle) {
                Text("请选择导入课表的方式", fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(16.dp))
                Text("新建再导入，点击首页“...”找到新导入的课表", color = textColor.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(24.dp))
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val json = pendingCsvJson ?: return@TextButton
                        pendingCsvJson = null
                        onCsvImportCurrent(json)
                    }
                ) {
                    Text("覆盖当前课表", color = textColor)
                }
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val json = pendingCsvJson ?: return@TextButton
                        pendingCsvJson = null
                        onCreateScheduleAndImport(json)
                    }
                ) {
                    Text("新建课表再导入", color = textColor)
                }
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { pendingCsvJson = null }
                ) {
                    Text("取消导入", color = Color(0xFFDC2626))
                }
            }
        }

        StyleAlertDialog(
            show = showSyncCreditsDialog,
            onDismissRequest = { showSyncCreditsDialog = false },
            title = "学分导入设置",
            text = "是否同步导入课程学分？\n导入后学分将显示在课程名称后。",
            confirmText = "同步导入",
            onConfirm = {
                showSyncCreditsDialog = false
                executeZhengfangImportJs(loadUrl, webViewRef, syncCredits = true)
            },
            dismissText = "忽略学分",
            onDismissButton = {
                showSyncCreditsDialog = false
                executeZhengfangImportJs(loadUrl, webViewRef, syncCredits = false)
            },
            materialContainerColor = if (isDark) Color(0xFF18181B) else Color.White,
            materialTitleColor = textColor,
            materialTextColor = textColor.copy(alpha = 0.8f),
        )

        StyleAlertDialog(
            show = showConfirmExamDialog,
            onDismissRequest = { showConfirmExamDialog = false },
            title = "确认导入考试",
            text = "检测到您当前课表中已经有课程。导入考试安排将作为日程叠加在现有课表上，是否确认继续导入？",
            confirmText = "确认导入",
            onConfirm = {
                showConfirmExamDialog = false
                executeZhengfangExamJs(loadUrl, webViewRef)
            },
            dismissText = "取消",
            onDismissButton = { showConfirmExamDialog = false },
            materialContainerColor = if (isDark) Color(0xFF18181B) else Color.White,
            materialTitleColor = textColor,
            materialTextColor = textColor.copy(alpha = 0.8f),
        )
    }
}


fun parseQingGuoXls(inputStream: InputStream): String? {
    try {
        val workbook = Workbook.getWorkbook(inputStream)
        val sheet = workbook.getSheet(0)
        val courses = mutableListOf<Map<String, Any>>()
        val colorList = listOf("blue", "pink", "purple", "slate", "indigo", "rose")

        for (row in 0 until sheet.rows) {
            val timeHeader = sheet.getCell(0, row).contents ?: ""
            if (timeHeader.isBlank() && row > 0) continue

            for (col in 1..7) {
                if (col >= sheet.columns) break
                val cellContent = sheet.getCell(col, row).contents ?: continue
                if (cellContent.isBlank() || cellContent.length < 5) continue

                val lines = cellContent.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                var i = 0
                while (i < lines.size) {
                    val name = lines[i]
                    var teacher = ""
                    var timeStr = ""
                    var location = "未排地点"

                    var timeIndex = -1
                    for (j in i + 1 until lines.size) {
                        if (lines[j].contains("周") && Regex("\\d").containsMatchIn(lines[j])) {
                            timeIndex = j
                            break
                        }
                    }

                    if (timeIndex != -1) {
                        timeStr = lines[timeIndex]
                        if (timeIndex > i + 1) teacher = lines[timeIndex - 1]
                        if (timeIndex + 1 < lines.size && !lines[timeIndex + 1].contains("周")) {
                            location = lines[timeIndex + 1]
                            i = timeIndex + 2
                        } else {
                            i = timeIndex + 1
                        }

                        var startNode = 1
                        var endNode = 2
                        val weeksArr = mutableListOf<Int>()

                        val weekStr = timeStr.substringBefore("(周)").substringBefore("([")
                        val parts = weekStr.split(",")
                        for (p in parts) {
                            val rangeMatch = Regex("(\\d+)-(\\d+)").find(p)
                            if (rangeMatch != null) {
                                val (s, e) = rangeMatch.destructured
                                for (w in s.toInt()..e.toInt()) weeksArr.add(w)
                            } else {
                                val singleMatch = Regex("(\\d+)").find(p)
                                if (singleMatch != null) {
                                    weeksArr.add(singleMatch.groupValues[1].toInt())
                                }
                            }
                        }

                        val sectionMatch = Regex("\\[(\\d+)-(\\d+)").find(timeStr)
                        if (sectionMatch != null) {
                            val (s, e) = sectionMatch.destructured
                            startNode = s.toInt()
                            endNode = e.toInt()
                        }

                        if (weeksArr.isNotEmpty() && name.isNotBlank()) {
                            var nameHash = 0
                            for (char in name) nameHash += char.code
                            val colorTheme = colorList[nameHash % colorList.size]

                            courses.add(mapOf(
                                "name" to name,
                                "location" to location,
                                "teacher" to teacher,
                                "dayOfWeek" to col,
                                "startNode" to startNode,
                                "endNode" to endNode,
                                "weeks" to weeksArr.toString(),
                                "colorTheme" to colorTheme
                            ))
                        }
                    } else {
                        i++
                    }
                }
            }
        }
        workbook.close()

        val sb = java.lang.StringBuilder()
        sb.append("[")
        for ((index, c) in courses.withIndex()) {
            sb.append("{")
            sb.append("\"name\":\"${c["name"].toString().replace("\"", "\\\"")}\",")
            sb.append("\"location\":\"${c["location"].toString().replace("\"", "\\\"")}\",")
            sb.append("\"teacher\":\"${c["teacher"].toString().replace("\"", "\\\"")}\",")
            sb.append("\"dayOfWeek\":${c["dayOfWeek"]},")
            sb.append("\"startNode\":${c["startNode"]},")
            sb.append("\"endNode\":${c["endNode"]},")
            sb.append("\"weeks\":\"${c["weeks"]}\",")
            sb.append("\"colorTheme\":\"${c["colorTheme"]}\"")
            sb.append("}")
            if (index < courses.size - 1) sb.append(",")
        }
        sb.append("]")
        return sb.toString()
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

@Composable
fun TimetableListScreen(viewModel: ScheduleViewModel, timetables: List<TimetableGroup>, currentLinkedId: String, isDark: Boolean, onBack: () -> Unit, onSelect: (String) -> Unit, onEdit: (String?) -> Unit, onDelete: (String) -> Unit) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color.White

    val predictiveBackEnabled by viewModel.predictiveBackEnabled.collectAsState()
    val backModifier = AppBackHandler(predictiveBackEnabled) { onBack() }
    val useMiuix = LocalUseMiuix.current

    var timetableIdToDelete by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(backModifier)
            .then(if (useMiuix) Modifier.background(MiuixTheme.colorScheme.surface) else Modifier)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (useMiuix) {
                MiuixTopAppBar(
                    title = "时间表",
                    navigationIcon = {
                        MiuixIconButton(onClick = onBack) {
                            MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = textColor, modifier = Modifier.clickable { onBack() }.padding(8.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("时间表", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                }
            }
            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                item {
                    if (useMiuix) {
                        MiuixSmallTitle(text = "当前课表关联的时间表")
                        timetables.find { it.id == currentLinkedId }?.let {
                            MiuixCard(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    MiuixText(it.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                                    MiuixIcon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = MiuixTheme.colorScheme.primary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        MiuixSmallTitle(text = "点击应用，操作菜单可编辑")
                    } else {
                        Text("当前课表关联的时间表", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp))
                        timetables.find { it.id == currentLinkedId }?.let {
                            Box(modifier = Modifier.fillMaxWidth().background(surfaceColor, RoundedCornerShape(12.dp)).border(0.5.dp, borderColor, RoundedCornerShape(12.dp)).padding(20.dp)) {
                                Text(it.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = textColor, modifier = Modifier.align(Alignment.CenterEnd))
                            }
                        }
                        Spacer(modifier = Modifier.height(32.dp))
                        Text("点击应用，操作菜单可编辑", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp))
                    }
                }
                items(timetables) { tGroup ->
                    var showMenu by remember { mutableStateOf(false) }
                    val menuEntries = buildList {
                        add(PopupMenuEntry("✏️ 编辑内容", onClick = { showMenu = false; onEdit(tGroup.id) }))
                        val isBuiltIn = tGroup.id == "tt_cjlu" || tGroup.id == "tt_zjhu_summer" || tGroup.id == "tt_zjhu_winter"
                        if (!isBuiltIn) {
                            add(
                                PopupMenuEntry(
                                    text = "🗑️ 删除时间表",
                                    textColor = Color(0xFFDC2626),
                                    dividerBefore = true,
                                    onClick = { showMenu = false; timetableIdToDelete = tGroup.id }
                                )
                            )
                        }
                    }
                    if (useMiuix) {
                        MiuixCard(
                            modifier = Modifier.fillMaxWidth().animateContentSize().padding(bottom = 12.dp),
                            insideMargin = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            onClick = { onSelect(tGroup.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiuixText(tGroup.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                                Box {
                                    MiuixIconButton(onClick = { showMenu = true }) {
                                        MiuixIcon(Icons.Rounded.MoreVert, contentDescription = "More", tint = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                                    }
                                    StyleDropdownMenu(
                                        expanded = showMenu,
                                        onDismissRequest = { showMenu = false },
                                        menuModifier = Modifier.materialMenuBackground(isDark, borderColor),
                                        materialTextColor = textColor,
                                        materialDividerColor = borderColor,
                                        entries = menuEntries,
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().animateContentSize().padding(bottom = 12.dp).background(surfaceColor, RoundedCornerShape(12.dp)).border(0.5.dp, borderColor, RoundedCornerShape(12.dp)).clickable { onSelect(tGroup.id) }.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tGroup.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                            Box {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = textColor.copy(alpha = 0.5f), modifier = Modifier.clickable { showMenu = true })
                                StyleDropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    menuModifier = Modifier.materialMenuBackground(isDark, borderColor),
                                    materialTextColor = textColor,
                                    materialDividerColor = borderColor,
                                    entries = menuEntries,
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(100.dp).navigationBarsPadding()) }
            }
        }

        StyleAlertDialog(
            show = timetableIdToDelete != null,
            onDismissRequest = { timetableIdToDelete = null },
            title = "确认删除",
            text = "确定要删除时间表「${timetables.find { it.id == timetableIdToDelete }?.name ?: ""}」吗？删除后将无法恢复，且可能影响与之关联的课表喵。",
            confirmText = "确认删除",
            confirmColor = Color(0xFFDC2626),
            onConfirm = {
                val tid = timetableIdToDelete ?: return@StyleAlertDialog
                timetableIdToDelete = null
                onDelete(tid)
            },
            dismissText = "取消",
            onDismissButton = { timetableIdToDelete = null },
            materialTitleColor = textColor,
            materialTextColor = textColor,
        )

        if (useMiuix) {
            MiuixFloatingActionButton(
                onClick = { onEdit(null) },
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(24.dp),
            ) {
                MiuixIcon(Icons.Rounded.Add, contentDescription = "Add Timetable", tint = MiuixTheme.colorScheme.onPrimary)
            }
        } else {
            val accent = com.example.simpleschedule.ui.theme.LocalAccentColor.current
            FloatingActionButton(
                onClick = { onEdit(null) },
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(24.dp),
                containerColor = accent ?: textColor,
                contentColor = if (accent != null) (if (isDark) Color.Black else Color.White) else (if (isDark) BgDark else BgLight),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, "Add Timetable")
            }
        }
    }
}

@Composable
fun TimetableEditScreen(timetableId: String?, timetables: List<TimetableGroup>, viewModel: ScheduleViewModel, isDark: Boolean, onBack: () -> Unit, onSave: (String?, String, List<TimeNode>) -> Unit) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color.White
    val context = LocalContext.current

    val predictiveBackEnabled by viewModel.predictiveBackEnabled.collectAsState()
    val backModifier = AppBackHandler(predictiveBackEnabled) { onBack() }
    val useMiuix = LocalUseMiuix.current

    var name by remember { mutableStateOf("") }
    var isSameDuration by remember { mutableStateOf(true) }
    var classDuration by remember { mutableStateOf("45") }
    var nodes by remember { mutableStateOf<List<TimeNode>>(emptyList()) }
    var showDeleteNodeDialog by remember { mutableStateOf(false) }
    var selectedNodeIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(timetableId) {
        if (timetableId != null) {
            name = timetables.find { it.id == timetableId }?.name ?: ""
            nodes = viewModel.getTimeNodesForEdit(timetableId)
        } else {
            name = "新时间表"
            var currentStart = "08:00"
            nodes = (1..12).map { i ->
                val end = addMinutes(currentStart, 45)
                val node = TimeNode(timetableId = "temp", nodeIndex = i, startTime = currentStart, endTime = end)
                currentStart = addMinutes(end, 10)
                node
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(backModifier)
            .then(if (useMiuix) Modifier.background(MiuixTheme.colorScheme.surface) else Modifier)
    ) {
        if (useMiuix) {
            MiuixTopAppBar(
                title = if (timetableId == null) "新建时间表" else "编辑时间表",
                navigationIcon = {
                    MiuixIconButton(onClick = onBack) {
                        MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    MiuixIconButton(
                        onClick = {
                            if (nodes.size > 1) {
                                selectedNodeIds = emptySet()
                                showDeleteNodeDialog = true
                            }
                        },
                        enabled = nodes.size > 1
                    ) {
                        MiuixIcon(
                            Icons.Rounded.Delete,
                            contentDescription = "删除时间节点",
                            tint = if (nodes.size > 1) Color(0xFFDC2626) else MiuixTheme.colorScheme.disabledOnSurface
                        )
                    }
                    MiuixTextButton(
                        text = "保存",
                        onClick = { onSave(timetableId, name, nodes) },
                        colors = MiuixButtonDefaults.textButtonColorsPrimary(),
                        minHeight = 34.dp,
                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = textColor, modifier = Modifier.clickable { onBack() }.padding(8.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (timetableId == null) "新建时间表" else "编辑时间表", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = {
                        if (nodes.size > 1) {
                            selectedNodeIds = emptySet()
                            showDeleteNodeDialog = true
                        }
                    },
                    enabled = nodes.size > 1
                ) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = "删除时间节点",
                        tint = if (nodes.size > 1) Color(0xFFDC2626) else textColor.copy(alpha = 0.25f)
                    )
                }
                Text("保存", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.clickable { onSave(timetableId, name, nodes) }.padding(8.dp))
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            item {
                if (useMiuix) {
                    MiuixTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "时间表名称",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    )
                    MiuixCard(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
                        MiuixSwitchPreference(
                            title = "每节课时长相同",
                            checked = isSameDuration,
                            onCheckedChange = { isSameDuration = it }
                        )
                        if (isSameDuration) {
                            MiuixHorizontalDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiuixText("一节课时长 (分钟)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                                MiuixTextField(
                                    value = classDuration,
                                    onValueChange = { classDuration = it },
                                    modifier = Modifier.width(88.dp),
                                    insideMargin = DpSize(12.dp, 8.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    textStyle = MiuixTheme.textStyles.main.copy(textAlign = TextAlign.Center)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    MiuixSmallTitle(text = "具体时间节点")
                } else {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("时间表名称", color = textColor.copy(alpha = 0.6f)) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = textColor,
                            unfocusedBorderColor = textColor.copy(alpha = 0.5f),
                            cursorColor = textColor
                        )
                    )
                    Row(modifier = Modifier.fillMaxWidth().background(surfaceColor, RoundedCornerShape(12.dp)).border(0.5.dp, borderColor, RoundedCornerShape(12.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("每节课时长相同", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                        val accent = com.example.simpleschedule.ui.theme.LocalAccentColor.current ?: textColor
                        Switch(checked = isSameDuration, onCheckedChange = { isSameDuration = it }, colors = SwitchDefaults.colors(checkedThumbColor = if (isDark) BgDark else BgLight, checkedTrackColor = accent))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (isSameDuration) {
                        Row(modifier = Modifier.fillMaxWidth().animateContentSize().background(surfaceColor, RoundedCornerShape(12.dp)).border(0.5.dp, borderColor, RoundedCornerShape(12.dp)).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("一节课时长 (分钟)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                            OutlinedTextField(
                                value = classDuration,
                                onValueChange = { classDuration = it },
                                modifier = Modifier.width(80.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = textColor,
                                    unfocusedBorderColor = textColor.copy(alpha = 0.5f),
                                    cursorColor = textColor
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("具体时间节点", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp))
                }
            }
            itemsIndexed(nodes) { index, node ->
                val pickStart = {
                    showTimePicker(context, node.startTime) { newStart ->
                        val dur = classDuration.toIntOrNull() ?: 45
                        val newEnd = if (isSameDuration) addMinutes(newStart, dur) else node.endTime
                        val newList = nodes.toMutableList()
                        newList[index] = node.copy(startTime = newStart, endTime = newEnd)
                        nodes = newList
                    }
                }
                val pickEnd = {
                    showTimePicker(context, node.endTime) { newEnd ->
                        val newList = nodes.toMutableList()
                        newList[index] = node.copy(endTime = newEnd)
                        nodes = newList
                    }
                }
                if (useMiuix) {
                    MiuixCard(
                        modifier = Modifier.fillMaxWidth().animateContentSize().padding(bottom = 12.dp),
                        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            MiuixText("第 ${node.nodeIndex} 节", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface, modifier = Modifier.width(64.dp))
                            Spacer(modifier = Modifier.weight(1f))
                            MiuixText(node.startTime, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.primary, modifier = Modifier.clickable(onClick = pickStart).padding(8.dp))
                            MiuixText(" - ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                            MiuixText(node.endTime, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.primary, modifier = Modifier.clickable(onClick = pickEnd).padding(8.dp))
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth().animateContentSize().padding(bottom = 12.dp).background(surfaceColor, RoundedCornerShape(12.dp)).border(0.5.dp, borderColor, RoundedCornerShape(12.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("第 ${node.nodeIndex} 节", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.width(60.dp))
                        Spacer(modifier = Modifier.weight(1f))
                        Text(node.startTime, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.clickable(onClick = pickStart).padding(8.dp))
                        Text(" - ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f))
                        Text(node.endTime, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.clickable(onClick = pickEnd).padding(8.dp))
                    }
                }
            }
            item {
                val addNode = {
                    val lastEnd = nodes.lastOrNull()?.endTime ?: "08:00"
                    val dur = classDuration.toIntOrNull() ?: 45
                    val newStart = addMinutes(lastEnd, 10)
                    val newEnd = addMinutes(newStart, dur)
                    nodes = nodes + TimeNode(timetableId = "temp", nodeIndex = nodes.size + 1, startTime = newStart, endTime = newEnd)
                }
                if (useMiuix) {
                    MiuixButton(
                        onClick = addNode,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp).navigationBarsPadding()
                    ) {
                        MiuixText("➕ 增加一节课", fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = addNode,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp).navigationBarsPadding(),
                        shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(0.5.dp, borderColor)
                    ) {
                        Text("➕ 增加一节课", color = textColor)
                    }
                }
            }
        }
    }

    StyleDialog(
        show = showDeleteNodeDialog,
        onDismissRequest = { showDeleteNodeDialog = false },
        title = "删除时间节点",
        summary = "可批量选择要删除的节次，删除后后面的节次会自动前移。",
        materialShape = RoundedCornerShape(24.dp),
        materialColor = if (isDark) Color(0xFF18181B) else Color.White,
        materialOuterModifier = Modifier.padding(16.dp),
        materialContentPadding = 24.dp,
    ) { renderTitle ->
        if (renderTitle) {
            Text("删除时间节点", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textColor)
            Spacer(modifier = Modifier.height(12.dp))
            Text("可批量选择要删除的节次，删除后后面的节次会自动前移。", color = textColor.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(8.dp))
        }
        val selectableNodeIds = nodes.drop(1).map { it.id }.toSet()
        val allSelected = selectableNodeIds.isNotEmpty() && selectedNodeIds.containsAll(selectableNodeIds)
        Column(
            modifier = Modifier
                .heightIn(max = 260.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedNodeIds = if (allSelected) emptySet() else selectableNodeIds
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (useMiuix) {
                    MiuixCheckbox(
                        state = if (allSelected) ToggleableState.On else ToggleableState.Off,
                        onClick = { selectedNodeIds = if (allSelected) emptySet() else selectableNodeIds }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    MiuixText("全选（保留第 1 节）", color = MiuixTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                } else {
                    Checkbox(
                        checked = allSelected,
                        onCheckedChange = {
                            selectedNodeIds = if (it) selectableNodeIds else emptySet()
                        }
                    )
                    Text("全选（保留第 1 节）", color = textColor, fontWeight = FontWeight.Bold)
                }
            }
            nodes.forEach { node ->
                val isFirstNode = node.id == nodes.firstOrNull()?.id
                val isSelected = selectedNodeIds.contains(node.id)
                val toggleNode = {
                    if (!isFirstNode) {
                        selectedNodeIds = if (isSelected) selectedNodeIds - node.id else selectedNodeIds + node.id
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isFirstNode) { toggleNode() }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (useMiuix) {
                        MiuixCheckbox(
                            state = if (isSelected) ToggleableState.On else ToggleableState.Off,
                            enabled = !isFirstNode,
                            onClick = toggleNode
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            MiuixText("第 ${node.nodeIndex} 节", color = if (isFirstNode) MiuixTheme.colorScheme.disabledOnSurface else MiuixTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            MiuixText("${node.startTime} - ${node.endTime}", color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        }
                    } else {
                        Checkbox(
                            checked = isSelected,
                            enabled = !isFirstNode,
                            onCheckedChange = { checked ->
                                selectedNodeIds = if (checked) selectedNodeIds + node.id else selectedNodeIds - node.id
                            }
                        )
                        Column {
                            Text("第 ${node.nodeIndex} 节", color = if (isFirstNode) textColor.copy(alpha = 0.45f) else textColor, fontWeight = FontWeight.Bold)
                            Text("${node.startTime} - ${node.endTime}", color = textColor.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        val canDelete = selectedNodeIds.isNotEmpty() && selectedNodeIds.size < nodes.size
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
        ) {
            if (useMiuix) {
                MiuixTextButton(
                    text = "取消",
                    onClick = {
                        selectedNodeIds = emptySet()
                        showDeleteNodeDialog = false
                    }
                )
                MiuixTextButton(
                    text = "删除所选",
                    enabled = canDelete,
                    colors = MiuixButtonDefaults.textButtonColors(textColor = Color(0xFFDC2626)),
                    onClick = {
                        nodes = nodes
                            .filterNot { selectedNodeIds.contains(it.id) }
                            .mapIndexed { index, remaining -> remaining.copy(nodeIndex = index + 1) }
                        selectedNodeIds = emptySet()
                        showDeleteNodeDialog = false
                    }
                )
            } else {
                TextButton(onClick = {
                    selectedNodeIds = emptySet()
                    showDeleteNodeDialog = false
                }) {
                    Text("取消", color = textColor.copy(alpha = 0.6f))
                }
                TextButton(
                    enabled = canDelete,
                    onClick = {
                        nodes = nodes
                            .filterNot { selectedNodeIds.contains(it.id) }
                            .mapIndexed { index, remaining -> remaining.copy(nodeIndex = index + 1) }
                        selectedNodeIds = emptySet()
                        showDeleteNodeDialog = false
                    }
                ) {
                    Text("删除所选", color = if (canDelete) Color(0xFFDC2626) else textColor.copy(alpha = 0.35f))
                }
            }
        }
    }
}

@Composable
fun CourseManagementScreen(viewModel: ScheduleViewModel, courses: List<Course>, isDark: Boolean, materialYou: Boolean, onBack: () -> Unit, onEditCourse: (Course) -> Unit, onDeleteCourse: (String) -> Unit) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight

    val predictiveBackEnabled by viewModel.predictiveBackEnabled.collectAsState()
    val courseColorPool by viewModel.courseColorPool.collectAsState()
    val backModifier = AppBackHandler(predictiveBackEnabled) { onBack() }
    val useMiuix = LocalUseMiuix.current

    var courseIdToDelete by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(backModifier)
            .then(if (useMiuix) Modifier.background(MiuixTheme.colorScheme.surface) else Modifier)
    ) {
        if (useMiuix) {
            MiuixTopAppBar(
                title = "课程管理",
                navigationIcon = {
                    MiuixIconButton(onClick = onBack) {
                        MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    MiuixText(
                        text = "长按删除",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = textColor, modifier = Modifier.clickable { onBack() }.padding(8.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("课程管理", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                Spacer(modifier = Modifier.weight(1f))
                Text("长按删除", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f))
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 48.dp),
            modifier = Modifier.navigationBarsPadding(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(courses) { course ->
                val palette = getCoursePalette(course.colorTheme, isDark, materialYou, course.name, courseColorPool)
                val cardShape = if (useMiuix) miuixShape(16.dp) else RoundedCornerShape(8.dp)
                Box(
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.5f).animateContentSize().clip(cardShape).background(palette.bg).border(if (useMiuix) 0.dp else 0.5.dp, if (useMiuix) Color.Transparent else palette.border, cardShape).pointerInput(Unit) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { courseIdToDelete = course.id },
                            onDrag = { _, _ -> }, onDragEnd = {}, onDragCancel = {}
                        )
                    }.clickable { onEditCourse(course) }.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (useMiuix) {
                        MiuixText(text = course.name + if (!course.credits.isNullOrBlank()) "（${course.credits}）" else "", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.text, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
                    } else {
                        Text(text = course.name + if (!course.credits.isNullOrBlank()) "（${course.credits}）" else "", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.text, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }

    StyleAlertDialog(
        show = courseIdToDelete != null,
        onDismissRequest = { courseIdToDelete = null },
        title = "确认删除",
        text = "确定要删除课程「${courses.find { it.id == courseIdToDelete }?.name ?: ""}」吗？删除后将无法恢复喵。",
        confirmText = "确认删除",
        confirmColor = Color(0xFFDC2626),
        onConfirm = {
            val cid = courseIdToDelete ?: return@StyleAlertDialog
            courseIdToDelete = null
            onDeleteCourse(cid)
        },
        dismissText = "取消",
        onDismissButton = { courseIdToDelete = null },
        materialTitleColor = textColor,
        materialTextColor = textColor,
    )
}

@Composable
fun ChangeWeekDialog(isDark: Boolean, title: String, currentValue: Int, maxValue: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val bgColor = if (isDark) Color(0xFF18181B) else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    var value by remember { mutableFloatStateOf(currentValue.toFloat()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(8.dp), color = bgColor, modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(24.dp))
                Text("${value.roundToInt()}", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                Spacer(modifier = Modifier.height(16.dp))
                Slider(value = value, onValueChange = { value = it }, valueRange = 1f..maxValue.toFloat(), steps = (maxValue - 2).coerceAtLeast(0), colors = SliderDefaults.colors(thumbColor = textColor, activeTrackColor = textColor, inactiveTrackColor = textColor.copy(alpha = 0.2f)))
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消", color = textColor.copy(alpha = 0.5f)) }
                    Button(onClick = { onConfirm(value.roundToInt()) }, colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = bgColor), shape = RoundedCornerShape(4.dp)) {
                        Text("确定")
                    }
                }
            }
        }
    }
}

@Composable
fun CourseDetailDialog(
    displayCourse: DisplayCourse,
    clickedWeek: Int,
    isDark: Boolean,
    materialYou: Boolean,
    viewModel: ScheduleViewModel,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val bgColor = if (isDark) Color(0xFF18181B) else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    val borderColor = if (isDark) BorderDark else BorderLight
    val course = displayCourse.course
    val courseColorPool by viewModel.courseColorPool.collectAsState()
    val palette = getCoursePalette(course.colorTheme, isDark, materialYou, course.name, courseColorPool)
    val weeksList = course.weeks.removeSurrounding("[", "]").split(",").mapNotNull { it.trim().toIntOrNull() }

    val statistic by viewModel.getCourseStatistic(course.name).collectAsState(initial = null)
    val absenceCount = statistic?.absenceCount ?: 0
    val calledCount = statistic?.calledCount ?: 0

    StyleDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = course.name,
        materialShape = RoundedCornerShape(16.dp),
        materialColor = bgColor,
        materialOuterModifier = Modifier.fillMaxWidth().padding(16.dp).border(0.5.dp, borderColor, RoundedCornerShape(16.dp)),
        materialContentPadding = 24.dp,
    ) { renderTitle ->
            var showLocationAlert by remember { mutableStateOf(false) }
            var showTeacherAlert by remember { mutableStateOf(false) }
            var showDeleteConfirm by remember { mutableStateOf(false) }

            if (renderTitle) {
                // Header with Color bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(12.dp).background(palette.accent))
                    Spacer(modifier = Modifier.width(8.dp))

                    val isOddOnly = weeksList.isNotEmpty() && weeksList.all { it % 2 != 0 } && weeksList.size > 1
                    val isEvenOnly = weeksList.isNotEmpty() && weeksList.all { it % 2 == 0 } && weeksList.size > 1
                    val modeText = if (isOddOnly) " (单周)" else if (isEvenOnly) " (双周)" else ""

                    Text(
                        text = if (clickedWeek > 0) "第 $clickedWeek 周$modeText" else "从第 ${weeksList.firstOrNull() ?: 1} 周开始$modeText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor.copy(alpha = 0.6f),
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(course.name, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textColor, lineHeight = 28.sp)
                Spacer(modifier = Modifier.height(20.dp))
            } else {
                Text(
                    text = if (clickedWeek > 0) "第 $clickedWeek 周" else "从第 ${weeksList.firstOrNull() ?: 1} 周开始",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

                // Location and Teacher Info Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { showLocationAlert = true },
                        modifier = Modifier.weight(1f).height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5), contentColor = textColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = "Loc", tint = textColor.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("上课地点", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { showTeacherAlert = true },
                        modifier = Modifier.weight(1f).height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5), contentColor = textColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Person, contentDescription = "Teacher", tint = textColor.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("授课教师", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                StyleAlertDialog(
                    show = showLocationAlert,
                    onDismissRequest = { showLocationAlert = false },
                    title = "上课地点",
                    text = course.location.ifBlank { "未排地点" },
                    confirmText = "确定",
                    onConfirm = { showLocationAlert = false },
                    materialTitleColor = textColor,
                    materialTextColor = textColor,
                )

                StyleAlertDialog(
                    show = showTeacherAlert,
                    onDismissRequest = { showTeacherAlert = false },
                    title = "授课教师",
                    text = course.teacher.ifBlank { "无" },
                    confirmText = "确定",
                    onConfirm = { showTeacherAlert = false },
                    materialTitleColor = textColor,
                    materialTextColor = textColor,
                )

                if (!course.credits.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().border(0.5.dp, borderColor).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = "Credits", tint = textColor.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("学分: ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), letterSpacing = 1.sp)
                        Text(course.credits, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textColor)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(borderColor))
                Spacer(modifier = Modifier.height(16.dp))

                // Stats / Counters Section
                Text("课堂表现统计 (科目内共享)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Absence Increment Button
                    Button(
                        onClick = { viewModel.incrementAbsenceCount(course.name) },
                        modifier = Modifier.weight(1f).height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5), contentColor = textColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("旷课: ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("$absenceCount 次", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626))
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.Add, contentDescription = "+1", modifier = Modifier.size(14.dp), tint = textColor.copy(alpha = 0.6f))
                        }
                    }
                    // Called Increment Button
                    Button(
                        onClick = { viewModel.incrementCalledCount(course.name) },
                        modifier = Modifier.weight(1f).height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5), contentColor = textColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("被点名: ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("$calledCount 次", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB))
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.Add, contentDescription = "+1", modifier = Modifier.size(14.dp), tint = textColor.copy(alpha = 0.6f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom actions (EDIT / REMOVE)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onEdit,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = bgColor)
                    ) {
                        Text("编辑", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                        border = BorderStroke(0.5.dp, borderColor)
                    ) {
                        Text("删除", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }

                StyleAlertDialog(
                    show = showDeleteConfirm,
                    onDismissRequest = { showDeleteConfirm = false },
                    title = "确认删除",
                    text = "确定要删除这门课程吗？删除后将无法恢复喵。",
                    confirmText = "确认删除",
                    confirmColor = Color(0xFFDC2626),
                    onConfirm = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    dismissText = "取消",
                    onDismissButton = { showDeleteConfirm = false },
                    materialTitleColor = textColor,
                    materialTextColor = textColor,
                )
    }
}


@Composable
fun CreateScheduleDialog(isDark: Boolean, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val bgColor = if (isDark) Color(0xFF18181B) else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    var name by remember { mutableStateOf("") }

    StyleDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = "新建课表",
        materialShape = RoundedCornerShape(8.dp),
        materialColor = bgColor,
        materialOuterModifier = Modifier.padding(16.dp),
        materialContentPadding = 24.dp,
    ) { renderTitle ->
            if (renderTitle) {
                Text("新建课表", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(16.dp))
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("例如：大二上学期", color = textColor.copy(alpha = 0.6f)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    focusedBorderColor = textColor,
                    unfocusedBorderColor = textColor.copy(alpha = 0.5f),
                    cursorColor = textColor
                )
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("取消", color = textColor.copy(alpha = 0.5f)) }
                Button(onClick = { if(name.isNotBlank()) onConfirm(name) }, colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = bgColor), shape = RoundedCornerShape(4.dp)) {
                    Text("创建")
                }
            }
    }
}

@Composable
fun CourseEditDialog(
    isDark: Boolean,
    initialCourse: Course?,
    viewModel: ScheduleViewModel,
    onDismiss: () -> Unit,
    onConfirm: (String?, String, String, String, Int, Int, Int, String, String, String?, Int, Int) -> Unit
) {
    val bgColor = if (isDark) Color(0xFF18181B) else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    val borderColor = if (isDark) BorderDark else BorderLight

    var name by remember { mutableStateOf(initialCourse?.name ?: "") }
    var loc by remember { mutableStateOf(initialCourse?.location ?: "") }
    var teacher by remember { mutableStateOf(initialCourse?.teacher ?: "") }
    var credits by remember { mutableStateOf(initialCourse?.credits ?: "") }
    var dayOfWeek by remember { mutableStateOf(initialCourse?.dayOfWeek ?: 1) }
    var startNode by remember { mutableStateOf(initialCourse?.startNode ?: 1) }
    var endNode by remember { mutableStateOf(initialCourse?.endNode ?: 2) }
    val colorTheme by remember { mutableStateOf(initialCourse?.colorTheme ?: listOf("blue", "pink", "purple", "slate", "indigo", "rose").random()) }

    var absenceCount by remember { mutableIntStateOf(0) }
    var calledCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(name) {
        if (name.isNotBlank()) {
            val stats = viewModel.getCourseStatisticDirect(name)
            absenceCount = stats?.absenceCount ?: 0
            calledCount = stats?.calledCount ?: 0
        } else {
            absenceCount = 0
            calledCount = 0
        }
    }

    val initialParsedWeeks = remember(initialCourse) {
        initialCourse?.weeks?.removeSurrounding("[", "]")?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.sorted() ?: (1..16).toList()
    }

    var useShortcutMode by remember {
        mutableStateOf(
            initialCourse == null || run {
                val min = initialParsedWeeks.firstOrNull() ?: 1
                val max = initialParsedWeeks.lastOrNull() ?: 16
                val isAll = (min..max).toList() == initialParsedWeeks
                val isOdd = (min..max).filter { it % 2 != 0 } == initialParsedWeeks
                val isEven = (min..max).filter { it % 2 == 0 } == initialParsedWeeks
                isAll || isOdd || isEven
            }
        )
    }

    var startWeekStr by remember { mutableStateOf((initialParsedWeeks.firstOrNull() ?: 1).toString()) }
    var endWeekStr by remember { mutableStateOf((initialParsedWeeks.lastOrNull() ?: 16).toString()) }
    var weekType by remember {
        mutableStateOf(
            run {
                val min = initialParsedWeeks.firstOrNull() ?: 1
                val max = initialParsedWeeks.lastOrNull() ?: 16
                val isOdd = (min..max).filter { it % 2 != 0 } == initialParsedWeeks
                val isEven = (min..max).filter { it % 2 == 0 } == initialParsedWeeks
                if (isOdd) 1 else if (isEven) 2 else 0
            }
        )
    }
    var customWeeksStr by remember { mutableStateOf(initialParsedWeeks.joinToString(", ")) }

    val activeWeeksList = remember(useShortcutMode, startWeekStr, endWeekStr, weekType, customWeeksStr) {
        if (useShortcutMode) {
            val startW = startWeekStr.toIntOrNull() ?: 1
            val endW = endWeekStr.toIntOrNull() ?: 16
            val range = startW..endW
            when (weekType) {
                1 -> range.filter { it % 2 != 0 }
                2 -> range.filter { it % 2 == 0 }
                else -> range.toList()
            }
        } else {
            customWeeksStr.split(Regex("[,，\\s]+"))
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 1..50 }
                .distinct()
                .sorted()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(12.dp), color = bgColor, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(if (initialCourse == null) "添加课程" else "编辑课程", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(16.dp))
                
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it }, label = { Text("课程名称", color = textColor.copy(alpha = 0.6f)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = textColor, unfocusedBorderColor = textColor.copy(alpha = 0.5f), cursorColor = textColor)
                    )
                    OutlinedTextField(
                        value = loc, onValueChange = { loc = it }, label = { Text("上课地点", color = textColor.copy(alpha = 0.6f)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = textColor, unfocusedBorderColor = textColor.copy(alpha = 0.5f), cursorColor = textColor)
                    )
                    OutlinedTextField(
                        value = teacher, onValueChange = { teacher = it }, label = { Text("授课教师", color = textColor.copy(alpha = 0.6f)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = textColor, unfocusedBorderColor = textColor.copy(alpha = 0.5f), cursorColor = textColor)
                    )
                    OutlinedTextField(
                        value = credits, onValueChange = { credits = it }, label = { Text("学分 (选择性输入)", color = textColor.copy(alpha = 0.6f)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = textColor, unfocusedBorderColor = textColor.copy(alpha = 0.5f), cursorColor = textColor)
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("课堂表现统计 (科目内共享)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.6f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("旷课次数", fontSize = 11.sp, color = textColor.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().border(0.5.dp, borderColor, RoundedCornerShape(8.dp)).padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { if (absenceCount > 0) absenceCount-- },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = textColor, modifier = Modifier.size(16.dp))
                                }
                                Text("$absenceCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textColor)
                                IconButton(
                                    onClick = { absenceCount++ },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = textColor, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("被点名次数", fontSize = 11.sp, color = textColor.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().border(0.5.dp, borderColor, RoundedCornerShape(8.dp)).padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { if (calledCount > 0) calledCount-- },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = textColor, modifier = Modifier.size(16.dp))
                                }
                                Text("$calledCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textColor)
                                IconButton(
                                    onClick = { calledCount++ },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = textColor, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // Day of Week
                    Column {
                        Text("星期", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val days = listOf("一", "二", "三", "四", "五", "六", "日")
                            days.forEachIndexed { index, dName ->
                                val isSelected = dayOfWeek == (index + 1)
                                val activeThemeColor = if (isDark) Color(0xFF90CDF4) else Color(0xFF3182CE)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { dayOfWeek = index + 1 },
                                    color = if (isSelected) activeThemeColor else (if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5)),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dName,
                                            color = if (isSelected) Color.White else textColor.copy(alpha = 0.8f),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Start/End Node
                    Column {
                        Text("节次", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            var startExpanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { startExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
                                ) {
                                    Text("起始: 第 $startNode 节")
                                }
                                StyleDropdownMenu(
                                    expanded = startExpanded,
                                    onDismissRequest = { startExpanded = false },
                                    materialTextColor = textColor,
                                    entries = (1..17).map { n ->
                                        PopupMenuEntry(
                                            text = "第 $n 节",
                                            selected = n == startNode,
                                            onClick = {
                                                startNode = n
                                                if (endNode < startNode) endNode = startNode
                                                startExpanded = false
                                            }
                                        )
                                    },
                                )
                            }

                            var endExpanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { endExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
                                ) {
                                    Text("结束: 第 $endNode 节")
                                }
                                StyleDropdownMenu(
                                    expanded = endExpanded,
                                    onDismissRequest = { endExpanded = false },
                                    materialTextColor = textColor,
                                    entries = (1..17).map { n ->
                                        PopupMenuEntry(
                                            text = "第 $n 节",
                                            selected = n == endNode,
                                            onClick = {
                                                if (n >= startNode) {
                                                    endNode = n
                                                }
                                                endExpanded = false
                                            }
                                        )
                                    },
                                )
                            }
                        }
                    }

                    // Weeks selection
                    Column {
                        Text("上课周数", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val activeTabColor = if (isDark) Color(0xFF90CDF4) else Color(0xFF3182CE)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { useShortcutMode = true },
                                color = if (useShortcutMode) activeTabColor.copy(alpha = 0.15f) else Color.Transparent,
                                border = BorderStroke(1.dp, if (useShortcutMode) activeTabColor else textColor.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    Text("快捷输入 (始末周)", color = if (useShortcutMode) activeTabColor else textColor.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { useShortcutMode = false },
                                color = if (!useShortcutMode) activeTabColor.copy(alpha = 0.15f) else Color.Transparent,
                                border = BorderStroke(1.dp, if (!useShortcutMode) activeTabColor else textColor.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    Text("自定义输入 (列出周数)", color = if (!useShortcutMode) activeTabColor else textColor.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (useShortcutMode) {
                            val activeTabColor = if (isDark) Color(0xFF90CDF4) else Color(0xFF3182CE)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = startWeekStr,
                                        onValueChange = { startWeekStr = it },
                                        label = { Text("起始周", fontSize = 11.sp, color = textColor.copy(alpha = 0.6f)) },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = textColor, unfocusedBorderColor = textColor.copy(alpha = 0.5f), cursorColor = textColor)
                                    )
                                    OutlinedTextField(
                                        value = endWeekStr,
                                        onValueChange = { endWeekStr = it },
                                        label = { Text("结束周", fontSize = 11.sp, color = textColor.copy(alpha = 0.6f)) },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = textColor, unfocusedBorderColor = textColor.copy(alpha = 0.5f), cursorColor = textColor)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val types = listOf("每周", "单周", "双周")
                                    types.forEachIndexed { index, tName ->
                                        val isTypeSelected = weekType == index
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { weekType = index },
                                            color = if (isTypeSelected) activeTabColor else (if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5)),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = tName,
                                                    color = if (isTypeSelected) Color.White else textColor.copy(alpha = 0.8f),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = customWeeksStr,
                                onValueChange = { customWeeksStr = it },
                                label = { Text("上课周数 (如 1, 2, 3, 5)", color = textColor.copy(alpha = 0.6f)) },
                                placeholder = { Text("例如: 1, 2, 3, 5", color = textColor.copy(alpha = 0.4f)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = textColor, unfocusedBorderColor = textColor.copy(alpha = 0.5f), cursorColor = textColor)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "已选周数预览: ${if (activeWeeksList.isEmpty()) "无" else activeWeeksList.joinToString(", ") { "${it}周" }}",
                            fontSize = 11.sp,
                            color = textColor.copy(alpha = 0.6f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消", color = textColor.copy(alpha = 0.5f)) }
                    val finalWeeksStr = remember(activeWeeksList) {
                        activeWeeksList.joinToString(prefix = "[", postfix = "]") { it.toString() }
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onConfirm(
                                    initialCourse?.id,
                                    name,
                                    loc,
                                    teacher,
                                    dayOfWeek,
                                    startNode,
                                    endNode,
                                    colorTheme,
                                    finalWeeksStr,
                                    credits.trim().ifEmpty { null },
                                    absenceCount,
                                    calledCount
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = bgColor), shape = RoundedCornerShape(4.dp)
                    ) { Text("保存") }
                }
            }
        }
    }
}

@Composable
fun AdjustCourseScreen(viewModel: ScheduleViewModel, isDark: Boolean, onBack: () -> Unit) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)

    val predictiveBackEnabled by viewModel.predictiveBackEnabled.collectAsState()
    val backModifier = AppBackHandler(predictiveBackEnabled) { onBack() }
    val useMiuix = LocalUseMiuix.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(backModifier)
            .then(if (useMiuix) Modifier.background(MiuixTheme.colorScheme.surface) else Modifier)
    ) {
        if (useMiuix) {
            MiuixTopAppBar(
                title = "日期之间调课",
                navigationIcon = {
                    MiuixIconButton(onClick = onBack) {
                        MiuixIcon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
            MiuixCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                insideMargin = PaddingValues(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    MiuixIcon(Icons.Rounded.Swipe, contentDescription = null, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    MiuixText("你已经可以直接拖拽啦！", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(8.dp))
                    MiuixText(
                        "请返回主页，长按你想要调整的课程卡片，直接拖动到新的日期和节次即可完成调课。\n此页面后续将作为【批量复杂调课】功能区。",
                        fontSize = 14.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = textColor, modifier = Modifier.clickable { onBack() }.padding(8.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("日期之间调课", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
            }
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp).background(surfaceColor, RoundedCornerShape(12.dp)).border(0.5.dp, borderColor, RoundedCornerShape(12.dp)).padding(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Swipe, contentDescription = null, tint = textColor.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("你已经可以直接拖拽啦！", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("请返回主页，长按你想要调整的课程卡片，直接拖动到新的日期和节次即可完成调课。\n此页面后续将作为【批量复杂调课】功能区。", fontSize = 14.sp, color = textColor.copy(alpha = 0.7f), lineHeight = 20.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MoreMenuBottomSheet(
    isDark: Boolean, currentPagerWeek: Int, totalWeeks: Int,
    scheduleGroups: List<ScheduleGroup>, currentScheduleId: String,
    onBrowseWeek: (Int) -> Unit, onSwitchSchedule: (String) -> Unit,
    onCreateScheduleClick: () -> Unit,
    onDismiss: () -> Unit, onManageCoursesClick: () -> Unit, onTimetableManageClick: () -> Unit,
    onScheduleSettingsClick: () -> Unit,
    onDeleteScheduleClick: (String, String) -> Unit
) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)
    val primaryColor = if (isDark) Color(0xFF90CDF4) else Color(0xFF3182CE)
    val useMiuix = LocalUseMiuix.current

    if (useMiuix) {
        MiuixWindowBottomSheet(
            show = true,
            title = "课表与周次",
            onDismissRequest = onDismiss,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiuixText("修改当前周", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                    MiuixTextButton(
                        text = "前往设置 >",
                        onClick = { onDismiss(); onScheduleSettingsClick() },
                        colors = MiuixButtonDefaults.textButtonColorsPrimary(),
                        minHeight = 30.dp,
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                MiuixSlider(
                    value = currentPagerWeek.toFloat(),
                    onValueChange = { onBrowseWeek(it.roundToInt()) },
                    valueRange = 1f..totalWeeks.toFloat().coerceAtLeast(2f),
                    steps = (totalWeeks - 2).coerceAtLeast(0),
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    MiuixText("课表", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.weight(1f))
                    MiuixText(
                        "新建课表",
                        fontSize = 14.sp,
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onDismiss(); onCreateScheduleClick() }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    MiuixText(
                        "管理",
                        fontSize = 14.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.clickable { onDismiss(); onScheduleSettingsClick() }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    scheduleGroups.forEach { group ->
                        val isSelected = group.id == currentScheduleId
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(miuixShape(16.dp))
                                .background(if (isSelected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.surfaceContainer)
                                .combinedClickable(
                                    onClick = { onSwitchSchedule(group.id) },
                                    onLongClick = {
                                        onDismiss()
                                        onDeleteScheduleClick(group.id, group.name)
                                    }
                                )
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                MiuixIcon(Icons.Rounded.Check, contentDescription = "Selected", tint = MiuixTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
                            }
                            MiuixText(
                                text = group.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSurface,
                                modifier = Modifier.align(Alignment.BottomCenter),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                data class MiuixMenuItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val onClick: () -> Unit)
                val menuItems = listOf(
                    MiuixMenuItem("上课时间", Icons.Rounded.Schedule) { onDismiss(); onTimetableManageClick() },
                    MiuixMenuItem("已添课程", Icons.Rounded.EventNote) { onDismiss(); onManageCoursesClick() },
                    MiuixMenuItem("课表设置", Icons.Rounded.Tune) { onDismiss(); onScheduleSettingsClick() }
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    menuItems.forEach { item ->
                        MiuixCard(
                            modifier = Modifier.weight(1f),
                            insideMargin = PaddingValues(vertical = 14.dp, horizontal = 8.dp),
                            colors = MiuixCardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer),
                            onClick = item.onClick
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                MiuixIcon(item.icon, contentDescription = item.label, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                MiuixText(item.label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MiuixTheme.colorScheme.onSurface, maxLines = 1)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                MiuixButton(
                    onClick = {
                        val currentName = scheduleGroups.find { it.id == currentScheduleId }?.name ?: "课表"
                        onDismiss()
                        onDeleteScheduleClick(currentScheduleId, currentName)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = MiuixButtonDefaults.buttonColors(
                        color = Color(0xFFDC2626).copy(alpha = 0.12f),
                        contentColor = Color(0xFFDC2626)
                    )
                ) {
                    MiuixIcon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    MiuixText("删除当前课表", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) BgDark else BgLight,
        dragHandle = { BottomSheetDefaults.DragHandle(color = borderColor) }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp).navigationBarsPadding().verticalScroll(rememberScrollState())) {

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("修改当前周", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                Surface(
                    color = primaryColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { onDismiss(); onScheduleSettingsClick() }
                ) {
                    Text(
                        text = "前往设置 >",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Slider(
                value = currentPagerWeek.toFloat(),
                onValueChange = { onBrowseWeek(it.roundToInt()) },
                valueRange = 1f..totalWeeks.toFloat().coerceAtLeast(2f),
                steps = (totalWeeks - 2).coerceAtLeast(0),
                colors = SliderDefaults.colors(thumbColor = primaryColor, activeTrackColor = primaryColor, inactiveTrackColor = primaryColor.copy(alpha = 0.2f))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("课表", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.weight(1f))
                Text("新建课表", fontSize = 14.sp, color = textColor.copy(alpha = 0.7f), modifier = Modifier.clickable { onDismiss(); onCreateScheduleClick() })
                Spacer(modifier = Modifier.width(16.dp))
                Text("管理", fontSize = 14.sp, color = textColor.copy(alpha = 0.7f), modifier = Modifier.clickable { onDismiss(); onScheduleSettingsClick() })
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                scheduleGroups.forEach { group ->
                    val isSelected = group.id == currentScheduleId
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) primaryColor else surfaceColor)
                            .border(0.5.dp, if (isSelected) primaryColor else borderColor, RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { onSwitchSchedule(group.id) },
                                onLongClick = {
                                    onDismiss()
                                    onDeleteScheduleClick(group.id, group.name)
                                }
                            )
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = if (isDark) BgDark else BgLight, modifier = Modifier.size(32.dp))
                        }
                        Text(
                            text = group.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) (if (isDark) BgDark else BgLight) else textColor,
                            modifier = Modifier.align(Alignment.BottomCenter),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            data class MenuItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val onClick: () -> Unit)
            val menuItems = listOf(
                MenuItem("上课时间", Icons.Rounded.Schedule) { onDismiss(); onTimetableManageClick() },
                MenuItem("已添课程", Icons.Rounded.EventNote) { onDismiss(); onManageCoursesClick() },
                MenuItem("课表设置", Icons.Rounded.Tune) { onDismiss(); onScheduleSettingsClick() }
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                menuItems.forEach { item ->
                    Column(
                        modifier = Modifier.weight(1f).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = item.onClick),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).background(surfaceColor, RoundedCornerShape(14.dp)).border(0.5.dp, borderColor, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = item.label, tint = textColor, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(item.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = {
                    val currentName = scheduleGroups.find { it.id == currentScheduleId }?.name ?: "课表"
                    onDismiss()
                    onDeleteScheduleClick(currentScheduleId, currentName)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                border = BorderStroke(0.5.dp, Color(0xFFDC2626)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("删除当前课表", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileScreen(
    isDark: Boolean,
    onCheckUpdateClick: () -> Unit = {}
) {
    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color.White
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val versionName = remember {
        try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            "v${packageInfo.versionName}"
        } catch (e: Exception) {
            "v3.0.1.261222"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 120.dp)
    ) {
        val useMiuix = LocalUseMiuix.current
        // 统一圆角形状（MD3E 路径）：背景 / 边框 / 裁剪都用同一个 shape，避免边框被裁掉
        val cardShape = RoundedCornerShape(12.dp)
        val logoShape = RoundedCornerShape(12.dp)

        if (useMiuix) {
            // Miuix 自带 systemBars 顶部内边距；根 Column 已经 statusBarsPadding，
            // 这里把顶部 inset 消费掉，避免出现两倍状态栏留白。
            Box(modifier = Modifier.consumeWindowInsets(WindowInsets.systemBars.only(WindowInsetsSides.Top))) {
                MiuixTopAppBar(title = "关于")
            }
        } else {
            Text("关于", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
        }
        Spacer(modifier = Modifier.height(32.dp))

        // ---------- 作者信息卡 ----------
        if (useMiuix) {
            MiuixCard(
                modifier = Modifier.fillMaxWidth(),
                insideMargin = PaddingValues(20.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(logoShape)
                            .background(textColor),
                        contentAlignment = Alignment.Center
                    ) {
                        MiuixText(
                            text = "S",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) BgDark else BgLight
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        MiuixText(text = "Made By 视界Seekai ", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        MiuixText(
                            text = "QQ交流群: 817954315",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MiuixTheme.colorScheme.onSurfaceContainer.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(surfaceColor)
                    .border(0.5.dp, borderColor, cardShape)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(logoShape)
                        .background(textColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text("S", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (isDark) BgDark else BgLight)
                }
                Spacer(modifier = Modifier.width(20.dp))
                Column {
                    Text("Made By 视界Seekai ", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                    Text("QQ交流群: 817954315", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = textColor.copy(alpha = 0.5f))
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
        // ---------- 关于 ----------
        if (useMiuix) {
            MiuixSmallTitle(text = "关于")
        } else {
            Text("关于", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp, start = 4.dp))
        }
        SettingsGroupContainer(surfaceColor = surfaceColor, borderColor = borderColor) {
            SettingValueItem(title = "版本", value = versionName, textColor = textColor, borderColor = borderColor, onClick = onCheckUpdateClick)
            SettingItemWithSubtext(
                title = "开源与反馈",
                subtext = "点击访问 GitHub 仓库获取源码或提交建议",
                showBottomBorder = false,
                textColor = textColor,
                borderColor = borderColor,
                onClick = { uriHandler.openUri("https://github.com/amaneyunomi/SimpleScheduleApp") }
            )
        }
    }
}

// --- 7. 自动提醒服务与调度引擎 ---

