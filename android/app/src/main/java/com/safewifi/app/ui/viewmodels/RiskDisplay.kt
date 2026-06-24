package com.safewifi.app.ui.viewmodels

import com.safewifi.app.core.util.JsonListCodec
import com.safewifi.app.data.db.entities.RiskCheckEntity
import com.safewifi.app.data.wifi.ApRisk
import com.safewifi.app.domain.model.MlRiskAssessment

data class RiskDisplay(
    val ssid: String,
    val bssid: String,
    val score: Int,
    val level: String,
    val reasons: List<String>,
    val recommendations: List<String>,
    val rssi: Int? = null,
    val frequency: Int? = null,
    val capabilities: String? = null,
    val informationElementHash: String? = null,
    val radioSummary: String? = null,
    val ieProfile: String? = null,
    val vendorOuiSummary: String? = null,
    val mlAssessment: MlRiskAssessment? = null
)

fun ApRisk.toRiskDisplay(): RiskDisplay = RiskDisplay(
    ssid = ap.ssid,
    bssid = ap.bssid,
    score = risk.score,
    level = risk.level,
    reasons = risk.reasons,
    recommendations = risk.recommendations,
    rssi = ap.rssi,
    frequency = ap.frequency,
    capabilities = ap.capabilities,
    informationElementHash = ap.informationElementHash,
    radioSummary = ap.advanced.shortRadioSummary().takeIf { it.isNotBlank() },
    ieProfile = ap.advanced.informationElementIdSignature,
    vendorOuiSummary = ap.advanced.vendorOuiSummary,
    mlAssessment = risk.mlAssessment
)

fun RiskCheckEntity.toRiskDisplay(): RiskDisplay = RiskDisplay(
    ssid = ssid,
    bssid = bssid,
    score = riskScore,
    level = riskLevel,
    reasons = JsonListCodec.decode(reasonsJson),
    recommendations = JsonListCodec.decode(recommendationsJson)
)
