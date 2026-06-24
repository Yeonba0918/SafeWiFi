package com.safewifi.app.data.official

import com.safewifi.app.data.db.dao.OfficialWifiDao
import com.safewifi.app.data.db.toDomain
import com.safewifi.app.data.db.toEntity
import com.safewifi.app.domain.model.OfficialWifi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MockOfficialWifiRepository(
    private val officialWifiDao: OfficialWifiDao
) : OfficialWifiRepository {
    override fun observeOfficialWifis(): Flow<List<OfficialWifi>> {
        return officialWifiDao.observeAll().map { items -> items.map { it.toDomain() } }
    }

    override fun searchOfficialWifis(query: String): Flow<List<OfficialWifi>> {
        return if (query.isBlank()) {
            observeOfficialWifis()
        } else {
            officialWifiDao.search(query).map { items -> items.map { it.toDomain() } }
        }
    }

    override suspend fun getOfficialWifisNear(latitude: Double?, longitude: Double?): List<OfficialWifi> {
        // 현재 버전은 오프라인 샘플 저장소입니다. Data.go.kr 연동 시 이 인터페이스만 교체하면 됩니다.
        return OfficialWifiLocationFilter.filterNear(
            items = officialWifiDao.getAll().map { it.toDomain() },
            latitude = latitude,
            longitude = longitude
        )
    }

    override suspend fun seedIfNeeded() {
        if (officialWifiDao.count() > 0) return
        officialWifiDao.insertAll(sampleRecords.map { it.toEntity() })
    }

    private val sampleRecords = listOf(
        OfficialWifi(
            ssid = "Public WiFi Free",
            locationName = "공공장소 샘플",
            address = "대한민국 공공장소",
            provider = "Mock Public Wi-Fi",
            latitude = 37.5665,
            longitude = 126.9780,
            securityType = "OPEN",
            dataDate = "2026-06-12"
        ),
        OfficialWifi(
            ssid = "SEOUL_Secure",
            locationName = "서울 보안 Wi-Fi 샘플",
            address = "서울특별시",
            provider = "Seoul Mock",
            latitude = 37.5665,
            longitude = 126.9780,
            securityType = "WPA2",
            dataDate = "2026-06-12"
        ),
        OfficialWifi(
            ssid = "Daejeon_Free_WiFi",
            locationName = "대전 공공 Wi-Fi 샘플",
            address = "대전광역시",
            provider = "Daejeon Mock",
            latitude = 36.3504,
            longitude = 127.3845,
            securityType = "OPEN",
            dataDate = "2026-06-12"
        ),
        OfficialWifi(
            ssid = "Korea_Free_WiFi",
            locationName = "전국 공공 Wi-Fi 샘플",
            address = "대한민국",
            provider = "Korea Mock",
            latitude = null,
            longitude = null,
            securityType = "OPEN",
            dataDate = "2026-06-12"
        )
    )
}
