package com.safewifi.app.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat

class LocationProvider(private val context: Context) {
    fun getLastKnownLocation(): LocationSnapshot {
        val now = System.currentTimeMillis()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return LocationSnapshot(
                latitude = null,
                longitude = null,
                accuracyMeters = null,
                provider = null,
                collectedAt = now,
                message = "위치 권한이 없어 공식 AP 위치 필터는 전체 목록 기준으로 수행했습니다."
            )
        }

        val manager = context.getSystemService(LocationManager::class.java)
            ?: return LocationSnapshot(null, null, null, null, now, "위치 서비스를 확인할 수 없어 공식 AP 전체 목록을 사용했습니다.")

        val location = runCatching {
            manager.getProviders(true)
                .mapNotNull { provider -> manager.getLastKnownLocation(provider) }
                .maxByOrNull(Location::getTime)
        }.getOrNull()

        return if (location != null) {
            LocationSnapshot(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracyMeters = location.accuracy,
                provider = location.provider,
                collectedAt = now,
                message = "현재 위치 근처 공식 AP 목록을 우선 비교했습니다."
            )
        } else {
            LocationSnapshot(
                latitude = null,
                longitude = null,
                accuracyMeters = null,
                provider = null,
                collectedAt = now,
                message = "최근 위치가 없어 공식 AP 전체 목록을 사용했습니다."
            )
        }
    }
}
