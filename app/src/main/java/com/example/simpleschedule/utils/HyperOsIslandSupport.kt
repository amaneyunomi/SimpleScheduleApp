package com.example.simpleschedule.utils

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.core.app.NotificationCompat
import org.json.JSONArray
import org.json.JSONObject

object HyperOsIslandSupport {

    /** Android 16 (API 36) 起支持 promoted ongoing / Live Update 通知。 */
    const val PROMOTED_ONGOING_MIN_SDK = 36

    /** Notification extras：请求提升为「实况通知」。 */
    const val EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing"

    /** Notification extras：实况通知胶囊上的短文本。 */
    const val EXTRA_SHORT_CRITICAL_TEXT = "android.shortCriticalText"

    /** 小米岛通知参数 extras key（官方文档）。 */
    const val EXTRA_MIUI_FOCUS_PARAM = "miui.focus.param"

    /** 小米岛通知图片 Bundle extras key（官方文档）。 */
    const val EXTRA_MIUI_FOCUS_PICS = "miui.focus.pics"

    /** 小米岛通知 Action Bundle extras key（官方文档）。 */
    const val EXTRA_MIUI_FOCUS_ACTIONS = "miui.focus.actions"

    /** 岛通知 JSON 里 `sequence` 的取值：课前提醒（UPCOMING）。 */
    const val SEQUENCE_UPCOMING = 1L

    /** 岛通知 JSON 里 `sequence` 的取值：上课中（IN_CLASS），必须大于 [SEQUENCE_UPCOMING]。 */
    const val SEQUENCE_IN_CLASS = 2L

    /** 图片 Bundle 内使用的 key（与 JSON 中 `pic` 字段的值对应）。 */
    const val PIC_KEY_ISLAND = "miui.focus.pic_imageText"

    /** 焦点通知协议版本系统设置 key（官方文档）。 */
    const val SETTING_FOCUS_PROTOCOL = "notification_focus_protocol"

    /** OS3：支持小米超级岛通知模板。 */
    const val PROTOCOL_OS3 = 3

    /** 息屏 / 状态栏文案最大字符数（岛内文本很短，做保守截断）。 */
    const val SHORT_TEXT_MAX_CHARS = 7

    /** 提醒通知的三种通知方式。 */
    enum class NotificationMode {
        /** 普通标准通知。 */
        STANDARD,

        /** Android 16 标准实况通知（Promoted Ongoing）。 */
        LIVE,

        /** 小米超级岛（需用户自行绕过官方白名单审核）。 */
        XIAOMI_ISLAND;

        companion object {
            /** 默认通知方式：普通标准通知。 */
            val DEFAULT: NotificationMode = STANDARD

            /** 解析持久化的字符串值。 */
            fun fromStored(value: String?): NotificationMode? =
                entries.firstOrNull { it.name == value }
        }
    }

    // ------------------------------------------------------------------
    // 纯函数（可直接单元测试）
    // ------------------------------------------------------------------

    /**
     * 超级岛大岛左侧 `textInfo` 三个文本槽位（frontTitle / title / content）可显示的内容类型。
     *
     * 注意：小米官方《小米超级岛开发指南》仅确认了 `bigIslandArea.imageTextInfoLeft.textInfo`
     * 的 `frontTitle` / `title` / `content` / `useHighLight` 字段，以及大岛 B 区 `picInfo`、
     * 小岛 `picInfo`。文档中没有定义右侧文本区（如 imageTextInfoRight / timerInfo），
     * 因此右侧保持图标，不写入任何未经官方文档确认的字段。
     */
    enum class IslandField {
        /** 课程名称。 */
        COURSE_NAME,

        /** 上课时间段（如 "08:00-09:40"）。 */
        CLASS_TIME,

        /** 上课地点（清洗后）。 */
        LOCATION,

        /** 状态文案：即将上课 / 上课中。 */
        STATUS,

        /** 该槽位不显示（写入空字符串）。 */
        NONE;

        companion object {
            /** 解析持久化的字符串值，非法值返回 null。 */
            fun fromStored(value: String?): IslandField? =
                entries.firstOrNull { it.name == value }
        }
    }

