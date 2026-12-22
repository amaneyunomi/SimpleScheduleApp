package com.example.simpleschedule.receiver

import android.app.NotificationChannel
import com.example.simpleschedule.utils.LocalLogger
import com.example.simpleschedule.utils.HyperOsIslandSupport
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.compose.ui.graphics.toArgb
import com.example.simpleschedule.MainActivity
import com.example.simpleschedule.R
import com.example.simpleschedule.data.local.datastore.SettingsKeys

class CourseAlarmService : Service() {
    private var handler: Handler? = null
    private var stopRunnable: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        val courseName = intent.getStringExtra("COURSE_NAME") ?: ""
        val location = intent.getStringExtra("LOCATION") ?: ""
        val timeStr = intent.getStringExtra("TIME_STR") ?: ""
        val classStartMillis = intent.getLongExtra("CLASS_START_MILLIS", 0L)
        val classEndMillis = intent.getLongExtra("CLASS_END_MILLIS", 0L)
        val colorTheme = intent.getStringExtra("COLOR_THEME") ?: "slate"
        val stateStr = intent.getStringExtra("STATE") ?: "UPCOMING"
        val state = if (stateStr == "IN_CLASS") NotificationState.IN_CLASS else NotificationState.UPCOMING
        val notificationMode = HyperOsIslandSupport.resolveNotificationMode(
            intent.getStringExtra("NOTIFICATION_MODE"),
            false
        )
        val islandContentConfig = HyperOsIslandSupport.decodeIslandContentConfig(
            intent.getStringExtra("ISLAND_CONTENT_CONFIG")
        )
        // 岛能力/权限由广播接收器在后台线程预先探测好并通过 Intent 传入；
        // 这里不做 ContentResolver.call，避免阻塞主线程。
        val islandSupported = intent.getBooleanExtra("ISLAND_SUPPORTED", false)

        LocalLogger.log(this, "Service", "onStartCommand: 课程=$courseName, 地点=$location, 状态=$stateStr, 通知方式=$notificationMode, 岛可用=$islandSupported")

        val notification = buildCourseNotification(
            this,
            state,
            courseName,
            location,
            timeStr,
            classStartMillis,
            classEndMillis,
            colorTheme,
            notificationMode,
            islandContentConfig,
            islandSupported
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1001, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1001, notification)
        }
        LocalLogger.log(this, "Service", "成功调用 startForeground 并启动前台通知")

        handler?.let { h ->
            stopRunnable?.let { r -> h.removeCallbacks(r) }
        }
        
        val targetSafetyStopMillis = if (classEndMillis > 0) {
            classEndMillis + 5 * 60 * 1000L
        } else if (classStartMillis > 0) {
            classStartMillis + 120 * 60 * 1000L
        } else {
            System.currentTimeMillis() + 60 * 60 * 1000L
        }

        val delay = targetSafetyStopMillis - System.currentTimeMillis()
        if (delay > 0) {
            if (handler == null) {
                handler = Handler(Looper.getMainLooper())
            }
            val r = Runnable {
                LocalLogger.log(this, "Service", "前台服务安全定时器触发：主动调用 stopSelf() 释放服务")
                stopSelf()
            }
            stopRunnable = r
            handler?.postDelayed(r, delay)
            LocalLogger.log(this, "Service", "已注册服务安全保护定时器：将于 ${delay / 1000} 秒后自动清理释放")
        } else {
            LocalLogger.log(this, "Service", "安全保护延迟小于等于0，立即停止服务")
            stopSelf()
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        LocalLogger.log(this, "Service", "onDestroy: 服务销毁并清理定时器")
        super.onDestroy()
        handler?.let { h ->
            stopRunnable?.let { r -> h.removeCallbacks(r) }
        }
    }
}
