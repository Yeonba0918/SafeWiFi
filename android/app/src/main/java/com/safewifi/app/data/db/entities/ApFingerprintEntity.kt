package com.safewifi.app.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ap_fingerprints",
    indices = [Index("ssid"), Index(value = ["ssid", "bssid"])]
)
data class ApFingerprintEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ssid: String,
    val bssid: String,
    val oui: String,
    val securityType: String,
    val frequency: Int,
    val avgRssi: Double,
    val rssiVariance: Double,
    val informationElementHash: String?,
    val locationGroup: String?,
    val trusted: Boolean,
    val createdAt: Long
)