    /**
     * 超级岛大岛左侧三个文本槽位的内容类型配置。
     *
     * 默认配置等价于升级前的硬编码行为：
     * frontTitle = STATUS，title = COURSE_NAME，content = LOCATION。
     */
    data class IslandContentConfig(
        val frontTitle: IslandField,
        val title: IslandField,
        val content: IslandField
    ) {
        companion object {
            /** 默认配置（与升级前硬编码行为完全一致）。 */
            val DEFAULT: IslandContentConfig = IslandContentConfig(
                frontTitle = IslandField.STATUS,
                title = IslandField.COURSE_NAME,
                content = IslandField.LOCATION
            )
        }
    }

    /** 各槽位内容类型的中文显示名称（设置页使用）。 */
    fun islandFieldLabel(field: IslandField): String = when (field) {
        IslandField.COURSE_NAME -> "课程名称"
        IslandField.CLASS_TIME -> "上课时间"
        IslandField.LOCATION -> "上课地点"
        IslandField.STATUS -> "状态（即将上课/上课中）"
        IslandField.NONE -> "不显示"
    }

    /**
     * 把配置编码为单个字符串，用于 DataStore 持久化。
     * 格式：`front=<FIELD>;title=<FIELD>;content=<FIELD>`，例如
     * `front=STATUS;title=COURSE_NAME;content=LOCATION`。
     */
    fun encodeIslandContentConfig(config: IslandContentConfig): String =
        "front=${config.frontTitle.name};title=${config.title.name};content=${config.content.name}"

    /**
     * 解码持久化的配置字符串。
     *
     * 字符串为 null / 空白 / 无法解析时整体回退到 [IslandContentConfig.DEFAULT]；
     * 单个槽位缺失或非法时，仅该槽位回退到默认配置中对应的值。
     */
    fun decodeIslandContentConfig(stored: String?): IslandContentConfig {
        if (stored.isNullOrBlank()) return IslandContentConfig.DEFAULT
        val parts = stored.split(';').mapNotNull { part ->
            val idx = part.indexOf('=')
            if (idx <= 0) return@mapNotNull null
            val key = part.substring(0, idx).trim()
            val value = part.substring(idx + 1).trim()
            if (key.isEmpty()) null else key to value
        }.toMap()

        if (parts.isEmpty()) return IslandContentConfig.DEFAULT

        fun slot(key: String, default: IslandField): IslandField =
            IslandField.fromStored(parts[key]) ?: default

        return IslandContentConfig(
            frontTitle = slot("front", IslandContentConfig.DEFAULT.frontTitle),
            title = slot("title", IslandContentConfig.DEFAULT.title),
            content = slot("content", IslandContentConfig.DEFAULT.content)
        )
    }

    /** 解析当前生效的通知方式。
     *
     * @param storedValue 新设置项 NOTIFICATION_MODE 的值
     * @param legacyIslandEnabled 旧版本布尔开关（用于向后兼容迁移）
     */
    fun resolveNotificationMode(storedValue: String?, legacyIslandEnabled: Boolean): NotificationMode {
        NotificationMode.fromStored(storedValue)?.let { return it }
        return if (legacyIslandEnabled) NotificationMode.LIVE else NotificationMode.DEFAULT
    }

    /** 该通知方式是否需要写入 Promoted Ongoing（实况通知）extra。 */
    fun requiresPromotedOngoing(mode: NotificationMode): Boolean = mode == NotificationMode.LIVE

    /** 该通知方式是否建议通过前台服务发送（实况/超级岛需要应用保持在后台运行）。 */
    fun requiresForegroundService(mode: NotificationMode): Boolean = mode != NotificationMode.STANDARD

    /** 是否为小米 / Redmi / POCO 设备（仅依据公开的 Build 字段）。 */
    fun isXiaomiDevice(manufacturer: String?, brand: String?): Boolean {
        val m = manufacturer?.trim()?.lowercase().orEmpty()
        val b = brand?.trim()?.lowercase().orEmpty()
        return m == "xiaomi" || m == "redmi" || m == "poco" ||
            b == "xiaomi" || b == "redmi" || b == "poco"
    }

