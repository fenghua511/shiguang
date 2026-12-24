package com.dsh.shiguang.apps.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

/* ==================== 基础工具与文本 ==================== */

private val uidCounter = AtomicLong(System.currentTimeMillis() % 46656L)

fun uid(): String {
    val n = uidCounter.getAndIncrement()
    val t = java.lang.Long.toString(System.currentTimeMillis(), 36)
    val c = java.lang.Long.toString(n, 36)
    val r = (0 until 4).map { Random.nextInt(36).toString(36) }.joinToString("")
    return t + c + r
}

fun leftText(n: Int): String = when (n) {
    0 -> "今天"
    1 -> "明天"
    2 -> "后天"
    else -> "$n 天"
}

/** 生日卡片右侧倒计时文案（保留「就是今天 / 明天 / 后天 / N 天后」的自然中文）。 */
fun countdownAfterText(n: Int): String = when (n) {
    0 -> "就是今天"
    1 -> "明天"
    2 -> "后天"
    else -> "$n 天后"
}

fun birthSubText(p: Person?): String {
    if (p == null) return ""
    val yearSuffix = p.y?.let { " · ${it}年生" } ?: ""
    return if (p.type == "lunar") "农历${lunarText(p.m, p.d, p.leap)}$yearSuffix"
    else "${p.m}月${p.d}日$yearSuffix"
}

fun festSubText(type: String, m: Int, d: Int, leap: Boolean, week: Int = 0, wd: Int = 0): String = when (type) {
    "lunar" -> "农历${lunarText(m, d, leap)}"
    "eve" -> "农历腊月最后一天"
    "weekday" -> "公历 · 每年${m}月第${week}个${WEEK.getOrElse(wd) { "周日" }}"
    "term" -> "节气 · 公历"
    else -> "公历 · 每年${m}月${d}日"
}

fun ageTextForDate(y: Int?, birthType: String, target: DateInfo): Pair<Int, Boolean>? {
    if (y == null) return null
    val turns = if (birthType == "lunar") {
        (solar2lunar(target.year, target.month, target.day)?.lYear ?: target.year) - y
    } else target.year - y
    if (turns <= 0 || turns > 130) return null
    return Pair(turns, true)
}

fun ageText(ev: CalEvent, today: DateInfo = todayDate()): String {
    val p = ev.person ?: return ""
    if (ev.kind != "birth" || p.y == null) return ""
    val turns = if (ev.type == "lunar") {
        (solar2lunar(ev.next.year, ev.next.month, ev.next.day)?.lYear ?: ev.next.year) - p.y
    } else ev.next.year - p.y
    if (turns <= 0 || turns > 130) return ""
    return if (dayDiff(today, ev.next) == 0) "今天满 ${turns} 岁" else "将满 ${turns} 岁"
}

private fun ageTextForIcs(ev: CalEvent, d: DateInfo): String {
    val p = ev.person ?: return ""
    if (p.y == null) return ""
    val turns = if (ev.type == "lunar") {
        (solar2lunar(d.year, d.month, d.day)?.lYear ?: d.year) - p.y
    } else d.year - p.y
    if (turns <= 0 || turns > 130) return ""
    return "满 ${turns} 岁"
}

/* ==================== 节日与日期计算 ==================== */

fun occSolarYear(type: String, m: Int, d: Int, week: Int, wd: Int, n: Int, year: Int): DateInfo? = when (type) {
    "solar" -> {
        val max = solarMonthDays(year, m)
        if (m !in 1..12 || max <= 0) null
        else if (d > max) {
            // 2 月 29 日出生的人，在平年落到 2 月 28 日过生日
            if (m == 2 && d == 29) DateInfo(year, 2, max) else null
        } else DateInfo(year, m, d)
    }
    "weekday" -> {
        if (m !in 1..12) null
        else {
            val first = DateInfo(year, m, 1).dayOfWeek
            val day = 1 + ((wd - first + 7) % 7) + 7 * (week - 1)
            if (day <= solarMonthDays(year, m)) DateInfo(year, m, day) else null
        }
    }
    "term" -> {
        val dd = getTerm(year, n)
        if (dd > 0) DateInfo(year, (n + 1) / 2, dd) else null
    }
    else -> null
}

