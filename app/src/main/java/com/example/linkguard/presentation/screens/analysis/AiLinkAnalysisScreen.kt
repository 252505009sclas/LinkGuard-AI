package com.example.linkguard.presentation.screens.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.RiskFactor
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.CustomTextField
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.LoadingIndicator
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.RiskLevelBadge
import com.example.linkguard.presentation.components.RiskScoreCard
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SurfaceBadge
import com.example.linkguard.presentation.theme.SurfaceCard
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.TextMuted
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 20: AI Link Analysis Screen.
 */
@Composable
fun AiLinkAnalysisScreen(
    viewModel: LinkAnalysisViewModel,
    initialUrl: String,
    initialAppId: String,
    initialScanId: Long,
    onOpenResult: (ScanRecord) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialUrl, initialAppId, initialScanId) {
        when {
            initialScanId > 0L -> viewModel.loadScanById(initialScanId)
            initialUrl.isNotBlank() -> viewModel.startAnalysis(
                rawUrl = initialUrl,
                sourceApp = SupportedAppType.fromId(initialAppId)
            )
        }
    }

    val pipelineSteps = listOf(
        "URL extraction & scheme normalization",
        "Domain reputation, TLD & homograph check",
        "Entropy, structure & brand spoof scoring",
        "Phishing keyword & risk classification"
    )

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CustomTopBar(
                title = "AI Link Analysis",
                subtitle = "Deterministic multi-signal engine",
                onBackClick = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SecurityCard {
                    CustomTextField(
                        value = state.inputUrl,
                        onValueChange = viewModel::updateInputUrl,
                        label = "Target URL",
                        placeholder = "https://secure-login.example/verify",
                        leadingIcon = Icons.Rounded.Link,
                        errorText = state.errorMessage
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Source App", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SupportedAppType.dedicatedDetectionApps) { app ->
                            FilterChip(
                                selected = state.selectedApp == app,
                                onClick = { viewModel.selectApp(app) },
                                label = { Text(app.displayName.substringBefore(" ")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryPurple,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        text = if (state.isAnalyzing) "Analyzing..." else "Run AI Analysis",
                        leadingIcon = Icons.Rounded.Search,
                        isLoading = state.isAnalyzing,
                        onClick = {
                            viewModel.startAnalysis(state.inputUrl, state.selectedApp)
                        }
                    )
                }

                // Pipeline progress card
                SecurityCard {
                    Text("Analysis Pipeline", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (state.analysisStep / 4f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = NeonCyan,
                        trackColor = SurfaceBadge
                    )
                    Spacer(Modifier.height(12.dp))
                    pipelineSteps.forEachIndexed { idx, label ->
                        val done = state.analysisStep > idx
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) SafeGreen else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (done) TextPrimary else TextMuted
                            )
                        }
                    }
                }

                if (state.isAnalyzing) {
                    LoadingIndicator("Evaluating URL structure and threat cues...")
                }

                val record = state.scanRecord
                if (record != null && !state.isAnalyzing) {
                    RiskScoreCard(
                        score = record.riskScore,
                        label = "${record.riskLevel.displayName} • ${record.threatCategory.displayName}",
                        subtitle = record.summary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Explainable Risk Factors", style = MaterialTheme.typography.titleMedium)
                        RiskLevelBadge(record.riskLevel)
                    }

                    record.factors.forEach { factor ->
                        RiskFactorRow(factor)
                    }

                    PrimaryButton(
                        text = when (record.riskLevel) {
                            RiskLevel.SAFE -> "Open Safe Link Report   →"
                            RiskLevel.SUSPICIOUS -> "Open Suspicious Report   →"
                            RiskLevel.DANGEROUS -> "Open Dangerous Alert Report   →"
                        },
                        onClick = { onOpenResult(record) }
                    )
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun RiskFactorRow(factor: RiskFactor) {
    val accent = when {
        factor.scoreImpact > 0 && factor.isWarning -> if (factor.scoreImpact >= 20) DangerousRed else SuspiciousAmber
        factor.scoreImpact < 0 -> SafeGreen
        else -> NeonCyan
    }
    SecurityCard(borderColor = accent.copy(alpha = 0.35f)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(accent.copy(alpha = 0.16f), CircleShape)
                    .border(1.dp, accent.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (factor.isWarning) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(factor.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                    val impactText = when {
                        factor.scoreImpact > 0 -> "+${factor.scoreImpact}"
                        factor.scoreImpact < 0 -> "${factor.scoreImpact}"
                        else -> "0"
                    }
                    StatusBadge(
                        text = impactText,
                        backgroundColor = accent.copy(alpha = 0.16f),
                        textColor = accent
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(factor.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = factor.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
