package com.example.linkguard.presentation.screens.results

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.CustomButton
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.LoadingIndicator
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.RiskScoreCard
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.screens.analysis.LinkAnalysisViewModel
import com.example.linkguard.presentation.screens.analysis.RiskFactorRow
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.DangerousRedBg
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SafeGreenBg
import com.example.linkguard.presentation.theme.SurfaceBadge
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.SuspiciousAmberBg
import com.example.linkguard.presentation.theme.TextMuted
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary
import com.example.linkguard.utils.NotificationPermissionUtils
import com.example.linkguard.utils.TimeUtils

/**
 * Screen 21: Safe Link Result Screen.
 */
@Composable
fun SafeLinkResultScreen(
    scanId: Long,
    viewModel: LinkAnalysisViewModel,
    onBackToDashboard: () -> Unit,
    onOpenFinalSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(scanId) { viewModel.loadScanById(scanId) }

    ResultScaffold(
        title = "Safe Link Verified",
        variant = BackgroundVariant.ALERT_SAFE,
        accentColor = SafeGreen,
        badgeBg = SafeGreenBg,
        icon = Icons.Rounded.GppGood,
        record = state.scanRecord,
        isLoading = state.isAnalyzing,
        onBack = onBack
    ) { record ->
        PrimaryButton(
            text = "Share Verification Report",
            leadingIcon = Icons.Rounded.Share,
            onClick = {
                NotificationPermissionUtils.shareText(
                    context,
                    "LinkGuard AI Report",
                    "SAFE (${record.riskScore}/100): ${record.domain}\n${record.summary}"
                )
            }
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "View Protection Summary",
            borderColor = SafeGreen,
            contentColor = SafeGreen,
            onClick = onOpenFinalSuccess
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = "Back to Dashboard", onClick = onBackToDashboard)
    }
}

/**
 * Screen 22: Suspicious Link Result Screen.
 */
@Composable
fun SuspiciousLinkResultScreen(
    scanId: Long,
    viewModel: LinkAnalysisViewModel,
    onOpenWarningPopup: (Long) -> Unit,
    onBackToDashboard: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(scanId) { viewModel.loadScanById(scanId) }

    ResultScaffold(
        title = "Suspicious Link Warning",
        variant = BackgroundVariant.ALERT_WARNING,
        accentColor = SuspiciousAmber,
        badgeBg = SuspiciousAmberBg,
        icon = Icons.Rounded.ReportProblem,
        record = state.scanRecord,
        isLoading = state.isAnalyzing,
        onBack = onBack
    ) { record ->
        CustomButton(
            text = if (record.isBlocked) "Domain Blocked ✓" else "Block Domain & Stay Safe",
            containerColor = SuspiciousAmber,
            contentColor = Color(0xFF1A142E),
            leadingIcon = Icons.Rounded.Block,
            enabled = !record.isBlocked,
            onClick = { viewModel.blockCurrentDomain() }
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "Trigger Instant Warning Popup",
            leadingIcon = Icons.Rounded.NotificationsActive,
            borderColor = SuspiciousAmber,
            contentColor = SuspiciousAmber,
            onClick = { onOpenWarningPopup(record.id) }
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = "Back to Dashboard", onClick = onBackToDashboard)
    }
}

/**
 * Screen 23: Dangerous Link Result Screen.
 */
@Composable
fun DangerousLinkResultScreen(
    scanId: Long,
    viewModel: LinkAnalysisViewModel,
    onOpenWarningPopup: (Long) -> Unit,
    onDeleted: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(scanId) { viewModel.loadScanById(scanId) }

    ResultScaffold(
        title = "Dangerous Threat Blocked",
        variant = BackgroundVariant.ALERT_DANGER,
        accentColor = DangerousRed,
        badgeBg = DangerousRedBg,
        icon = Icons.Rounded.Shield,
        record = state.scanRecord,
        isLoading = state.isAnalyzing,
        onBack = onBack
    ) { record ->
        CustomButton(
            text = if (record.isBlocked) "Domain Permanently Blocked ✓" else "Block Domain Immediately",
            containerColor = DangerousRed,
            leadingIcon = Icons.Rounded.Block,
            enabled = !record.isBlocked,
            onClick = { viewModel.blockCurrentDomain() }
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "Preview Instant Warning Popup",
            leadingIcon = Icons.Rounded.NotificationsActive,
            borderColor = DangerousRed,
            contentColor = DangerousRed,
            onClick = { onOpenWarningPopup(record.id) }
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "Delete Threat Record",
            leadingIcon = Icons.Rounded.Delete,
            onClick = { viewModel.deleteCurrentScan(onDeleted) }
        )
    }
}

