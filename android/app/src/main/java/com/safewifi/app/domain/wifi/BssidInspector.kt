package com.safewifi.app.domain.wifi

object BssidInspector {
    private val bssidPattern = Regex("^[0-9a-fA-F]{2}(:[0-9a-fA-F]{2}){5}$")

    fun isValid(bssid: String): Boolean = bssidPattern.matches(bssid.trim())

    fun isLocallyAdministered(bssid: String): Boolean {
        val firstOctet = firstOctet(bssid) ?: return false
        return firstOctet and 0x02 != 0
    }

    fun isMulticastOrGroupAddress(bssid: String): Boolean {
        val firstOctet = firstOctet(bssid) ?: return false
        return firstOctet and 0x01 != 0
    }

    private fun firstOctet(bssid: String): Int? {
        if (!isValid(bssid)) return null
        return bssid.substringBefore(":").toIntOrNull(16)
    }
}
