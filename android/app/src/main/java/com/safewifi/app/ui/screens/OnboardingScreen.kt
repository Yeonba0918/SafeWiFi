package com.safewifi.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.safewifi.app.ui.components.BigPrimaryButton
import com.safewifi.app.ui.components.IconCircle
import com.safewifi.app.ui.components.InfoPanel
import com.safewifi.app.ui.components.SafeCard
import com.safewifi.app.ui.components.SafeWifiLogo
import com.safewifi.app.ui.components.ScreenHeader
import com.safewifi.app.ui.components.SignalChip

@Composable
fun OnboardingScreen(
    hasPermissions: Boolean,
    locationServiceEnabled: Boolean,
    onRequestPermissions: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = "SafeWiFi",
            subtitle = "권한 안내 1/3",
            showLogo = true,
            showActions = false
        )
        LinearProgressIndicator(
            progress = { 0.34f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SafeCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("앱 권한 안내", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "주변 Wi-Fi 목록은 Android에서 위치와 근처 Wi-Fi 권한이 있어야 읽을 수 있습니다.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            SignalChip(
                                text = if (hasPermissions) "권한 허용됨" else "권한 필요",
                                icon = if (hasPermissions) Icons.Default.CheckCircle else Icons.Default.Security,
                                color = if (hasPermissions) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                            )
                        }
                        SafeWifiLogo(size = 70.dp)
                    }
                }
            }
            item {
                PermissionCard(
                    icon = Icons.Default.LocationOn,
                    title = "위치 권한",
                    body = "Wi-Fi 스캔 결과가 위치 추정에 사용될 수 있어 Android가 요구합니다. SafeWiFi는 정확한 위치를 서버로 보내지 않습니다.",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                PermissionCard(
                    icon = Icons.Default.Wifi,
                    title = "근처 기기/Wi-Fi 권한",
                    body = "Android 13 이상에서 주변 AP의 SSID, BSSID, 보안 방식 등을 확인하기 위해 필요합니다.",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            item {
                PermissionCard(
                    icon = Icons.Default.Notifications,
                    title = "알림 권한",
                    body = "현재 버전은 백그라운드 감시를 하지 않으며, 필수 권한으로 요청하지 않습니다.",
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            item {
                PrivacyGuarantee(locationServiceEnabled = locationServiceEnabled)
            }
        }
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BigPrimaryButton(
                text = if (hasPermissions) "시작하기" else "권한 허용하고 시작",
                icon = if (hasPermissions) Icons.Default.CheckCircle else Icons.Default.Security,
                onClick = if (hasPermissions) onContinue else onRequestPermissions
            )
            OutlinedButton(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("나중에 설정하기")
            }
            Text(
                "검사는 사용자가 버튼을 눌렀을 때만 실행됩니다.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    body: String,
    color: Color
) {
    SafeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconCircle(icon = icon, color = color)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PrivacyGuarantee(locationServiceEnabled: Boolean) {
    SafeCard(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
    ) {
        Text("개인정보 보호 안내", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        PrivacyRow("Wi-Fi 스캔 결과는 로컬 진단 데이터로만 저장합니다.")
        PrivacyRow("계정, 비밀번호, 결제 정보, 웹 페이지 내용은 수집하지 않습니다.")
        PrivacyRow("가짜 AP 생성, 접속 해제 공격, 패킷 주입 기능은 없습니다.")
        InfoPanel(
            text = if (locationServiceEnabled) {
                "위치 서비스가 켜져 있어 Wi-Fi 스캔 준비가 되어 있습니다."
            } else {
                "위치 서비스가 꺼져 있으면 Android 정책상 Wi-Fi 스캔 결과가 제한될 수 있습니다."
            },
            icon = Icons.Default.Lock,
            accent = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun PrivacyRow(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        IconCircle(icon = Icons.Default.CheckCircle, color = MaterialTheme.colorScheme.secondary, size = 30.dp)
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}
