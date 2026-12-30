package com.example.linkguard.presentation.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.presentation.components.AppIconBadge
import com.example.linkguard.presentation.components.AppLogo
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.BottomNavigationBar
import com.example.linkguard.presentation.components.CustomTextField
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.NotificationCard
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.RiskScoreCard
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.navigation.ScreenRoutes
import com.example.linkguard.presentation.theme.BorderSubtle
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SafeGreenBg
import com.example.linkguard.presentation.theme.SurfaceCardElevated
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.SuspiciousAmberBg
import com.example.linkguard.presentation.theme.TextMuted
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 12: Protection Dashboard.
 */
@Composable
fun ProtectionDashboardScreen(
    viewModel: SecurityDashboardViewModel,
    onNavigateBottom: (String) -> Unit,
    onOpenLiveMonitor: () -> Unit,
    onAnalyzeUrl: (String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onOpenAppDetection: (SupportedAppType) -> Unit,
    onOpenInsights: () -> Unit,
    onOpenAppsManagement: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenFinalSuccess: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var quickUrl by remember { mutableStateOf("") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isActivelyMonitoring = state.isListenerGranted && state.preferences.isMonitoringEnabled

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 20.dp,
                    vertical = 14.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppLogo(modifier = Modifier.size(40.dp), showGlow = false)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    "LINKGUARD AI",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    state.preferences.activeUserName?.let { "Hi, $it" } ?: "Cybersecurity Command",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonCyan
                                )
                            }
                        }
                        StatusBadge(
                            text = if (isActivelyMonitoring) "LIVE" else if (!state.isListenerGranted) "NO ACCESS" else "PAUSED",
                            backgroundColor = if (isActivelyMonitoring) SafeGreenBg else SuspiciousAmberBg,
                            textColor = if (isActivelyMonitoring) SafeGreen else SuspiciousAmber,
                            modifier = Modifier.clickable {
                                if (!state.isListenerGranted) onOpenNotificationAccess()
                                else onOpenFinalSuccess()
                            }
                        )
                    }
                }

                // Permission Warning Banner when listener is not actually granted
                if (!state.isListenerGranted) {
                    item {
                        SecurityCard(
                            containerColor = SuspiciousAmberBg,
                            borderColor = SuspiciousAmber,
                            onClick = onOpenNotificationAccess
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = SuspiciousAmber)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Notification Access Required", style = MaterialTheme.typography.titleSmall, color = SuspiciousAmber)
                                    Text(
                                        "Background monitoring is inactive. Tap to grant Android permission.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Safety Score Gauge Card
                item {
                    RiskScoreCard(
                        score = state.analytics.safetyScore,
                        label = when {
                            state.analytics.safetyScore >= 85 -> "Protection Strong"
                            state.analytics.safetyScore >= 60 -> "Review Flagged Links"
                            else -> "Action Required"
                        },
                        subtitle = "${state.protectedApps.count { it.isEnabled }} apps shielded • ${state.preferences.sensitivityMode.displayName} AI mode",
                        isSafetyScore = true
                    )
                }

                // Real-time Monitor Toggle Card
                item {
                    SecurityCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(
                                        (if (isActivelyMonitoring) SafeGreen else TextMuted).copy(alpha = 0.16f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isActivelyMonitoring) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isActivelyMonitoring) SafeGreen else TextSecondary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Real-Time Link Shield", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = when {
                                        !state.isListenerGranted -> "Permission needed for auto-scan"
                                        state.preferences.isMonitoringEnabled -> "Listening to incoming notifications"
                                        else -> "Monitoring paused by user"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isActivelyMonitoring) SafeGreen else TextSecondary
                                )
                            }
                            Switch(
                                checked = state.preferences.isMonitoringEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && !state.isListenerGranted) {
                                        onOpenNotificationAccess()
                                    } else {
                                        viewModel.toggleMonitoring(enabled)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextPrimary,
                                    checkedTrackColor = PrimaryPurple
                                )
                            )
                        }
                    }
                }

                // Quick URL Scanner
                item {
                    SecurityCard(containerColor = SurfaceCardElevated) {
                        Text("Quick AI Link Scanner", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                        Spacer(Modifier.height(8.dp))
                        CustomTextField(
                            value = quickUrl,
                            onValueChange = { quickUrl = it },
                            label = "Paste suspicious URL",
                            placeholder = "https://example.com/verify-login",
                            leadingIcon = Icons.Rounded.Link
                        )
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(
                            text = "Analyze Link Now",
                            leadingIcon = Icons.Rounded.Search,
                            onClick = {
                                val target = quickUrl.trim().ifBlank { "http://paypal-secure-verify.xyz/login" }
                                onAnalyzeUrl(target)
                            }
                        )
                    }
                }

                // 2x2 Stats Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile(
                                label = "Total Scanned",
                                value = "${state.analytics.totalScanned}",
                                accent = NeonCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = "Threats Blocked",
                                value = "${state.analytics.blockedCount}",
                                accent = DangerousRed,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile(
                                label = "Suspicious",
                                value = "${state.analytics.suspiciousCount}",
                                accent = SuspiciousAmber,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = "Safe Verified",
                                value = "${state.analytics.safeCount}",
                                accent = SafeGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Quick Action Shortcuts
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionChip(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "AI Insights",
                            onClick = onOpenInsights,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionChip(
                            icon = Icons.Rounded.Apps,
                            label = "Apps",
                            onClick = onOpenAppsManagement,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionChip(
                            icon = Icons.Rounded.Assessment,
                            label = "Reports",
                            onClick = { onNavigateBottom(ScreenRoutes.THREAT_REPORTS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Dedicated App Shields Horizontal Strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Protected App Shields", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Manage",
                            color = NeonCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onOpenAppsManagement() }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(SupportedAppType.dedicatedDetectionApps) { appType ->
                            val protected = state.protectedApps.firstOrNull { it.appType == appType }
                            Column(
                                modifier = Modifier
                                    .width(86.dp)
                                    .background(SurfaceCardElevated, RoundedCornerShape(16.dp))
                                    .border(
                                        1.dp,
                                        if (protected?.isEnabled == true) BorderSubtle else DangerousRed.copy(alpha = 0.4f),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { onOpenAppDetection(appType) }
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AppIconBadge(appType = appType, size = 38.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = appType.displayName.substringBefore(" "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${protected?.totalScanned ?: 0} scans",
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }

                // Recent Alerts Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Detections", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Live Feed →",
                            color = NeonCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onOpenLiveMonitor() }
                        )
                    }
                }

                items(state.allScans.take(5), key = { it.id }) { scan ->
                    NotificationCard(
                        scan = scan,
                        onClick = { onOpenScan(scan) }
                    )
                }

                item { Spacer(Modifier.height(8.dp)) }
            }

            BottomNavigationBar(
                currentRoute = ScreenRoutes.DASHBOARD,
                onNavigate = onNavigateBottom
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    SecurityCard(modifier = modifier, borderColor = accent.copy(alpha = 0.35f)) {
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = accent)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SecurityCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp, horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}
