package com.example.linkguard.presentation.screens.live

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.presentation.components.AppLogo
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.BottomNavigationBar
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.NotificationCard
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.RadarShieldIllustration
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.navigation.ScreenRoutes
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SafeGreenBg
import com.example.linkguard.presentation.theme.SurfaceCard
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.SuspiciousAmberBg
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 13: Live Monitor Screen.
 */
@Composable
fun LiveMonitorScreen(
    viewModel: SecurityDashboardViewModel,
    onNavigateBottom: (String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf<RiskLevel?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val liveActive = state.isListenerGranted && state.preferences.isMonitoringEnabled
    val filtered = remember(state.allScans, selectedFilter) {
        if (selectedFilter == null) state.allScans else state.allScans.filter { it.riskLevel == selectedFilter }
    }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            CustomTopBar(
                title = "Live Monitor",
                subtitle = if (liveActive) "Real-time shield active" else if (!state.isListenerGranted) "Notification permission needed" else "Monitoring paused",
                onBackClick = onBack,
                actions = {
                    StatusBadge(
                        text = if (liveActive) "ACTIVE" else "IDLE",
                        backgroundColor = if (liveActive) SafeGreenBg else SuspiciousAmberBg,
                        textColor = if (liveActive) SafeGreen else SuspiciousAmber
                    )
                }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SecurityCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                                RadarShieldIllustration(
                                    modifier = Modifier.fillMaxSize(),
                                    ringColor = if (liveActive) SafeGreen else SuspiciousAmber,
                                    animate = liveActive
                                )
                                AppLogo(
                                    modifier = Modifier.size(40.dp),
                                    accentColor = if (liveActive) SafeGreen else SuspiciousAmber,
                                    showGlow = false
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (liveActive) "Scanning Notifications" else if (!state.isListenerGranted) "Access Not Granted" else "Shield Paused",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (liveActive) {
                                        "Monitoring ${state.protectedApps.count { it.isEnabled }} enabled apps for embedded URLs."
                                    } else if (!state.isListenerGranted) {
                                        "Android requires Notification Access before live scanning can begin."
                                    } else {
                                        "Tap Resume to restart automatic URL inspection."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(Modifier.height(8.dp))
                                if (!state.isListenerGranted) {
                                    Text(
                                        text = "Open Settings →",
                                        color = SuspiciousAmber,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.clickable { onOpenNotificationAccess() }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrimaryButton(
                                text = if (state.preferences.isMonitoringEnabled) "Pause Monitor" else "Resume Monitor",
                                leadingIcon = if (state.preferences.isMonitoringEnabled) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                                onClick = {
                                    if (!state.isListenerGranted && !state.preferences.isMonitoringEnabled) {
                                        onOpenNotificationAccess()
                                    } else {
                                        viewModel.toggleMonitoring(!state.preferences.isMonitoringEnabled)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        SecondaryButton(
                            text = "Test Detection Engine (Sample Scan)",
                            leadingIcon = Icons.Rounded.Bolt,
                            borderColor = NeonCyan.copy(alpha = 0.6f),
                            contentColor = NeonCyan,
                            height = 46.dp,
                            onClick = {
                                viewModel.simulateIncomingScan(SupportedAppType.WHATSAPP) { scan ->
                                    onOpenScan(scan)
                                }
                            }
                        )
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedFilter == null,
                                onClick = { selectedFilter = null },
                                label = { Text("All (${state.allScans.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryPurple,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                        items(RiskLevel.entries) { level ->
                            val count = state.allScans.count { it.riskLevel == level }
                            FilterChip(
                                selected = selectedFilter == level,
                                onClick = { selectedFilter = level },
                                label = { Text("${level.displayName} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryPurple,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        SecurityCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = TextSecondary)
                                Spacer(Modifier.width(10.dp))
                                Text("No events match this filter yet.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { scan ->
                        NotificationCard(scan = scan, onClick = { onOpenScan(scan) })
                    }
                }

                item { Spacer(Modifier.height(8.dp)) }
            }

            BottomNavigationBar(
                currentRoute = ScreenRoutes.LIVE_MONITOR,
                onNavigate = onNavigateBottom
            )
        }
    }
}
