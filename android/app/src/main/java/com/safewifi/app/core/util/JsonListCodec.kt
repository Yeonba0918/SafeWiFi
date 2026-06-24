package com.safewifi.app.core.util

object JsonListCodec {
    fun encode(values: List<String>): String {
        return values.joinToString(prefix = "[", postfix = "]") { value ->
            "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n") + "\""
        }
    }

    fun decode(json: String): List<String> {
        val source = json.trim()
        if (source.length < 2 || source.first() != '[' || source.last() != ']') return emptyList()
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inString = false
        var escaping = false

        for (ch in source.drop(1).dropLast(1)) {
            when {
                escaping -> {
                    current.append(if (ch == 'n') '\n' else ch)
                    escaping = false
                }
                ch == '\\' && inString -> escaping = true
                ch == '"' -> {
                    if (inString) {
                        result += current.toString()
                        current.clear()
                    }
                    inString = !inString
                }
                inString -> current.append(ch)
            }
        }
        return result
    }
}
