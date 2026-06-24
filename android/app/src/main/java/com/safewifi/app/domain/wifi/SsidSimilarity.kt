package com.safewifi.app.domain.wifi

import kotlin.math.max
import kotlin.math.min

enum class SsidSimilarityClass {
    EXACT,
    SIMILAR,
    DIFFERENT
}

data class SsidSimilarityResult(
    val classification: SsidSimilarityClass,
    val ratio: Double
)

object SsidSimilarity {
    private val removable = Regex("[\\s_\\-.]+")

    fun normalize(ssid: String): String {
        return ssid.lowercase().replace(removable, "")
    }

    fun isExact(a: String, b: String): Boolean = normalize(a) == normalize(b)

    fun classify(a: String, b: String): SsidSimilarityResult {
        val first = normalize(a)
        val second = normalize(b)
        if (first.isBlank() || second.isBlank()) {
            return SsidSimilarityResult(SsidSimilarityClass.DIFFERENT, 0.0)
        }
        if (first == second) {
            return SsidSimilarityResult(SsidSimilarityClass.EXACT, 1.0)
        }

        val containsBased = first.length >= 4 && second.length >= 4 &&
            (first.contains(second) || second.contains(first))
        val ratio = similarityRatio(first, second)
        val classification = if (containsBased || ratio >= 0.78) {
            SsidSimilarityClass.SIMILAR
        } else {
            SsidSimilarityClass.DIFFERENT
        }
        return SsidSimilarityResult(classification, ratio)
    }

    fun similarityRatio(a: String, b: String): Double {
        val first = normalize(a)
        val second = normalize(b)
        val maxLength = max(first.length, second.length)
        if (maxLength == 0) return 1.0
        return 1.0 - levenshtein(first, second).toDouble() / maxLength.toDouble()
    }

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)

        for (i in 1..a.length) {
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = min(
                    min(current[j - 1] + 1, previous[j] + 1),
                    previous[j - 1] + cost
                )
            }
            val swap = previous
            previous = current
            current = swap
        }
        return previous[b.length]
    }
}
