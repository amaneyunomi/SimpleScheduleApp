package com.example.simpleschedule

import com.example.simpleschedule.utils.UpdateChecker
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 「检查更新（GitHub Releases）」的纯逻辑单元测试。
 *
 * 全部使用构造好的 JSON 字符串 / JSONArray，**不发起任何网络请求**，
 * 因此可以在无网络环境下运行。
 */
class UpdateCheckerTest {

    // ---------------------------------------------------------------
    // 版本号比较
    // ---------------------------------------------------------------

    @Test
    fun `相同版本号视为相等`() {
        assertEquals(0, UpdateChecker.compareVersionNames("3.0.1.261222", "3.0.1.261222"))
    }

    @Test
    fun `日期段递增视为更新`() {
        assertTrue(UpdateChecker.compareVersionNames("3.0.1.261223", "3.0.1.261222") > 0)
    }

    @Test
    fun `次版本递增视为更新`() {
        assertTrue(UpdateChecker.compareVersionNames("3.0.2.0", "3.0.1.261222") > 0)
    }

    @Test
    fun `数字段按数值比较而不是字典序`() {
        // 字典序下 "3.0.1.9" > "3.0.1.10"，这是错误的；按数值比较应相反。
        assertTrue(UpdateChecker.compareVersionNames("3.0.1.10", "3.0.1.9") > 0)
        assertTrue(UpdateChecker.compareVersionNames("3.0.1.9", "3.0.1.10") < 0)
    }

    @Test
    fun `更旧的版本`() {
        assertTrue(UpdateChecker.compareVersionNames("2.9.1.1016", "3.0.1.261222") < 0)
    }

    @Test
    fun `版本号前导 v 与缺失段容错`() {
        assertEquals(0, UpdateChecker.compareVersionNames("v3.0.1.261222", "3.0.1.261222"))
        // 段数不同：缺失段按 0 处理
        assertTrue(UpdateChecker.compareVersionNames("3.0.1", "3.0.1.0") == 0)
        assertTrue(UpdateChecker.compareVersionNames("3.0.1", "3.0.1.1") < 0)
    }

    @Test
    fun `非数字段按字符串兜底比较`() {
        assertTrue(UpdateChecker.compareVersionNames("3.0.1.beta", "3.0.1.alpha") > 0)
    }

    @Test
    fun `versionKey 稳定且不同版本不同`() {
        assertEquals(
            UpdateChecker.versionKeyOf("3.0.1.261222"),
            UpdateChecker.versionKeyOf("v3.0.1.261222")
        )
        assertTrue(
            UpdateChecker.versionKeyOf("3.0.1.261222") != UpdateChecker.versionKeyOf("3.0.1.261223")
        )
        assertTrue(UpdateChecker.versionKeyOf("3.0.1.261222") >= 0)
    }

    // ---------------------------------------------------------------
    // 附件匹配
    // ---------------------------------------------------------------

    @Test
    fun `同时存在 release 与 debug 时优先 release`() {
        val assets = JSONArray("""
            [
              { "name": "app-debug.apk", "browser_download_url": "https://example.com/app-debug.apk" },
              { "name": "app-release.apk", "browser_download_url": "https://example.com/app-release.apk" },
              { "name": "notes.txt", "browser_download_url": "https://example.com/notes.txt" }
            ]
        """.trimIndent())
        assertEquals(
            "https://example.com/app-release.apk",
            UpdateChecker.selectApkUrl(assets)
        )
    }

    @Test
    fun `只有 debug 版时也能选到`() {
        val assets = JSONArray("""
            [
              { "name": "app-debug.apk", "browser_download_url": "https://example.com/app-debug.apk" }
            ]
        """.trimIndent())
        assertEquals(
            "https://example.com/app-debug.apk",
            UpdateChecker.selectApkUrl(assets)
        )
    }

    @Test
    fun `没有 apk 附件时返回 null`() {
        val assets = JSONArray("""
            [
              { "name": "notes.txt", "browser_download_url": "https://example.com/notes.txt" }
            ]
        """.trimIndent())
        assertNull(UpdateChecker.selectApkUrl(assets))
        assertNull(UpdateChecker.selectApkUrl(null))
    }

    @Test
    fun `apk 后缀大小写不敏感`() {
        val assets = JSONArray("""
            [
              { "name": "SimpleSchedule.APK", "browser_download_url": "https://example.com/a.apk" }
            ]
        """.trimIndent())
        assertEquals("https://example.com/a.apk", UpdateChecker.selectApkUrl(assets))
    }

