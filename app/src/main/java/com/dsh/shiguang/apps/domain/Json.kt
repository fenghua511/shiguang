package com.dsh.shiguang.apps.domain

/**
 * 自包含的 JSON 解析与序列化（纯 Kotlin，无 Android 依赖）。
 * 用于本地备份读写与旧 localStorage 迁移，区分「键不存在」(null) 与 JSON null (JsonValue.Null)，
 * 以便 1:1 保留旧版 JS 清洗逻辑（String(null) / Number(null) 等行为差异）。
 */
sealed class JsonValue {
    data class Obj(val map: MutableMap<String, JsonValue> = LinkedHashMap()) : JsonValue()
    data class Arr(val list: MutableList<JsonValue> = mutableListOf()) : JsonValue()
    data class Str(val value: String) : JsonValue()
    data class Num(val value: Double) : JsonValue()
    data class Bool(val value: Boolean) : JsonValue()
    data object Null : JsonValue()
}

class JsonParseException(message: String) : IllegalArgumentException(message)

operator fun JsonValue?.get(key: String): JsonValue? =
    (this as? JsonValue.Obj)?.map?.get(key)

/** JS 真值判断（用于 cleanRecord 的 !!o.leap 与 String(t || 'solar')）。 */
fun JsonValue?.truthy(): Boolean = when (this) {
    null, JsonValue.Null -> false
    is JsonValue.Bool -> value
    is JsonValue.Num -> value != 0.0 && !value.isNaN()
    is JsonValue.Str -> value.isNotEmpty()
    else -> true
}

private fun formatJsNumber(d: Double): String {
    if (d.isNaN()) return "NaN"
    if (d.isInfinite()) return if (d > 0) "Infinity" else "-Infinity"
    if (d == 0.0) return "0"
    if (d == Math.floor(d) && Math.abs(d) < 1e15) return d.toLong().toString()
    return d.toString()
}

/** JS String(x) 语义（调用方需自行处理 x == null 的三元判断，与 app.html 一致）。 */
fun JsonValue?.toJsString(): String = when (this) {
    null -> "undefined"
    JsonValue.Null -> "null"
    is JsonValue.Str -> value
    is JsonValue.Num -> formatJsNumber(value)
    is JsonValue.Bool -> value.toString()
    is JsonValue.Arr -> list.joinToString(",") { if (it is JsonValue.Obj || it is JsonValue.Arr) it.toJsString() else it.toJsString() }
    is JsonValue.Obj -> "[object Object]"
}

/** JS Number(x) 语义：Kotlin null 代表 undefined（NaN），JsonValue.Null 代表 null（0）。 */
fun JsonValue?.toJsNumber(): Double = when (this) {
    null -> Double.NaN
    JsonValue.Null -> 0.0
    is JsonValue.Bool -> if (value) 1.0 else 0.0
    is JsonValue.Num -> value
    is JsonValue.Str -> {
        val t = value.trim()
        if (t.isEmpty()) 0.0
        else if (t.startsWith("0x", ignoreCase = true) || t.startsWith("-0x", ignoreCase = true)) {
            runCatching { t.substringAfter("0x", "").ifEmpty { t.substringAfter("0X") }.toLong(16) }
                .map { if (t.startsWith("-")) -it.toDouble() else it.toDouble() }
                .getOrDefault(Double.NaN)
        } else t.toDoubleOrNull() ?: Double.NaN
    }
    else -> Double.NaN
}

/** JS Math.round：向 +∞ 方向的半数进位。 */
fun jsRound(d: Double): Long = if (!d.isFinite()) 0L else Math.floor(d + 0.5).toLong()

object Json {
    fun parse(text: String): JsonValue {
        val p = Parser(text)
        p.skipWs()
        val v = p.value(0)
        p.skipWs()
        if (p.pos != text.length) throw JsonParseException("多余内容 at ${p.pos}")
        return v
    }

    fun parseOrNull(text: String?): JsonValue? {
        if (text == null) return null
        return try { parse(text) } catch (_: Exception) { null }
    }

    fun stringify(value: JsonValue, indentStep: Int = 0): String {
        val sb = StringBuilder()
        writeValue(sb, value, indentStep.coerceIn(0, 10), 0)
        return sb.toString()
    }

    private fun writeValue(sb: StringBuilder, v: JsonValue, indent: Int, level: Int) {
        when (v) {
            JsonValue.Null -> sb.append("null")
            is JsonValue.Bool -> sb.append(v.value.toString())
            is JsonValue.Num -> sb.append(formatJsNumber(v.value))
            is JsonValue.Str -> writeString(sb, v.value)
            is JsonValue.Arr -> {
                if (v.list.isEmpty()) { sb.append("[]"); return }
                sb.append('[')
                v.list.forEachIndexed { i, item ->
                    if (i > 0) sb.append(',')
                    newlineIndent(sb, indent, level + 1)
                    writeValue(sb, item, indent, level + 1)
                }
                newlineIndent(sb, indent, level)
                sb.append(']')
            }
            is JsonValue.Obj -> {
                if (v.map.isEmpty()) { sb.append("{}"); return }
                sb.append('{')
                v.map.entries.forEachIndexed { i, (k, item) ->
                    if (i > 0) sb.append(',')
                    newlineIndent(sb, indent, level + 1)
                    writeString(sb, k)
                    sb.append(if (indent > 0) ": " else ":")
                    writeValue(sb, item, indent, level + 1)
                }
                newlineIndent(sb, indent, level)
                sb.append('}')
            }
        }
    }

