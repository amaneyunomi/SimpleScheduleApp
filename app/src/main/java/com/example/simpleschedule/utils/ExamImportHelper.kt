package com.example.simpleschedule.utils

import com.example.simpleschedule.data.local.room.TimeNode
import org.jsoup.Jsoup
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * 解析正方教务系统的考试 HTML 文件
 * @return Pair(JSON字符串, 错误消息)
 */
fun parseZhengfangExamHtml(
    inputStream: InputStream,
    timeNodes: List<TimeNode>,
    startDateStr: String
): Pair<String?, String?> {
    if (startDateStr.isEmpty()) {
        return Pair(null, "当前课表未设置起始日期（第一周的周一），无法自动计算考试周次！请先在课表设置中设置第一周的第一天喵~")
    }

    try {
        val htmlContent = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val doc = Jsoup.parse(htmlContent)

        // 查找所有 jqgrow 行
        val rows = doc.select("tr.jqgrow")
        if (rows.isEmpty()) {
            return Pair(null, "在 HTML 文件中未找到任何考试数据行。请确保文件是正确的正方教务考试安排页面（包含 tabGrid 表格）！")
        }

        val coursesJsonArray = JSONArray()
        val colorList = listOf("blue", "pink", "purple", "slate", "indigo", "rose")
        val timePattern = Regex("""(\d{4}-\d{2}-\d{2})\((\d{2}:\d{2})-(\d{2}:\d{2})\)""")

        for (row in rows) {
            val nameCell = row.selectFirst("td[aria-describedby$=tabGrid_kcmc]")
            val timeCell = row.selectFirst("td[aria-describedby$=tabGrid_kssj]")
            val locCell = row.selectFirst("td[aria-describedby$=tabGrid_cdmc]")
            val seatCell = row.selectFirst("td[aria-describedby$=tabGrid_zwh]")
            val creditsCell = row.selectFirst("td[aria-describedby$=tabGrid_xf]") ?: row.selectFirst("td[aria-describedby$=tabGrid_credits]")

            val kcmc = nameCell?.text()?.trim() ?: ""
            val kssj = timeCell?.text()?.trim() ?: ""
            val cdmc = locCell?.text()?.trim() ?: ""
            val zwh = seatCell?.text()?.trim() ?: ""
            val credits = creditsCell?.text()?.trim() ?: ""

            if (kcmc.isEmpty() || kssj.isEmpty()) {
                continue
            }

            // 匹配日期与时间
            val match = timePattern.find(kssj) ?: continue
            val dateStr = match.groupValues[1]
            val examStart = match.groupValues[2]
            val examEnd = match.groupValues[3]

            // 计算考试周次和星期几
            val weekAndDay = getWeekAndDay(dateStr, startDateStr) ?: continue
            val week = weekAndDay.first
            val dayOfWeek = weekAndDay.second

            // 计算占用的节数区间 (向上取整逻辑：重叠的节均被占用)
            val overlappingNodes = timeNodes.filter { node ->
                val nodeStart = node.startTime.trim()
                val nodeEnd = node.endTime.trim()
                nodeStart < examEnd && nodeEnd > examStart
            }

            val startNode = if (overlappingNodes.isNotEmpty()) {
                overlappingNodes.minOf { it.nodeIndex }
            } else {
                1
            }
            val endNode = if (overlappingNodes.isNotEmpty()) {
                overlappingNodes.maxOf { it.nodeIndex }
            } else {
                startNode
            }

            // 如果有座位号，追加到考试地点
            val finalLocation = if (zwh.isNotEmpty() && zwh != " " && zwh != "&nbsp;") {
                "$cdmc (座号: $zwh)"
            } else {
                cdmc
            }

            // 基于课程名哈希选择颜色主题
            var nameHash = 0
            for (char in kcmc) {
                nameHash += char.code
            }
            val colorTheme = colorList[abs(nameHash) % colorList.size]
            val finalName = "[考试]$kcmc"

            val courseObj = JSONObject().apply {
                put("name", finalName)
                put("location", finalLocation)
                put("teacher", "考试")
                put("dayOfWeek", dayOfWeek)
                put("startNode", startNode)
                put("endNode", endNode)
                put("weeks", "[$week]")
                put("colorTheme", colorTheme)
                if (credits.isNotEmpty()) {
                    put("credits", credits)
                }
            }
            coursesJsonArray.put(courseObj)
        }

        if (coursesJsonArray.length() == 0) {
            return Pair(null, "解析完成，但未成功提取到任何有效的考试时间信息。请检查 HTML 文件格式是否正确！")
        }

        return Pair(coursesJsonArray.toString(), null)
    } catch (e: Exception) {
        return Pair(null, "解析 HTML 文件失败: ${e.message}")
    }
}

/**
 * 解析强智科技（qzdatasoft）考试安排页的 HTML。
 *
 * 页面：/jsxsd/xsks/xsksap_query
 * 表格：layui 渲染的 .layui-table-view[lay-id="dataTable"]
 * 列字段（data-field）：
 *   xqmc 校区 / ksxq 考试校区 / kssj 考试时间 / js_mc 考场 / kch 课程编号 /
 *   kskcmc 课程名称 / jsxm 授课教师 / zwh 座位号 / zkzh 准考证号 /
 *   ksccmc 考试场次 / bzywmc 备注
 *
 * 老版本页面是普通 table#dataList，同样按表头文字匹配列，两种都兼容。
 * 时间格式常见为 2026-12-30 08:20~10:45 或 2026-12-30(08:20-10:45)。
 */
