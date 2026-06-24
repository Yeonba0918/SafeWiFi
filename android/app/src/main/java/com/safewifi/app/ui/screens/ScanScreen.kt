package com.safewifi.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.safewifi.app.ui.components.BigPrimaryButton
import com.safewifi.app.ui.components.IconCircle
import com.safewifi.app.ui.components.InfoPanel
import com.safewifi.app.ui.components.SafeCard
import com.safewifi.app.ui.components.ScreenHeader
import com.safewifi.app.ui.components.SignalChip
import com.safewifi.app.ui.viewmodels.ScanUiState

@Composable
fun ScanScreen(
    state: ScanUiState,
    hasPermissions: Boolean,
    locationServiceEnabled: Boolean,
    onStartScan: (Boolean, Boolean) -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenResults: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var captivePortalReported by remember { mutableStateOf(false) }
    var sensitiveLoginRequested by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Wi-Fi 검사",
            subtitle = "사용자 버튼으로만 제한 반복 스캔",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ScanHero(state = state)
            }
            item {
                ScanStepCard(state = state)
            }
            item {
                UserChecklist(
                    captivePortalReported = captivePortalReported,
                    onCaptivePortalChanged = { captivePortalReported = it },
                    sensitiveLoginRequested = sensitiveLoginRequested,
                    onSensitiveLoginChanged = { sensitiveLoginRequested = it }
                )
            }
            if (!hasPermissions || !locationServiceEnabled) {
                item {
                    InfoPanel(
                        icon = Icons.Default.Warning,
                        text = permissionWarningText(hasPermissions, locationServiceEnabled),
                        accent = MaterialTheme.colorScheme.tertiary
                    )
                }
                item {
                    BigPrimaryButton(
                        text = "권한 허용",
                        icon = Icons.Default.Security,
                        onClick = onRequestPermissions
                    )
                }
            }
            item {
                BigPrimaryButton(
                    text = if (state.isScanning) "검사 진행 중" else "검사 시작",
                    icon = if (state.isScanning) Icons.Default.Stop else Icons.Default.Search,
                    enabled = hasPermissions && locationServiceEnabled && !state.isScanning,
                    onClick = { onStartScan(captivePortalReported, sensitiveLoginRequested) }
                )
            }
            item {
                ScanStatusCard(state = state)
            }
            state.error?.let { error ->
                item {
                    InfoPanel(
                        icon = Icons.Default.Warning,
                        text = error,
                        accent = MaterialTheme.colorScheme.error
                    )
                }
            }
            if (state.messages.isNotEmpty()) {
                item {
                    SafeCard {
                        Text("수집 상태", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        state.messages.takeLast(5).forEach { message ->
                            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (state.apRisks.isNotEmpty()) {
                item {
                    OutlinedButton(onClick = onOpenResults, modifier = Modifier.fillMaxWidth()) {
                        Text("주변 AP 목록 보기 (${state.apRisks.size})")
                    }
                }
            }
        }
    }
}

@Composable
private fun ScanHero(state: ScanUiState) {
    SafeCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconCircle(
                icon = Icons.Default.Wifi,
                size = 76.dp,
                color = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (state.isScanning) "주변 Wi-Fi 검사 중" else "주변 Wi-Fi 검사",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "약 3회 스캔을 시도하고, Android 제한으로 실패하면 저장된 결과와 데모 샘플을 안전하게 사용합니다.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ScanStepCard(state: ScanUiState) {
    val activeStep = when {
        state.isScanning && state.currentAttempt <= 1 -> 0
        state.isScanning -> 1
        state.apRisks.isNotEmpty() -> 2
        else -> 0
    }
    SafeCard {
        Text("검사 단계", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        StepRow(0, activeStep, Icons.Default.Wifi, "주변 AP 스캔", "SSID, BSSID, RSSI, 채널, Beacon IE")
        StepRow(1, activeStep, Icons.Default.LocationOn, "공식 DB 비교", "공식 SSID와 위치 기반 필터 비교")
        StepRow(2, activeStep, Icons.Default.Analytics, "의심도 분석", "규칙 점수와 온디바이스 ML 힌트 결합")
    }
}

@Composable
private fun StepRow(
    index: Int,
    activeStep: Int,
    icon: ImageVector,
    title: String,
    body: String
) {
    val done = index < activeStep
    val active = index == activeStep
    val color = when {
        done -> MaterialTheme.colorScheme.secondary
        active -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconCircle(icon = if (done) Icons.Default.CheckCircle else icon, color = color, size = 38.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun UserChecklist(
    captivePortalReported: Boolean,
    onCaptivePortalChanged: (Boolean) -> Unit,
    sensitiveLoginRequested: Boolean,
    onSensitiveLoginChanged: (Boolean) -> Unit
) {
    SafeCard {
        Text("사용자 체크", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        ChecklistRow(
            checked = captivePortalReported,
            onCheckedChange = onCaptivePortalChanged,
            text = "연결 후 로그인 또는 동의 화면이 보였어요."
        )
        ChecklistRow(
            checked = sensitiveLoginRequested,
            onCheckedChange = onSensitiveLoginChanged,
            text = "계정, 비밀번호, 인증번호, 결제 정보를 요구했어요."
        )
    }
}

@Composable
private fun ChecklistRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ScanStatusCard(state: ScanUiState) {
    val progress = if (state.totalAttempts <= 0) {
        0f
    } else {
        (state.currentAttempt.toFloat() / state.totalAttempts.toFloat()).coerceIn(0f, 1f)
    }
    SafeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("발견된 AP", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${state.apRisks.size}개", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("진행", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${state.currentAttempt}/${state.totalAttempts}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Text(state.statusMessage, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SignalChip("로컬 분석", icon = Icons.Default.Security, color = MaterialTheme.colorScheme.secondary)
            SignalChip("데모 보강", icon = Icons.Default.Info, color = MaterialTheme.colorScheme.tertiary)
        }
    }
}

private fun permissionWarningText(
    hasPermissions: Boolean,
    locationServiceEnabled: Boolean
): String = when {
    !hasPermissions -> "Wi-Fi 스캔 권한이 없어 검사할 수 없습니다. 위치/근처 Wi-Fi 권한을 허용해 주세요."
    !locationServiceEnabled -> "위치 서비스가 꺼져 있습니다. Android 정책상 주변 Wi-Fi 스캔 결과가 제한됩니다."
    else -> "검사 준비가 필요합니다."
}
