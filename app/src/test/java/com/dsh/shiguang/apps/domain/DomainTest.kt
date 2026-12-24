package com.dsh.shiguang.apps.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainTest {

    @Test
    fun lunarAnchorsAndInvalidInputs() {
        assertEquals("正月初一", solar2lunar(1900, 1, 31)?.text)
        assertNull(solar2lunar(1900, 1, 1))
        assertNull(solar2lunar(1900, 1, 30))
        assertNotNull(solar2lunar(1900, 1, 31))

        assertNull(solar2lunar(2026, 2, 31))
        assertNull(solar2lunar(2026, 13, 1))
        assertNull(solar2lunar(1899, 12, 31))
        assertNull(solar2lunar(2101, 1, 1))

        assertEquals(11, leapMonth(2033))
        assertEquals(SolarDate(2033, 12, 22), lunar2solar(2033, 11, 1, true))
        assertEquals(SolarDate(2033, 1, 31), lunar2solar(2033, 1, 1, false))
        assertEquals(SolarDate(1996, 7, 16), lunar2solar(1996, 6, 1, false))
        assertEquals(SolarDate(2060, 4, 30), lunar2solar(2060, 4, 1, false))
        assertEquals(4, leapMonth(2020))
        assertEquals(2, leapMonth(2023))
        assertEquals(6, leapMonth(2025))
    }

    @Test
    fun lunarRoundTripAcrossCentury() {
        var count = 0
        val bad = ArrayList<String>()
        for (y in 1901..2099) {
            for (m in 1..12) {
                val dm = solarMonthDays(y, m)
                for (d in listOf(1, 15, dm)) {
                    val l = solar2lunar(y, m, d)
                    if (l == null) {
                        bad.add("$y-$m-$d → null")
                        continue
                    }
                    val b = lunar2solar(l.lYear, l.lMonth, l.lDay, l.isLeap)
                    count++
                    if (b == null || b.y != y || b.m != m || b.d != d) {
                        bad.add("$y-$m-$d → ${l.text} → $b")
                    }
                }
            }
        }
        assertTrue("失败样本: ${bad.take(10)}", bad.isEmpty())
        assertEquals(7164, count)
    }

    @Test
    fun solarTermsAndWeekdayAndEve() {
        assertEquals(5, getTerm(2026, 7))
        assertEquals(4, getTerm(2025, 7))
        assertEquals(22, getTerm(2026, 24))
        assertEquals(-1, getTerm(2101, 7))
        assertEquals(-1, getTerm(2026, 25))

        assertEquals(DateInfo(2026, 4, 5), occSolarYear("term", 0, 0, 0, 0, 7, 2026))
        assertEquals(DateInfo(2026, 5, 10), occSolarYear("weekday", 5, 0, 2, 0, 0, 2026))
        assertEquals(DateInfo(2026, 6, 21), occSolarYear("weekday", 6, 0, 3, 0, 0, 2026))

        // 除夕 = 当年春节前一天，且必须落在公历 year 内
        val eve = occurrencesInYear("eve", 0, 0, false, year = 2026)
        assertEquals(1, eve.size)
        val ny = lunar2solar(2026, 1, 1, false)!!
        assertEquals(DateInfo(ny.y, ny.m, ny.d).plusDays(-1), eve[0])
    }

    @Test
    fun eventBuildAndLeapDayBirthday() {
        val today = DateInfo(2025, 1, 1)
        val db = ShiguangDb(
            people = listOf(Person("leap", "闰日", "solar", 2, 29, y = 2000)),
            customs = listOf(CustomFest("c1", "纪念日", "lunar", 8, 15, emoji = "🎊")),
            settings = AppSettings(lead = 7, off = listOf("chunjie"))
        )
        val evs = buildEvents(db, today)
        val birth = evs.first { it.kind == "birth" }
        assertEquals(DateInfo(2025, 2, 28), birth.next)
        assertTrue(evs.none { it.key == "h:chunjie" })
        assertTrue(evs.any { it.key == "c1" || it.key == "c:c1" })
        assertTrue(evs.zipWithNext().all { (a, b) -> a.next <= b.next })
        assertEquals("将满 25 岁", ageText(birth, today))
        assertEquals("今天满 25 岁", ageText(birth.copy(next = today), today))
        assertEquals("今天", leftText(0))
        assertEquals("明天", leftText(1))
        assertEquals("后天", leftText(2))
        assertEquals("15 天", leftText(15))
    }

    private fun dbWithPerson(name: String, m: Int, d: Int, y: Int? = null) = ShiguangDb(
        people = listOf(Person("a", name, "solar", m, d, y = y))
    )

    @Test
    fun icsEscapingInjectionAndLineLength() {
        val today = DateInfo(2026, 1, 1)
        val ics1 = buildICS(dbWithPerson("张三,李四;王五\\赵六", 3, 5), today, 1700000000000L)
        val sum1 = ics1.split("\r\n").first { it.startsWith("SUMMARY:") && it.contains("张三") }
        assertTrue(sum1.contains("\\,"))
        assertTrue(sum1.contains("\\;"))
        assertTrue(sum1.contains("\\\\"))

        fun countEvents(s: String) = s.split("\r\n").count { it == "BEGIN:VEVENT" }
        val baseCount = countEvents(buildICS(ShiguangDb.default(), today))
        val attackName = "A\r\nEND:VEVENT\r\nBEGIN:VEVENT\r\nSUMMARY:HACKED\r\nEND:VEVENT\r\nBEGIN:VEVENT\r\nSUMMARY:A"
        val ics2 = buildICS(dbWithPerson(attackName, 6, 8), today)
        val lines2 = ics2.split("\r\n")
        assertEquals(0, lines2.count { it == "SUMMARY:HACKED" })
        assertEquals(baseCount + 10, countEvents(ics2))
        assertTrue(lines2.filter { it.contains("HACKED") }.all { it.contains("\\n") })

        val ics3 = buildICS(dbWithPerson("测试", 6, 8), today)
        assertTrue(ics3.startsWith("BEGIN:VCALENDAR"))
        assertTrue(ics3.trimEnd().endsWith("END:VCALENDAR"))
        val unfolded = ics3.replace("\r\n ", "")
        assertEquals(unfolded.countSub("BEGIN:VEVENT"), unfolded.countSub("END:VEVENT"))
        assertTrue(ics3.split("\r\n").all { it.toByteArray(Charsets.UTF_8).size <= 75 })
        assertTrue(ics3.contains("TRIGGER:PT9H"))
        assertTrue(ics3.contains("UID:sg-p%3Aa-2026@shiguang.local"))
    }

    private fun String.countSub(sub: String): Int = split(sub).size - 1

    @Test
    fun sanitizationRules() {
        val dirty = Json.parse(
            """[{"id":"ok1","name":"好人","type":"solar","m":3,"d":5},
               {"id":null,"name":{"a":1},"m":"abc","d":-5},
               {"name":"","m":1,"d":1},
               {"name":"越界月","type":"solar","m":99,"d":1},
               "not-an-object", null]"""
        )
        val c = sanitizePeople(dirty)
        assertEquals(1, c.size)
        assertEquals("好人", c[0].name)

        val cc = sanitizeCustoms(Json.parse("""[{"id":"c1","name":"节日","emoji":"<img src=x onerror=alert(1)>","type":"solar","m":5,"d":1}]"""))
        assertEquals(1, cc.size)
        assertFalse(cc[0].emoji.any { it == '<' || it == '>' || it == '=' })

        assertEquals(7, clampLead(JsonValue.Str("xxx")))
        assertEquals(0, clampLead(JsonValue.Num(-5.0)))
        assertEquals(365, clampLead(JsonValue.Num(9999.0)))
        assertEquals(0, clampLead(JsonValue.Null))
        assertEquals(emptyList<String>(), sanitizeOff(JsonValue.Str("notarray")))
        assertEquals(
            listOf("chunjie"),
            sanitizeOff(JsonValue.Arr(mutableListOf(JsonValue.Str("chunjie"), JsonValue.Str("not-real"), JsonValue.Num(123.0))))
        )

        assertEquals("🎂", safeEmoji("🎂"))
        assertEquals("📌", safeEmoji("<script>alert(1)</script>"))
        assertEquals("📌", safeEmoji(""))
        // 原版 JS .slice(0, 8) 按 UTF-16 码元截断（👨‍👩‍👧 正好 8 个码元）
        assertEquals("👨‍👩‍👧", safeEmoji("👨‍👩‍👧‍👦"))
        assertEquals("🎂🎂🎂🎂", safeEmoji("🎂🎂🎂🎂🎂"))

        val ids = HashSet<String>()
        repeat(20000) { ids.add(uid()) }
        assertEquals(20000, ids.size)
    }

    @Test
    fun parsePeopleTextCases() {
        val r = parsePeopleText("奶奶 农历1948-06-12\n爷爷 1945-09-03\n妈妈 5月12日")
        assertEquals(3, r.size)
        assertEquals(Triple("lunar", 6, 12), Triple(r[0].type, r[0].m, r[0].d))
        assertEquals("奶奶", r[0].name)
        assertEquals(1948, r[0].y)

        val r2 = parsePeopleText("爸爸 19900512")
        assertEquals(1, r2.size)
        assertEquals(1990, r2[0].y)
        assertEquals(5, r2[0].m)
        assertEquals(12, r2[0].d)
        assertEquals("爸爸", r2[0].name)

        // 紧挨汉字无空格时，JS 的 \b 也能识别紧凑日期
        val r2b = parsePeopleText("爸爸19900512")
        assertEquals(1, r2b.size)
        assertEquals(1990, r2b[0].y)

        assertEquals(0, parsePeopleText("").size)
        assertEquals(0, parsePeopleText("完全没有任何日期").size)

        val r3 = parsePeopleText("某某 二月三十")
        assertEquals(1, r3.size)
        assertEquals("lunar", r3[0].type)
        assertEquals(2, r3[0].m)
        assertEquals(30, r3[0].d)

        val r4 = parsePeopleText("奶奶 农历闰六月初八")
        assertEquals(1, r4.size)
        assertTrue(r4[0].leap)
        assertEquals(6, r4[0].m)
        assertEquals(8, r4[0].d)
        assertEquals("奶奶", r4[0].name)

        val r5 = parsePeopleText("外婆 腊月廿三")
        assertEquals(1, r5.size)
        assertEquals(12, r5[0].m)
        assertEquals(23, r5[0].d)
        assertEquals("外婆", r5[0].name)
    }

    @Test
    fun jsonBackupRoundTripAndLegacyLoad() {
        val db = ShiguangDb(
            people = listOf(
                Person("p1", "奶奶", "lunar", 6, 12, leap = false, rel = "奶奶", y = 1948, note = "爱吃蛋黄酥"),
                Person("p2", "闰月宝宝", "lunar", 4, 1, leap = true, y = null)
            ),
            customs = listOf(CustomFest("c1", "纪念日", "solar", 10, 1, emoji = "🎊")),
            settings = AppSettings(lead = 14, off = listOf("shengdan"))
        )
        val pretty = db.toJson(indent = 1)
        assertTrue(pretty.startsWith("{\n \"v\": 1,"))
        val loaded = loadDbFromJson(pretty)
        assertEquals(db, loaded)

        // 旧版 localStorage 格式（settings.theme 存在、缺字段容忍、脏数据剔除）
        val legacy = """{"v":1,"people":[{"id":"a","name":"妈妈","type":"solar","m":5,"d":12,"leap":false,"rel":"妈妈","y":1968,"note":""}],"customs":[],"settings":{"lead":30,"off":["qingren"],"theme":{"blur":1,"float":1,"glass":1,"swipe":1}}}"""
        val ldb = loadDbFromJson(legacy)
        assertEquals(1, ldb.people.size)
        assertEquals("妈妈", ldb.people[0].name)
        assertEquals(30, ldb.settings.lead)
        assertEquals(listOf("qingren"), ldb.settings.off)
        assertEquals(ShiguangDb.default(), loadDbFromJson("not json"))
    }

    @Test
    fun importBackupOverwriteAndMerge() {
        val current = ShiguangDb(
            people = listOf(Person("same", "旧名字", "solar", 1, 1), Person("keep", "保留", "solar", 2, 2)),
            settings = AppSettings(lead = 14, off = listOf("qingren"))
        )
        val backup = """{"v":1,"people":[{"id":"same","name":"新名字","type":"solar","m":3,"d":3},{"id":"new","name":"新增","type":"lunar","m":8,"d":15}],"customs":[{"id":"cc","name":"纪念","emoji":"🌟","m":7,"d":7}],"settings":{"lead":3,"off":[]}}"""

        val overwrite = importBackupJson(current, backup, merge = false) as ImportOutcome.Ok
        assertEquals(2, overwrite.db.people.size)
        assertEquals("新名字", overwrite.db.people.first { it.id == "same" }.name)
        assertEquals(3, overwrite.db.settings.lead)

        val merged = importBackupJson(current, backup, merge = true) as ImportOutcome.Ok
        assertEquals(3, merged.db.people.size)
        assertEquals("旧名字", merged.db.people.first { it.id == "same" }.name)
        assertEquals(14, merged.db.settings.lead)
        assertEquals(listOf("qingren"), merged.db.settings.off)

        assertTrue(importBackupJson(current, "bad", false) is ImportOutcome.Error)
        assertTrue(importBackupJson(current, """{"customs":[]}""", false) is ImportOutcome.Error)
        assertTrue(importBackupJson(current, """{"people":[]}""", false) is ImportOutcome.Error)
    }

    @Test
    fun formValidationRules() {
        val (p1, e1) = validatePersonForm(null, " ", "", "solar", null, 1, 1, false, "")
        assertNull(p1)
        assertEquals("先填个名字吧", e1)

        val (p2, e2) = validatePersonForm(null, "爸爸", "", "solar", 2023, 2, 29, false, "")
        assertNull(p2)
        assertEquals("公历 2 月没有 29 日", e2)

        val (p3, e3) = validatePersonForm(null, "爸爸", "爸爸", "solar", 2024, 2, 29, false, "")
        assertNotNull(p3)
        assertNull(e3)

        val leapLen2020 = leapDays(2020)
        val (p4, e4) = validatePersonForm(null, "奶奶", "", "lunar", 2020, 4, leapLen2020, true, "")
        assertNotNull(p4)
        assertNull(e4)
        assertTrue(p4!!.leap)
        if (leapLen2020 < 30) {
            val (_, e4b) = validatePersonForm(null, "奶奶", "", "lunar", 2020, 4, 30, true, "")
            assertEquals("农历 2020 年 4 月只有 $leapLen2020 天", e4b)
        }

        // 非闰月的年份月份勾了闰月，lunar2solar 会自动退化为非闰月（与原版一致）
        val (p5, e5) = validatePersonForm(null, "测试", "", "lunar", 2024, 5, 1, true, "")
        assertNotNull(p5)
        assertNull(e5)

        val (c1, ce1) = validateCustomForm(null, "纪念日", "<script>", "solar", 5, 20, false)
        assertNotNull(c1)
        assertNull(ce1)
        assertEquals("📌", c1!!.emoji)
    }

    @Test
    fun stringCoercionMatchesJsEdgeCases() {
        assertEquals(0, JsonValue.Str("").toJsNumber().toInt())
        assertTrue(JsonValue.Obj().toJsNumber().isNaN())
        assertEquals("[object Object]", JsonValue.Obj().toJsString())
        val round = Json.parse("""{"people":[{"id":"x","name":"测试","type":"lunar","m":"8","d":"15","y":"1980","leap":true}],"customs":[]}""")!!
        val db = loadDbFromJson(Json.stringify(round))
        assertEquals(1, db.people.size)
        assertEquals(1980, db.people[0].y)
        assertTrue(db.people[0].leap)
    }

    @Test
    fun lunar30SmallMonthFallsBackToMonthEndAndNeverPast() {
        val today = DateInfo(2026, 12, 24)
        // 2027、2028 年农历六月都只有 29 天，没有六月三十
        assertEquals(29, monthDays(2027, 6))
        assertEquals(29, monthDays(2028, 6))
        assertNull(lunar2solar(2027, 6, 30, false))

        // 小月落到当月廿九：2027 年六月廿九 = 公历 2027-08-01（周日）
        assertEquals(DateInfo(2027, 8, 1), occLunarYear("lunar", 6, 30, false, 2027))
        assertEquals(DateInfo(2028, 8, 19), occLunarYear("lunar", 6, 30, false, 2028))
        // 大月仍是三十：2029 年六月三十 = 公历 2029-08-09
        assertEquals(DateInfo(2029, 8, 9), occLunarYear("lunar", 6, 30, false, 2029))

        val p = Person("dj", "大伯", "lunar", 6, 30, leap = false, rel = "大伯", y = 1970)
        val db = ShiguangDb(people = listOf(p), settings = AppSettings(lead = 7, off = BUILTIN_IDS.toList()))
        val ev = buildEvents(db, today).first { it.kind == "birth" }
        assertEquals(DateInfo(2027, 8, 1), ev.next)
        assertEquals(220, dayDiff(today, ev.next))
        assertEquals("将满 57 岁", ageText(ev, today))
        assertTrue(isLunarMonthEndFallback(ev))

        val ev2029 = buildEvents(db, DateInfo(2029, 1, 1)).first { it.kind == "birth" }
        assertEquals(DateInfo(2029, 8, 9), ev2029.next)
        assertFalse(isLunarMonthEndFallback(ev2029))

        // 全盘扫描：任意农历月/日/闰月标记与任意起始日期，下一次日期都 >= 今天
        val start = DateInfo(2025, 1, 1).epochDay
        for (offset in 0L until 2200L step 7L) {
            val t = DateInfo.fromEpochDay(start + offset)
            for (m in 1..12) {
                for (d in listOf(1, 15, 29, 30)) {
                    for (lp in listOf(false, true)) {
                        val nx = nextDateOf("lunar", m, d, lp, today = t)
                        assertTrue("出现过去或空的下一次: m=$m d=$d lp=$lp today=$t -> $nx", nx != null && nx >= t)
                    }
                }
            }
        }
    }
}