fun parseQiangzhiExamHtml(
    inputStream: InputStream,
    timeNodes: List<TimeNode>,
    startDateStr: String
): Pair<String?, String?> {
    if (startDateStr.isEmpty()) {
        return Pair(null, "当前课表未设置起始日期（第一周的周一），无法自动计算考试周次！请先在课表设置中设置第一周的第一天喵~")
    }

    try {
        val htmlContent = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val doc = Jsoup.parse(htmlContent)

        // layui 表格：行在 .layui-table-body tbody tr，每个单元格带 data-field
        val rows = doc.select(".layui-table-body tbody tr")
            .ifEmpty { doc.select("#dataList tr") }
            .ifEmpty { doc.select("table tr") }

        if (rows.isEmpty()) {
            return Pair(null, "未找到考试数据行，请确保已进入「考试安排查询」并点击查询！")
        }

        // 检查是否提示无数据
        val pageText = doc.body().text()
        if (pageText.contains("未查询到相关数据") || pageText.contains("未查询到数据")) {
            return Pair(null, "当前学期没有考试安排（教务系统提示「未查询到数据」）")
        }

        val coursesJsonArray = JSONArray()
        val colorList = listOf("blue", "pink", "purple", "slate", "indigo", "rose")
        // 2026-12-30 08:20~10:45 / 2026-12-30(08:20-10:45) / 2026-12-30 08:20-10:45
        val timePattern = Regex("""(\d{4}-\d{2}-\d{2})\s*[(\s]?\s*(\d{1,2}:\d{2})\s*[-~～]\s*(\d{1,2}:\d{2})""")

        for (row in rows) {
            val cells = row.select("td")
            if (cells.isEmpty()) continue

            // 优先用 data-field（layui）；否则用表头列序匹配
            fun cellByField(vararg fields: String): String {
                for (f in fields) {
                    val c = row.selectFirst("td[data-field=\"$f\"]")
                    if (c != null) {
                        val t = c.text().trim()
                        if (t.isNotEmpty()) return t
                    }
                }
                return ""
            }

            var kcmc = cellByField("kskcmc", "kcmc")
            var kssj = cellByField("kssj")
            var cdmc = cellByField("js_mc", "cdmc")
            var zwh = cellByField("zwh")
            var teacher = cellByField("jsxm")

            // 没有 data-field 时，按表头文字定位列
            if (kcmc.isEmpty() || kssj.isEmpty()) {
                val headerCells = row.parent()?.parent()?.select("tr:first-child th, tr:first-child td")
                    ?: doc.select("tr:first-child th")
                val headers = headerCells.map { it.text().trim() }
                fun colOf(vararg names: String): Int {
                    for (n in names) {
                        val i = headers.indexOfFirst { it.contains(n) }
                        if (i >= 0) return i
                    }
                    return -1
                }
                val iName = colOf("课程名称", "课程名")
                val iTime = colOf("考试时间", "时间")
                val iLoc = colOf("考场", "教室", "地点")
                val iSeat = colOf("座位号")
                val iTeacher = colOf("授课教师", "教师")
                if (kcmc.isEmpty() && iName in cells.indices) kcmc = cells[iName].text().trim()
                if (kssj.isEmpty() && iTime in cells.indices) kssj = cells[iTime].text().trim()
                if (cdmc.isEmpty() && iLoc in cells.indices) cdmc = cells[iLoc].text().trim()
                if (zwh.isEmpty() && iSeat in cells.indices) zwh = cells[iSeat].text().trim()
                if (teacher.isEmpty() && iTeacher in cells.indices) teacher = cells[iTeacher].text().trim()
            }

            if (kcmc.isEmpty() || kssj.isEmpty()) continue

            val match = timePattern.find(kssj) ?: continue
            val dateStr = match.groupValues[1]
            val examStart = match.groupValues[2].let { if (it.length == 4) "0$it" else it }
            val examEnd = match.groupValues[3].let { if (it.length == 4) "0$it" else it }

            val weekAndDay = getWeekAndDay(dateStr, startDateStr) ?: continue
            val week = weekAndDay.first
            val dayOfWeek = weekAndDay.second

            val overlappingNodes = timeNodes.filter { node ->
                val nodeStart = node.startTime.trim()
                val nodeEnd = node.endTime.trim()
                nodeStart < examEnd && nodeEnd > examStart
            }

            val startNode = if (overlappingNodes.isNotEmpty()) {
                overlappingNodes.minOf { it.nodeIndex }
            } else 1
            val endNode = if (overlappingNodes.isNotEmpty()) {
                overlappingNodes.maxOf { it.nodeIndex }
            } else startNode

            val seat = zwh.trim()
            val finalLocation = if (seat.isNotEmpty() && seat != "&nbsp;" && seat != " ") {
                "$cdmc (座号: $seat)"
            } else {
                cdmc
            }

            var nameHash = 0
            for (char in kcmc) {
                nameHash += char.code
            }
            val colorTheme = colorList[abs(nameHash) % colorList.size]

            val courseObj = JSONObject().apply {
                put("name", "[考试]$kcmc")
                put("location", finalLocation)
                put("teacher", if (teacher.isNotEmpty()) teacher else "考试")
                put("dayOfWeek", dayOfWeek)
                put("startNode", startNode)
                put("endNode", endNode)
                put("weeks", "[$week]")
                put("colorTheme", colorTheme)
            }
            coursesJsonArray.put(courseObj)
        }

        if (coursesJsonArray.length() == 0) {
            return Pair(null, "解析完成，但未成功提取到任何有效的考试时间信息。请确认已点击「查询」且本学期有排考数据！")
        }

        return Pair(coursesJsonArray.toString(), null)
    } catch (e: Exception) {
        return Pair(null, "解析考试数据失败: ${e.message}")
    }
}