    // ---------------------------------------------------------------
    // GitHub Releases 解析
    // ---------------------------------------------------------------

    private val releasesJson = """
        [
          {
            "tag_name": "3.0.2.261230",
            "name": "v3.0.2.261230",
            "body": "新增：课程搜索\n修复：导出崩溃",
            "draft": false,
            "prerelease": false,
            "assets": [
              { "name": "app-release.apk", "browser_download_url": "https://github.com/amaneyunomi/SimpleScheduleApp/releases/download/v3.0.2.261230/app-release.apk" },
              { "name": "app-debug.apk", "browser_download_url": "https://github.com/amaneyunomi/SimpleScheduleApp/releases/download/v3.0.2.261230/app-debug.apk" }
            ]
          },
          {
            "tag_name": "3.0.1.261222",
            "body": "首个正式版",
            "draft": false,
            "prerelease": false,
            "assets": [
              { "name": "app-release.apk", "browser_download_url": "https://github.com/amaneyunomi/SimpleScheduleApp/releases/download/v3.0.1.261222/app-release.apk" }
            ]
          },
          {
            "tag_name": "3.1.0-beta",
            "body": "预发布",
            "draft": false,
            "prerelease": true,
            "assets": []
          },
          {
            "tag_name": "9.9.9",
            "body": "草稿",
            "draft": true,
            "prerelease": false,
            "assets": []
          }
        ]
    """.trimIndent()

    @Test
    fun `解析出最新的正式 release`() {
        val release = UpdateChecker.parseLatestRelease(releasesJson)
        assertNotNull(release)
        assertEquals("3.0.2.261230", release!!.tagName)
        assertEquals("新增：课程搜索\n修复：导出崩溃", release.body)
        assertEquals(
            "https://github.com/amaneyunomi/SimpleScheduleApp/releases/download/v3.0.2.261230/app-release.apk",
            release.apkUrl
        )
    }

    @Test
    fun `draft 与 prerelease 被排除`() {
        val release = UpdateChecker.parseLatestRelease(releasesJson)!!
        // 3.1.0-beta 是 prerelease，9.9.9 是 draft，都不应被选中
        assertTrue(release.tagName != "3.1.0-beta")
        assertTrue(release.tagName != "9.9.9")
        // 且正式版里应取版本号最大的那个
        assertTrue(UpdateChecker.compareVersionNames(release.tagName, "3.0.1.261222") > 0)
    }

    @Test
    fun `只有 draft 和 prerelease 时解析结果为 null`() {
        val onlyBad = """
            [
              { "tag_name": "3.1.0-beta", "body": "x", "draft": false, "prerelease": true, "assets": [] },
              { "tag_name": "9.9.9", "body": "y", "draft": true, "prerelease": false, "assets": [] }
            ]
        """.trimIndent()
        assertNull(UpdateChecker.parseLatestRelease(onlyBad))
    }

    @Test
    fun `解析单个 release 对象`() {
        val obj = org.json.JSONObject("""
            {
              "tag_name": "3.0.1.261222",
              "body": "新增 / 修复",
              "draft": false,
              "prerelease": false,
              "assets": [
                { "name": "app-release.apk", "browser_download_url": "https://example.com/app-release.apk" }
              ]
            }
        """.trimIndent())
        val release = UpdateChecker.parseReleaseObject(obj)
        assertNotNull(release)
        assertEquals("3.0.1.261222", release!!.tagName)
        assertEquals("新增 / 修复", release.body)
        assertEquals("https://example.com/app-release.apk", release.apkUrl)
    }

    @Test
    fun `解析 draft release 对象返回 null`() {
        val obj = org.json.JSONObject("""
            { "tag_name": "1.0.0", "body": "x", "draft": true, "prerelease": false, "assets": [] }
        """.trimIndent())
        assertNull(UpdateChecker.parseReleaseObject(obj))
    }

    @Test
    fun `release 无附件时 apkUrl 为 null 但版本信息仍可用`() {
        val release = UpdateChecker.parseLatestRelease("""
            [ { "tag_name": "3.0.1.261222", "body": "b", "draft": false, "prerelease": false, "assets": [] } ]
        """.trimIndent())
        assertNotNull(release)
        assertEquals("3.0.1.261222", release!!.tagName)
        assertNull(release.apkUrl)
    }
}
