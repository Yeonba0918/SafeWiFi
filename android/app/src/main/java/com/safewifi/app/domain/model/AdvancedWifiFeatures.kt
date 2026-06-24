package com.safewifi.app.domain.model

data class AdvancedWifiFeatures(
    val channelWidth: Int? = null,
    val centerFrequency0: Int? = null,
    val centerFrequency1: Int? = null,
    val wifiStandard: String? = null,
    val is80211mcResponder: Boolean? = null,
    val isPasspointNetwork: Boolean? = null,
    val informationElementCount: Int? = null,
    val informationElementIdSignature: String? = null,
    val vendorOuiSummary: String? = null
) {
    fun shortRadioSummary(): String {
        return listOfNotNull(
            channelWidth?.let { "폭 ${channelWidthLabel(it)}" },
            centerFrequency0?.takeIf { it > 0 }?.let { "중심 $it MHz" },
            wifiStandard,
            is80211mcResponder?.let { if (it) "FTM 지원" else "FTM 미지원" }
        ).joinToString(" · ")
    }

    private fun channelWidthLabel(value: Int): String {
        return when (value) {
            0 -> "20 MHz"
            1 -> "40 MHz"
            2 -> "80 MHz"
            3 -> "160 MHz"
            4 -> "80+80 MHz"
            5 -> "320 MHz"
            else -> "코드 $value"
        }
    }
}
