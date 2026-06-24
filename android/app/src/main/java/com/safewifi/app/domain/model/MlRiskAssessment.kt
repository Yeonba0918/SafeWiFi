package com.safewifi.app.domain.model

data class MlRiskAssessment(
    val label: String,
    val probability: Double,
    val topSignals: List<String>
)
