package com.safewifi.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.safewifi.app.data.db.entities.SecurityGuideEntity
import com.safewifi.app.domain.model.OfficialWifi
import com.safewifi.app.ui.components.IconCircle
import com.safewifi.app.ui.components.InfoPanel
import com.safewifi.app.ui.components.SafeCard
import com.safewifi.app.ui.components.ScreenHeader
import com.safewifi.app.ui.components.SignalChip

@Composable
fun GuideScreen(
    officialWifis: List<OfficialWifi>,
    guides: List<SecurityGuideEntity>,
    easyExplanation: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = "공식 공공 Wi-Fi DB",
            subtitle = "오프라인 샘플 카탈로그",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LocationCard()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    label = { Text("내 주변 공식 AP") },
                    leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Public, contentDescription = null) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                FilterChip(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    label = { Text("안전 안내") },
                    leadingIcon = { androidx.compose.material3.Icon(Icons.Default.MenuBook, contentDescription = null) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
            if (tabIndex == 0) {
                OfficialWifiList(officialWifis, Modifier.weight(1f))
            } else {
                SecurityGuideList(guides, easyExplanation, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LocationCard() {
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
                    Text("공식 데이터 확인", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("현재는 데모 카탈로그를 로컬에서 사용합니다.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            SignalChip("업데이트 준비", icon = Icons.Default.Sync)
        }
    }
}

@Composable
private fun OfficialWifiList(
    officialWifis: List<OfficialWifi>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            InfoPanel(
                icon = Icons.Default.Info,
                text = "Data.go.kr 같은 공공 API 연동은 OfficialWifiRepository 인터페이스만 교체하면 확장할 수 있습니다."
            )
        }
        if (officialWifis.isEmpty()) {
            item {
                SafeCard {
                    Text("공식 Wi-Fi 샘플이 없습니다.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            items(officialWifis) { item ->
                OfficialWifiCard(item)
            }
        }
    }
}

@Composable
private fun OfficialWifiCard(item: OfficialWifi) {
    SafeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                IconCircle(Icons.Default.Wifi, color = MaterialTheme.colorScheme.secondary)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        item.ssid,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(item.locationName, style = MaterialTheme.typography.bodyLarge)
                    Text(item.address, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            SignalChip("공식 DB", icon = Icons.Default.CheckCircle, color = MaterialTheme.colorScheme.secondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SignalChip(item.provider, icon = Icons.Default.Public)
            SignalChip(item.securityType ?: "보안 정보 없음", icon = Icons.Default.Security, color = MaterialTheme.colorScheme.secondary)
        }
        item.dataDate?.let {
            Text("데이터 기준일 $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SecurityGuideList(
    guides: List<SecurityGuideEntity>,
    easyExplanation: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            InfoPanel(
                icon = Icons.Default.Search,
                text = "공공 Wi-Fi에서는 공식 안내문에 적힌 SSID와 보안 방식을 먼저 확인하세요."
            )
        }
        items(guides) { guide ->
            SafeCard {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    IconCircle(Icons.Default.MenuBook, color = MaterialTheme.colorScheme.tertiary)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(guide.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (easyExplanation) guide.easyContent else guide.content,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        SignalChip(guide.category, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}
