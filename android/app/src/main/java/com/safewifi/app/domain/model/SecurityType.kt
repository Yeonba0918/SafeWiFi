package com.safewifi.app.domain.model

enum class SecurityType(val label: String) {
    OPEN("OPEN"),
    WEP("WEP"),
    WPA("WPA"),
    WPA2("WPA2"),
    WPA3("WPA3"),
    ENTERPRISE("EAP/Enterprise"),
    UNKNOWN("UNKNOWN");

    val isSecure: Boolean
        get() = this != OPEN && this != UNKNOWN
}
