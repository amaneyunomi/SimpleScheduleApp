package com.example.simpleschedule

import com.example.simpleschedule.utils.HyperOsIslandSupport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HyperOsIslandSupportTest {

    @Test
    fun detectsXiaomiBrands() {
        assertTrue(HyperOsIslandSupport.isXiaomiDevice("Xiaomi", "Xiaomi"))
        assertTrue(HyperOsIslandSupport.isXiaomiDevice("Xiaomi", "Redmi"))
        assertTrue(HyperOsIslandSupport.isXiaomiDevice("xiaomi", "POCO"))
        assertFalse(HyperOsIslandSupport.isXiaomiDevice("samsung", "samsung"))
        assertFalse(HyperOsIslandSupport.isXiaomiDevice(null, null))
    }

    @Test
    fun promotedOngoingRequiresApi36() {
        assertFalse(HyperOsIslandSupport.supportsPromotedOngoing(35))
        assertTrue(HyperOsIslandSupport.supportsPromotedOngoing(36))
        assertTrue(HyperOsIslandSupport.supportsPromotedOngoing(37))
    }

    @Test
    fun cleansLocationPrefixes() {
        assertEquals("教3-201", HyperOsIslandSupport.cleanLocation("上课地点：教3-201楼"))
        assertEquals("A101", HyperOsIslandSupport.cleanLocation("教室: A101"))
    }

    @Test
    fun shortTextFallsBackToCourseName() {
        assertEquals("教3-201", HyperOsIslandSupport.shortCriticalText("高等数学", "教3-201"))
        assertEquals("高等数学", HyperOsIslandSupport.shortCriticalText("高等数学", ""))
        assertEquals("高等数学", HyperOsIslandSupport.shortCriticalText("高等数学", "上课地点："))
    }

    @Test
    fun shortTextIsTruncated() {
        val text = HyperOsIslandSupport.shortCriticalText("课程", "一二三四五六七八九十")
        assertEquals(HyperOsIslandSupport.SHORT_TEXT_MAX_CHARS, text.length)
    }

    @Test
    fun detectsHyperOsFeature() {
        assertTrue(HyperOsIslandSupport.hasHyperOsFeature(listOf("com.xiaomi.miui.hyperos")))
        assertFalse(HyperOsIslandSupport.hasHyperOsFeature(listOf("android.hardware.camera")))
    }

    @Test
    fun islandRequiresOs3Protocol() {
        assertFalse(HyperOsIslandSupport.supportsIslandProtocol(0))
        assertFalse(HyperOsIslandSupport.supportsIslandProtocol(1))
        assertFalse(HyperOsIslandSupport.supportsIslandProtocol(2))
        assertTrue(HyperOsIslandSupport.supportsIslandProtocol(3))
    }

    @Test
    fun resolvesNotificationMode() {
        assertEquals(
            HyperOsIslandSupport.NotificationMode.STANDARD,
            HyperOsIslandSupport.resolveNotificationMode(null, false)
        )
        // 旧版本布尔开关向后兼容：true => LIVE
        assertEquals(
            HyperOsIslandSupport.NotificationMode.LIVE,
            HyperOsIslandSupport.resolveNotificationMode(null, true)
        )
        assertEquals(
            HyperOsIslandSupport.NotificationMode.XIAOMI_ISLAND,
            HyperOsIslandSupport.resolveNotificationMode("XIAOMI_ISLAND", false)
        )
        // 非法值回退到旧开关
        assertEquals(
            HyperOsIslandSupport.NotificationMode.LIVE,
            HyperOsIslandSupport.resolveNotificationMode("BOGUS", true)
        )
    }

    @Test
    fun islandParamJsonFollowsOfficialSchema() {
        val json = HyperOsIslandSupport.buildIslandParamJson(
            courseName = "高等数学",
            rawLocation = "上课地点：教3-201楼",
            isUpcoming = true,
            accentColorHex = "#006EFF"
        )
        val root = org.json.JSONObject(json)
        val paramV2 = root.getJSONObject("param_v2")
        assertEquals("course_reminder", paramV2.getString("business"))
        assertTrue(paramV2.getBoolean("updatable"))
        assertEquals("教3-201", paramV2.getString("ticker"))
        assertEquals("教3-201", paramV2.getString("aodTitle"))

        val island = paramV2.getJSONObject("param_island")
        assertEquals(1, island.getInt("islandProperty"))
        val big = island.getJSONObject("bigIslandArea")
        val left = big.getJSONObject("imageTextInfoLeft")
        assertEquals(1, left.getInt("type"))
        assertEquals(
            HyperOsIslandSupport.PIC_KEY_ISLAND,
            left.getJSONObject("picInfo").getString("pic")
        )
        val textInfo = left.getJSONObject("textInfo")
        assertEquals("即将上课", textInfo.getString("frontTitle"))
        assertEquals("高等数学", textInfo.getString("title"))
        assertTrue(textInfo.getBoolean("useHighLight"))

        assertEquals(
            HyperOsIslandSupport.PIC_KEY_ISLAND,
            island.getJSONObject("smallIslandArea").getJSONObject("picInfo").getString("pic")
        )
        assertEquals(2, paramV2.getJSONObject("baseInfo").getInt("type"))
    }

    @Test
    fun islandParamJsonUsesInClassFrontTitle() {
        val json = HyperOsIslandSupport.buildIslandParamJson(
            courseName = "大学英语",
            rawLocation = "",
            isUpcoming = false,
            accentColorHex = "#006EFF"
        )
        val paramV2 = org.json.JSONObject(json).getJSONObject("param_v2")
        val textInfo = paramV2
            .getJSONObject("param_island")
            .getJSONObject("bigIslandArea")
            .getJSONObject("imageTextInfoLeft")
            .getJSONObject("textInfo")
        assertEquals("上课中", textInfo.getString("frontTitle"))
        // 地点为空时回退为课程名
        assertEquals("大学英语", textInfo.getString("content"))
    }

    // ------------------------------------------------------------------
    // 岛内容配置（IslandContentConfig）
    // ------------------------------------------------------------------

    private fun textInfoOf(
        courseName: String = "高等数学",
        rawLocation: String = "上课地点：教3-201楼",
        isUpcoming: Boolean = true,
        classTimeStr: String = "08:00-09:40",
        config: HyperOsIslandSupport.IslandContentConfig
    ): org.json.JSONObject =
        org.json.JSONObject(
            HyperOsIslandSupport.buildIslandParamJson(
                courseName = courseName,
                rawLocation = rawLocation,
                isUpcoming = isUpcoming,
                accentColorHex = "#006EFF",
                classTimeStr = classTimeStr,
                config = config
            )
        )
            .getJSONObject("param_v2")
            .getJSONObject("param_island")
            .getJSONObject("bigIslandArea")
            .getJSONObject("imageTextInfoLeft")
            .getJSONObject("textInfo")

    @Test
    fun decodeDefaultsWhenMissingOrBlank() {
        assertEquals(
            HyperOsIslandSupport.IslandContentConfig.DEFAULT,
            HyperOsIslandSupport.decodeIslandContentConfig(null)
        )
        assertEquals(
            HyperOsIslandSupport.IslandContentConfig.DEFAULT,
            HyperOsIslandSupport.decodeIslandContentConfig("")
        )
        assertEquals(
            HyperOsIslandSupport.IslandContentConfig.DEFAULT,
            HyperOsIslandSupport.decodeIslandContentConfig("   ")
        )
        // 默认配置 = 升级前的硬编码行为
        assertEquals(HyperOsIslandSupport.IslandField.STATUS, HyperOsIslandSupport.IslandContentConfig.DEFAULT.frontTitle)
        assertEquals(HyperOsIslandSupport.IslandField.COURSE_NAME, HyperOsIslandSupport.IslandContentConfig.DEFAULT.title)
        assertEquals(HyperOsIslandSupport.IslandField.LOCATION, HyperOsIslandSupport.IslandContentConfig.DEFAULT.content)
    }

    @Test
    fun decodeFallsBackOnIllegalValues() {
        // 完全无法解析
        assertEquals(
            HyperOsIslandSupport.IslandContentConfig.DEFAULT,
            HyperOsIslandSupport.decodeIslandContentConfig("garbage")
        )
        // 单个槽位非法：仅该槽位回退
        val partiallyIllegal = HyperOsIslandSupport.decodeIslandContentConfig(
            "front=BOGUS;title=CLASS_TIME;content=NONE"
        )
        assertEquals(HyperOsIslandSupport.IslandField.STATUS, partiallyIllegal.frontTitle)
        assertEquals(HyperOsIslandSupport.IslandField.CLASS_TIME, partiallyIllegal.title)
        assertEquals(HyperOsIslandSupport.IslandField.NONE, partiallyIllegal.content)
        // 槽位缺失：回退默认
        val missingSlot = HyperOsIslandSupport.decodeIslandContentConfig("title=CLASS_TIME")
        assertEquals(HyperOsIslandSupport.IslandField.STATUS, missingSlot.frontTitle)
        assertEquals(HyperOsIslandSupport.IslandField.CLASS_TIME, missingSlot.title)
        assertEquals(HyperOsIslandSupport.IslandField.LOCATION, missingSlot.content)
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val config = HyperOsIslandSupport.IslandContentConfig(
            frontTitle = HyperOsIslandSupport.IslandField.CLASS_TIME,
            title = HyperOsIslandSupport.IslandField.LOCATION,
            content = HyperOsIslandSupport.IslandField.NONE
        )
        val encoded = HyperOsIslandSupport.encodeIslandContentConfig(config)
        assertEquals("front=CLASS_TIME;title=LOCATION;content=NONE", encoded)
        assertEquals(config, HyperOsIslandSupport.decodeIslandContentConfig(encoded))
        // 默认配置的编码往返
        assertEquals(
            HyperOsIslandSupport.IslandContentConfig.DEFAULT,
            HyperOsIslandSupport.decodeIslandContentConfig(
                HyperOsIslandSupport.encodeIslandContentConfig(HyperOsIslandSupport.IslandContentConfig.DEFAULT)
            )
        )
    }

    @Test
    fun defaultConfigMatchesLegacyHardcodedSlots() {
        val textInfo = textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT)
        assertEquals("即将上课", textInfo.getString("frontTitle"))
        assertEquals("高等数学", textInfo.getString("title"))
        assertEquals("教3-201", textInfo.getString("content"))
    }

    @Test
    fun islandSlotsUseConfiguredFields() {
        // frontTitle 槽位：课程名 / 上课时间 / 地点 / 状态
        assertEquals(
            "高等数学",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(frontTitle = HyperOsIslandSupport.IslandField.COURSE_NAME))
                .getString("frontTitle")
        )
        assertEquals(
            "08:00-09:40",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(frontTitle = HyperOsIslandSupport.IslandField.CLASS_TIME))
                .getString("frontTitle")
        )
        assertEquals(
            "教3-201",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(frontTitle = HyperOsIslandSupport.IslandField.LOCATION))
                .getString("frontTitle")
        )
        assertEquals(
            "上课中",
            textInfoOf(isUpcoming = false, config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(frontTitle = HyperOsIslandSupport.IslandField.STATUS))
                .getString("frontTitle")
        )

        // title 槽位
        assertEquals(
            "08:00-09:40",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(title = HyperOsIslandSupport.IslandField.CLASS_TIME))
                .getString("title")
        )
        assertEquals(
            "教3-201",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(title = HyperOsIslandSupport.IslandField.LOCATION))
                .getString("title")
        )
        assertEquals(
            "即将上课",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(title = HyperOsIslandSupport.IslandField.STATUS))
                .getString("title")
        )

        // content 槽位
        assertEquals(
            "高等数学",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(content = HyperOsIslandSupport.IslandField.COURSE_NAME))
                .getString("content")
        )
        assertEquals(
            "08:00-09:40",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(content = HyperOsIslandSupport.IslandField.CLASS_TIME))
                .getString("content")
        )
        assertEquals(
            "即将上课",
            textInfoOf(config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(content = HyperOsIslandSupport.IslandField.STATUS))
                .getString("content")
        )
        // 地点槽位在地点为空时回退为课程名（保持升级前行为）
        assertEquals(
            "高等数学",
            textInfoOf(rawLocation = "", config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(content = HyperOsIslandSupport.IslandField.LOCATION))
                .getString("content")
        )
    }

    @Test
    fun noneSlotWritesEmptyStringAndKeepsSchema() {
        val textInfo = textInfoOf(
            config = HyperOsIslandSupport.IslandContentConfig(
                frontTitle = HyperOsIslandSupport.IslandField.NONE,
                title = HyperOsIslandSupport.IslandField.NONE,
                content = HyperOsIslandSupport.IslandField.NONE
            )
        )
        // JSON 结构仍然合法，字段仍然存在（只是为空字符串）
        assertTrue(textInfo.has("frontTitle"))
        assertTrue(textInfo.has("title"))
        assertTrue(textInfo.has("content"))
        assertEquals("", textInfo.getString("frontTitle"))
        assertEquals("", textInfo.getString("title"))
        assertEquals("", textInfo.getString("content"))
        assertTrue(textInfo.getBoolean("useHighLight"))
    }

    @Test
    fun classTimeSlotIsEmptyWhenTimeMissing() {
        val textInfo = textInfoOf(
            classTimeStr = "",
            config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(title = HyperOsIslandSupport.IslandField.CLASS_TIME)
        )
        assertEquals("", textInfo.getString("title"))
    }

    @Test
    fun rightAreaStaysIconOnly() {
        // 官方文档中大岛 B 区仅支持 picInfo，不写入任何未经确认的文本字段
        val json = HyperOsIslandSupport.buildIslandParamJson(
            courseName = "高等数学",
            rawLocation = "上课地点：教3-201楼",
            isUpcoming = true,
            accentColorHex = "#006EFF",
            classTimeStr = "08:00-09:40",
            config = HyperOsIslandSupport.IslandContentConfig.DEFAULT.copy(content = HyperOsIslandSupport.IslandField.CLASS_TIME)
        )
        val island = org.json.JSONObject(json).getJSONObject("param_v2").getJSONObject("param_island")
        val big = island.getJSONObject("bigIslandArea")
        assertEquals(
            HyperOsIslandSupport.PIC_KEY_ISLAND,
            big.getJSONObject("picInfo").getString("pic")
        )
        assertFalse(big.has("imageTextInfoRight"))
        assertFalse(big.has("timerInfo"))
        assertFalse(big.has("progressInfo"))
        assertEquals(
            HyperOsIslandSupport.PIC_KEY_ISLAND,
            island.getJSONObject("smallIslandArea").getJSONObject("picInfo").getString("pic")
        )
    }

    @Test
    fun islandFieldLabelsAreReadable() {
        assertEquals("课程名称", HyperOsIslandSupport.islandFieldLabel(HyperOsIslandSupport.IslandField.COURSE_NAME))
        assertEquals("上课时间", HyperOsIslandSupport.islandFieldLabel(HyperOsIslandSupport.IslandField.CLASS_TIME))
        assertEquals("上课地点", HyperOsIslandSupport.islandFieldLabel(HyperOsIslandSupport.IslandField.LOCATION))
        assertEquals("状态（即将上课/上课中）", HyperOsIslandSupport.islandFieldLabel(HyperOsIslandSupport.IslandField.STATUS))
        assertEquals("不显示", HyperOsIslandSupport.islandFieldLabel(HyperOsIslandSupport.IslandField.NONE))
    }
}
