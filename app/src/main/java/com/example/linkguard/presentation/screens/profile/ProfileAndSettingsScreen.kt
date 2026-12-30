package com.example.linkguard.presentation.screens.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.BottomNavigationBar
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.ReusableDialog
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.navigation.ScreenRoutes
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 29: Profile and Settings Screen.
 */
@Composable
fun ProfileAndSettingsScreen(
    viewModel: SecurityDashboardViewModel,
    onNavigateBottom: (String) -> Unit,
    onOpenAppsManagement: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenFinalSuccess: () -> Unit,
    onSignedOut: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showClearDialog) {
        ReusableDialog(
            title = "Clear All History?",
            message = "Delete all scanned link records from local storage.",
            confirmText = "Clear",
            confirmColor = DangerousRed,
            onConfirm = {
                viewModel.clearAllHistory()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    if (showSignOutDialog) {
        ReusableDialog(
            title = "Sign Out?",
            message = "You'll return to the Sign In screen. Your local protection settings remain saved.",
            confirmText = "Sign Out",
            confirmColor = DangerousRed,
            onConfirm = {
                showSignOutDialog = false
                viewModel.signOut(onSignedOut)
            },
            onDismiss = { showSignOutDialog = false }
        )
    }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            CustomTopBar(
                title = "Profile & Settings",
                subtitle = "Account & shield preferences",
                onBackClick = onBack
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // User Profile Card
                item {
                    SecurityCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(PrimaryPurple.copy(alpha = 0.28f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    state.preferences.activeUserName ?: "LinkGuard Defender",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    state.preferences.activeUserEmail ?: "Local Device Profile",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(text = "SHIELD")
                        }
                    }
                }

                // Protection Toggles
                item {
                    Text("Protection Controls", style = MaterialTheme.typography.titleMedium)
                }
                item {
                    SecurityCard {
                        SettingsSwitchRow(
                            title = "Background Monitoring",
                            subtitle = if (state.isListenerGranted) "Scan incoming notifications automatically" else "Grant Notification Access first",
                            checked = state.preferences.isMonitoringEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !state.isListenerGranted) onOpenNotificationAccess()
                                else viewModel.toggleMonitoring(enabled)
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        SettingsSwitchRow(
                            title = "Instant Warning Popups",
                            subtitle = "Raise high-priority alerts for risky links",
                            checked = state.preferences.instantPopupAlerts,
                            onCheckedChange = viewModel::toggleInstantAlerts
                        )
                        Spacer(Modifier.height(12.dp))
                        SettingsSwitchRow(
                            title = "Auto-Block High Risk",
                            subtitle = "Automatically add dangerous domains to blocklist",
                            checked = state.preferences.autoBlockHighRisk,
                            onCheckedChange = viewModel::toggleAutoBlock
                        )
                    }
                }

                // AI Sensitivity Selector
                item {
                    Text("AI Detection Sensitivity", style = MaterialTheme.typography.titleMedium)
                }
                item {
                    SecurityCard {
                        SensitivityMode.entries.forEach { mode ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = state.preferences.sensitivityMode == mode,
                                    onClick = { viewModel.setSensitivityMode(mode) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = NeonCyan,
                                        unselectedColor = TextSecondary
                                    )
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text(mode.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }

                // Shortcut Navigation Rows
                item {
                    Text("Management", style = MaterialTheme.typography.titleMedium)
                }
                item {
                    SettingsNavRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Notification Access",
                        subtitle = if (state.isListenerGranted) "Granted (Live)" else "Action required",
                        badgeText = if (state.isListenerGranted) "OK" else "OFF",
                        badgeColor = if (state.isListenerGranted) SafeGreen else SuspiciousAmber,
                        onClick = onOpenNotificationAccess
                    )
                }
                item {
                    SettingsNavRow(
                        icon = Icons.Rounded.Apps,
                        title = "Protected Applications",
                        subtitle = "${state.protectedApps.count { it.isEnabled }} apps shielded",
                        onClick = onOpenAppsManagement
                    )
                }
                item {
                    SettingsNavRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "AI Protection Insights",
                        subtitle = "Recommendations & engine weights",
                        onClick = onOpenInsights
                    )
                }
                item {
                    SettingsNavRow(
                        icon = Icons.Rounded.VerifiedUser,
                        title = "Protection Summary",
                        subtitle = "View final shield status screen",
                        onClick = onOpenFinalSuccess
                    )
                }
                item {
                    SettingsNavRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = "Clear Scan History",
                        subtitle = "${state.allScans.size} records stored on device",
                        onClick = { showClearDialog = true }
                    )
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    SecondaryButton(
                        text = "Sign Out",
                        leadingIcon = Icons.Rounded.Logout,
                        borderColor = DangerousRed.copy(alpha = 0.6f),
                        contentColor = DangerousRed,
                        onClick = { showSignOutDialog = true }
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "LINKGUARD AI v1.0 • Clean Architecture • Room + Hilt + Compose",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            BottomNavigationBar(
                currentRoute = ScreenRoutes.PROFILE_SETTINGS,
                onNavigate = onNavigateBottom
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = PrimaryPurple
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    badgeText: String? = null,
    badgeColor: androidx.compose.ui.graphics.Color = NeonCyan
) {
    SecurityCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (badgeText != null) {
                StatusBadge(text = badgeText, textColor = badgeColor)
                Spacer(Modifier.width(6.dp))
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
    }
}
