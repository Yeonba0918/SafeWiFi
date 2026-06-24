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
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.safewifi.app.core.accessibility.VoiceGuideSpeaker
import com.safewifi.app.ui.components.IconCircle
import com.safewifi.app.ui.components.InfoPanel
import com.safewifi.app.ui.components.RiskBadge
import com.safewifi.app.ui.components.SafeCard
import com.safewifi.app.ui.components.ScreenHeader
import com.safewifi.app.ui.components.SectionTitle
import com.safewifi.app.ui.components.SignalChip
import com.safewifi.app.ui.components.riskColor
import com.safewifi.app.ui.components.riskIcon
import com.safewifi.app.ui.viewmodels.RiskDisplay

@Composable
fun RiskResultScreen(
    risk: RiskDisplay?,
    voiceGuideEnabled: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val speaker = remember { VoiceGuideSpeaker(context.applicationContext) }

    DisposableEffect(Unit) {
        onDispose { speaker.shutdown() }
    }

    LaunchedEffect(voiceGuideEnabled, risk?.ssid, risk?.bssid, risk?.score) {
        if (voiceGuideEnabled && risk != null) {
            speaker.speak(risk.toSpeechText())
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = "분석 상세",
            subtitle = risk?.ssid ?: "선택된 결과 없음",
            onBack = onBack
        )
        if (risk == null) {
            SafeCard(modifier = Modifier.padding(20.dp)) {
                Text("표시할 결과가 없습니다.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("검사 후 AP 목록에서 항목을 선택해 주세요.", style = MaterialTheme.typography.bodyLarge)
            }
            return@Column
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                RiskHero(risk)
            }
            item {
                InfoPanel(
                    icon = Icons.Default.Info,
                    text = "이 결과는 공격 확정이 아니라 의심도 분석입니다. 실제 공공 Wi-Fi 안내문과 기관 안내를 함께 확인하세요.",
                    accent = MaterialTheme.colorScheme.tertiary
                )
            }
            item {
                SectionTitle("요약")
                RiskSummaryBlock(risk)
            }
            risk.mlAssessment?.let { assessment ->
                item {
                    SectionTitle("온디바이스 ML 힌트")
                    SafeCard(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconCircle(Icons.Default.Memory, color = MaterialTheme.colorScheme.tertiary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(assessment.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("의심 확률 ${(assessment.probability * 100).toInt()}%", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        assessment.topSignals.take(4).forEach { signal ->
                            Text(signal, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                SectionTitle("의심 이유")
            }
            items(risk.reasons.ifEmpty { listOf("현재 기록된 의심 사유가 없습니다.") }) { reason ->
                EvidenceRow(
                    icon = Icons.Default.Warning,
                    text = reason,
                    color = riskColor(risk.score)
                )
            }
            item {
                SectionTitle("권장 조치")
            }
            items(risk.recommendations.ifEmpty { listOf("공식 안내문에 적힌 SSID와 보안 방식을 확인하세요.") }) { recommendation ->
                EvidenceRow(
                    icon = Icons.Default.Security,
                    text = recommendation,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            item {
                SectionTitle("기술 근거")
                TechnicalEvidence(risk)
            }
        }
    }
}

@Composable
private fun RiskHero(risk: RiskDisplay) {
    val color = riskColor(risk.score)
    SafeCard(
        containerColor = color.copy(alpha = 0.10f),
        borderColor = color.copy(alpha = 0.22f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconCircle(icon = riskIcon(risk.score), color = color, size = 64.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    risk.ssid.ifBlank { "(숨김 SSID)" },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(risk.bssid, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                RiskBadge(level = risk.level, score = risk.score)
            }
        }
        risk.mlAssessment?.let {
            SignalChip(
                text = "ML 의심 확률 ${(it.probability * 100).toInt()}%",
                icon = Icons.Default.Memory,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@Composable
private fun RiskSummaryBlock(risk: RiskDisplay) {
    SafeCard {
        KeyValueRow("의심도 점수", "${risk.score}점")
        KeyValueRow("판정 문구", risk.level)
        risk.rssi?.let { KeyValueRow("수신 신호", "$it dBm") }
        risk.frequency?.let { KeyValueRow("주파수", "$it MHz") }
        KeyValueRow("BSSID", risk.bssid)
    }
}

@Composable
private fun TechnicalEvidence(risk: RiskDisplay) {
    SafeCard {
        KeyValueRow("SSID", risk.ssid.ifBlank { "(숨김 SSID)" })
        KeyValueRow("BSSID", risk.bssid)
        risk.capabilities?.let { KeyValueRow("보안 capabilities", it) }
        risk.radioSummary?.let { KeyValueRow("무선 특성", it) }
        risk.informationElementHash?.let { KeyValueRow("Beacon IE hash", it.take(32) + "...") }
        risk.ieProfile?.let { KeyValueRow("IE 구조", it.take(72)) }
        risk.vendorOuiSummary?.let { KeyValueRow("Vendor IE OUI", it) }
    }
}

@Composable
private fun KeyValueRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            modifier = Modifier.weight(0.35f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            modifier = Modifier.weight(0.65f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EvidenceRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: androidx.compose.ui.graphics.Color
) {
    SafeCard(
        containerColor = color.copy(alpha = 0.07f),
        borderColor = color.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            IconCircle(icon = icon, color = color, size = 36.dp)
            Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        }
    }
}

private fun RiskDisplay.toSpeechText(): String {
    val reasonText = reasons.take(2).joinToString(". ")
    val recommendationText = recommendations.take(2).joinToString(". ")
    return buildString {
        append("Safe WiFi 분석 결과입니다. ")
        append("SSID $ssid. ")
        append("의심도는 $level, 점수는 ${score}점입니다. ")
        append("이 결과는 공격 확정이 아니라 의심도 분석입니다. ")
        if (reasonText.isNotBlank()) append("주요 이유. $reasonText. ")
        if (recommendationText.isNotBlank()) append("권장 조치. $recommendationText.")
    }
}
