package com.example.simpleschedule

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import com.example.simpleschedule.receiver.NotificationState
import com.example.simpleschedule.receiver.buildCourseNotification
import com.example.simpleschedule.utils.HyperOsIslandSupport
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 验证「小米超级岛」模式下构建出的 Notification 的 extras 中确实携带 `miui.focus.param`，
 * 并且 JSON 结构满足小米官方文档要求（param_v2.business / param_island.bigIslandArea /
 * param_island.smallIslandArea）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HyperOsFocusNotificationExtrasTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel("CourseAlarmChannel_v2", "上课提醒", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    private fun buildIslandNotification(
        courseName: String = "高等数学",
        location: String = "上课地点：教3-201楼",
        state: NotificationState = NotificationState.UPCOMING
    ): Notification = buildCourseNotification(
        context = context,
        state = state,
        courseName = courseName,
        location = location,
        timeStr = "08:00-09:40",
        classStartMillis = System.currentTimeMillis() + 10 * 60_000L,
        classEndMillis = System.currentTimeMillis() + 110 * 60_000L,
        colorTheme = "slate",
        notificationMode = HyperOsIslandSupport.NotificationMode.XIAOMI_ISLAND,
        islandSupported = true
    )

    private fun paramV2(notification: Notification): JSONObject {
        val raw = notification.extras.getString(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PARAM)
        assertNotNull("通知 extras 中缺少 miui.focus.param", raw)
        return JSONObject(raw!!).getJSONObject("param_v2")
    }

    @Test
    fun islandModeWritesFocusParamExtras() {
        val notification = buildIslandNotification()
        val extras = notification.extras

        // 1. extras 里确实有 miui.focus.param
        assertTrue(extras.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PARAM))
        // 2. 图片 / Action Bundle 也一并写入
        assertTrue(extras.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PICS))
        assertTrue(extras.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_ACTIONS))

        // 3. JSON 可解析，且必选字段齐全
        val paramV2 = paramV2(notification)
        assertTrue(paramV2.getString("business").isNotEmpty())
        val island = paramV2.getJSONObject("param_island")
        assertTrue(island.has("bigIslandArea"))
        assertTrue(island.has("smallIslandArea"))

        // 4. 大岛 / 小岛结构符合官方文档
        val big = island.getJSONObject("bigIslandArea")
        val left = big.getJSONObject("imageTextInfoLeft")
        assertEquals(1, left.getInt("type"))
        val textInfo = left.getJSONObject("textInfo")
        assertEquals("即将上课", textInfo.getString("frontTitle"))
        assertEquals("高等数学", textInfo.getString("title"))
        assertEquals("教3-201", textInfo.getString("content"))
        assertEquals(
            HyperOsIslandSupport.PIC_KEY_ISLAND,
            island.getJSONObject("smallIslandArea").getJSONObject("picInfo").getString("pic")
        )

        // 5. OS2 状态栏 ticker 与息屏 aodTitle
        assertTrue(paramV2.getString("ticker").isNotEmpty())
        assertTrue(paramV2.getString("aodTitle").isNotEmpty())

        // 6. 持续性通知 + 序号
        assertTrue(paramV2.getBoolean("updatable"))
        assertFalse(paramV2.getBoolean("filterWhenNoPermission"))
        assertEquals(HyperOsIslandSupport.SEQUENCE_UPCOMING, paramV2.getLong("sequence"))
    }

    @Test
    fun islandModeKeepsBaseNotificationContent() {
        val notification = buildIslandNotification()
        val extras = notification.extras
        assertEquals("高等数学", extras.getCharSequence(Notification.EXTRA_TITLE)?.toString())
        assertEquals("上课地点：教3-201", extras.getCharSequence(Notification.EXTRA_TEXT)?.toString())
        assertNotNull(notification.smallIcon)
    }

    @Test
    fun islandModeDoesNotRequestPromotedOngoing() {
        // 超级岛模式必须走焦点通知通道，不能再请求 Android Live Update
        val notification = buildIslandNotification()
        assertFalse(
            notification.extras.getBoolean(HyperOsIslandSupport.EXTRA_REQUEST_PROMOTED_ONGOING, false)
        )
        assertFalse(notification.extras.containsKey(HyperOsIslandSupport.EXTRA_SHORT_CRITICAL_TEXT))
    }

    @Test
    fun inClassUpdateUsesSameIdAndIncreasingSequence() {
        val upcoming = paramV2(buildIslandNotification(state = NotificationState.UPCOMING))
        val inClass = paramV2(buildIslandNotification(state = NotificationState.IN_CLASS))
        assertEquals(HyperOsIslandSupport.SEQUENCE_UPCOMING, upcoming.getLong("sequence"))
        assertEquals(HyperOsIslandSupport.SEQUENCE_IN_CLASS, inClass.getLong("sequence"))
        assertTrue(inClass.getLong("sequence") > upcoming.getLong("sequence"))
        val textInfo = inClass
            .getJSONObject("param_island")
            .getJSONObject("bigIslandArea")
            .getJSONObject("imageTextInfoLeft")
            .getJSONObject("textInfo")
        assertEquals("上课中", textInfo.getString("frontTitle"))
    }

    @Test
    fun unsupportedDeviceFallsBackToPlainNotification() {
        // 岛不可用（islandSupported = false）时退回普通通知，不写 miui.focus.*，也不写 promoted ongoing
        val notification = buildCourseNotification(
            context = context,
            state = NotificationState.UPCOMING,
            courseName = "高等数学",
            location = "上课地点：教3-201楼",
            timeStr = "08:00-09:40",
            classStartMillis = System.currentTimeMillis() + 10 * 60_000L,
            classEndMillis = System.currentTimeMillis() + 110 * 60_000L,
            colorTheme = "slate",
            notificationMode = HyperOsIslandSupport.NotificationMode.XIAOMI_ISLAND,
            islandSupported = false
        )
        val extras = notification.extras
        assertFalse(extras.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PARAM))
        assertFalse(extras.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PICS))
        assertFalse(extras.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_ACTIONS))
        assertFalse(extras.getBoolean(HyperOsIslandSupport.EXTRA_REQUEST_PROMOTED_ONGOING, false))
        // 基础通知内容仍然保留
        assertEquals("高等数学", extras.getCharSequence(Notification.EXTRA_TITLE)?.toString())
    }

    @Test
    fun standardAndLiveModesUnaffected() {
        fun build(mode: HyperOsIslandSupport.NotificationMode): Notification = buildCourseNotification(
            context = context,
            state = NotificationState.UPCOMING,
            courseName = "高等数学",
            location = "教3-201",
            timeStr = "08:00-09:40",
            classStartMillis = System.currentTimeMillis() + 10 * 60_000L,
            classEndMillis = System.currentTimeMillis() + 110 * 60_000L,
            colorTheme = "slate",
            notificationMode = mode
        )
        val standard = build(HyperOsIslandSupport.NotificationMode.STANDARD).extras
        assertFalse(standard.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PARAM))
        assertFalse(standard.getBoolean(HyperOsIslandSupport.EXTRA_REQUEST_PROMOTED_ONGOING, false))

        val live = build(HyperOsIslandSupport.NotificationMode.LIVE).extras
        // 实时活动通知模式绝不写入小米焦点通知参数
        assertFalse(live.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PARAM))
        assertFalse(live.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PICS))
        // promoted ongoing 仅在 API 36+ 生效；本测试运行在 SDK 34 上，此时应退化为 colorized 标准通知
        if (HyperOsIslandSupport.supportsPromotedOngoing(android.os.Build.VERSION.SDK_INT)) {
            assertTrue(live.getBoolean(HyperOsIslandSupport.EXTRA_REQUEST_PROMOTED_ONGOING, false))
        } else {
            assertFalse(live.getBoolean(HyperOsIslandSupport.EXTRA_REQUEST_PROMOTED_ONGOING, false))
        }
    }

    @Test
    fun jsonStaysParseableWithQuotesAndBackslashes() {
        val nastyCourse = """课程 "A\B" \ 名称"""
        val nastyLocation = """地点 "C:\D" 楼"""
        val notification = buildIslandNotification(courseName = nastyCourse, location = nastyLocation)
        // 能解析即说明转义正确
        val paramV2 = paramV2(notification)
        val textInfo = paramV2
            .getJSONObject("param_island")
            .getJSONObject("bigIslandArea")
            .getJSONObject("imageTextInfoLeft")
            .getJSONObject("textInfo")
        // 截断只作用于长度，转义由 JSONObject 负责
        assertEquals(nastyCourse.take(12), textInfo.getString("title"))
        assertTrue(paramV2.getString("business").isNotEmpty())
    }

    @Test
    fun applyNotificationModeWritesFocusParamOnBuilder() {
        val builder = NotificationCompat.Builder(context, "CourseAlarmChannel_v2")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        HyperOsIslandSupport.applyNotificationMode(
            context = context,
            builder = builder,
            mode = HyperOsIslandSupport.NotificationMode.XIAOMI_ISLAND,
            isUpcoming = true,
            courseName = "高等数学",
            rawLocation = "教3-201",
            chronometerTargetMillis = 0L,
            accentColorHex = "#006EFF",
            dismissAction = null,
            classTimeStr = "08:00-09:40",
            islandSupported = true
        )
        val raw = builder.build().extras.getString(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_PARAM)
        assertNotNull(raw)
        val paramV2 = JSONObject(raw!!).getJSONObject("param_v2")
        assertEquals("course_reminder", paramV2.getString("business"))
        assertTrue(paramV2.getJSONObject("param_island").has("bigIslandArea"))
        assertTrue(paramV2.getJSONObject("param_island").has("smallIslandArea"))
        // dismissAction 为 null 时不写 actions Bundle
        assertFalse(builder.build().extras.containsKey(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_ACTIONS))
    }

    @Test
    fun dismissActionIsCarriedInFocusActionsBundle() {
        val intent = Intent("ACTION_DISMISS_REMINDER")
        val action = Notification.Action.Builder(
            android.graphics.drawable.Icon.createWithResource(context, android.R.drawable.ic_menu_close_clear_cancel),
            "一键清除",
            android.app.PendingIntent.getBroadcast(
                context, 1, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
        ).build()
        val builder = NotificationCompat.Builder(context, "CourseAlarmChannel_v2")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        HyperOsIslandSupport.applyNotificationMode(
            context = context,
            builder = builder,
            mode = HyperOsIslandSupport.NotificationMode.XIAOMI_ISLAND,
            isUpcoming = true,
            courseName = "高等数学",
            rawLocation = "教3-201",
            chronometerTargetMillis = 0L,
            accentColorHex = "#006EFF",
            dismissAction = action,
            islandSupported = true
        )
        val bundle = builder.build().extras.getBundle(HyperOsIslandSupport.EXTRA_MIUI_FOCUS_ACTIONS)
        assertNotNull(bundle)
        @Suppress("DEPRECATION")
        assertNotNull(bundle!!.getParcelable<android.os.Parcelable>("miui.focus.action_dismiss"))
    }
}