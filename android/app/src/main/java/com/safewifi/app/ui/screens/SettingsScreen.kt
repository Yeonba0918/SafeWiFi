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
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.safewifi.app.core.settings.BarrierFreeSettings
import com.safewifi.app.ui.components.BigPrimaryButton
import com.safewifi.app.ui.components.IconCircle
import com.safewifi.app.ui.components.InfoPanel
import com.safewifi.app.ui.components.SafeCard
import com.safewifi.app.ui.components.SafeWifiBottomBar
import com.safewifi.app.ui.components.ScreenHeader
import com.safewifi.app.ui.components.SignalChip

@Composable
fun SettingsScreen(
    settings: BarrierFreeSettings,
    onLargeTextChanged: (Boolean) -> Unit,
    onEasyExplanationChanged: (Boolean) -> Unit,
    onHighContrastChanged: (Boolean) -> Unit,
    onVoiceGuideChanged: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenHome: () -> Unit = onBack,
    onOpenScan: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = "배리어프리 설정",
            subtitle = "읽기 쉬운 화면으로 조정",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SettingsList(
                    settings = settings,
                    onLargeTextChanged = onLargeTextChanged,
                    onEasyExplanationChanged = onEasyExplanationChanged,
                    onHighContrastChanged = onHighContrastChanged,
                    onVoiceGuideChanged = onVoiceGuideChanged
                )
            }
            item {
                PreviewCard(settings)
            }
            item {
                FontSizeSelector(settings.largeText, onLargeTextChanged)
            }
            item {
                InfoPanel(
                    icon = Icons.Default.Info,
                    text = "설정은 기기에만 저장되며, 서버로 전송되지 않습니다."
                )
            }
            item {
                BigPrimaryButton(
                    text = "설정 적용",
                    icon = Icons.Default.CheckCircle,
                    onClick = onBack
                )
            }
        }
        SafeWifiBottomBar(
            selected = "settings",
            onHome = onOpenHome,
            onScan = onOpenScan,
            onHistory = onOpenHistory,
            onSettings = {}
        )
    }
}

@Composable
private fun SettingsList(
    settings: BarrierFreeSettings,
    onLargeTextChanged: (Boolean) -> Unit,
    onEasyExplanationChanged: (Boolean) -> Unit,
    onHighContrastChanged: (Boolean) -> Unit,
    onVoiceGuideChanged: (Boolean) -> Unit
) {
    SafeCard {
        SettingRow(
            icon = Icons.Default.TextFields,
            title = "큰 글씨",
            subtitle = "본문과 버튼 글자를 더 크게 표시합니다.",
            checked = settings.largeText,
            onCheckedChange = onLargeTextChanged
        )
        SettingRow(
            icon = Icons.Default.Visibility,
            title = "쉬운 설명",
            subtitle = "보안 안내를 더 쉬운 문장으로 보여줍니다.",
            checked = settings.easyExplanation,
            onCheckedChange = onEasyExplanationChanged
        )
        SettingRow(
            icon = Icons.Default.Contrast,
            title = "고대비",
            subtitle = "텍스트와 테두리 대비를 높입니다.",
            checked = settings.highContrast,
            onCheckedChange = onHighContrastChanged
        )
        SettingRow(
            icon = Icons.Default.VolumeUp,
            title = "음성 안내",
            subtitle = "분석 결과와 권장 조치를 한국어 음성으로 읽습니다.",
            checked = settings.voiceGuide,
            onCheckedChange = onVoiceGuideChanged
        )
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconCircle(icon = icon, size = 42.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PreviewCard(settings: BarrierFreeSettings) {
    SafeCard(
        containerColor = if (settings.highContrast) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer,
        borderColor = if (settings.highContrast) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("미리보기", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            SignalChip(
                if (settings.highContrast || settings.largeText) "고대비+큰글씨 예시" else "기본 화면",
                color = if (settings.highContrast) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
            )
        }
        Text(
            "의심도 분석 결과를 색상, 아이콘, 텍스트로 함께 보여줍니다.",
            style = MaterialTheme.typography.bodyLarge
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SignalChip("위험도", icon = Icons.Default.CheckCircle, color = MaterialTheme.colorScheme.secondary)
            SignalChip("권장 조치", icon = Icons.Default.Info, color = MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
private fun FontSizeSelector(
    largeText: Boolean,
    onLargeTextChanged: (Boolean) -> Unit
) {
    SafeCard {
        Text("글씨 크기", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FontChip("기본", selected = !largeText, onClick = { onLargeTextChanged(false) })
            FontChip("크게", selected = largeText, onClick = { onLargeTextChanged(true) })
            FontChip("매우 크게", selected = largeText, onClick = { onLargeTextChanged(true) })
        }
        SignalChip(
            text = "음성 안내 ${if (largeText) "함께 사용 권장" else "사용 가능"}",
            icon = Icons.Default.VolumeUp,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun FontChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.primary
        )
    )
}
