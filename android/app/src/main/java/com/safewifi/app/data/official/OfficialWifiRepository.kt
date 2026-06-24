package com.safewifi.app.data.official

import com.safewifi.app.domain.model.OfficialWifi
import kotlinx.coroutines.flow.Flow

interface OfficialWifiRepository {
    fun observeOfficialWifis(): Flow<List<OfficialWifi>>
    fun searchOfficialWifis(query: String): Flow<List<OfficialWifi>>
    suspend fun getOfficialWifisNear(latitude: Double? = null, longitude: Double? = null): List<OfficialWifi>
    suspend fun seedIfNeeded()
}
