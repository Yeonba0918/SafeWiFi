package com.safewifi.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.safewifi.app.data.wifi.ApRisk
import com.safewifi.app.domain.wifi.SecurityTypeParser
import com.safewifi.app.ui.components.IconCircle
import com.safewifi.app.ui.components.InfoPanel
import com.safewifi.app.ui.components.RiskAccentBar
import com.safewifi.app.ui.components.RiskBadge
import com.safewifi.app.ui.components.SafeCard
import com.safewifi.app.ui.components.SafeWifiBottomBar
import com.safewifi.app.ui.components.ScreenHeader
import com.safewifi.app.ui.components.SignalChip
import com.safewifi.app.ui.components.riskColor
import com.safewifi.app.ui.components.riskIcon

@Composable
fun ApListScreen(
    apRisks: List<ApRisk>,
    onRiskClick: (ApRisk) -> Unit,
    onBack: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenScan: () -> Unit = onBack,
    onOpenHistory: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(ApRiskFilter.All) }
    val filtered = remember(apRisks, filter) {
        apRisks.filter { filter.matches(it.risk.score) }
            .sortedByDescending { it.risk.score }
    }

    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = "주변 AP 목록",
            subtitle = "위험도 높은 항목 우선 표시",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ApSummaryCard(apRisks)
            }
            item {
                FilterRow(selected = filter, onSelected = { filter = it })
            }
            item {
                InfoPanel(
                    icon = Icons.Default.Info,
                    text = "색상, 아이콘, 텍스트, 점수로 위험도를 함께 표시합니다. 결과는 공격 확정이 아니라 의심도 분석입니다."
                )
            }
            if (filtered.isEmpty()) {
                item {
                    SafeCard {
                        Text("표시할 AP가 없습니다.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("필터를 바꾸거나 검사를 다시 실행해 주세요.", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            } else {
                items(filtered) { item ->
                    ApRiskCard(item = item, onClick = { onRiskClick(item) })
                }
            }
        }
        SafeWifiBottomBar(
            selected = "scan",
            onHome = onOpenHome,
            onScan = onOpenScan,
            onHistory = onOpenHistory,
            onSettings = onOpenSettings
        )
    }
}

@Composable
private fun ApSummaryCard(apRisks: List<ApRisk>) {
    val high = apRisks.count { it.risk.score >= 90 }
    val suspicious = apRisks.count { it.risk.score in 60..89 }
    val caution = apRisks.count { it.risk.score in 30..59 }
    SafeCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconCircle(Icons.Default.LocationOn, size = 48.dp)
                Column {
                    Text("현재 주변 네트워크", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("총 ${apRisks.size}개 AP 발견", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            SignalChip("로컬 분석", icon = Icons.Default.Security)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryMetric("고위험", high.toString(), MaterialTheme.colorScheme.error, Modifier.weight(1f))
            SummaryMetric("의심", suspicious.toString(), riskColor(70), Modifier.weight(1f))
            SummaryMetric("주의", caution.toString(), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    SafeCard(
        modifier = modifier,
        containerColor = color.copy(alpha = 0.08f),
        borderColor = color.copy(alpha = 0.18f)
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FilterRow(
    selected: ApRiskFilter,
    onSelected: (ApRiskFilter) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ApRiskFilter.entries) { filter ->
            FilterChip(
                selected = selected == filter,
                onClick = { onSelected(filter) },
                label = { Text(filter.label) },
                leadingIcon = {
                    Icon(
                        imageVector = if (selected == filter) Icons.Default.CheckCircle else Icons.Default.FilterList,
                        contentDescription = null
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
private fun ApRiskCard(
    item: ApRisk,
    onClick: () -> Unit
) {
    val score = item.risk.score
    val color = riskColor(score)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            RiskAccentBar(score = score)
            IconCircle(icon = riskIcon(score), color = color, size = 48.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.ap.ssid.ifBlank { "(숨김 SSID)" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(item.ap.bssid, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    RiskBadge(level = item.risk.level, score = score)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    SignalChip("${item.ap.rssi} dBm", icon = Icons.Default.SignalWifi4Bar, color = signalColor(item.ap.rssi))
                    SignalChip("${item.ap.frequency} MHz", icon = Icons.Default.Wifi)
                    SignalChip(SecurityTypeParser.parse(item.ap.capabilities).label, icon = Icons.Default.Security, color = MaterialTheme.colorScheme.secondary)
                }
                item.ap.advanced.shortRadioSummary().takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    item.risk.mlAssessment?.let { assessment ->
                        SignalChip(
                            "${(assessment.probability * 100).toInt()}% ML",
                            color = MaterialTheme.colorScheme.tertiary,
                            icon = Icons.Default.Warning
                        )
                    }
                    if (item.ap.informationElementHash != null) {
                        SignalChip("IE hash", color = MaterialTheme.colorScheme.secondary, icon = Icons.Default.CheckCircle)
                    }
                    if (item.ap.advanced.vendorOuiSummary != null) {
                        SignalChip("Vendor IE", color = MaterialTheme.colorScheme.primary, icon = Icons.Default.Info)
                    }
                }
            }
        }
    }
}

private fun signalColor(rssi: Int) = when {
    rssi >= -45 -> androidx.compose.ui.graphics.Color(0xFF11884A)
    rssi >= -65 -> androidx.compose.ui.graphics.Color(0xFF0B5FE8)
    else -> androidx.compose.ui.graphics.Color(0xFFEF8A00)
}

private enum class ApRiskFilter(val label: String) {
    All("전체"),
    High("고위험"),
    Suspicious("Evil Twin 의심"),
    Caution("주의"),
    Normal("정상 가능성 높음");

    fun matches(score: Int): Boolean = when (this) {
        All -> true
        High -> score >= 90
        Suspicious -> score in 60..89
        Caution -> score in 30..59
        Normal -> score < 30
    }
}