fun occLunarYear(type: String, m: Int, d: Int, leap: Boolean, lunarYear: Int): DateInfo? = when (type) {
    "lunar" -> {
        // 小月只有 29 天、没有三十时，落到当月最后一天（廿九）过，与公历 2月29日 平年落 2月28日 同理。
        // 避免连续几年没有三十时，candidatesOf 窗口内只剩过去日期而误把今年已过生日当成下一次。
        val isL = leap && leapMonth(lunarYear) == m
        val md = if (isL) leapDays(lunarYear) else monthDays(lunarYear, m)
        val dd = if (md in 1 until d) md else d
        lunar2solar(lunarYear, m, dd, leap)?.let { DateInfo(it.y, it.m, it.d) }
    }
    "eve" -> lunar2solar(lunarYear, 1, 1, false)?.let { DateInfo(it.y, it.m, it.d).plusDays(-1) }
    else -> null
}

fun occurrencesInYear(
    type: String, m: Int, d: Int, leap: Boolean = false,
    week: Int = 0, wd: Int = 0, n: Int = 0, year: Int
): List<DateInfo> {
    if (type == "lunar" || type == "eve") {
        val out = ArrayList<DateInfo>()
        for (ly in listOf(year - 1, year)) {
            val dd = occLunarYear(type, m, d, leap, ly)
            if (dd != null && dd.year == year) out.add(dd)
        }
        return out
    }
    val d0 = occSolarYear(type, m, d, week, wd, n, year)
    return if (d0 != null) listOf(d0) else emptyList()
}

fun candidatesOf(
    type: String, m: Int, d: Int, leap: Boolean = false,
    week: Int = 0, wd: Int = 0, n: Int = 0, today: DateInfo = todayDate()
): List<DateInfo> {
    val tl = solar2lunar(today.year, today.month, today.day)
    val ly = tl?.lYear ?: today.year
    val out = ArrayList<DateInfo>()
    for (k in -1..2) {
        val dd = if (type == "lunar" || type == "eve") {
            occLunarYear(type, m, d, leap, ly + k)
        } else occSolarYear(type, m, d, week, wd, n, today.year + k)
        if (dd != null) out.add(dd)
    }
    return out.sorted()
}

fun nextDateOf(
    type: String, m: Int, d: Int, leap: Boolean = false,
    week: Int = 0, wd: Int = 0, n: Int = 0, today: DateInfo = todayDate()
): DateInfo? {
    val c = candidatesOf(type, m, d, leap, week, wd, n, today)
    // 只返回今天或未来的日期；越界找不到未来日期时返回 null（由 buildEvents 跳过），绝不拿过去日期凑数。
    return c.firstOrNull { it >= today }
}

/** 该事件是否为「农历三十遇小月（29天），落到当月廿九过」的情况。 */
fun isLunarMonthEndFallback(ev: CalEvent): Boolean {
    if (ev.type != "lunar" || ev.d != 30) return false
    val l = solar2lunar(ev.next.year, ev.next.month, ev.next.day) ?: return false
    return !l.isLeap && l.lMonth == ev.m && l.lDay == 29
}

fun buildEvents(db: ShiguangDb, today: DateInfo = todayDate()): List<CalEvent> {
    val out = ArrayList<CalEvent>()
    for (p in db.people) {
        val nx = nextDateOf(p.type, p.m, p.d, p.leap, today = today) ?: continue
        out.add(
            CalEvent(
                key = "p:${p.id}", kind = "birth", name = p.name.ifEmpty { "未命名" },
                emoji = "🎂", type = p.type, m = p.m, d = p.d, leap = p.leap,
                person = p, next = nx
            )
        )
    }
    val off = db.settings.off
    for (h in BUILTIN) {
        if (h.id in off) continue
        val nx = nextDateOf(h.type, h.m, h.d, false, h.week, h.wd, h.n, today) ?: continue
        out.add(
            CalEvent(
                key = "h:${h.id}", kind = "fest", name = h.name, emoji = h.emoji,
                type = h.type, m = h.m, d = h.d, week = h.week, wd = h.wd, n = h.n, next = nx
            )
        )
    }
    for (c in db.customs) {
        val nx = nextDateOf(c.type, c.m, c.d, c.leap, today = today) ?: continue
        out.add(
            CalEvent(
                key = "c:${c.id}", kind = "fest", name = c.name.ifEmpty { "节日" },
                emoji = c.emoji.ifEmpty { "📌" }, type = c.type, m = c.m, d = c.d, leap = c.leap,
                custom = c, isCustom = true, next = nx
            )
        )
    }
    return out.sortedBy { it.next }
}

