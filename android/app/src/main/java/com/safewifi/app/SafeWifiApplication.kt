package com.safewifi.app

import android.app.Application
import com.safewifi.app.core.permissions.PermissionManager
import com.safewifi.app.core.settings.SettingsRepository
import com.safewifi.app.core.util.CaptivePortalDetector
import com.safewifi.app.core.util.DeviceEnvironment
import com.safewifi.app.data.db.SafeWifiDatabase
import com.safewifi.app.data.location.LocationProvider
import com.safewifi.app.data.official.MockOfficialWifiRepository
import com.safewifi.app.data.official.SecurityGuideSeeder
import com.safewifi.app.data.security.MockExternalSignalRepository
import com.safewifi.app.data.wifi.WifiScanRepository
import com.safewifi.app.data.wifi.WifiScanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SafeWifiApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        applicationScope.launch {
            container.officialWifiRepository.seedIfNeeded()
            container.securityGuideSeeder.seedIfNeeded()
        }
    }
}

class AppContainer(application: Application) {
    val database: SafeWifiDatabase = SafeWifiDatabase.create(application)
    val permissionManager = PermissionManager(application)
    val settingsRepository = SettingsRepository(application)
    val officialWifiRepository = MockOfficialWifiRepository(database.officialWifiDao())
    val externalSignalRepository = MockExternalSignalRepository(DeviceEnvironment.isProbablyEmulator())
    private val locationProvider = LocationProvider(application)
    val securityGuideSeeder = SecurityGuideSeeder(database.securityGuideDao())
    private val captivePortalDetector = CaptivePortalDetector(application)
    private val wifiScanner = WifiScanner(application, permissionManager)

    val wifiScanRepository = WifiScanRepository(
        wifiScanner = wifiScanner,
        wifiScanDao = database.wifiScanDao(),
        apFingerprintDao = database.apFingerprintDao(),
        riskCheckDao = database.riskCheckDao(),
        officialWifiRepository = officialWifiRepository,
        externalSignalRepository = externalSignalRepository,
        locationProvider = locationProvider,
        captivePortalDetector = captivePortalDetector
    )
}
