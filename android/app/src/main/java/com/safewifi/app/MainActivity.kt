package com.safewifi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safewifi.app.ui.screens.ApListScreen
import com.safewifi.app.ui.screens.GuideScreen
import com.safewifi.app.ui.screens.HistoryScreen
import com.safewifi.app.ui.screens.HomeScreen
import com.safewifi.app.ui.screens.OnboardingScreen
import com.safewifi.app.ui.screens.RiskResultScreen
import com.safewifi.app.ui.screens.ScanScreen
import com.safewifi.app.ui.screens.SettingsScreen
import com.safewifi.app.ui.theme.SafeWifiTheme
import com.safewifi.app.ui.viewmodels.SafeWifiViewModel
import com.safewifi.app.ui.viewmodels.SafeWifiViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as SafeWifiApplication).container

        setContent {
            val viewModel: SafeWifiViewModel = viewModel(factory = SafeWifiViewModelFactory(appContainer))
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            SafeWifiTheme(settings = settings) {
                Surface {
                    SafeWifiApp(viewModel = viewModel, modifier = Modifier)
                }
            }
        }
    }
}

@Composable
private fun SafeWifiApp(
    viewModel: SafeWifiViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val officialWifis by viewModel.officialWifis.collectAsStateWithLifecycle()
    val guides by viewModel.guides.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    var destination by rememberSaveable { mutableStateOf(if (viewModel.permissionGranted) "home" else "onboarding") }
    var resultBackDestination by rememberSaveable { mutableStateOf("aps") }
    var pendingScanAfterPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshPermissionState()
        if (viewModel.permissionGranted) {
            destination = if (pendingScanAfterPermission) "scan" else "home"
            pendingScanAfterPermission = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshPermissionState()
    }

    BackHandler(enabled = destination != "home") {
        destination = "home"
    }

    key(destination) {
        when (destination) {
            "onboarding" -> OnboardingScreen(
            hasPermissions = viewModel.permissionGranted,
            locationServiceEnabled = viewModel.locationServiceEnabled,
            onRequestPermissions = {
                pendingScanAfterPermission = false
                permissionLauncher.launch(viewModel.requiredRuntimePermissions())
            },
            onContinue = { destination = "home" },
            modifier = modifier
        )
            "home" -> HomeScreen(
            hasPermissions = viewModel.permissionGranted,
            onStartScan = {
                viewModel.refreshPermissionState()
                if (viewModel.permissionGranted) destination = "scan" else destination = "onboarding"
            },
            onOpenApList = {
                destination = if (viewModel.scanUiState.apRisks.isNotEmpty()) "aps" else "scan"
            },
            onOpenHistory = { destination = "history" },
            onOpenGuide = { destination = "guide" },
            onOpenSettings = { destination = "settings" },
            modifier = modifier
        )
            "scan" -> ScanScreen(
            state = viewModel.scanUiState,
            hasPermissions = viewModel.permissionGranted,
            locationServiceEnabled = viewModel.locationServiceEnabled,
            onStartScan = viewModel::startScan,
            onRequestPermissions = {
                pendingScanAfterPermission = true
                permissionLauncher.launch(viewModel.requiredRuntimePermissions())
            },
            onOpenResults = { destination = "aps" },
            onBack = { destination = "home" },
            modifier = modifier
        )
            "aps" -> ApListScreen(
            apRisks = viewModel.scanUiState.apRisks,
            onRiskClick = {
                viewModel.selectRisk(it)
                resultBackDestination = "aps"
                destination = "result"
            },
            onBack = { destination = "scan" },
            onOpenHome = { destination = "home" },
            onOpenScan = { destination = "scan" },
            onOpenHistory = { destination = "history" },
            onOpenSettings = { destination = "settings" },
            modifier = modifier
        )
            "result" -> RiskResultScreen(
            risk = viewModel.selectedRisk,
            voiceGuideEnabled = settings.voiceGuide,
            onBack = { destination = resultBackDestination },
            modifier = modifier
        )
            "history" -> HistoryScreen(
            history = history,
            onHistoryClick = {
                viewModel.selectHistory(it)
                resultBackDestination = "history"
                destination = "result"
            },
            onDeleteHistorySession = viewModel::deleteHistorySession,
            onDeleteAllHistory = viewModel::deleteAllHistory,
            onBack = { destination = "home" },
            onOpenHome = { destination = "home" },
            onOpenScan = { destination = "scan" },
            onOpenSettings = { destination = "settings" },
            modifier = modifier
        )
            "guide" -> GuideScreen(
            officialWifis = officialWifis,
            guides = guides,
            easyExplanation = settings.easyExplanation,
            onBack = { destination = "home" },
            modifier = modifier
        )
            "settings" -> SettingsScreen(
            settings = settings,
            onLargeTextChanged = viewModel::setLargeText,
            onEasyExplanationChanged = viewModel::setEasyExplanation,
            onHighContrastChanged = viewModel::setHighContrast,
            onVoiceGuideChanged = viewModel::setVoiceGuide,
            onBack = { destination = "home" },
            onOpenHome = { destination = "home" },
            onOpenScan = { destination = "scan" },
            onOpenHistory = { destination = "history" },
            modifier = modifier
        )
        }
    }
}
