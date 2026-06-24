package com.safewifi.app.domain.model

data class RiskResult(
    val score: Int,
    val level: String,
    val reasons: List<String>,
    val recommendations: List<String>,
    val mlAssessment: MlRiskAssessment? = null
)
