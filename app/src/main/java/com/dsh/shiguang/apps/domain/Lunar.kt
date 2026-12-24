package com.dsh.shiguang.apps.domain

import java.util.Calendar
import kotlin.math.min

/**
 * 公历/农历/节气内核（1900–2100），逐行移植自旧版 src/app.html 并做边界保护。
 * 使用纯整数儒略日偏移（1970-01-01 为 0），不受时区、夏令时或 Android API 等级影响。
 */
val WEEK = arrayOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")
val TERM_NAMES = arrayOf(
    "小寒", "大寒", "立春", "雨水", "惊蛰", "春分", "清明", "谷雨", "立夏", "小满", "芒种", "夏至",
    "小暑", "大暑", "立秋", "处暑", "白露", "秋分", "寒露", "霜降", "立冬", "小雪", "大雪", "冬至"
)
private val N1 = arrayOf("零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十")
private val N2 = arrayOf("初", "十", "廿", "卅")
private val CN_M = arrayOf("正", "二", "三", "四", "五", "六", "七", "八", "九", "十", "冬", "腊")
private val SM = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
private val EPOCH_1900_01_31: Long = daysFromCivil(1900, 1, 31)

data class DateInfo(val year: Int, val month: Int, val day: Int) : Comparable<DateInfo> {
    val epochDay: Long get() = daysFromCivil(year, month, day)

    /** 0=周日 … 6=周六，与 JS Date.getDay() 一致（1970-01-01 为周四 = 4）。 */
    val dayOfWeek: Int get() = (((epochDay + 4) % 7 + 7) % 7).toInt()

    fun plusDays(n: Long): DateInfo = fromEpochDay(epochDay + n)

    override fun compareTo(other: DateInfo): Int = epochDay.compareTo(other.epochDay)

    override fun toString(): String = "$year-$month-$day"

    companion object {
        fun fromEpochDay(z: Long): DateInfo {
            val shifted = z + 719468L
            val era = Math.floorDiv(shifted, 146097L)
            val doe = shifted - era * 146097L
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val y = yoe + era * 400
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = doy - (153 * mp + 2) / 5 + 1
            val m = mp + (if (mp < 10) 3 else -9)
            return DateInfo((if (m <= 2) y + 1 else y).toInt(), m.toInt(), d.toInt())
        }
    }
}

fun daysFromCivil(y: Int, m: Int, d: Int): Long {
    val y2 = if (m <= 2) y - 1 else y
    val era = Math.floorDiv(y2.toLong(), 400L)
    val yoe = y2 - era * 400
    val mp = (m + 9) % 12
    val doy = (153 * mp + 2) / 5 + d - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097L + doe - 719468L
}

