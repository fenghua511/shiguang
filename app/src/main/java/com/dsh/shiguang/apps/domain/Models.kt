package com.dsh.shiguang.apps.domain

data class Person(
    val id: String,
    val name: String,
    val type: String = "solar",
    val m: Int,
    val d: Int,
    val leap: Boolean = false,
    val rel: String = "",
    val y: Int? = null,
    val note: String = ""
)

data class CustomFest(
    val id: String,
    val name: String,
    val type: String = "solar",
    val m: Int,
    val d: Int,
    val leap: Boolean = false,
    val emoji: String = "📌"
)

data class AppSettings(
    val lead: Int = 7,
    val off: List<String> = emptyList()
)

data class ShiguangDb(
    val v: Int = 1,
    val people: List<Person> = emptyList(),
    val customs: List<CustomFest> = emptyList(),
    val settings: AppSettings = AppSettings()
) {
    fun toJsonValue(): JsonValue.Obj {
        val peopleArr = JsonValue.Arr(people.map { p ->
            val m = LinkedHashMap<String, JsonValue>()
            m["id"] = JsonValue.Str(p.id)
            m["name"] = JsonValue.Str(p.name)
            m["type"] = JsonValue.Str(p.type)
            m["m"] = JsonValue.Num(p.m.toDouble())
            m["d"] = JsonValue.Num(p.d.toDouble())
            m["leap"] = JsonValue.Bool(p.leap)
            m["rel"] = JsonValue.Str(p.rel)
            m["y"] = p.y?.let { JsonValue.Num(it.toDouble()) } ?: JsonValue.Null
            m["note"] = JsonValue.Str(p.note)
            JsonValue.Obj(m)
        }.toMutableList())
        val customArr = JsonValue.Arr(customs.map { c ->
            val m = LinkedHashMap<String, JsonValue>()
            m["id"] = JsonValue.Str(c.id)
            m["name"] = JsonValue.Str(c.name)
            m["type"] = JsonValue.Str(c.type)
            m["m"] = JsonValue.Num(c.m.toDouble())
            m["d"] = JsonValue.Num(c.d.toDouble())
            m["leap"] = JsonValue.Bool(c.leap)
            m["emoji"] = JsonValue.Str(c.emoji)
            JsonValue.Obj(m)
        }.toMutableList())
        val offArr = JsonValue.Arr(settings.off.map { JsonValue.Str(it) }.toMutableList())
        val theme = LinkedHashMap<String, JsonValue>()
        theme["blur"] = JsonValue.Num(1.0)
        theme["float"] = JsonValue.Num(1.0)
        theme["glass"] = JsonValue.Num(1.0)
        theme["swipe"] = JsonValue.Num(1.0)
        val settingsObj = LinkedHashMap<String, JsonValue>()
        settingsObj["lead"] = JsonValue.Num(settings.lead.toDouble())
        settingsObj["off"] = offArr
        settingsObj["theme"] = JsonValue.Obj(theme)
        val root = LinkedHashMap<String, JsonValue>()
        root["v"] = JsonValue.Num(v.toDouble())
        root["people"] = peopleArr
        root["customs"] = customArr
        root["settings"] = JsonValue.Obj(settingsObj)
        return JsonValue.Obj(root)
    }

    fun toJson(indent: Int = 0): String = Json.stringify(toJsonValue(), indent)

    companion object {
        fun default(): ShiguangDb = ShiguangDb()
    }
}

data class BuiltinFest(
    val id: String,
    val name: String,
    val emoji: String,
    val type: String,
    val m: Int = 0,
    val d: Int = 0,
    val week: Int = 0,
    val wd: Int = 0,
    val n: Int = 0
)

val BUILTIN: List<BuiltinFest> = listOf(
    BuiltinFest("yuandan", "元旦", "🎉", "solar", m = 1, d = 1),
    BuiltinFest("qingren", "情人节", "💐", "solar", m = 2, d = 14),
    BuiltinFest("funv", "妇女节", "🌷", "solar", m = 3, d = 8),
    BuiltinFest("qingming", "清明节", "🌿", "term", n = 7),
    BuiltinFest("laodong", "劳动节", "🛠", "solar", m = 5, d = 1),
    BuiltinFest("muqin", "母亲节", "🌹", "weekday", m = 5, week = 2, wd = 0),
    BuiltinFest("ertong", "儿童节", "🎈", "solar", m = 6, d = 1),
    BuiltinFest("fuqin", "父亲节", "👔", "weekday", m = 6, week = 3, wd = 0),
    BuiltinFest("jiaoshi", "教师节", "📚", "solar", m = 9, d = 10),
    BuiltinFest("guoqing", "国庆节", "🇨🇳", "solar", m = 10, d = 1),
    BuiltinFest("shengdan", "圣诞节", "🎄", "solar", m = 12, d = 25),
    BuiltinFest("chunjie", "春节", "🧧", "lunar", m = 1, d = 1),
    BuiltinFest("yuanxiao", "元宵节", "🏮", "lunar", m = 1, d = 15),
    BuiltinFest("longtai", "龙抬头", "🐉", "lunar", m = 2, d = 2),
    BuiltinFest("duanwu", "端午节", "🍙", "lunar", m = 5, d = 5),
    BuiltinFest("qixi", "七夕", "🌌", "lunar", m = 7, d = 7),
    BuiltinFest("zhongyuan", "中元节", "🕯️", "lunar", m = 7, d = 15),
    BuiltinFest("zhongqiu", "中秋节", "🥮", "lunar", m = 8, d = 15),
    BuiltinFest("chongyang", "重阳节", "🌾", "lunar", m = 9, d = 9),
    BuiltinFest("laba", "腊八节", "🥣", "lunar", m = 12, d = 8),
    BuiltinFest("xiaonian", "小年", "🧹", "lunar", m = 12, d = 23),
    BuiltinFest("chuxi", "除夕", "🧨", "eve")
)

val BUILTIN_IDS: Set<String> = BUILTIN.map { it.id }.toSet()

val RELS = listOf(
    "爸爸", "妈妈", "爷爷", "奶奶", "外公", "外婆", "老公",
    "老婆", "儿子", "女儿", "哥哥", "姐姐", "弟弟", "妹妹"
)

val AVATAR_COLORS = listOf(
    "#c9542e", "#b0742f", "#9c7a3c", "#8a6f4e", "#6f8a6a", "#5f7f8c", "#8c6f8c", "#a85f6b"
)

data class CalEvent(
    val key: String,
    val kind: String, // "birth" | "fest"
    val name: String,
    val emoji: String,
    val type: String,
    val m: Int,
    val d: Int,
    val leap: Boolean = false,
    val week: Int = 0,
    val wd: Int = 0,
    val n: Int = 0,
    val person: Person? = null,
    val custom: CustomFest? = null,
    val isCustom: Boolean = false,
    val next: DateInfo
) {
    val id: String get() = key.substringAfter(':')
}

fun avColorHex(name: String): String {
    var h = 0
    for (ch in name) h = (h * 31 + ch.code) % 9973
    return AVATAR_COLORS[h % AVATAR_COLORS.size]
}
