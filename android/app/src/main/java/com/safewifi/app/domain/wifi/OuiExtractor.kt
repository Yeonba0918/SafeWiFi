package com.safewifi.app.domain.wifi

object OuiExtractor {
    private val bssidPattern = Regex("^[0-9a-fA-F]{2}(:[0-9a-fA-F]{2}){5}$")

    fun extract(bssid: String): String {
        val trimmed = bssid.trim()
        if (!bssidPattern.matches(trimmed)) return "UNKNOWN"
        return trimmed.uppercase().split(":").take(3).joinToString(":")
    }
}