    /** 是否为 HyperOS（基于公开的 system feature 字符串）。 */
    fun hasHyperOsFeature(featureNames: Collection<String>): Boolean =
        featureNames.any { it.equals(FEATURE_HYPEROS, ignoreCase = true) }

    /** 当前系统是否支持 promoted ongoing 实况通知。 */
    fun supportsPromotedOngoing(sdkInt: Int): Boolean = sdkInt >= PROMOTED_ONGOING_MIN_SDK

    /** 协议版本是否支持超级岛（OS3）。 */
    fun supportsIslandProtocol(protocol: Int): Boolean = protocol >= PROTOCOL_OS3

    /** 清理上课地点文本（去掉前缀与「楼」字）。 */
    fun cleanLocation(rawLocation: String): String =
        rawLocation
            .replace("上课地点：", "")
            .replace("上课地点:", "")
            .replace("地点：", "")
            .replace("地点:", "")
            .replace("教室：", "")
            .replace("教室:", "")
            .replace("楼", "")
            .trim()

    /** 计算岛/胶囊上的短文本。地点为空（或清洗后为空）时回退为课程名。 */
    fun shortCriticalText(courseName: String, rawLocation: String): String {
        val cleaned = cleanLocation(rawLocation)
        val candidate = if (cleaned.isNotEmpty()) cleaned else courseName.trim()
        return candidate.take(SHORT_TEXT_MAX_CHARS)
    }

    // ------------------------------------------------------------------
    // 设备侧判断（全部 try/catch 兜底，失败即视为不支持）
    // ------------------------------------------------------------------

    /** 当前设备是否为小米 / Redmi / POCO。 */
    fun isXiaomiDevice(): Boolean = isXiaomiDevice(Build.MANUFACTURER, Build.BRAND)

    /** 当前设备是否为 HyperOS。 */
    fun isHyperOs(context: Context): Boolean = try {
        hasHyperOsFeature(context.packageManager.systemAvailableFeatures.mapNotNull { it.name })
    } catch (_: Exception) {
        false
    }

    /** 当前系统是否支持实况通知（promoted ongoing）。 */
    fun supportsPromotedOngoing(): Boolean = supportsPromotedOngoing(Build.VERSION.SDK_INT)

