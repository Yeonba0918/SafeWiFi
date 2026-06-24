package com.safewifi.app.data.wifi

import com.safewifi.app.core.util.CaptivePortalDetector
import com.safewifi.app.core.util.DeviceEnvironment
import com.safewifi.app.data.db.dao.ApFingerprintDao
import com.safewifi.app.data.db.dao.RiskCheckDao
import com.safewifi.app.data.db.dao.WifiScanDao
import com.safewifi.app.data.db.toDomain
import com.safewifi.app.data.db.toEntity
import com.safewifi.app.data.location.LocationProvider
import com.safewifi.app.data.official.OfficialWifiRepository
import com.safewifi.app.data.security.ExternalSignalRepository
import com.safewifi.app.domain.model.RiskAnalysisInput
import com.safewifi.app.domain.risk.FingerprintBuilder
import com.safewifi.app.domain.risk.RiskAnalyzer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WifiScanRepository(
    private val wifiScanner: WifiScanner,
    private val wifiScanDao: WifiScanDao,
    private val apFingerprintDao: ApFingerprintDao,
    private val riskCheckDao: RiskCheckDao,
    private val officialWifiRepository: OfficialWifiRepository,
    private val externalSignalRepository: ExternalSignalRepository,
    private val locationProvider: LocationProvider,
    private val captivePortalDetector: CaptivePortalDetector,
    private val riskAnalyzer: RiskAnalyzer = RiskAnalyzer(),
    private val fingerprintBuilder: FingerprintBuilder = FingerprintBuilder(),
    private val demoFallbackEnabled: Boolean = DeviceEnvironment.isProbablyEmulator()
) {
    fun startScan(
        captivePortalReported: Boolean,
        sensitiveLoginRequested: Boolean
    ): Flow<ScanProgress> = flow {
        val scanSessionId = System.currentTimeMillis()
        val attempts = mutableListOf<WifiScanAttempt>()
        emit(ScanProgress.Started)

        wifiScanner.runLimitedScanSession().collect { event ->
            when (event) {
                is WifiScannerEvent.AttemptFinished -> {
                    attempts += event.attempt
                    emit(
                        ScanProgress.Step(
                            attempt = event.attempt.attempt,
                            totalAttempts = event.totalAttempts,
                            message = event.attempt.message,
                            resultCount = event.attempt.results.size
                        )
                    )
                }
                is WifiScannerEvent.Failed -> {
                    emit(ScanProgress.Failed(event.message))
                    return@collect
                }
                is WifiScannerEvent.Finished -> {
                    val rawResults = event.attempts.flatMap { it.results }
                    val allResults = if (demoFallbackEnabled) {
                        DemoWifiCatalog.appendIfSparse(rawResults, System.currentTimeMillis())
                    } else {
                        rawResults
                    }
                    if (allResults.isEmpty()) {
                        emit(ScanProgress.Failed("스캔 결과가 없습니다. 권한, 위치 서비스, Wi-Fi 상태를 확인해 주세요."))
                        return@collect
                    }

                    wifiScanDao.insertAll(allResults.map { it.toEntity(scanSessionId) })

                    val aggregated = fingerprintBuilder.aggregateAccessPoints(allResults)
                    val locationSnapshot = locationProvider.getLastKnownLocation()
                    val official = officialWifiRepository.getOfficialWifisNear(
                        latitude = locationSnapshot.latitude,
                        longitude = locationSnapshot.longitude
                    )
                    val existingFingerprints = apFingerprintDao.getAll().map { it.toDomain() }
                    val rttObservations = externalSignalRepository.getRttObservations()
                    val wipsAlerts = externalSignalRepository.getWipsAlerts()
                    val captivePortalSignal = captivePortalDetector.checkStatus()
                    val checkedAt = System.currentTimeMillis()
                    val apRisks = aggregated.map { ap ->
                        val risk = riskAnalyzer.analyze(
                            RiskAnalysisInput(
                                ap = ap,
                                officialWifis = official,
                                fingerprints = existingFingerprints,
                                sessionAps = allResults,
                                rttObservations = rttObservations,
                                wipsAlerts = wipsAlerts,
                                captivePortalSignal = captivePortalSignal,
                                captivePortalReported = captivePortalReported,
                                captivePortalDetected = captivePortalSignal.detected,
                                sensitiveLoginRequested = sensitiveLoginRequested
                            )
                        )
                        ApRisk(ap = ap, risk = risk)
                    }.sortedByDescending { it.risk.score }

                    riskCheckDao.insertAll(apRisks.map { it.risk.toEntity(scanSessionId, it.ap, checkedAt) })
                    apFingerprintDao.insertAll(
                        fingerprintBuilder.buildFromScanResults(
                            results = allResults,
                            trusted = false,
                            createdAt = checkedAt
                        ).map { it.toEntity() }
                    )

                    emit(
                        ScanProgress.Finished(
                            scanSessionId = scanSessionId,
                            apRisks = apRisks,
                            messages = buildList {
                                addAll(event.attempts.map { it.message }.distinct())
                                if (demoFallbackEnabled && rawResults.distinctBy { it.ssid to it.bssid.uppercase() }.size < 3) {
                                    add("에뮬레이터/스캔 제한으로 실제 AP가 부족해 데모 AP를 추가했습니다.")
                                }
                                add(locationSnapshot.message)
                                add(captivePortalSignal.message)
                            }
                        )
                    )
                }
            }
        }
    }
}
