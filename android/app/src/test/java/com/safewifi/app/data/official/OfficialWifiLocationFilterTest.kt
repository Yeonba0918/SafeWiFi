package com.safewifi.app.data.official

import com.safewifi.app.domain.model.OfficialWifi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfficialWifiLocationFilterTest {
    @Test
    fun filtersNearbyRecordsAndKeepsNationwideRecords() {
        val result = OfficialWifiLocationFilter.filterNear(
            items = listOf(
                OfficialWifi(
                    ssid = "SEOUL_Secure",
                    locationName = "서울",
                    address = "서울",
                    provider = "Mock",
                    latitude = 37.5665,
                    longitude = 126.9780
                ),
                OfficialWifi(
                    ssid = "Daejeon_Free_WiFi",
                    locationName = "대전",
                    address = "대전",
                    provider = "Mock",
                    latitude = 36.3504,
                    longitude = 127.3845
                ),
                OfficialWifi(
                    ssid = "Korea_Free_WiFi",
                    locationName = "전국",
                    address = "대한민국",
                    provider = "Mock",
                    latitude = null,
                    longitude = null
                )
            ),
            latitude = 37.5665,
            longitude = 126.9780
        )

        assertEquals(listOf("SEOUL_Secure", "Korea_Free_WiFi"), result.map { it.ssid })
    }

    @Test
    fun returnsAllRecordsWhenLocationIsUnavailable() {
        val result = OfficialWifiLocationFilter.filterNear(
            items = listOf(
                OfficialWifi(ssid = "A", locationName = "서울", address = "서울", provider = "Mock"),
                OfficialWifi(ssid = "B", locationName = "대전", address = "대전", provider = "Mock")
            ),
            latitude = null,
            longitude = null
        )

        assertEquals(2, result.size)
    }

    @Test
    fun fallsBackToAllRecordsWhenNoNearbyOfficialRecordExists() {
        val result = OfficialWifiLocationFilter.filterNear(
            items = listOf(
                OfficialWifi(
                    ssid = "SEOUL_Secure",
                    locationName = "서울",
                    address = "서울",
                    provider = "Mock",
                    latitude = 37.5665,
                    longitude = 126.9780
                ),
                OfficialWifi(
                    ssid = "Daejeon_Free_WiFi",
                    locationName = "대전",
                    address = "대전",
                    provider = "Mock",
                    latitude = 36.3504,
                    longitude = 127.3845
                )
            ),
            latitude = 35.1796,
            longitude = 129.0756
        )

        assertEquals(2, result.size)
    }

    @Test
    fun distanceBetweenSeoulAndDaejeonIsLargeEnoughForFiltering() {
        val distance = OfficialWifiLocationFilter.distanceMeters(
            firstLatitude = 37.5665,
            firstLongitude = 126.9780,
            secondLatitude = 36.3504,
            secondLongitude = 127.3845
        )

        assertTrue(distance > 100_000.0)
    }
}
