package com.safewifi.app.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "risk_checks",
    indices = [Index("scanSessionId"), Index(value = ["ssid", "bssid"])]
)
data class RiskCheckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scanSessionId: Long,
    val ssid: String,
    val bssid: String,
    val riskScore: Int,
    val riskLevel: String,
    val reasonsJson: String,
    val recommendationsJson: String,
    val checkedAt: Long
)
