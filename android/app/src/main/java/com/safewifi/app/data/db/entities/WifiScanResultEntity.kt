package com.safewifi.app.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wifi_scan_results",
    indices = [Index("scanSessionId"), Index(value = ["ssid", "bssid"])]
)
data class WifiScanResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scanSessionId: Long,
    val ssid: String,
    val bssid: String,
    val oui: String,
    val capabilities: String,
    val frequency: Int,
    val rssi: Int,
    val timestamp: Long,
    val informationElementHash: String?,
    val scannedAt: Long
)