/* ==================== 数据校验（与 app.html 对齐） ==================== */

private fun jsTrim(s: String): String = s.trim { it.isWhitespace() || it.code == 0x00A0 || it.code == 0xFEFF }

fun clampLead(v: JsonValue?): Int {
    val n = v.toJsNumber()
    if (!n.isFinite()) return 7
    val r = Math.floor(n + 0.5).toInt()
    return r.coerceIn(0, 365)
}

fun sanitizeOff(v: JsonValue?): List<String> {
    if (v !is JsonValue.Arr) return emptyList()
    val out = ArrayList<String>()
    for (item in v.list) {
        if (item is JsonValue.Str && item.value in BUILTIN_IDS && item.value !in out) {
            out.add(item.value)
        }
    }
    return out
}

fun normType(t: String?): String = when (t) {
    "lunar", "eve", "weekday", "term" -> t
    else -> "solar"
}

private val EMOJI_RANGES = listOf(
    0x1F000..0x1FAFF, 0x2190..0x27BF, 0x2B00..0x2BFF, 0x2600..0x27FF,
    0xFE00..0xFE0F, 0x1F1E6..0x1F1FF, 0x1F3FB..0x1F3FF
)
private val EMOJI_SINGLES = setOf(0x200D, 0x20E3, 0x3030, 0x303D, 0x00A9, 0x00AE, 0x2122)

private fun isEmojiCp(cp: Int): Boolean =
    cp in EMOJI_SINGLES || EMOJI_RANGES.any { cp in it }

fun safeEmoji(v: Any?, fallback: String = "📌"): String {
    val s = when (v) {
        null, JsonValue.Null -> ""
        is JsonValue -> v.toJsString()
        else -> v.toString()
    }
    val sb = StringBuilder()
    var i = 0
    while (i < s.length) {
        val cp = s.codePointAt(i)
        if (isEmojiCp(cp)) sb.appendCodePoint(cp)
        i += Character.charCount(cp)
    }
    var kept = sb.toString().take(8)
    if (kept.isNotEmpty() && kept.last().isHighSurrogate()) kept = kept.dropLast(1)
    return kept.ifEmpty { fallback }
}

private fun cleanPerson(o: JsonValue?): Person? {
    if (o !is JsonValue.Obj) return null
    val nameNode = o["name"]
    val name = jsTrim(if (nameNode == null || nameNode is JsonValue.Null) "" else nameNode.toJsString()).take(60)
    if (name.isEmpty()) return null
    val rawT = o["type"]
    val type = normType(if (!rawT.truthy()) "solar" else rawT.toJsString())
    val mRaw = o["m"].toJsNumber()
    val dRaw = o["d"].toJsNumber()
    if (!mRaw.isFinite() || !dRaw.isFinite()) return null
    val m = Math.floor(mRaw + 0.5).toInt()
    val d = Math.floor(dRaw + 0.5).toInt()
    if (m !in 1..12 || d !in 1..31) return null
    val yv = o["y"].toJsNumber()
    val y = if (yv.isFinite() && yv >= 1900 && yv <= 2100) Math.floor(yv + 0.5).toInt() else null
    val idNode = o["id"]
    val id = (idNode as? JsonValue.Str)?.value?.takeIf { it.isNotEmpty() } ?: uid()
    val relNode = o["rel"]
    val noteNode = o["note"]
    return Person(
        id = id, name = name, type = type, m = m, d = d,
        leap = type == "lunar" && o["leap"].truthy(),
        rel = jsTrim(if (relNode == null || relNode is JsonValue.Null) "" else relNode.toJsString()).take(20),
        y = y,
        note = jsTrim(if (noteNode == null || noteNode is JsonValue.Null) "" else noteNode.toJsString()).take(120)
    )
}

