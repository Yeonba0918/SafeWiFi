package com.safewifi.app.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safewifi.app.AppContainer
import com.safewifi.app.core.permissions.PermissionManager
import com.safewifi.app.core.settings.BarrierFreeSettings
import com.safewifi.app.core.settings.SettingsRepository
import com.safewifi.app.data.db.dao.RiskCheckDao
import com.safewifi.app.data.db.dao.SecurityGuideDao
import com.safewifi.app.data.db.entities.RiskCheckEntity
import com.safewifi.app.data.db.entities.SecurityGuideEntity
import com.safewifi.app.data.official.OfficialWifiRepository
import com.safewifi.app.data.wifi.ApRisk
import com.safewifi.app.data.wifi.ScanProgress
import com.safewifi.app.data.wifi.WifiScanRepository
import com.safewifi.app.domain.model.OfficialWifi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ScanUiState(
    val isScanning: Boolean = false,
    val statusMessage: String = "검사를 시작할 준비가 되었습니다.",
    val currentAttempt: Int = 0,
    val totalAttempts: Int = 3,
    val scanSessionId: Long? = null,
    val apRisks: List<ApRisk> = emptyList(),
    val messages: List<String> = emptyList(),
    val error: String? = null
)

class SafeWifiViewModel(
    private val permissionManager: PermissionManager,
    private val settingsRepository: SettingsRepository,
    private val officialWifiRepository: OfficialWifiRepository,
    private val wifiScanRepository: WifiScanRepository,
    securityGuideDao: SecurityGuideDao,
    private val riskCheckDao: RiskCheckDao
) : ViewModel() {
    var permissionGranted by mutableStateOf(false)
        private set

    var locationServiceEnabled by mutableStateOf(false)
        private set

    var scanUiState by mutableStateOf(ScanUiState())
        private set

    var selectedRisk by mutableStateOf<RiskDisplay?>(null)
        private set

    val settings: StateFlow<BarrierFreeSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BarrierFreeSettings()
    )

    val officialWifis: StateFlow<List<OfficialWifi>> = officialWifiRepository.observeOfficialWifis().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val guides: StateFlow<List<SecurityGuideEntity>> = securityGuideDao.observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val history: StateFlow<List<RiskCheckEntity>> = riskCheckDao.observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        refreshPermissionState()
    }

    fun requiredRuntimePermissions(): Array<String> = permissionManager.runtimePermissions()

    fun refreshPermissionState() {
        permissionGranted = permissionManager.hasScanPermissions()
        locationServiceEnabled = permissionManager.isLocationServiceEnabled()
    }

    fun startScan(captivePortalReported: Boolean, sensitiveLoginRequested: Boolean) {
        if (scanUiState.isScanning) return
        refreshPermissionState()
        if (!permissionGranted) {
            scanUiState = scanUiState.copy(error = "권한을 먼저 허용해 주세요.")
            return
        }
        if (!locationServiceEnabled) {
            scanUiState = scanUiState.copy(error = "위치 서비스를 켠 뒤 다시 시도해 주세요.")
            return
        }

        viewModelScope.launch {
            runCatching {
                wifiScanRepository.startScan(
                    captivePortalReported = captivePortalReported,
                    sensitiveLoginRequested = sensitiveLoginRequested
                ).collect { progress ->
                    scanUiState = when (progress) {
                        ScanProgress.Started -> ScanUiState(
                            isScanning = true,
                            statusMessage = "주변 Wi-Fi 검사를 시작합니다.",
                            totalAttempts = 3
                        )
                        is ScanProgress.Step -> scanUiState.copy(
                            isScanning = true,
                            statusMessage = progress.message,
                            currentAttempt = progress.attempt,
                            totalAttempts = progress.totalAttempts,
                            error = null
                        )
                        is ScanProgress.Failed -> scanUiState.copy(
                            isScanning = false,
                            statusMessage = "검사를 완료하지 못했습니다.",
                            error = progress.message
                        )
                        is ScanProgress.Finished -> {
                            selectedRisk = progress.apRisks.firstOrNull()?.toRiskDisplay()
                            ScanUiState(
                                isScanning = false,
                                statusMessage = "검사가 완료되었습니다.",
                                currentAttempt = 3,
                                totalAttempts = 3,
                                scanSessionId = progress.scanSessionId,
                                apRisks = progress.apRisks,
                                messages = progress.messages,
                                error = null
                            )
                        }
                    }
                }
            }.onFailure { throwable ->
                scanUiState = scanUiState.copy(
                    isScanning = false,
                    statusMessage = "검사를 완료하지 못했습니다.",
                    error = throwable.message ?: "알 수 없는 오류가 발생했습니다."
                )
            }
        }
    }

    fun selectRisk(apRisk: ApRisk) {
        selectedRisk = apRisk.toRiskDisplay()
    }

    fun selectHistory(item: RiskCheckEntity) {
        selectedRisk = item.toRiskDisplay()
    }

    fun setLargeText(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setLargeText(enabled) }
    }

    fun setEasyExplanation(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setEasyExplanation(enabled) }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHighContrast(enabled) }
    }

    fun setVoiceGuide(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setVoiceGuide(enabled) }
    }

    fun deleteHistorySession(scanSessionId: Long) {
        viewModelScope.launch {
            riskCheckDao.deleteBySession(scanSessionId)
            if (selectedRisk != null) {
                selectedRisk = null
            }
        }
    }

    fun deleteAllHistory() {
        viewModelScope.launch {
            riskCheckDao.deleteAll()
            selectedRisk = null
        }
    }
}

class SafeWifiViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SafeWifiViewModel(
            permissionManager = container.permissionManager,
            settingsRepository = container.settingsRepository,
            officialWifiRepository = container.officialWifiRepository,
            wifiScanRepository = container.wifiScanRepository,
            securityGuideDao = container.database.securityGuideDao(),
            riskCheckDao = container.database.riskCheckDao()
        ) as T
    }
}