    private fun newlineIndent(sb: StringBuilder, indent: Int, level: Int) {
        if (indent <= 0) return
        sb.append('\n')
        repeat(indent * level) { sb.append(' ') }
    }

    private fun writeString(sb: StringBuilder, s: String) {
        sb.append('"')
        for (ch in s) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) {
                    sb.append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                } else sb.append(ch)
            }
        }
        sb.append('"')
    }

    private class Parser(private val s: String) {
        var pos = 0

        fun skipWs() {
            while (pos < s.length && (s[pos] == ' ' || s[pos] == '\t' || s[pos] == '\n' || s[pos] == '\r')) pos++
        }

        fun value(depth: Int): JsonValue {
            if (depth > 200) throw JsonParseException("嵌套过深")
            if (pos >= s.length) throw JsonParseException("意外结束")
            return when (s[pos]) {
                '{' -> obj(depth)
                '[' -> arr(depth)
                '"' -> JsonValue.Str(str())
                't' -> { expect("true"); JsonValue.Bool(true) }
                'f' -> { expect("false"); JsonValue.Bool(false) }
                'n' -> { expect("null"); JsonValue.Null }
                else -> num()
            }
        }

        private fun expect(token: String) {
            if (!s.startsWith(token, pos)) throw JsonParseException("非法字面量 at $pos")
            pos += token.length
        }

        private fun obj(depth: Int): JsonValue.Obj {
            pos++ // {
            val map = LinkedHashMap<String, JsonValue>()
            skipWs()
            if (pos < s.length && s[pos] == '}') { pos++; return JsonValue.Obj(map) }
            while (true) {
                skipWs()
                if (pos >= s.length || s[pos] != '"') throw JsonParseException("对象键应为字符串 at $pos")
                val k = str()
                skipWs()
                if (pos >= s.length || s[pos] != ':') throw JsonParseException("缺少冒号 at $pos")
                pos++
                skipWs()
                map[k] = value(depth + 1)
                skipWs()
                if (pos >= s.length) throw JsonParseException("对象未闭合")
                when (s[pos]) {
                    ',' -> { pos++ }
                    '}' -> { pos++; return JsonValue.Obj(map) }
                    else -> throw JsonParseException("对象分隔符错误 at $pos")
                }
            }
        }

        private fun arr(depth: Int): JsonValue.Arr {
            pos++ // [
            val list = ArrayList<JsonValue>()
            skipWs()
            if (pos < s.length && s[pos] == ']') { pos++; return JsonValue.Arr(list) }
            while (true) {
                skipWs()
                list.add(value(depth + 1))
                skipWs()
                if (pos >= s.length) throw JsonParseException("数组未闭合")
                when (s[pos]) {
                    ',' -> { pos++ }
                    ']' -> { pos++; return JsonValue.Arr(list) }
                    else -> throw JsonParseException("数组分隔符错误 at $pos")
                }
            }
        }

        private fun str(): String {
            pos++ // opening "
            val sb = StringBuilder()
            while (pos < s.length) {
                val ch = s[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= s.length) throw JsonParseException("转义未闭合")
                        when (val e = s[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > s.length) throw JsonParseException("非法 unicode 转义")
                                val hex = s.substring(pos, pos + 4)
                                val code = hex.toIntOrNull(16) ?: throw JsonParseException("非法 unicode 转义 $hex")
                                sb.append(code.toChar())
                                pos += 4
                            }
                            else -> throw JsonParseException("未知转义 \\$e")
                        }
                    }
                    else -> {
                        if (ch.code < 0x20) throw JsonParseException("字符串含未转义控制符")
                        sb.append(ch)
                    }
                }
            }
            throw JsonParseException("字符串未闭合")
        }

        private fun num(): JsonValue {
            val start = pos
            if (pos < s.length && s[pos] == '-') pos++
            val digitStart = pos
            while (pos < s.length && s[pos].isDigit()) pos++
            val intDigits = s.substring(digitStart, pos)
            if (intDigits.isEmpty() || (intDigits.length > 1 && intDigits[0] == '0')) {
                throw JsonParseException("非法数字 at $start")
            }
            if (pos < s.length && s[pos] == '.') {
                pos++
                val fStart = pos
                while (pos < s.length && s[pos].isDigit()) pos++
                if (fStart == pos) throw JsonParseException("小数点后缺数字 at $start")
            }
            if (pos < s.length && (s[pos] == 'e' || s[pos] == 'E')) {
                pos++
                if (pos < s.length && (s[pos] == '+' || s[pos] == '-')) pos++
                val eStart = pos
                while (pos < s.length && s[pos].isDigit()) pos++
                if (eStart == pos) throw JsonParseException("指数缺数字 at $start")
            }
            val raw = s.substring(start, pos)
            val d = raw.toDoubleOrNull() ?: throw JsonParseException("数字无法解析 $raw")
            return JsonValue.Num(d)
        }
    }
}