private fun cleanCustom(o: JsonValue?): CustomFest? {
    if (o !is JsonValue.Obj) return null
    val nameNode = o["name"]
    val name = jsTrim(if (nameNode == null || nameNode is JsonValue.Null) "" else nameNode.toJsString()).take(60)
    if (name.isEmpty()) return null
    val rawT = o["type"]
    val type = normType(if (!rawT.truthy()) "solar" else rawT.toJsString())
    val mRaw = o["m"].toJsNumber()
    val dRaw = o["d"].toJsNumber()
    if (!mRaw.isFinite() || !dRaw.isFinite()) return null
    val m = Math.floor(mRaw + 0.5).toInt()
    val d = Math.floor(dRaw + 0.5).toInt()
    if (m !in 1..12 || d !in 1..31) return null
    val idNode = o["id"]
    val id = (idNode as? JsonValue.Str)?.value?.takeIf { it.isNotEmpty() } ?: uid()
    return CustomFest(
        id = id, name = name, type = type, m = m, d = d,
        leap = type == "lunar" && o["leap"].truthy(),
        emoji = safeEmoji(o["emoji"], "📌")
    )
}

fun sanitizePeople(arr: JsonValue?): List<Person> {
    if (arr !is JsonValue.Arr) return emptyList()
    val out = ArrayList<Person>()
    val seen = HashSet<String>()
    for (item in arr.list) {
        val r = cleanPerson(item) ?: continue
        if (!seen.add(r.id)) continue
        out.add(r)
        if (out.size >= 5000) break
    }
    return out
}

fun sanitizeCustoms(arr: JsonValue?): List<CustomFest> {
    if (arr !is JsonValue.Arr) return emptyList()
    val out = ArrayList<CustomFest>()
    val seen = HashSet<String>()
    for (item in arr.list) {
        val r = cleanCustom(item) ?: continue
        if (!seen.add(r.id)) continue
        out.add(r)
        if (out.size >= 2000) break
    }
    return out
}

/** 对应旧版 loadDB：解析 localStorage 的 JSON 字符串。 */
fun loadDbFromJson(raw: String?): ShiguangDb {
    val parsed = Json.parseOrNull(raw) as? JsonValue.Obj ?: return ShiguangDb.default()
    val s = parsed["settings"]
    return ShiguangDb(
        v = 1,
        people = sanitizePeople(parsed["people"]),
        customs = sanitizeCustoms(parsed["customs"]),
        settings = AppSettings(
            lead = if (s is JsonValue.Obj) clampLead(s["lead"]) else 7,
            off = sanitizeOff(if (s is JsonValue.Obj) s["off"] else null)
        )
    )
}

sealed class ImportOutcome {
    data class Ok(val db: ShiguangDb, val peopleCount: Int, val customsCount: Int) : ImportOutcome()
    data class Error(val message: String) : ImportOutcome()
}

fun importBackupJson(current: ShiguangDb, raw: String, merge: Boolean): ImportOutcome {
    val d = Json.parseOrNull(raw)
    if (d !is JsonValue.Obj) return ImportOutcome.Error("格式不对，检查一下")
    if (d["people"] !is JsonValue.Arr) return ImportOutcome.Error("没找到生日数据")
    val cleanP = sanitizePeople(d["people"])
    val cleanC = sanitizeCustoms(d["customs"])
    if (cleanP.isEmpty() && cleanC.isEmpty()) return ImportOutcome.Error("备份里没有可导入的记录")
    return if (!merge) {
        val settingsNode = d["settings"]
        val lead = when (settingsNode) {
            null -> 7
            JsonValue.Null -> clampLead(JsonValue.Null) // JS: d.settings && d.settings.lead -> null -> Number(null)=0
            is JsonValue.Obj -> clampLead(settingsNode["lead"])
            else -> 7
        }
        val off = if (settingsNode is JsonValue.Obj) sanitizeOff(settingsNode["off"]) else emptyList()
        ImportOutcome.Ok(
            ShiguangDb(v = 1, people = cleanP, customs = cleanC, settings = AppSettings(lead, off)),
            cleanP.size, cleanC.size
        )
    } else {
        val pList = current.people.toMutableList()
        val ids = HashSet(pList.map { it.id })
        for (p in cleanP) if (ids.add(p.id)) pList.add(p)
        val cList = current.customs.toMutableList()
        val cids = HashSet(cList.map { it.id })
        for (c in cleanC) if (cids.add(c.id)) cList.add(c)
        ImportOutcome.Ok(current.copy(people = pList, customs = cList), cleanP.size, cleanC.size)
    }
}

