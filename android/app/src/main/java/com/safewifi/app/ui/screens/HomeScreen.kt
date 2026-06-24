package com.safewifi.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import com.safewifi.app.ui.components.SafeCard
import com.safewifi.app.ui.components.SafeWifiBottomBar
import com.safewifi.app.ui.components.SafeWifiLogo
import com.safewifi.app.ui.components.ScreenHeader
import com.safewifi.app.ui.components.SignalChip

@Composable
fun HomeScreen(
    hasPermissions: Boolean,
    onStartScan: () -> Unit,
    onOpenApList: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        ScreenHeader(
            title = "SafeWiFi",
            subtitle = "공공 Wi-Fi Evil Twin 의심도 분석",
            showLogo = true
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HomeHeroCard(
                    hasPermissions = hasPermissions,
                    onStartScan = onStartScan
                )
            }
            item {
                HomeInfoCard()
            }
            item {
                QuickActions(
                    onOpenApList = onOpenApList,
                    onOpenGuide = onOpenGuide,
                    onOpenHistory = onOpenHistory,
                    onOpenSettings = onOpenSettings
                )
            }
            item {
                AccessibilityPreview()
            }
        }
        SafeWifiBottomBar(
            selected = "home",
            onHome = {},
            onScan = onStartScan,
            onHistory = onOpenHistory,
            onSettings = onOpenSettings
        )
    }
}

@Composable
private fun HomeHeroCard(
    hasPermissions: Boolean,
    onStartScan: () -> Unit
) {
    SafeCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SignalChip(
                    text = if (hasPermissions) "검사 준비 완료" else "권한 확인 필요",
                    icon = if (hasPermissions) Icons.Default.CheckCircle else Icons.Default.Info,
                    color = if (hasPermissions) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "공공 Wi-Fi 안전 검사",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "주변 AP를 로컬에서 분석하고 Evil Twin 의심 신호를 점수로 보여줍니다.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SafeWifiLogo(size = 72.dp)
        }
        BigPrimaryButton(
            text = "검사 시작",
            icon = Icons.Default.Search,
            onClick = onStartScan
        )
    }
}

@Composable
private fun HomeInfoCard() {
    SafeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("안전 분석 원칙", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            SignalChip(text = "데모 모드 포함", color = MaterialTheme.colorScheme.tertiary)
        }
        InfoRow(Icons.Default.CheckCircle, "로컬 분석", "스캔 결과는 외부 서버로 전송하지 않습니다.", MaterialTheme.colorScheme.secondary)
        InfoRow(Icons.Default.Security, "개인정보 보호", "비밀번호, 계정, 결제 정보는 수집하지 않습니다.", MaterialTheme.colorScheme.primary)
        InfoRow(Icons.Default.Info, "의심도 분석", "결과는 공격 확정이 아니라 여러 단서 기반 추정입니다.", MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    body: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconCircle(icon = icon, color = color, size = 38.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun QuickActions(
    onOpenApList: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickActionCard("주변 AP 목록", "최근 스캔 결과", Icons.Default.List, onOpenApList, Modifier.weight(1f))
            QuickActionCard("공식 공공 Wi-Fi DB", "샘플/향후 API", Icons.Default.Wifi, onOpenGuide, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickActionCard("검사 기록", "로컬 히스토리", Icons.Default.History, onOpenHistory, Modifier.weight(1f))
            QuickActionCard("배리어프리 설정", "큰 글씨/음성", Icons.Default.Settings, onOpenSettings, Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconCircle(icon = icon, size = 42.dp)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AccessibilityPreview() {
    SafeCard(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
    ) {
        Text("배리어프리 지원", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AccessibilityFeature(Icons.Default.TextFields, "큰 글씨")
            AccessibilityFeature(Icons.Default.Visibility, "쉬운 설명")
            AccessibilityFeature(Icons.Default.Contrast, "고대비")
            AccessibilityFeature(Icons.Default.Accessibility, "음성 안내")
        }
    }
}

@Composable
private fun AccessibilityFeature(
    icon: ImageVector,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}
