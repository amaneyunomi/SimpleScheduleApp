package com.example.simpleschedule

import com.example.simpleschedule.data.local.datastore.SettingsKeys
import com.example.simpleschedule.data.local.room.*
import com.example.simpleschedule.viewmodel.ScheduleViewModel
import com.example.simpleschedule.ui.theme.*
import com.example.simpleschedule.ui.screens.*
import com.example.simpleschedule.ui.miuix.LocalUseMiuix
import com.example.simpleschedule.ui.miuix.MiuixThemeIf
import com.example.simpleschedule.ui.miuix.UI_STYLE_MIUIX
import com.example.simpleschedule.ui.miuix.resolveMiuixColorSchemeMode
import com.example.simpleschedule.ui.miuix.StyleDialog
import com.example.simpleschedule.widget.WidgetUpdateWorker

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
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavType
import androidx.navigation.navArgument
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
// Miuix 官方背景采样（miuix-blur），用于悬浮底栏的液态玻璃背景模糊
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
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
import androidx.lifecycle.lifecycleScope
import androidx.compose.ui.graphics.StrokeCap
import kotlinx.coroutines.delay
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
import org.json.JSONObject
import android.app.DownloadManager
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.simpleschedule.data.local.datastore.dataStore
import com.example.simpleschedule.utils.UpdateChecker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt


class MainActivity : ComponentActivity() {
    private val viewModel: ScheduleViewModel by viewModels()

    private var downloadProgress by mutableFloatStateOf(0f)
    private var downloadStatus by mutableStateOf<String?>(null)
    private var downloadedSizeLabel by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = androidx.activity.SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        if ((applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            WebView.setWebContentsDebuggingEnabled(true)
        }
        super.onCreate(savedInstanceState)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val oldApkFile = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "app-release.apk")
                if (oldApkFile.exists()) {
                    oldApkFile.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        ContextCompat.registerReceiver(
            this,
            downloadReceiver,
            android.content.IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val context = LocalContext.current
            val coroutineScope = rememberCoroutineScope()
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }

            var updateInfoToShow by remember { mutableStateOf<UpdateInfo?>(null) }
            var isCheckingManualUpdate by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                    Toast.makeText(context, "注意：请前往设置允许应用的「精确闹钟」权限，否则桌面卡片将无法准时刷新喵！", Toast.LENGTH_LONG).show()
                }