fun todayDate(): DateInfo {
    val c = Calendar.getInstance()
    return DateInfo(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
}

fun atDate(y: Int, m: Int, d: Int): DateInfo = DateInfo(y, m, d)
fun dayDiff(a: DateInfo, b: DateInfo): Int = (b.epochDay - a.epochDay).toInt()
fun fmtMD(d: DateInfo): String = "${d.month}月${d.day}日"
fun fmtYMD(d: DateInfo): String = "${d.year}年${d.month}月${d.day}日"
fun pad2(n: Int): String = if (n < 10) "0$n" else "$n"

fun leapMonth(y: Int): Int =
    if (y in 1900..2100) LunarTables.LUNAR_INFO[y - 1900] and 0xf else 0

fun leapDays(y: Int): Int =
    if (leapMonth(y) != 0) (if ((LunarTables.LUNAR_INFO[y - 1900] and 0x10000) != 0) 30 else 29) else 0

fun monthDays(y: Int, m: Int): Int {
    if (y !in 1900..2100 || m < 1 || m > 12) return -1
    return if ((LunarTables.LUNAR_INFO[y - 1900] and (0x10000 shr m)) != 0) 30 else 29
}

fun lYearDays(y: Int): Int {
    if (y !in 1900..2100) return 0
    var s = 348
    var i = 0x8000
    while (i > 0x8) {
        if ((LunarTables.LUNAR_INFO[y - 1900] and i) != 0) s += 1
        i = i shr 1
    }
    return s + leapDays(y)
}

fun solarMonthDays(y: Int, m: Int): Int {
    if (m < 1 || m > 12) return -1
    return if (m == 2) (if ((y % 4 == 0 && y % 100 != 0) || y % 400 == 0) 29 else 28) else SM[m - 1]
}

fun cnDay(d: Int): String {
    if (d !in 1..30) return ""
    if (d == 10) return "初十"
    if (d == 20) return "二十"
    if (d == 30) return "三十"
    return N2[d / 10] + N1[d % 10]
}

fun lunarText(m: Int, d: Int, isLeap: Boolean): String {
    if (m !in 1..12) return ""
    return (if (isLeap) "闰" else "") + CN_M[m - 1] + "月" + cnDay(d)
}

data class LunarDate(
    val lYear: Int,
    val lMonth: Int,
    val lDay: Int,
    val isLeap: Boolean,
    val monthCn: String,
    val dayCn: String,
    val text: String
)

data class SolarDate(val y: Int, val m: Int, val d: Int)

private fun jsSubstr(s: String, start: Int, length: Int? = null): String {
    if (start < 0 || start >= s.length) return ""
    val end = if (length == null) s.length else min(s.length, start + length)
    return if (end <= start) "" else s.substring(start, end)
}

private fun jsParseInt10(s: String): Int {
    val prefix = s.takeWhile { it.isDigit() }
    return prefix.toIntOrNull() ?: -1
}

fun getTerm(y: Int, n: Int): Int {
    if (y < 1900 || y > 2100 || n < 1 || n > 24) return -1
    val tb = LunarTables.LTERM.getOrNull(y - 1900) ?: return -1
    val info = (0 until 6).map { i ->
        jsSubstr(tb, i * 5, 5).toLongOrNull(16)?.toString() ?: "0"
    }
    val cal = ArrayList<String>(24)
    for (s in info) {
        cal.add(jsSubstr(s, 0, 1))
        cal.add(jsSubstr(s, 1, 2))
        cal.add(jsSubstr(s, 3, 1))
        cal.add(jsSubstr(s, 4, 2))
    }
    return jsParseInt10(cal.getOrElse(n - 1) { "" })
}

fun termToday(today: DateInfo = todayDate()): String {
    for (n in 1..24) {
        val dd = getTerm(today.year, n)
        if (dd == today.day && (n + 1) / 2 == today.month) return TERM_NAMES[n - 1]
    }
    return ""
}

fun solar2lunar(y: Int, m: Int, d: Int): LunarDate? {
    if (y < 1900 || y > 2100) return null
    if (m !in 1..12 || d < 1 || d > solarMonthDays(y, m)) return null
    var offset = (daysFromCivil(y, m, d) - EPOCH_1900_01_31).toInt()
    if (offset < 0) return null

    var i = 1900
    var temp = 0
    while (i < 2100 && offset > 0) {
        temp = lYearDays(i)
        offset -= temp
        i++
    }
    if (offset < 0) {
        offset += temp
        i--
    }
    val ly = i
    if (ly < 1900 || ly > 2100) return null
    val lp = leapMonth(ly)
    var isLeap = false
    i = 1
    while (i < 13 && offset > 0) {
        if (lp > 0 && i == lp + 1 && !isLeap) {
            --i
            isLeap = true
            temp = leapDays(ly)
        } else {
            temp = monthDays(ly, i)
        }
        if (isLeap && i == lp + 1) isLeap = false
        offset -= temp
        i++
    }
    if (offset == 0 && lp > 0 && i == lp + 1) {
        if (isLeap) isLeap = false else {
            isLeap = true
            --i
        }
    }
    if (offset < 0) {
        offset += temp
        --i
    }
    val lm = i
    val ld = offset + 1
    if (lm !in 1..12 || ld !in 1..30) return null
    val monthCn = (if (isLeap) "闰" else "") + CN_M[lm - 1] + "月"
    val dayCn = cnDay(ld)
    return LunarDate(ly, lm, ld, isLeap, monthCn, dayCn, monthCn + dayCn)
}

fun lunar2solar(y: Int, m: Int, d: Int, isLeap: Boolean): SolarDate? {
    if (y < 1900 || y > 2100 || m !in 1..12 || d < 1) return null
    val lp = leapMonth(y)
    var leap = isLeap
    if (leap && lp != m) leap = false
    val md = if (leap) leapDays(y) else monthDays(y, m)
    if (d > md || md <= 0) return null
    var offset = 0
    for (yr in 1900 until y) offset += lYearDays(yr)
    var added = false
    for (i in 1 until m) {
        if (!added && lp > 0 && lp <= i) {
            offset += leapDays(y)
            added = true
        }
        offset += monthDays(y, i)
    }
    if (leap) offset += monthDays(y, m)
    val date = DateInfo.fromEpochDay(EPOCH_1900_01_31 + (offset + d - 1).toLong())
    return SolarDate(date.year, date.month, date.day)
}

fun lunarOfDate(d: DateInfo): String {
    val l = solar2lunar(d.year, d.month, d.day)
    return if (l != null) "农历${l.text}" else ""
}
