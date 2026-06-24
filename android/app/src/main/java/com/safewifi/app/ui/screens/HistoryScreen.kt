package com.safewifi.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.safewifi.app.data.db.entities.RiskCheckEntity
import com.safewifi.app.ui.components.IconCircle
import com.safewifi.app.ui.components.InfoPanel
import com.safewifi.app.ui.components.RiskBadge
import com.safewifi.app.ui.components.SafeCard
import com.safewifi.app.ui.components.SafeWifiBottomBar
import com.safewifi.app.ui.components.ScreenHeader
import com.safewifi.app.ui.components.SignalChip
import com.safewifi.app.ui.components.riskColor
import com.safewifi.app.ui.components.riskIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<RiskCheckEntity>,
    onHistoryClick: (RiskCheckEntity) -> Unit,
    onDeleteHistorySession: (Long) -> Unit,
    onDeleteAllHistory: () -> Unit,
    onBack: () -> Unit,
    onOpenHome: () -> Unit = onBack,
    onOpenScan: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(HistoryFilter.All) }
    var deleteTarget by remember { mutableStateOf<RiskCheckEntity?>(null) }
    var deleteAllRequested by remember { mutableStateOf(false) }
    val filtered = remember(history, filter) {
        history.filter { filter.matches(it.riskScore) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = "검사 기록",
            subtitle = "로컬에 저장된 진단 기록",
            onBack = onBack,
            showLogo = false
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HistorySummary(
                    history = history,
                    onDeleteAllClick = { deleteAllRequested = true }
                )
            }
            item {
                HistoryFilterRow(selected = filter, onSelected = { filter = it })
            }
            if (history.isEmpty()) {
                item {
                    EmptyHistoryCard()
                }
            } else if (filtered.isEmpty()) {
                item {
                    InfoPanel("선택한 필터에 해당하는 기록이 없습니다.", icon = Icons.Default.Info)
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    HistoryCard(
                        item = item,
                        onClick = { onHistoryClick(item) },
                        onDeleteClick = { deleteTarget = item }
                    )
                }
            }
        }
        SafeWifiBottomBar(
            selected = "history",
            onHome = onOpenHome,
            onScan = onOpenScan,
            onHistory = {},
            onSettings = onOpenSettings
        )
    }

    deleteTarget?.let { item ->
        ConfirmDeleteDialog(
            title = "이 검사 기록을 삭제할까요?",
            body = "'${item.ssid}'가 포함된 같은 검사 세션의 기록이 함께 삭제됩니다.",
            confirmText = "삭제",
            onDismiss = { deleteTarget = null },
            onConfirm = {
                onDeleteHistorySession(item.scanSessionId)
                deleteTarget = null
            }
        )
    }

    if (deleteAllRequested) {
        ConfirmDeleteDialog(
            title = "모든 검사 기록을 삭제할까요?",
            body = "로컬에 저장된 위험 분석 기록이 모두 삭제됩니다. Wi-Fi 스캔 기능에는 영향을 주지 않습니다.",
            confirmText = "전체 삭제",
            onDismiss = { deleteAllRequested = false },
            onConfirm = {
                onDeleteAllHistory()
                deleteAllRequested = false
            }
        )
    }
}

@Composable
private fun HistorySummary(
    history: List<RiskCheckEntity>,
    onDeleteAllClick: () -> Unit
) {
    val high = history.count { it.riskScore >= 90 }
    val caution = history.count { it.riskScore in 30..89 }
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
                IconCircle(Icons.Default.History, size = 48.dp)
                Column {
                    Text("최근 검사 요약", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("저장된 결과 ${history.size}건", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            SignalChip("오프라인 저장", icon = Icons.Default.Security, color = MaterialTheme.colorScheme.secondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SummaryTile("고위험", high.toString(), MaterialTheme.colorScheme.error, Modifier.weight(1f))
            SummaryTile("주의 이상", caution.toString(), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            SummaryTile("전체", history.size.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        }
        OutlinedButton(
            onClick = onDeleteAllClick,
            enabled = history.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.DeleteSweep, contentDescription = null)
            Text("전체 기록 삭제", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun SummaryTile(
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
private fun HistoryFilterRow(
    selected: HistoryFilter,
    onSelected: (HistoryFilter) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(HistoryFilter.entries) { filter ->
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
private fun EmptyHistoryCard() {
    SafeCard {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconCircle(Icons.Default.History)
            Column(modifier = Modifier.weight(1f)) {
                Text("아직 저장된 검사 기록이 없습니다.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("검사를 실행하면 결과가 이곳에 저장됩니다.", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun HistoryCard(
    item: RiskCheckEntity,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val color = riskColor(item.riskScore)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, color.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconCircle(riskIcon(item.riskScore), color = color)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    item.ssid,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(formatTime(item.checkedAt), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("BSSID ${item.bssid}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RiskBadge(level = item.riskLevel, score = item.riskScore)
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "검사 기록 삭제", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ConfirmDeleteDialog(
    title: String,
    body: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}

private enum class HistoryFilter(val label: String) {
    All("전체"),
    High("고위험"),
    Caution("주의 이상"),
    Normal("정상 가능성 높음");

    fun matches(score: Int): Boolean = when (this) {
        All -> true
        High -> score >= 90
        Caution -> score in 30..89
        Normal -> score < 30
    }
}

private fun formatTime(timeMillis: Long): String {
    return SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.KOREA).format(Date(timeMillis))
}