    /**
     * 应用是否已获得「实况通知」发布权限（Android 16+）。
     * 低于 Android 16 时一律返回 true（无需该权限）。
     */
    fun canPostPromotedNotifications(context: Context): Boolean {
        if (!supportsPromotedOngoing()) return true
        return try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            @Suppress("NewApi")
            nm.canPostPromotedNotifications()
        } catch (_: Exception) {
            false
        }
    }

    /**
     * 查询焦点通知协议版本（官方文档方式）。
     * 1 = OS1，2 = OS2，3 = OS3（支持超级岛），0 = 未知/不支持。
     */
    fun focusProtocolVersion(context: Context): Int = try {
        Settings.System.getInt(context.contentResolver, SETTING_FOCUS_PROTOCOL, 0)
    } catch (_: Exception) {
        0
    }

    /** 当前 ROM 是否支持岛功能（官方文档给的是反射 SystemProperties 的写法）。 */
    fun isIslandFeatureEnabled(): Boolean = try {
        val clazz = Class.forName("android.os.SystemProperties")
        val method = clazz.getDeclaredMethod("getBoolean", String::class.java, Boolean::class.javaPrimitiveType)
        method.invoke(null, "persist.sys.feature.island", false) as? Boolean ?: false
    } catch (_: Exception) {
        false
    }

    /**
     * 查询应用是否开启焦点通知权限（官方文档方式，耗时操作，不要在主线程频繁调用）。
     */
    fun hasFocusPermission(context: Context): Boolean = try {
        val extras = Bundle().apply { putString("package", context.packageName) }
        val bundle = context.contentResolver.call(
            Uri.parse(FOCUS_PERMISSION_URI),
            "canShowFocus",
            null,
            extras
        )
        bundle?.getBoolean("canShowFocus", false) ?: false
    } catch (_: Exception) {
        false
    }

    /** 小米设备 + OS3 协议 + 岛功能开启 => 超级岛路径在系统层面可用（不含白名单）。 */
    fun isIslandSupportedBySystem(context: Context): Boolean =
        isXiaomiDevice() && supportsIslandProtocol(focusProtocolVersion(context)) && isIslandFeatureEnabled()

    /**
     * 完整的焦点通知/超级岛可用性判断（系统能力 + 焦点通知权限）。
     *
     * **耗时操作**：`hasFocusPermission` 会走 ContentProvider 调用（官方文档标注耗时），
     * 必须在后台线程调用，不要在主线程调用。
     *
     * 任何一步失败（ROM 不提供对应 Provider / 反射被拦）都视为不可用，调用方应退回普通通知。
     */
    fun resolveIslandSupported(context: Context): Boolean = try {
        isIslandSupportedBySystem(context) && hasFocusPermission(context)
    } catch (_: Exception) {
        false
    }

    // ------------------------------------------------------------------
    // 岛通知参数构建（官方文档 JSON 结构）
    // ------------------------------------------------------------------

    /**
     * 构建 `miui.focus.param` 的 JSON 字符串。
     *
     * 结构依据官方综合模板示例：
     * ```
     * { "param_v2": {
     *     "protocol": 1, "business": "...", "enableFloat": ..., "updatable": true,
     *     "ticker": "...", "aodTitle": "...",
     *     "param_island": { "islandProperty": 1, "bigIslandArea": {...},
     *                       "smallIslandArea": {...}, "shareData": {...} },
     *     "baseInfo": { "title": ..., "content": ..., "colorTitle": ..., "type": 2 }
     * } }
     * ```
     * 图片通过 `miui.focus.pics` Bundle 传入，JSON 中以 key 引用。
     * @param classTimeStr 上课时间段（如 "08:00-09:40"），供 [IslandField.CLASS_TIME] 使用
     * @param config 三个文本槽位的内容类型配置；默认等价于升级前的硬编码行为
     * @param sequence 第几次更新（官方文档建议实时更新类必传，避免乱序）；0 表示不写入该字段
     */
    fun buildIslandParamJson(
        courseName: String,
        rawLocation: String,
        isUpcoming: Boolean,
        accentColorHex: String,
        classTimeStr: String = "",
        config: IslandContentConfig = IslandContentConfig.DEFAULT,
        sequence: Long = 0L
    ): String {
        val shortText = shortCriticalText(courseName, rawLocation)
        val location = cleanLocation(rawLocation)
        val statusText = if (isUpcoming) "即将上课" else "上课中"
        // 升级前行为：地点为空时回退为课程名
        val locationOrCourse = if (location.isNotEmpty()) location else courseName

        fun resolve(field: IslandField): String = when (field) {
            IslandField.COURSE_NAME -> courseName
            IslandField.CLASS_TIME -> classTimeStr
            IslandField.LOCATION -> locationOrCourse
            IslandField.STATUS -> statusText
            IslandField.NONE -> ""
        }

        val frontTitle = resolve(config.frontTitle).take(12)
        val title = resolve(config.title).take(12)
        val content = resolve(config.content).take(16)

        val bigIslandArea = JSONObject().apply {
            put("imageTextInfoLeft", JSONObject().apply {
                put("type", 1)
                put("picInfo", JSONObject().apply {
                    put("type", 1)
                    put("pic", PIC_KEY_ISLAND)
                })
                put("textInfo", JSONObject().apply {
                    put("frontTitle", frontTitle)
                    put("title", title)
                    put("content", content)
                    put("useHighLight", true)
                })
            })
            put("picInfo", JSONObject().apply {
                put("type", 1)
                put("pic", PIC_KEY_ISLAND)
            })
        }

        val smallIslandArea = JSONObject().apply {
            put("picInfo", JSONObject().apply {
                put("type", 1)
                put("pic", PIC_KEY_ISLAND)
            })
        }

        val paramIsland = JSONObject().apply {
            put("islandProperty", 1) // 1 = 信息展示为主
            put("islandTimeout", 60 * 60) // 秒，官方默认 60*60
            put("bigIslandArea", bigIslandArea)
            put("smallIslandArea", smallIslandArea)
        }

        val paramV2 = JSONObject().apply {
            put("protocol", 1)
            put("business", BUSINESS_COURSE_REMINDER)
            put("enableFloat", false)
            // 焦点通知权限关闭时不过滤，退化为普通通知（官方默认行为）
            put("filterWhenNoPermission", false)
            // 持续性通知（课程从「即将上课」更新到「上课中」）
            put("updatable", true)
            // 同 ID 被 cancel 后再次发送仍然展示
            put("reopen", "reopen")
            if (sequence > 0L) put("sequence", sequence)
            put("ticker", shortText)
            put("tickerPic", PIC_KEY_ISLAND)
            put("aodTitle", shortText)
            put("aodPic", PIC_KEY_ISLAND)
            put("param_island", paramIsland)
            put("baseInfo", JSONObject().apply {
                put("title", statusText)
                put("content", "$courseName $locationOrCourse")
                put("colorTitle", accentColorHex)
                put("type", 2)
            })
            put("hintInfo", JSONObject().apply {
                put("type", 1)
                put("title", shortText)
            })
            put("actions", JSONArray().put(JSONObject().put("action", ACTION_KEY_DISMISS)))
        }

        return JSONObject().put("param_v2", paramV2).toString()
    }

    // ------------------------------------------------------------------
    // 通知构建
    // ------------------------------------------------------------------

    /**
     * 按通知方式为课程提醒通知应用适配。
     *
     * - [NotificationMode.STANDARD]：colorized + 倒计时 chronometer，不写入任何 extra；
     * - [NotificationMode.LIVE]：写入标准 Android 16 promoted ongoing extra（系统支持时）；
     * - [NotificationMode.XIAOMI_ISLAND]：按官方开发指南写入 `miui.focus.param` /
     *   `miui.focus.pics` / `miui.focus.actions`；当 [islandSupported] 为 false
     *   （非小米 ROM / 协议 < OS3 / 岛能力未开启 / 无焦点通知权限）时退回普通标准通知。
     *
     * @param islandSupported 系统层 + 权限层是否允许发送焦点通知/超级岛。必须在后台线程预先算好
     *   （`canShowFocus` 是耗时操作），不要在主线程调用 [resolveIslandSupported]。
     */
    fun applyNotificationMode(
        context: Context,
        builder: NotificationCompat.Builder,
        mode: NotificationMode,
        isUpcoming: Boolean,
        courseName: String,
        rawLocation: String,
        chronometerTargetMillis: Long,
        accentColorHex: String,
        dismissAction: Notification.Action?,
        classTimeStr: String = "",
        islandContentConfig: IslandContentConfig = IslandContentConfig.DEFAULT,
        islandSupported: Boolean = false
    ) {
        when (mode) {
            NotificationMode.STANDARD -> applyStandardStyle(builder, chronometerTargetMillis)

            NotificationMode.LIVE -> applyPromotedOngoing(
                builder = builder,
                courseName = courseName,
                rawLocation = rawLocation,
                chronometerTargetMillis = chronometerTargetMillis
            )

            NotificationMode.XIAOMI_ISLAND -> {
                // 只有「系统层支持岛」时才写 miui.focus.*；否则退回普通标准通知
                // （绝不退回 Live Update，否则用户会以为超级岛没有生效）。
                if (islandSupported) {
                    applyMiuiFocusExtras(
                        context = context,
                        builder = builder,
                        isUpcoming = isUpcoming,
                        courseName = courseName,
                        rawLocation = rawLocation,
                        accentColorHex = accentColorHex,
                        dismissAction = dismissAction,
                        classTimeStr = classTimeStr,
                        config = islandContentConfig,
                        sequence = if (isUpcoming) SEQUENCE_UPCOMING else SEQUENCE_IN_CLASS
                    )
                } else {
                    applyStandardStyle(builder, chronometerTargetMillis)
                }
            }
        }
    }

    private fun applyStandardStyle(
        builder: NotificationCompat.Builder,
        chronometerTargetMillis: Long
    ) {
        builder.setColorized(true)
        if (chronometerTargetMillis > 0) {
            builder.setWhen(chronometerTargetMillis)
            builder.setUsesChronometer(true)
            builder.setChronometerCountDown(true)
        }
    }

    private fun applyPromotedOngoing(
        builder: NotificationCompat.Builder,
        courseName: String,
        rawLocation: String,
        chronometerTargetMillis: Long
    ) {
        if (!supportsPromotedOngoing()) {
            // 系统不支持实况通知时退化为带倒计时的标准通知
            applyStandardStyle(builder, chronometerTargetMillis)
            return
        }
        // 绝对不能 colorized，否则 Android 16 会拒绝提升为胶囊通知
        builder.setColorized(false)
        builder.getExtras().putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true)
        builder.getExtras().putCharSequence(
            EXTRA_SHORT_CRITICAL_TEXT,
            shortCriticalText(courseName, rawLocation)
        )
    }

    /**
     * 按官方《小米超级岛开发指南》写入岛通知扩展参数。
     * 全部为公开的 extras key，写入失败时静默忽略（不影响普通通知展示）。
     */
    private fun applyMiuiFocusExtras(
        context: Context,
        builder: NotificationCompat.Builder,
        isUpcoming: Boolean,
        courseName: String,
        rawLocation: String,
        accentColorHex: String,
        dismissAction: Notification.Action?,
        classTimeStr: String = "",
        config: IslandContentConfig = IslandContentConfig.DEFAULT,
        sequence: Long = 0L
    ) {
        try {
            val json = buildIslandParamJson(
                courseName = courseName,
                rawLocation = rawLocation,
                isUpcoming = isUpcoming,
                accentColorHex = accentColorHex,
                classTimeStr = classTimeStr,
                config = config,
                sequence = sequence
            )

            val pics = Bundle().apply {
                putParcelable(PIC_KEY_ISLAND, Icon.createWithResource(context, android.R.drawable.ic_lock_idle_alarm))
            }
            builder.addExtras(Bundle().apply { putBundle(EXTRA_MIUI_FOCUS_PICS, pics) })

            if (dismissAction != null) {
                val actions = Bundle().apply { putParcelable(ACTION_KEY_DISMISS, dismissAction) }
                builder.addExtras(Bundle().apply { putBundle(EXTRA_MIUI_FOCUS_ACTIONS, actions) })
            }

            builder.getExtras().putString(EXTRA_MIUI_FOCUS_PARAM, json)
        } catch (_: Exception) {
            // 岛参数构建失败不影响普通通知
        }
    }

    // ------------------------------------------------------------------
    // UI 文案
    // ------------------------------------------------------------------

    /** 各通知方式的显示名称。 */
    fun modeLabel(mode: NotificationMode): String = when (mode) {
        NotificationMode.STANDARD -> "标准通知"
        NotificationMode.LIVE -> "实时活动通知"
        NotificationMode.XIAOMI_ISLAND -> "小米超级岛通知"
    }

    /** 各通知方式的说明文案。 */
    fun modeDescription(mode: NotificationMode): String = when (mode) {
        NotificationMode.STANDARD ->
            "安卓标准通知"
        NotificationMode.LIVE ->
            "安卓原生实时通知，仅 Android 16 以上可用"
        NotificationMode.XIAOMI_ISLAND ->
            "小米超级岛通知，仅 HyperOS 3.0 以上可用"
    }

    /** 选中「小米超级岛」时展示的白名单提示。 */
    const val XIAOMI_WHITELIST_WARNING: String =
        "需要你自行想办法绕过焦点通知白名单"

    private const val FEATURE_HYPEROS = "com.xiaomi.miui.hyperos"
    private const val FOCUS_PERMISSION_URI = "content://miui.statusbar.notification.public"
    private const val BUSINESS_COURSE_REMINDER = "course_reminder"
    private const val ACTION_KEY_DISMISS = "miui.focus.action_dismiss"
}
