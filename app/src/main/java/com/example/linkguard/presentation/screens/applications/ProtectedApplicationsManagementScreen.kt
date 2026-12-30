package com.example.linkguard.presentation.screens.applications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.presentation.components.AppIconBadge
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.theme.BorderSubtle
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary
import com.example.linkguard.utils.NotificationPermissionUtils

/**
 * Screen 28: Protected Applications Management Screen.
 */
@Composable
fun ProtectedApplicationsManagementScreen(
    viewModel: SecurityDashboardViewModel,
    onOpenAppDetection: (SupportedAppType) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CustomTopBar(
                title = "Protected Applications",
                subtitle = "${state.protectedApps.count { it.isEnabled }} of ${state.protectedApps.size} shields active",
                onBackClick = onBack
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SecurityCard(
                        borderColor = if (state.isListenerGranted) SafeGreen.copy(alpha = 0.5f) else SuspiciousAmber.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Android Notification Access", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (state.isListenerGranted) "Granted — per-app switches actively filter notifications."
                                    else "Not granted — grant permission to activate auto-scanning.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(
                                text = if (state.isListenerGranted) "OK" else "OFF",
                                textColor = if (state.isListenerGranted) SafeGreen else SuspiciousAmber
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        SecondaryButton(
                            text = "Open Android Notification Settings",
                            leadingIcon = Icons.Rounded.Settings,
                            height = 42.dp,
                            borderColor = NeonCyan.copy(alpha = 0.5f),
                            contentColor = NeonCyan,
                            onClick = { NotificationPermissionUtils.openNotificationListenerSettings(context) }
                        )
                    }
                }

                items(state.protectedApps, key = { it.appType.id }) { app ->
                    val hasDedicated = app.appType in SupportedAppType.dedicatedDetectionApps
                    SecurityCard(
                        borderColor = if (app.isEnabled) BorderSubtle else DangerousRed.copy(alpha = 0.4f),
                        onClick = if (hasDedicated) {
                            { onOpenAppDetection(app.appType) }
                        } else null
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIconBadge(appType = app.appType)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(app.appType.displayName, style = MaterialTheme.typography.titleSmall)
                                    if (hasDedicated) {
                                        Text("Inspect →", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                                    }
                                }
                                Text(
                                    "${app.totalScanned} scanned • ${app.threatsBlocked} threats blocked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = app.isEnabled,
                                onCheckedChange = { viewModel.toggleAppProtection(app.appType, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextPrimary,
                                    checkedTrackColor = PrimaryPurple
                                )
                            )
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    SecondaryButton(
                        text = "Permission Setup Guide",
                        onClick = onOpenNotificationAccess
                    )
                }
            }
        }
    }
}
