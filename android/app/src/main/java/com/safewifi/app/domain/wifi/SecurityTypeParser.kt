package com.safewifi.app.domain.wifi

import com.safewifi.app.domain.model.SecurityType

object SecurityTypeParser {
    fun parse(capabilities: String?): SecurityType {
        val caps = capabilities.orEmpty().uppercase()
        if (caps.isBlank() || caps == "[ESS]") return SecurityType.OPEN

        return when {
            caps.contains("EAP") || caps.contains("802.1X") -> SecurityType.ENTERPRISE
            caps.contains("SAE") || caps.contains("OWE") || caps.contains("WPA3") || caps.contains("SUITE_B_192") -> SecurityType.WPA3
            caps.contains("WPA2") || caps.contains("RSN") -> SecurityType.WPA2
            caps.contains("WPA") -> SecurityType.WPA
            caps.contains("WEP") -> SecurityType.WEP
            !caps.contains("PRIVACY") -> SecurityType.OPEN
            else -> SecurityType.UNKNOWN
        }
    }

    fun parseSecurityTypeName(value: String?): SecurityType {
        val normalized = value.orEmpty().trim().uppercase()
        return when {
            normalized == "OPEN" || normalized == "NONE" -> SecurityType.OPEN
            normalized == "WEP" -> SecurityType.WEP
            normalized == "WPA" -> SecurityType.WPA
            normalized == "WPA2" -> SecurityType.WPA2
            normalized == "WPA3" -> SecurityType.WPA3
            normalized.contains("EAP") || normalized.contains("ENTERPRISE") -> SecurityType.ENTERPRISE
            else -> SecurityType.UNKNOWN
        }
    }
}