/* ==================== 批量文字解析 ==================== */

private val CN_MONTH = mapOf(
    "正" to 1, "一" to 1, "二" to 2, "三" to 3, "四" to 4, "五" to 5, "六" to 6,
    "七" to 7, "八" to 8, "九" to 9, "十" to 10, "冬" to 11, "十一" to 11, "腊" to 12, "十二" to 12
)
private val CN_DAY = mapOf(
    "初一" to 1, "初二" to 2, "初三" to 3, "初四" to 4, "初五" to 5, "初六" to 6, "初七" to 7, "初八" to 8, "初九" to 9, "初十" to 10,
    "十一" to 11, "十二" to 12, "十三" to 13, "十四" to 14, "十五" to 15, "十六" to 16, "十七" to 17, "十八" to 18, "十九" to 19, "二十" to 20,
    "廿一" to 21, "廿二" to 22, "廿三" to 23, "廿四" to 24, "廿五" to 25, "廿六" to 26, "廿七" to 27, "廿八" to 28, "廿九" to 29, "三十" to 30,
    "二十一" to 21, "二十二" to 22, "二十三" to 23, "二十四" to 24, "二十五" to 25, "二十六" to 26, "二十七" to 27, "二十八" to 28, "二十九" to 29
)

private val RE_SEG_SPLIT = Regex("[\\n\\r;；,，、|]+")
private val RE_LUNAR_KW = Regex("农历|阴历|旧历|老历")
private val RE_LEAP_KW = Regex("闰")
private val RE_FULL_DATE = Regex("((?:18|19|20)\\d{2})\\s*[年\\-\\/\\.]\\s*(\\d{1,2})\\s*[月\\-\\/\\.]\\s*(\\d{1,2})")
private val RE_MD_DATE = Regex("(\\d{1,2})\\s*[月\\-\\/\\.]\\s*(\\d{1,2})\\s*日?")
// JS 的 \b 只把 [A-Za-z0-9_] 视为单词字符；Java 默认 \b 会把汉字也当成单词字符，因此显式写 ASCII 边界
private val RE_COMPACT = Regex("(?<![A-Za-z0-9_])(\\d{4})(\\d{2})(\\d{2})(?![A-Za-z0-9_])")
private val RE_CN_LUNAR = Regex(
    "(闰)?\\s*(十二|十一|正|冬|腊|[一二三四五六七八九十])\\s*月\\s*(初[一二三四五六七八九十]|廿[一二三四五六七八九]|三十|二十[一二三四五六七八九]?|十[一二三四五六七八九]?)"
)
private val RE_NAME_WORDS = Regex("农历|阴历|旧历|老历|公历|阳历|生日|出生|闰月|闰")
private val RE_NAME_BRACKETS = Regex("[()（）【】\\[\\]:：\\-—·]")
private val RE_NAME_NUMS = Regex("\\d+\\s*[年月日号]?")
private val RE_NAME_SPACES = Regex("\\s+")
private val RE_NAME_TAIL = Regex("[\\s日月号]+$")

