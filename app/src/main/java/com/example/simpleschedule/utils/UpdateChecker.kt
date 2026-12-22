package com.example.simpleschedule.utils

import org.json.JSONArray
import org.json.JSONObject

/**
 * 「检查更新」的纯逻辑部分（GitHub Releases）。
 *
 * 这里刻意不依赖任何 Android API，以便在无网络的 JVM 单元测试里直接覆盖：
 * - 版本号比较（逐段数字比较，不是字典序）
 * - GitHub Releases JSON 解析（排除 draft / prerelease）
 * - 附件（.apk）匹配（优先 release 版）
 */
object UpdateChecker {

    /** GitHub release 的 tag / 正文 / 附件下载地址。 */
    data class GithubRelease(
        val tagName: String,
        val body: String,
        val apkUrl: String?
    )

    /** 匹配 .apk 附件（大小写不敏感）。 */
    private val APK_NAME_REGEX = Regex(""".*\.apk$""", RegexOption.IGNORE_CASE)

    /** 优先选择文件名含 release 的附件。 */
    private val RELEASE_NAME_REGEX = Regex("""release""", RegexOption.IGNORE_CASE)

    /**
     * 比较两个点分版本号，返回 >0 表示 a 更新，<0 表示 a 更旧，==0 表示相等。
     *
     * 规则：
     * 1. 去掉首尾空白与开头的 `v` / `V`（GitHub tag 常见写法）。
     * 2. 按 `.` 拆成若干段，逐段比较；缺失的段按 `0` 处理。
     * 3. 两段都能解析为数字时按**数字**比较（因此 `3.0.1.10 > 3.0.1.9`，
     *    而不是字典序给出的错误结果）。
     * 4. 只要有一段不是数字，则这两段按**字符串**比较兜底。
     */
    fun compareVersionNames(a: String, b: String): Int {
        val aParts = normalizeVersion(a).split(".")
        val bParts = normalizeVersion(b).split(".")
        val size = maxOf(aParts.size, bParts.size)
        for (i in 0 until size) {
            val pa = aParts.getOrNull(i) ?: "0"
            val pb = bParts.getOrNull(i) ?: "0"
            val na = pa.toLongOrNull()
            val nb = pb.toLongOrNull()
            val cmp = if (na != null && nb != null) {
                na.compareTo(nb)
            } else {
                pa.compareTo(pb)
            }
            if (cmp != 0) return cmp
        }
        return 0
    }

    /** 归一化版本号：去空白、去开头的 `v`/`V`。 */
    private fun normalizeVersion(version: String): String {
        var v = version.trim()
        if (v.startsWith("v") || v.startsWith("V")) {
            v = v.substring(1)
        }
        return v
    }

    /**
     * 由版本号派生一个稳定的 Int 标识。
     *
     * 「忽略本次」已改用 release tag 字符串去重（SettingsKeys.LAST_SILENCED_VERSION_TAG），
     * 本函数保留供兼容与测试使用，**不参与**版本新旧比较。
     */
    fun versionKeyOf(versionName: String): Int {
        var hash = 0
        for (c in normalizeVersion(versionName)) {
            hash = hash * 31 + c.code
        }
        return hash and 0x7FFFFFFF
    }

    /**
     * 解析 GitHub Releases API 返回的 JSON 数组，取最新的正式 release。
     *
     * - 排除 `draft` 与 `prerelease`。
     * - 多个正式 release 中取 **tag 版本号最大** 的那个（与应用内的版本比较规则一致）。
     */
    fun parseLatestRelease(json: String): GithubRelease? {
        val array = JSONArray(json)
        var best: GithubRelease? = null
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optBoolean("draft", false)) continue
            if (obj.optBoolean("prerelease", false)) continue
            val tag = obj.optString("tag_name").takeIf { it.isNotBlank() } ?: continue
            val body = obj.optString("body") ?: ""
            val apkUrl = selectApkUrl(obj.optJSONArray("assets"))
            val release = GithubRelease(tagName = tag, body = body, apkUrl = apkUrl)
            if (best == null || compareVersionNames(release.tagName, best.tagName) > 0) {
                best = release
            }
        }
        return best
    }

    /**
     * 从 release 的 assets 中挑出 APK 下载地址。
     *
     * - 只认文件名以 `.apk` 结尾的附件（用正则匹配，不硬编码文件名）。
     * - 若存在多个，优先文件名含 `release` 的；否则取任意一个 `.apk`。
     */
    fun selectApkUrl(assets: JSONArray?): String? {
        if (assets == null) return null
        var fallback: String? = null
        for (i in 0 until assets.length()) {
            val obj = assets.optJSONObject(i) ?: continue
            val name = obj.optString("name")
            if (!APK_NAME_REGEX.matches(name)) continue
            val url = obj.optString("browser_download_url")
            if (url.isBlank()) continue
            if (RELEASE_NAME_REGEX.containsMatchIn(name)) return url
            if (fallback == null) fallback = url
        }
        return fallback
    }

    /** 便于测试：直接从一个 release JSON 对象里取信息。 */
    fun parseReleaseObject(obj: JSONObject): GithubRelease? {
        if (obj.optBoolean("draft", false)) return null
        if (obj.optBoolean("prerelease", false)) return null
        val tag = obj.optString("tag_name").takeIf { it.isNotBlank() } ?: return null
        return GithubRelease(
            tagName = tag,
            body = obj.optString("body") ?: "",
            apkUrl = selectApkUrl(obj.optJSONArray("assets"))
        )
    }
}
