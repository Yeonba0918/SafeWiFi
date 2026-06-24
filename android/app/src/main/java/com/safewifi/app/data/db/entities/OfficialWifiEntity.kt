package com.safewifi.app.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "official_wifi")
data class OfficialWifiEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ssid: String,
    val locationName: String,
    val address: String,
    val provider: String,
    val latitude: Double?,
    val longitude: Double?,
    val securityType: String?,
    val dataDate: String?
)
