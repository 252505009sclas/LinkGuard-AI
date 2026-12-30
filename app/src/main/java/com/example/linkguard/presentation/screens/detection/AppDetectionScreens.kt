package com.example.linkguard.presentation.screens.detection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.presentation.components.AppIconBadge
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.CustomTextField
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.NotificationCard
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.components.appAccentColor
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 14: WhatsApp Detection Screen
 */
@Composable
fun WhatsAppDetectionScreen(
    viewModel: SecurityDashboardViewModel,
    onAnalyzeUrl: (String, String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) = AppDetectionScreenContent(SupportedAppType.WHATSAPP, viewModel, onAnalyzeUrl, onOpenScan, onBack)

/**
 * Screen 15: Instagram Detection Screen
 */
@Composable
fun InstagramDetectionScreen(
    viewModel: SecurityDashboardViewModel,
    onAnalyzeUrl: (String, String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) = AppDetectionScreenContent(SupportedAppType.INSTAGRAM, viewModel, onAnalyzeUrl, onOpenScan, onBack)

/**
 * Screen 16: Facebook Detection Screen
 */
@Composable
fun FacebookDetectionScreen(
    viewModel: SecurityDashboardViewModel,
    onAnalyzeUrl: (String, String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) = AppDetectionScreenContent(SupportedAppType.FACEBOOK, viewModel, onAnalyzeUrl, onOpenScan, onBack)

/**
 * Screen 17: X (Twitter) Detection Screen
 */
@Composable
fun XDetectionScreen(
    viewModel: SecurityDashboardViewModel,
    onAnalyzeUrl: (String, String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) = AppDetectionScreenContent(SupportedAppType.X_TWITTER, viewModel, onAnalyzeUrl, onOpenScan, onBack)

/**
 * Screen 18: LinkedIn Detection Screen
 */
@Composable
fun LinkedInDetectionScreen(
    viewModel: SecurityDashboardViewModel,
    onAnalyzeUrl: (String, String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) = AppDetectionScreenContent(SupportedAppType.LINKEDIN, viewModel, onAnalyzeUrl, onOpenScan, onBack)

/**
 * Screen 19: SMS Detection Screen
 */
@Composable
fun SmsDetectionScreen(
    viewModel: SecurityDashboardViewModel,
    onAnalyzeUrl: (String, String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) = AppDetectionScreenContent(SupportedAppType.SMS, viewModel, onAnalyzeUrl, onOpenScan, onBack)

@Composable
private fun AppDetectionScreenContent(
    appType: SupportedAppType,
    viewModel: SecurityDashboardViewModel,
    onAnalyzeUrl: (String, String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val appState = state.protectedApps.firstOrNull { it.appType == appType }
    val isEnabled = appState?.isEnabled ?: true
    val appScans = remember(state.allScans, appType) {
        state.allScans.filter { it.sourceAppId == appType.id }
    }
    val safeCount = appScans.count { it.riskLevel == RiskLevel.SAFE }
    val riskyCount = appScans.count { it.riskLevel != RiskLevel.SAFE }
    val accent = appAccentColor(appType)
    var testUrl by remember { mutableStateOf("") }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CustomTopBar(
                title = "${appType.displayName} Shield",
                subtitle = appType.riskFocus,
                onBackClick = onBack
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero App Status Card
                item {
                    SecurityCard(borderColor = accent.copy(alpha = 0.5f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIconBadge(appType = appType, size = 56.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(appType.displayName, style = MaterialTheme.typography.titleLarge)
                                    StatusBadge(
                                        text = if (isEnabled) "ON" else "OFF",
                                        textColor = if (isEnabled) SafeGreen else DangerousRed
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(appType.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isEnabled) "Real-time ${appType.displayName} scanning enabled" else "Shield paused for ${appType.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isEnabled) SafeGreen else SuspiciousAmber
                            )
                            Switch(
                                checked = isEnabled,
                                onCheckedChange = { viewModel.toggleAppProtection(appType, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextPrimary,
                                    checkedTrackColor = PrimaryPurple
                                )
                            )
                        }
                    }
                }

                // App Stats Row
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DetectionMiniStat("Scanned", "${appScans.size}", NeonCyan, Modifier.weight(1f))
                        DetectionMiniStat("Flagged", "$riskyCount", DangerousRed, Modifier.weight(1f))
                        DetectionMiniStat("Safe", "$safeCount", SafeGreen, Modifier.weight(1f))
                    }
                }

                // Check a Link from this App
                item {
                    SecurityCard {
                        Text("Inspect ${appType.displayName} Link", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                        Spacer(Modifier.height(8.dp))
                        CustomTextField(
                            value = testUrl,
                            onValueChange = { testUrl = it },
                            label = "Paste link from ${appType.displayName}",
                            placeholder = "https://...",
                            leadingIcon = Icons.Rounded.Link
                        )
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(
                            text = "Analyze Link",
                            leadingIcon = Icons.Rounded.Search,
                            onClick = {
                                if (testUrl.isNotBlank()) {
                                    onAnalyzeUrl(testUrl.trim(), appType.id)
                                } else {
                                    viewModel.simulateIncomingScan(appType) { onOpenScan(it) }
                                }
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                        SecondaryButton(
                            text = "Run Sample ${appType.shortLabel} Threat Test",
                            leadingIcon = Icons.Rounded.Bolt,
                            borderColor = accent.copy(alpha = 0.6f),
                            contentColor = accent,
                            height = 46.dp,
                            onClick = { viewModel.simulateIncomingScan(appType) { onOpenScan(it) } }
                        )
                    }
                }

                item {
                    Text(
                        "${appType.displayName} Detection History",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (appScans.isEmpty()) {
                    item {
                        SecurityCard {
                            Text(
                                "No links captured from ${appType.displayName} yet. Paste a link above or run a sample threat test.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(appScans, key = { it.id }) { scan ->
                        NotificationCard(scan = scan, onClick = { onOpenScan(scan) })
                    }
                }
            }
        }
    }
}

@Composable
private fun DetectionMiniStat(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    SecurityCard(modifier = modifier, borderColor = color.copy(alpha = 0.35f)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
