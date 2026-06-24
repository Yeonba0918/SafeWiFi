package com.safewifi.app.data.official

import com.safewifi.app.domain.model.OfficialWifi
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object OfficialWifiLocationFilter {
    private const val EARTH_RADIUS_METERS = 6_371_000.0

    fun filterNear(
        items: List<OfficialWifi>,
        latitude: Double?,
        longitude: Double?,
        radiusMeters: Double = 20_000.0
    ): List<OfficialWifi> {
        if (latitude == null || longitude == null) return items

        val nationwide = items.filter { it.latitude == null || it.longitude == null }
        val nearby = items.filter { wifi ->
            val itemLatitude = wifi.latitude ?: return@filter false
            val itemLongitude = wifi.longitude ?: return@filter false
            distanceMeters(latitude, longitude, itemLatitude, itemLongitude) <= radiusMeters
        }

        if (nearby.isEmpty()) return items
        return (nearby + nationwide).distinctBy { it.ssid to it.locationName }
    }

    fun distanceMeters(
        firstLatitude: Double,
        firstLongitude: Double,
        secondLatitude: Double,
        secondLongitude: Double
    ): Double {
        val dLat = Math.toRadians(secondLatitude - firstLatitude)
        val dLon = Math.toRadians(secondLongitude - firstLongitude)
        val lat1 = Math.toRadians(firstLatitude)
        val lat2 = Math.toRadians(secondLatitude)
        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_METERS * c
    }
}