fun parsePeopleText(txt: String): List<Person> {
    val out = ArrayList<Person>()
    for (seg in txt.split(RE_SEG_SPLIT)) {
        var s = seg.trim()
        if (s.isEmpty()) continue
        var lunar = RE_LUNAR_KW.containsMatchIn(s)
        var leap = RE_LEAP_KW.containsMatchIn(s)
        var y: Int? = null
        var m = 0
        var d = 0

        val mm1 = RE_FULL_DATE.find(s)
        val mm2 = RE_MD_DATE.find(s)
        val mm3 = RE_COMPACT.find(s)
        val mm4 = RE_CN_LUNAR.find(s)

        when {
            mm1 != null -> {
                y = mm1.groupValues[1].toInt()
                m = mm1.groupValues[2].toInt()
                d = mm1.groupValues[3].toInt()
                s = s.replaceFirst(mm1.value, " ")
            }
            mm2 != null -> {
                m = mm2.groupValues[1].toInt()
                d = mm2.groupValues[2].toInt()
                s = s.replaceFirst(mm2.value, " ")
            }
            mm3 != null -> {
                y = mm3.groupValues[1].toInt()
                m = mm3.groupValues[2].toInt()
                d = mm3.groupValues[3].toInt()
                s = s.replaceFirst(mm3.value, " ")
            }
            mm4 != null -> {
                if (mm4.groupValues[1].isNotEmpty()) leap = true
                lunar = true
                m = CN_MONTH[mm4.groupValues[2]] ?: 0
                d = CN_DAY[mm4.groupValues[3]] ?: 0
                s = s.replaceFirst(mm4.value, " ")
            }
            else -> continue
        }

        if (m !in 1..12 || d < 1) continue
        val maxD = if (lunar) 30 else solarMonthDays(y ?: 2000, m)
        if (d > maxD) d = maxD

        var name = RE_NAME_WORDS.replace(s, " ")
        name = RE_NAME_BRACKETS.replace(name, " ")
        name = RE_NAME_NUMS.replace(name, " ")
        name = RE_NAME_SPACES.replace(name, " ").trim()
        name = jsTrim(RE_NAME_TAIL.replace(name, "").trim())
        if (name.isEmpty()) name = "未命名"
        if (d !in 1..31) continue
        out.add(
            Person(
                id = uid(), name = name, rel = "",
                type = if (lunar) "lunar" else "solar",
                y = if (y != null && y > 1900 && y <= 2100) y else null,
                m = m, d = d, leap = lunar && leap, note = ""
            )
        )
    }
    return out
}

/* ==================== 表单校验（对应 readPersonForm / readFestForm） ==================== */

fun validatePersonForm(
    id: String?, name: String, rel: String, type: String, year: Int?,
    month: Int, day: Int, leap: Boolean, note: String
): Pair<Person?, String?> {
    val nm = jsTrim(name)
    if (nm.isEmpty()) return Pair(null, "先填个名字吧")
    val t = if (type == "lunar") "lunar" else "solar"
    if (month !in 1..12) return Pair(null, "请选择月份")
    if (t == "solar") {
        val max = solarMonthDays(year ?: 2000, month)
        if (day < 1 || day > max) return Pair(null, "公历 ${month} 月没有 ${day} 日")
    } else {
        if (year != null) {
            val isL = leapMonth(year) == month && leap
            val dm = if (isL) leapDays(year) else monthDays(year, month)
            if (day > dm) return Pair(null, "农历 $year 年 ${month} 月只有 $dm 天")
        }
        if (day !in 1..30) return Pair(null, "农历日期应在 1–30 之间")
    }
    return Pair(
        Person(
            id = id ?: uid(), name = nm, rel = jsTrim(rel), type = t,
            y = year, m = month, d = day,
            leap = t == "lunar" && leap, note = jsTrim(note)
        ), null
    )
}

fun validateCustomForm(
    id: String?, name: String, emoji: String, type: String, month: Int, day: Int, leap: Boolean
): Pair<CustomFest?, String?> {
    val nm = jsTrim(name)
    if (nm.isEmpty()) return Pair(null, "先填个名字吧")
    val t = if (type == "lunar") "lunar" else "solar"
    if (month !in 1..12) return Pair(null, "请选择月份")
    if (t == "solar") {
        if (day < 1 || day > solarMonthDays(2000, month)) return Pair(null, "公历 ${month} 月没有 ${day} 日")
    } else if (day !in 1..30) {
        return Pair(null, "农历日期应在 1–30 之间")
    }
    return Pair(
        CustomFest(
            id = id ?: uid(), name = nm, emoji = safeEmoji(emoji, "📌"),
            type = t, m = month, d = day, leap = t == "lunar" && leap
        ), null
    )
}

/* ==================== 日历 ICS 导出 ==================== */