@Composable
private fun ResultScaffold(
    title: String,
    variant: BackgroundVariant,
    accentColor: Color,
    badgeBg: Color,
    icon: ImageVector,
    record: ScanRecord?,
    isLoading: Boolean,
    onBack: () -> Unit,
    actionsContent: @Composable (ScanRecord) -> Unit
) {
    GradientBackground(variant = variant) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CustomTopBar(
                title = title,
                subtitle = record?.sourceAppName ?: "LinkGuard AI Verdict",
                onBackClick = onBack
            )

            if (isLoading || record == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator("Loading security report...")
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .background(accentColor.copy(alpha = 0.16f), CircleShape)
                            .border(2.dp, accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(48.dp))
                    }

                    Spacer(Modifier.height(12.dp))

                    StatusBadge(
                        text = record.threatCategory.displayName,
                        backgroundColor = badgeBg,
                        textColor = accentColor
                    )

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = record.domain,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Detected via ${record.sourceAppName} • ${TimeUtils.formatDateTime(record.timestamp)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    Spacer(Modifier.height(16.dp))

                    RiskScoreCard(
                        score = record.riskScore,
                        label = "${record.riskLevel.displayName} Risk Level",
                        subtitle = record.summary
                    )

                    Spacer(Modifier.height(12.dp))

                    SecurityCard {
                        Text("Defanged URL Preview", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(record.defangedUrl, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Spacer(Modifier.height(10.dp))
                        Text("Recommended Action", style = MaterialTheme.typography.labelSmall, color = accentColor)
                        Spacer(Modifier.height(4.dp))
                        Text(record.recommendation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Explainable Factors (${record.factors.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        record.factors.forEach { factor ->
                            RiskFactorRow(factor)
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    actionsContent(record)
                    Spacer(Modifier.height(22.dp))
                }
            }
        }
    }
}

/**
 * Screen 24: Instant Warning Popup (high-urgency overlay triggered by risky links).
 */
@Composable
fun InstantWarningPopupScreen(
    scanId: Long,
    viewModel: LinkAnalysisViewModel,
    onInspectAnalysis: (Long) -> Unit,
    onDismissed: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(scanId) { viewModel.loadScanById(scanId) }
    val record = state.scanRecord
    val isDangerous = record?.riskScore ?: 80 >= 65
    val accent = if (isDangerous) DangerousRed else SuspiciousAmber

    GradientBackground(
        variant = if (isDangerous) BackgroundVariant.ALERT_DANGER else BackgroundVariant.ALERT_WARNING
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            if (record == null) {
                LoadingIndicator("Loading instant alert...")
            } else {
                SecurityCard(
                    containerColor = Color(0xFF1A1026),
                    borderColor = accent,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StatusBadge(
                            text = "INSTANT SECURITY ALERT",
                            backgroundColor = accent.copy(alpha = 0.2f),
                            textColor = accent
                        )
                        Spacer(Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .background(accent.copy(alpha = 0.18f), CircleShape)
                                .border(2.dp, accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReportProblem,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isDangerous) "Stop! Dangerous Link" else "Caution: Suspicious Link",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Intercepted from ${record.sourceAppName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Spacer(Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { record.riskScore / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = accent,
                            trackColor = SurfaceBadge
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "AI Risk Score: ${record.riskScore} / 100 • ${record.threatCategory.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(14.dp))
                        SecurityCard(containerColor = Color(0xFF100C1E), borderColor = accent.copy(alpha = 0.3f)) {
                            Text(
                                text = record.defangedUrl,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            record.factors.filter { it.isWarning }.take(3).forEach { factor ->
                                Text(
                                    text = "• ${factor.title} (+${factor.scoreImpact})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        CustomButton(
                            text = "Block Domain & Stay Safe",
                            containerColor = accent,
                            contentColor = if (isDangerous) Color.White else Color(0xFF1A142E),
                            leadingIcon = Icons.Rounded.Block,
                            onClick = { viewModel.blockCurrentDomain { onDismissed() } }
                        )
                        Spacer(Modifier.height(10.dp))
                        SecondaryButton(
                            text = "Inspect Full AI Analysis",
                            borderColor = NeonCyan,
                            contentColor = NeonCyan,
                            onClick = { onInspectAnalysis(record.id) }
                        )
                        Spacer(Modifier.height(8.dp))
                        SecondaryButton(
                            text = "Dismiss Alert",
                            onClick = { viewModel.dismissCurrentAlert { onDismissed() } }
                        )
                    }
                }
            }
        }
    }
}