                val fallbackRequest = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(30, TimeUnit.MINUTES).build()
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    "WidgetFallback",
                    ExistingPeriodicWorkPolicy.KEEP,
                    fallbackRequest
                )

            }

            val isSystemDark = isSystemInDarkTheme()
            val isDarkSetting by viewModel.isDarkTheme.collectAsState()
            val isDark = isDarkSetting ?: isSystemDark
            val materialYou by viewModel.materialYou.collectAsState()
            val predictiveBackEnabled by viewModel.predictiveBackEnabled.collectAsState()
            val accentColor by viewModel.accentColor.collectAsState()
            val parsedAccent = if (accentColor != -1L) Color(accentColor) else null

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshCurrentWeek()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val navController = rememberNavController()
            var currentTab by remember { mutableIntStateOf(0) }
            var courseToEdit by remember { mutableStateOf<Course?>(null) }
            var editingTimetableId by remember { mutableStateOf<String?>(null) }
            var showAddDialog by remember { mutableStateOf(false) }
            var showShareCodeDialog by remember { mutableStateOf(false) }
            var showCreateScheduleDialog by remember { mutableStateOf(false) }

            val uiStyle by viewModel.uiStyle.collectAsState()
            val useMiuix = uiStyle == UI_STYLE_MIUIX
            val miuixColorSchemeMode = resolveMiuixColorSchemeMode(isDark = isDark, materialYou = materialYou)

            // 「全局配置」页的层级 / 搜索状态必须在这里（MiuixThemeIf 之上）创建：
            // 切换 UI 风格时 MiuixThemeIf 的两个分支是不同的组合，会整体重建其下的子树，
            // 放在其中的 remember 状态会丢失（二级页会被弹回一级页）。
            val settingsLevelState = remember { SettingsLevelState() }

            SimpleScheduleTheme(
                darkTheme = isDark,
                dynamicColor = materialYou,
                accentColor = accentColor
            ) {
                MiuixThemeIf(enabled = useMiuix, colorSchemeMode = miuixColorSchemeMode) {
                CompositionLocalProvider(com.example.simpleschedule.ui.theme.LocalAccentColor provides parsedAccent) {
                CompositionLocalProvider(LocalUseMiuix provides useMiuix) {
                    val animatedBgColor by animateColorAsState(
                    targetValue = if (isDark) {
                        if (materialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MaterialTheme.colorScheme.background else BgDark
                    } else {
                        if (materialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MaterialTheme.colorScheme.background else BgLight
                    },
                    animationSpec = tween(500),
                    label = "bg"
                )

                // 悬浮底栏液态玻璃的背景采样层：只记录 NavHost 背后的内容，
                // 不包含底栏自身（否则会自采样）。
                // 用 Box 包裹 NavHost 并打上 layerBackdrop，底栏则作为兄弟节点叠在其上。
                val navBackdrop = rememberLayerBackdrop()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(animatedBgColor)
                ) {
                    // 采样层必须自带不透明底色：page 背景（animatedBgColor）原本只画在外层 Box 上，
                    // 不在 layerBackdrop 的录制范围内，采样层里页面内容之外的部分是全透明的。
                    // 底栏背后一旦只有透明像素，官方 gaussianBlur 着色器的 `rgb / a` 反预乘
                    // 会把极小的 alpha 放大并把 alpha 强制为 1，底栏就退化成一块纯色实心胶囊
                    // （设置首页分类列表很短、延伸不到底栏时最明显）。
                    // 注意：layerBackdrop 只录制「排在它之后」的链上内容，所以 background 必须写在它后面。
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(navBackdrop)
                            .background(animatedBgColor)
                    ) {
                        DotMatrixBackground(isDark = isDark)

                        NavHost(
                            navController = navController,
                            startDestination = "main",
                            modifier = Modifier.fillMaxSize(),
                            enterTransition = { 
                                fadeIn(animationSpec = tween(300)) + 
                                slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)) +
                                scaleIn(initialScale = 0.9f, animationSpec = tween(300))
                            },
                            exitTransition = { 
                                fadeOut(animationSpec = tween(300)) + 
                                scaleOut(targetScale = 0.9f, animationSpec = tween(300)) 
                            },
                            popEnterTransition = { 
                                fadeIn(animationSpec = tween(300)) + 
                                scaleIn(initialScale = 0.9f, animationSpec = tween(300)) 
                            },
                            popExitTransition = { 
                                fadeOut(animationSpec = tween(300)) + 
                                slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300)) + 
                                scaleOut(targetScale = 0.9f, animationSpec = tween(300)) 
                            }
                        ) {
                            composable("main") {
                                val currentWeek by viewModel.currentWeek.collectAsState()
                                val displayCourses by viewModel.displayCourses.collectAsState()
                                val scheduleGroups by viewModel.scheduleGroups.collectAsState()
                                val currentScheduleId by viewModel.currentScheduleId.collectAsState()
                                val activeTimeNodes by viewModel.activeTimeNodes.collectAsState()
                                val totalWeeks by viewModel.totalWeeks.collectAsState()
                                val floatingBottomBar by viewModel.floatingBottomBar.collectAsState()
                                val tabAnimationType by viewModel.tabAnimationType.collectAsState()

                                AnimatedContent(
                                    targetState = currentTab,
                                    label = "tab_anim",
                                    transitionSpec = {
                                        if (tabAnimationType == "Slide") {
                                            if (targetState > initialState) {
                                                // 向左滑动切入 (进入 '我的')
                                                (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { -it } + fadeOut())
                                            } else {
                                                // 向右滑动切入 (进入 '课表')
                                                (slideInHorizontally { -it } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
                                            }
                                        } else {
                                            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                                        }
                                    }
                                ) { tab ->
                                    when (tab) {
                                        0 -> {
                                            TimetableScreen(
                                                viewModel = viewModel,
                                                courses = displayCourses,
                                                timeNodes = activeTimeNodes,
                                                currentWeek = currentWeek,
                                                totalWeeks = totalWeeks,
                                                scheduleGroups = scheduleGroups,
                                                currentScheduleId = currentScheduleId,
                                                isDark = isDark,
                                                onAddClick = { courseToEdit = null; showAddDialog = true },
                                                onManageCoursesClick = { navController.navigate("course_management") },
                                                onManageTimetablesClick = { navController.navigate("timetable_list") },
                                                onScheduleSettingsClick = { navController.navigate("schedule_settings") },
                                                onEditCourse = { courseToEdit = it; showAddDialog = true },
                                                onWebViewImportClick = { navController.navigate("webview_import") },
                                                onCsvImportClick = { navController.navigate("webview_import?stage=csv") },
                                                onShareCodeClick = { showShareCodeDialog = true },
                                                onCreateScheduleClick = { showCreateScheduleDialog = true }
                                            )
                                        }
                                        1 -> {
                                            GlobalSettingsScreen(
                                                viewModel = viewModel,
                                                isDark = isDark,
                                                levelState = settingsLevelState,
                                                onAdjustCourseClick = { navController.navigate("adjust_course") },
                                                onMoreAppearanceClick = { navController.navigate("appearance_settings") }
                                            )
                                        }
                                        else -> {
                                            ProfileScreen(
                                                isDark = isDark,
                                                onCheckUpdateClick = {
                                                    if (!isCheckingManualUpdate) {
                                                        isCheckingManualUpdate = true
                                                        Toast.makeText(context, "正在检查更新...", Toast.LENGTH_SHORT).show()
                                                        coroutineScope.launch {
                                                            val update = checkUpdate()
                                                            isCheckingManualUpdate = false
                                                            if (update == null) {
                                                                Toast.makeText(context, "检查更新失败，请稍后重试", Toast.LENGTH_SHORT).show()
                                                            } else {
                                                                // 当前应用版本来自 packageInfo.versionName，与 release tag 同格式，
                                                                // 用「逐段数字比较」判断是否更新（不能用字典序）。
                                                                val currentVersionName = try {
                                                                    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                                                                    packageInfo.versionName ?: "0"
                                                                } catch (e: Exception) {
                                                                    "0"
                                                                }
                                                                // 「忽略本次」按 release tag 去重（字符串精确比较）。
                                                                // 旧版本写的是 int key LAST_SILENCED_VERSION_CODE（存真正的
                                                                // versionCode），语义已失效，这里不再读取，新写入只走 tag key。
                                                                val silencedTag = try {
                                                                    context.dataStore.data.first()[SettingsKeys.LAST_SILENCED_VERSION_TAG]
                                                                } catch (e: Exception) {
                                                                    null
                                                                }
                                                                when {
                                                                    silencedTag != null && silencedTag == update.versionName -> {
                                                                        Toast.makeText(context, "该版本已忽略，不再提醒喵", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                    UpdateChecker.compareVersionNames(update.versionName, currentVersionName) > 0 -> {
                                                                        updateInfoToShow = update
                                                                    }
                                                                    else -> {
                                                                        Toast.makeText(context, "当前已经是最新版本喵！", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            composable("course_management") {
                                val displayCourses by viewModel.displayCourses.collectAsState()
                                CourseManagementScreen(
                                    viewModel = viewModel,
                                    courses = displayCourses.map { it.course }.distinctBy { it.id },
                                    isDark = isDark,
                                    materialYou = materialYou,
                                    onBack = { navController.popBackStack() },
                                    onEditCourse = { courseToEdit = it; showAddDialog = true },
                                    onDeleteCourse = { viewModel.deleteCourse(it) }
                                )
                            }

                            composable("timetable_list") {
                                val scheduleGroups by viewModel.scheduleGroups.collectAsState()
                                val currentScheduleId by viewModel.currentScheduleId.collectAsState()
                                val timetableGroups by viewModel.timetableGroups.collectAsState()

                                val currentSchedule = scheduleGroups.find { it.id == currentScheduleId }
                                TimetableListScreen(
                                    viewModel = viewModel,
                                    timetables = timetableGroups,
                                    currentLinkedId = currentSchedule?.timetableId ?: "tt_cjlu",
                                    isDark = isDark,
                                    onBack = { navController.popBackStack() },
                                    onSelect = { viewModel.linkTimetableToCurrentSchedule(it) },
                                    onEdit = { id -> editingTimetableId = id; navController.navigate("timetable_edit") },
                                    onDelete = { viewModel.deleteTimetable(it) }
                                )
                            }

                            composable("timetable_edit") {
                                val timetableGroups by viewModel.timetableGroups.collectAsState()

                                TimetableEditScreen(
                                    timetableId = editingTimetableId,
                                    timetables = timetableGroups,
                                    viewModel = viewModel,
                                    isDark = isDark,
                                    onBack = { navController.popBackStack() },
                                    onSave = { id, name, nodes ->
                                        viewModel.saveTimetable(id, name, nodes)
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable("schedule_settings") {
                                val currentWeek by viewModel.currentWeek.collectAsState()
                                val scheduleGroups by viewModel.scheduleGroups.collectAsState()
                                val currentScheduleId by viewModel.currentScheduleId.collectAsState()
                                val activeTimeNodes by viewModel.activeTimeNodes.collectAsState()
                                val totalWeeks by viewModel.totalWeeks.collectAsState()

                                ScheduleSettingsScreen(
                                    viewModel = viewModel,
                                    scheduleGroups = scheduleGroups,
                                    currentScheduleId = currentScheduleId,
                                    currentWeek = currentWeek,
                                    timeNodeCount = activeTimeNodes.size,
                                    totalWeeks = totalWeeks,
                                    isDark = isDark,
                                    onBack = { navController.popBackStack() },
                                    onRenameSchedule = { id, newName -> viewModel.renameSchedule(id, newName) },
                                    onWeekChange = { viewModel.updateWeekAndReverseCalculateStartDate(currentScheduleId, it) },
                                    onStartDateChange = { viewModel.updateScheduleStartDate(currentScheduleId, it) },
                                    onTotalWeeksChange = { viewModel.updateSetting(SettingsKeys.TOTAL_WEEKS, it) },
                                    onManageTimetableClick = { navController.navigate("timetable_list") },
                                    onManageCoursesClick = { navController.navigate("course_management") },
                                    onMoreAppearanceClick = { navController.navigate("appearance_settings") }
                                )
                            }

                            composable("appearance_settings") {
                                AppearanceSettingsScreen(
                                    viewModel = viewModel,
                                    isDark = isDark,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("adjust_course") {
                                AdjustCourseScreen(viewModel = viewModel, isDark = isDark, onBack = { navController.popBackStack() })
                            }

                            composable(
                                route = "webview_import?stage={stage}",
                                arguments = listOf(navArgument("stage") {
                                    type = NavType.StringType
                                    defaultValue = "select"
                                })
                            ) {
                                val displayCourses by viewModel.displayCourses.collectAsState()
                                val scheduleGroups by viewModel.scheduleGroups.collectAsState()
                                val currentScheduleId by viewModel.currentScheduleId.collectAsState()
                                val activeTimeNodes by viewModel.activeTimeNodes.collectAsState()
                                val importStage = if (it.arguments?.getString("stage") == "csv") {
                                    ImportStage.CSV_IMPORT
                                } else {
                                    ImportStage.SELECT_MODE
                                }

                                WebViewImportScreen(
                                    isDark = isDark,
                                    activeTimeNodes = activeTimeNodes,
                                    startDate = scheduleGroups.find { it.id == currentScheduleId }?.startDate ?: "",
                                    hasCourses = displayCourses.isNotEmpty(),
                                    predictiveBackEnabled = predictiveBackEnabled,
                                    initialStage = importStage,
                                    onBack = { navController.popBackStack() },
                                    onCsvImportCurrent = { json ->
                                        viewModel.importFromJson(json, replaceCurrent = true) { success ->
                                            Toast.makeText(context, if (success) "已覆盖当前课表并导入" else "导入失败", Toast.LENGTH_SHORT).show()
                                            if (success) navController.popBackStack("main", inclusive = false)
                                        }
                                    },
                                    onCreateScheduleAndImport = { json ->
                                        viewModel.createNewSchedule("CSV导入课表") {
                                            viewModel.importFromJson(json) { success ->
                                                Toast.makeText(context, if (success) "已新建课表并导入" else "导入失败", Toast.LENGTH_SHORT).show()
                                                if (success) navController.popBackStack("main", inclusive = false)
                                            }
                                        }
                                    },
                                    onImport = { json ->
                                        viewModel.importFromJson(json) { success ->
                                            Toast.makeText(context, if (success) "导入成功" else "解析失败", Toast.LENGTH_SHORT).show()
                                            if (success) navController.popBackStack("main", inclusive = false)
                                        }
                                    }
                                )
                            }

                        }

                        // 背景采样层到此结束：底栏必须作为它的兄弟节点叠在上方，
                        // 否则底栏自身会被录进 backdrop，产生自采样。
                        }

                        // 将底栏放置在 NavHost 同级的 Box 中，作为顶层 Overlay
                        // 只在 "main" 路由下显示（简单起见，这里演示主逻辑）
                        val floatingBottomBar by viewModel.floatingBottomBar.collectAsState()
                        val floatingBarLiquidGlass by viewModel.floatingBarLiquidGlass.collectAsState()
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        if (navBackStackEntry?.destination?.route == "main") {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .background(Color.Transparent)
                            ) {
                                BottomNavBar(
                                    isDark = isDark,
                                    isFloating = floatingBottomBar,
                                    liquidGlass = floatingBarLiquidGlass,
                                    backdrop = navBackdrop,
                                    currentTab = currentTab,
                                    onTabSelected = { currentTab = it }
                                )
                            }
                        }
                    }
                }
                }

                if (showAddDialog) {
                    key(courseToEdit?.id ?: "new-course") {
                        CourseEditDialog(
                            isDark = isDark,
                            initialCourse = courseToEdit,
                            viewModel = viewModel,
                            onDismiss = { showAddDialog = false; courseToEdit = null },
                            onConfirm = { id, name, loc, t, d, s, e, c, w, credits, abs, call ->
                                if (id == null) {
                                    viewModel.addCustomCourse(name, loc, t, d, s, e, c, credits)
                                } else {
                                    viewModel.updateCustomCourse(id, name, loc, t, d, s, e, c, w, credits)
                                }
                                viewModel.updateCourseStatistic(name, abs, call)
                                showAddDialog = false
                                courseToEdit = null
                            }
                        )
                    }
                }

                if (showShareCodeDialog) {
                    ShareCodeDialog(
                        isDark = isDark,
                        onDismiss = { showShareCodeDialog = false },
                        onConfirm = { code ->
                            viewModel.importFromShareCode(code) { success ->
                                Toast.makeText(context, if (success) "口令解析成功" else "无效口令", Toast.LENGTH_SHORT).show()
                                if(success) showShareCodeDialog = false
                            }
                        }
                    )
                }

                if (showCreateScheduleDialog) {
                    CreateScheduleDialog(
                        isDark = isDark,
                        onDismiss = { showCreateScheduleDialog = false },
                        onConfirm = { name ->
                            viewModel.createNewSchedule(name)
                            showCreateScheduleDialog = false
                        }
                    )
                }

                if (updateInfoToShow != null) {
                    UpdateDialog(
                        updateInfo = updateInfoToShow!!,
                        isDark = isDark,
                        onDismiss = { updateInfoToShow = null },
                        onConfirm = {
                            startDownloadApk(context, updateInfoToShow!!.apkUrl)
                            updateInfoToShow = null
                        },
                        onSilence = {
                            // 「忽略本次」：记录被忽略的 release tag，后续检查到同一个
                            // 版本时不再弹窗；新版本仍会正常提示。
                            val silencedTag = updateInfoToShow!!.versionName
                            coroutineScope.launch {
                                try {
                                    context.dataStore.edit {
                                        it[SettingsKeys.LAST_SILENCED_VERSION_TAG] = silencedTag
                                    }
                                } catch (e: Exception) {}
                            }
                            updateInfoToShow = null
                        }
                    )
                }

                if (downloadStatus != null) {
                    DownloadProgressDialog(
                        progress = downloadProgress,
                        sizeLabel = downloadedSizeLabel,
                        status = downloadStatus,
                        isDark = isDark,
                        onCancel = { cancelDownload(context) }
                    )
                }
            }
            }
            }
        }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(downloadReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        /** 更新检查改为检测 GitHub Releases（官方 API）。 */
        const val GITHUB_RELEASES_URL = "https://api.github.com/repos/amaneyunomi/SimpleScheduleApp/releases"

        /** 两次真实网络请求之间的最小间隔（毫秒），用于规避 GitHub API 速率限制。 */
        const val UPDATE_CHECK_MIN_INTERVAL_MS = 60_000L
    }

    /**
     * 更新信息。
     *
     * - [versionName]：GitHub release 的 tag（如 `3.0.1.261222`），版本新旧比较一律用它。
     * - [versionKey]：由 versionName 派生的稳定 Int 标识，保留供兼容与测试使用；
     *   版本新旧比较与「忽略本次」去重都改用 [versionName]（tag 字符串）。
     * - [forceUpdate]：GitHub Releases 没有「强制更新」概念，恒为 false。
     */
    data class UpdateInfo(
        val versionKey: Int,
        val versionName: String,
        val changelog: String,
        val apkUrl: String,
        val forceUpdate: Boolean
    )

    private var downloadId: Long = -1

    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
            if (id == downloadId && id != -1L) {
                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val query = DownloadManager.Query().setFilterById(id)
                val cursor = manager.query(query)
                if (cursor != null && cursor.moveToFirst()) {
                    val statusColumn = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                    val status = if (statusColumn >= 0) {
                        cursor.getInt(statusColumn)
                    } else {
                        DownloadManager.STATUS_FAILED
                    }
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        installDownloadedApk(context)
                    } else {
                        Toast.makeText(context, "下载失败，请检查网络后重试喵", Toast.LENGTH_SHORT).show()
                        downloadStatus = null
                    }
                    cursor.close()
                }
            }
        }
    }

    private fun startDownloadApk(context: Context, url: String) {
        val apkFile = getApkTargetFile(context)
        try {
            if (apkFile.exists()) {
                apkFile.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            val cacheBusterUrl = if (url.contains("?")) {
                "$url&_t=${System.currentTimeMillis()}"
            } else {
                "$url?_t=${System.currentTimeMillis()}"
            }
            val request = DownloadManager.Request(Uri.parse(cacheBusterUrl)).apply {
                setTitle("正在下载课表更新...")
                setDescription("SimpleSchedule 最新版本")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationUri(Uri.fromFile(apkFile))
                setMimeType("application/vnd.android.package-archive")
            }
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadId = manager.enqueue(request)
            
            trackDownloadProgress(context, downloadId)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "启动下载失败: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun trackDownloadProgress(context: Context, id: Long) {
        downloadStatus = "pending"
        downloadProgress = 0f
        downloadedSizeLabel = "准备中..."

        lifecycleScope.launch(Dispatchers.IO) {
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            var downloading = true
            while (downloading) {
                val query = DownloadManager.Query().setFilterById(id)
                val cursor = manager.query(query)
                if (cursor != null && cursor.moveToFirst()) {
                    val downloadedColumn = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                    val totalColumn = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                    val statusColumn = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                    val bytesDownloaded = if (downloadedColumn >= 0) cursor.getLong(downloadedColumn) else 0L
                    val bytesTotal = if (totalColumn >= 0) cursor.getLong(totalColumn) else -1L
                    val status = if (statusColumn >= 0) cursor.getInt(statusColumn) else DownloadManager.STATUS_FAILED

                    withContext(Dispatchers.Main) {
                        if (bytesTotal > 0) {
                            downloadProgress = bytesDownloaded.toFloat() / bytesTotal
                            val downloadedMb = String.format(Locale.US, "%.2f", bytesDownloaded.toFloat() / (1024 * 1024))
                            val totalMb = String.format(Locale.US, "%.2f", bytesTotal.toFloat() / (1024 * 1024))
                            downloadedSizeLabel = "$downloadedMb MB / $totalMb MB"
                        }

                        when (status) {
                            DownloadManager.STATUS_SUCCESSFUL -> {
                                downloadStatus = "success"
                                downloading = false
                                installDownloadedApk(context)
                            }
                            DownloadManager.STATUS_FAILED -> {
                                downloadStatus = "failed"
                                downloading = false
                            }
                            DownloadManager.STATUS_PENDING -> {
                                downloadStatus = "pending"
                            }
                            DownloadManager.STATUS_RUNNING -> {
                                downloadStatus = "downloading"
                            }
                            DownloadManager.STATUS_PAUSED -> {
                                downloadStatus = "paused"
                            }
                        }
                    }
                    cursor.close()
                } else {
                    downloading = false
                }
                delay(300)
            }
        }
    }

    private fun cancelDownload(context: Context) {
        if (downloadId != -1L) {
            try {
                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                manager.remove(downloadId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            downloadId = -1
        }
        downloadStatus = null
    }

    private fun installDownloadedApk(context: Context) {
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        var fileUri: Uri? = null
        if (downloadId != -1L) {
            val query = DownloadManager.Query().setFilterById(downloadId)
            val cursor = manager.query(query)
            if (cursor != null && cursor.moveToFirst()) {
                // getColumnIndex 可能返回 -1（列不存在），直接传给 getInt/getString 会抛异常
                val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val status = if (statusIndex >= 0) cursor.getInt(statusIndex) else -1
                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                    val uriIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                    val uriString = if (uriIndex >= 0) cursor.getString(uriIndex) else null
                    if (!uriString.isNullOrEmpty()) {
                        fileUri = Uri.parse(uriString)
                    }
                }
                cursor.close()
            }
        }

        val apkFile = if (fileUri != null && fileUri.path != null && !fileUri.toString().startsWith("content://")) {
            File(fileUri.path!!)
        } else {
            getApkTargetFile(context)
        }

        if (!apkFile.exists()) {
            Toast.makeText(context, "未找到下载的更新包喵", Toast.LENGTH_SHORT).show()
            downloadStatus = null
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${context.packageName}")
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                    Toast.makeText(context, "请先允许应用「安装未知应用」权限喵！", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "无法自动跳转设置，请在系统设置中手动授权未知应用安装权限", Toast.LENGTH_LONG).show()
                }
                return
            }
        }

        val authority = "${context.packageName}.fileprovider"
        try {
            val apkUri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
            downloadStatus = null
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "拉起安装程序失败，请尝试在文件管理器中手动安装: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun getApkTargetFile(context: Context): File {
        // 1. 尝试在外部存储根目录下创建 SimpleSchedule/UpGrade
        val rootDir = File(Environment.getExternalStorageDirectory(), "SimpleSchedule/UpGrade")
        try {
            if (!rootDir.exists()) rootDir.mkdirs()
            if (rootDir.exists() && rootDir.canWrite()) return File(rootDir, "app-release.apk")
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. 尝试在公共下载目录下创建 Download/SimpleSchedule/UpGrade (适配高版本 Scoped Storage)
        val publicDownloadDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SimpleSchedule/UpGrade")
        try {
            if (!publicDownloadDir.exists()) publicDownloadDir.mkdirs()
            if (publicDownloadDir.exists() && publicDownloadDir.canWrite()) return File(publicDownloadDir, "app-release.apk")
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. 回退到应用私有外部存储目录
        return File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "app-release.apk")
    }

    /**
     * 检查 GitHub Releases 是否有新版本。
     *
     * - 请求 URL：`https://api.github.com/repos/amaneyunomi/SimpleScheduleApp/releases`
     * - **必须**带 `User-Agent` 请求头，否则 GitHub API 会返回 403。
     * - 排除 `draft` / `prerelease`，取 tag 版本号最大的正式 release。
     * - 附件用正则匹配 `.apk`，优先文件名含 `release` 的。
     * - 速率限制：距上次真实网络请求不足 [UPDATE_CHECK_MIN_INTERVAL_MS] 时，
     *   直接复用内存中的缓存结果，不重复打 GitHub API。
     */
    private suspend fun checkUpdate(): UpdateInfo? = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (lastUpdateCheckAt > 0L && now - lastUpdateCheckAt < UPDATE_CHECK_MIN_INTERVAL_MS) {
            return@withContext lastUpdateCheckResult
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL(GITHUB_RELEASES_URL)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            // GitHub API 硬性要求 User-Agent，缺失会返回 403
            connection.setRequestProperty("User-Agent", "SimpleScheduleApp-Android")
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }

                val release = UpdateChecker.parseLatestRelease(response.toString())
                if (release == null) {
                    lastUpdateCheckAt = now
                    lastUpdateCheckResult = null
                    null
                } else {
                    val info = UpdateInfo(
                        versionKey = UpdateChecker.versionKeyOf(release.tagName),
                        versionName = release.tagName,
                        changelog = release.body,
                        apkUrl = release.apkUrl ?: "",
                        // GitHub Releases 没有「强制更新」概念，恒为 false
                        forceUpdate = false
                    )
                    lastUpdateCheckAt = now
                    lastUpdateCheckResult = info
                    info
                }
            } else {
                lastUpdateCheckAt = now
                lastUpdateCheckResult = null
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastUpdateCheckAt = now
            lastUpdateCheckResult = null
            null
        } finally {
            connection?.disconnect()
        }
    }

    /** 上一次真实网络请求的时间戳，用于规避 GitHub API 速率限制。 */
    private var lastUpdateCheckAt: Long = 0L

    /** 上一次检查结果（内存缓存）。 */
    private var lastUpdateCheckResult: UpdateInfo? = null
}

@Composable
fun UpdateDialog(
    updateInfo: MainActivity.UpdateInfo,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onSilence: () -> Unit
) {
    val bgColor = if (isDark) Color(0xFF18181B) else Color.White
    val textColor = if (isDark) Color.White else Color.Black

    StyleDialog(
        show = true,
        onDismissRequest = { if (!updateInfo.forceUpdate) onDismiss() },
        title = "发现新版本: ${updateInfo.versionName}",
        materialShape = RoundedCornerShape(12.dp),
        materialColor = bgColor,
        materialOuterModifier = Modifier.padding(16.dp),
        materialContentPadding = 24.dp,
    ) { renderTitle ->
            if (renderTitle) {
                Text("发现新版本: ${updateInfo.versionName}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                Spacer(modifier = Modifier.height(16.dp))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                val lines = updateInfo.changelog.split("\n")
                lines.forEach { line ->
                    if (line.trim().isEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                    } else {
                        val isHighlight = line.contains("官网") || line.contains("http") || 
                                          line.contains("https") || line.contains("重要") || 
                                          line.contains("⚠️") || line.contains("下载")
                        if (isHighlight) {
                            Surface(
                                color = if (isSystemInDarkTheme()) Color(0xFF3F2D0B) else Color(0xFFFEF3C7),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                            ) {
                                Text(
                                    text = line,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSystemInDarkTheme()) Color(0xFFFBBF24) else Color(0xFFD97706),
                                    lineHeight = 22.sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            Text(
                                text = line,
                                fontSize = 14.sp,
                                color = textColor.copy(alpha = 0.8f),
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!updateInfo.forceUpdate) {
                    TextButton(onClick = onSilence) { Text("不再提醒", color = Color(0xFFDC2626)) }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = onDismiss) { Text("以后再说", color = textColor.copy(alpha = 0.5f)) }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = textColor, contentColor = bgColor),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text("立即更新")
                }
            }
    }
}

@Composable
fun DownloadProgressDialog(
    progress: Float,
    sizeLabel: String,
    status: String?,
    isDark: Boolean,
    onCancel: () -> Unit
) {
    val bgColor = if (isDark) Color(0xFF18181B) else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    val progressColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)

    StyleDialog(
        show = true,
        onDismissRequest = { /* Prevent dismissal by clicking outside */ },
        title = "正在下载更新...",
        materialShape = RoundedCornerShape(16.dp),
        materialColor = bgColor,
        materialOuterModifier = Modifier.padding(16.dp).fillMaxWidth(),
        materialContentPadding = 24.dp,
    ) { renderTitle ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (renderTitle) {
                    Text(
                        text = "正在下载更新...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = progressColor,
                    trackColor = textColor.copy(alpha = 0.1f),
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (status == "pending") "等待中..." else "${(progress * 100).roundToInt()}%",
                        fontSize = 13.sp,
                        color = textColor.copy(alpha = 0.6f)
                    )
                    Text(
                        text = sizeLabel,
                        fontSize = 13.sp,
                        color = textColor.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("取消下载", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                }
            }
    }
}