fun icsEsc(s: String?): String = (s ?: "")
    .replace("\\", "\\\\")
    .replace(";", "\\;")
    .replace(",", "\\,")
    .replace("\r\n", "\n")
    .replace("\r", "\n")
    .replace("\n", "\\n")

fun foldLine(line: String): String {
    val out = ArrayList<String>()
    val cur = StringBuilder()
    var len = 0
    var i = 0
    while (i < line.length) {
        val cp = line.codePointAt(i)
        val piece = String(Character.toChars(cp))
        val b = piece.toByteArray(Charsets.UTF_8).size
        if (len + b > 70 && cur.isNotEmpty()) {
            out.add(cur.toString())
            cur.setLength(0)
            cur.append(piece)
            len = b
        } else {
            cur.append(piece)
            len += b
        }
        i += Character.charCount(cp)
    }
    out.add(cur.toString())
    return out.joinToString("\r\n ")
}

fun encodeURIComponent(s: String): String {
    val safe = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_.!~*'()"
    val sb = StringBuilder()
    for (b in s.toByteArray(Charsets.UTF_8)) {
        val c = b.toInt() and 0xff
        val ch = c.toChar()
        if (c < 128 && ch in safe) sb.append(ch)
        else sb.append('%').append(c.toString(16).uppercase(Locale.ROOT).padStart(2, '0'))
    }
    return sb.toString()
}

private fun icsDateStr(d: DateInfo): String = "${d.year}${pad2(d.month)}${pad2(d.day)}"

fun buildICS(db: ShiguangDb, today: DateInfo = todayDate(), nowMillis: Long = System.currentTimeMillis()): String {
    val startY = today.year
    val lines = mutableListOf(
        "BEGIN:VCALENDAR", "VERSION:2.0", "PRODID:-//ShiGuang//BirthFest//CN",
        "CALSCALE:GREGORIAN", "METHOD:PUBLISH", "X-WR-CALNAME:拾光 生日与节日"
    )
    val sdf = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.ROOT).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val dtst = sdf.format(java.util.Date(nowMillis))
    val evs = buildEvents(db, today)
    for (y in startY..(startY + 9)) {
        for (e in evs) {
            val all = occurrencesInYear(e.type, e.m, e.d, e.leap, e.week, e.wd, e.n, y)
            if (all.isEmpty()) continue
            val d = all[0]
            if (dayDiff(today, d) < 0) continue
            val ll = solar2lunar(d.year, d.month, d.day)
            val title: String
            val desc: String
            if (e.kind == "birth") {
                title = "${e.name} 生日 🎂"
                val a = ageTextForIcs(e, d)
                var descB = birthSubText(e.person)
                if (a.isNotEmpty()) descB += (if (descB.isNotEmpty()) " · " else "") + a
                if (ll != null) {
                    val lt = "农历${ll.text}"
                    if (!descB.contains(lt)) descB += (if (descB.isNotEmpty()) " · " else "") + lt
                }
                desc = descB
            } else {
                title = "${safeEmoji(e.emoji)} ${e.name}"
                desc = (if (e.type == "lunar" || e.type == "eve") "农历节日" else "节日") + (if (ll != null) " · 农历${ll.text}" else "")
            }
            val endD = d.plusDays(1)
            lines.add("BEGIN:VEVENT")
            lines.add("UID:sg-${encodeURIComponent(e.key)}-$y@shiguang.local")
            lines.add("DTSTAMP:$dtst")
            lines.add("DTSTART;VALUE=DATE:${icsDateStr(d)}")
            lines.add("DTEND;VALUE=DATE:${icsDateStr(endD)}")
            lines.add("SUMMARY:${icsEsc(title)}")
            lines.add("DESCRIPTION:${icsEsc(desc)}")
            lines.add("BEGIN:VALARM")
            lines.add("TRIGGER:PT9H")
            lines.add("ACTION:DISPLAY")
            lines.add("DESCRIPTION:${icsEsc(title)}")
            lines.add("END:VALARM")
            lines.add("END:VEVENT")
        }
    }
    lines.add("END:VCALENDAR")
    return lines.joinToString("\r\n", transform = ::foldLine) + "\r\n"
}
