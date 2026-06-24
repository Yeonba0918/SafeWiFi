package com.safewifi.app.data.db

import com.safewifi.app.core.util.JsonListCodec
import com.safewifi.app.data.db.entities.ApFingerprintEntity
import com.safewifi.app.data.db.entities.OfficialWifiEntity
import com.safewifi.app.data.db.entities.RiskCheckEntity
import com.safewifi.app.data.db.entities.WifiScanResultEntity
import com.safewifi.app.domain.model.ApFingerprint
import com.safewifi.app.domain.model.OfficialWifi
import com.safewifi.app.domain.model.RiskResult
import com.safewifi.app.domain.model.WifiAp

fun OfficialWifiEntity.toDomain(): OfficialWifi = OfficialWifi(
    id = id,
    ssid = ssid,
    locationName = locationName,
    address = address,
    provider = provider,
    latitude = latitude,
    longitude = longitude,
    securityType = securityType,
    dataDate = dataDate
)

fun OfficialWifi.toEntity(): OfficialWifiEntity = OfficialWifiEntity(
    id = id,
    ssid = ssid,
    locationName = locationName,
    address = address,
    provider = provider,
    latitude = latitude,
    longitude = longitude,
    securityType = securityType,
    dataDate = dataDate
)

fun WifiScanResultEntity.toDomain(): WifiAp = WifiAp(
    ssid = ssid,
    bssid = bssid,
    oui = oui,
    capabilities = capabilities,
    frequency = frequency,
    rssi = rssi,
    timestamp = timestamp,
    informationElementHash = informationElementHash,
    scannedAt = scannedAt
)

fun WifiAp.toEntity(scanSessionId: Long): WifiScanResultEntity = WifiScanResultEntity(
    scanSessionId = scanSessionId,
    ssid = ssid,
    bssid = bssid,
    oui = oui,
    capabilities = capabilities,
    frequency = frequency,
    rssi = rssi,
    timestamp = timestamp,
    informationElementHash = informationElementHash,
    scannedAt = scannedAt
)

fun ApFingerprintEntity.toDomain(): ApFingerprint = ApFingerprint(
    id = id,
    ssid = ssid,
    bssid = bssid,
    oui = oui,
    securityType = securityType,
    frequency = frequency,
    avgRssi = avgRssi,
    rssiVariance = rssiVariance,
    informationElementHash = informationElementHash,
    locationGroup = locationGroup,
    trusted = trusted,
    createdAt = createdAt
)

fun ApFingerprint.toEntity(): ApFingerprintEntity = ApFingerprintEntity(
    id = id,
    ssid = ssid,
    bssid = bssid,
    oui = oui,
    securityType = securityType,
    frequency = frequency,
    avgRssi = avgRssi,
    rssiVariance = rssiVariance,
    informationElementHash = informationElementHash,
    locationGroup = locationGroup,
    trusted = trusted,
    createdAt = createdAt
)

fun RiskResult.toEntity(scanSessionId: Long, ap: WifiAp, checkedAt: Long): RiskCheckEntity {
    return RiskCheckEntity(
        scanSessionId = scanSessionId,
        ssid = ap.ssid,
        bssid = ap.bssid,
        riskScore = score,
        riskLevel = level,
        reasonsJson = JsonListCodec.encode(reasons),
        recommendationsJson = JsonListCodec.encode(recommendations),
        checkedAt = checkedAt
    )
}
