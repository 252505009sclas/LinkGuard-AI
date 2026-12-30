package com.example.linkguard.presentation.screens.protection

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phishing
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.SensitivityMode
import com.example.linkguard.presentation.components.AppIconBadge
import com.example.linkguard.presentation.components.AppLogo
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.theme.BorderSubtle
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.DangerousRedBg
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SafeGreenBg
import com.example.linkguard.presentation.theme.SurfaceBadge
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.SuspiciousAmberBg
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary
import com.example.linkguard.utils.NotificationPermissionUtils

/**
 * Screen 08: Protection Setup Screen (Step 1 of 3).
 */
@Composable
fun ProtectionSetupScreen(
    viewModel: ProtectionSetupViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CustomTopBar(
                title = "Protection Setup",
                subtitle = "Step 1 of 3 • Configure AI Shield",
                onBackClick = onBack
            )
            LinearProgressIndicator(
                progress = { 0.33f },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).height(5.dp),
                color = NeonCyan,
                trackColor = SurfaceBadge
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 18.dp)
            ) {
                Text("Active Threat Layers", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "LinkGuard AI inspects links across four deterministic detection engines.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(14.dp))

                ShieldLayerRow(Icons.Rounded.Phishing, "Phishing & Credential Guard", "Flags fake logins, OTP traps & urgency lures.")
                Spacer(Modifier.height(10.dp))
                ShieldLayerRow(Icons.Rounded.Spellcheck, "Homograph & Brand Spoof", "Detects punycode (xn--) & lookalike domains.")
                Spacer(Modifier.height(10.dp))
                ShieldLayerRow(Icons.Rounded.LinkOff, "Shortened URL Unmasking", "Adds caution weight to bit.ly, t.co & tinyurl.")
                Spacer(Modifier.height(10.dp))
                ShieldLayerRow(Icons.Rounded.Security, "IP & Malware Vector Check", "Blocks numeric IP hosts, custom ports & APKs.")

                Spacer(Modifier.height(22.dp))
                Text("AI Sensitivity Level", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))

                SensitivityMode.entries.forEach { mode ->
                    val selected = prefs.sensitivityMode == mode
                    SecurityCard(
                        borderColor = if (selected) NeonCyan else BorderSubtle,
                        onClick = { viewModel.setSensitivity(mode) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selected,
                                onClick = { viewModel.setSensitivity(mode) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = NeonCyan,
                                    unselectedColor = TextSecondary
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(mode.displayName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    if (mode == SensitivityMode.STANDARD) StatusBadge("Recommended")
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(mode.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            Box(modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp)) {
                PrimaryButton(text = "Select Protected Apps   →", onClick = onContinue)
            }
        }
    }
}

@Composable
private fun ShieldLayerRow(icon: ImageVector, title: String, subtitle: String) {
    SecurityCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NeonCyan.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * Screen 09: Protected Apps Selection Screen (Step 2 of 3).
 */
@Composable
fun ProtectedAppsSelectionScreen(
    viewModel: ProtectionSetupViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val apps by viewModel.protectedApps.collectAsStateWithLifecycle()
    val enabledCount = apps.count { it.isEnabled }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CustomTopBar(
                title = "Protected Apps",
                subtitle = "Step 2 of 3 • $enabledCount of ${apps.size} selected",
                onBackClick = onBack,
                actions = {
                    Text(
                        text = if (enabledCount == apps.size) "Clear" else "Select All",
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.setAllAppsEnabled(enabledCount != apps.size) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            )
            LinearProgressIndicator(
                progress = { 0.66f },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).height(5.dp),
                color = NeonCyan,
                trackColor = SurfaceBadge
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Choose which messaging and social apps LinkGuard AI should monitor for incoming links.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(4.dp))

                apps.forEach { app ->
                    SecurityCard(
                        borderColor = if (app.isEnabled) NeonCyan.copy(alpha = 0.45f) else BorderSubtle,
                        onClick = { viewModel.toggleApp(app.appType, !app.isEnabled) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIconBadge(appType = app.appType)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.appType.displayName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(app.appType.riskFocus, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Switch(
                                checked = app.isEnabled,
                                onCheckedChange = { viewModel.toggleApp(app.appType, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextPrimary,
                                    checkedTrackColor = PrimaryPurple
                                )
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp)) {
                PrimaryButton(
                    text = "Continue to Permissions   →",
                    onClick = onContinue
                )
            }
        }
    }
}

/**
 * Screen 10: Notification Access Screen (Step 3 of 3).
 * Checks real Android NotificationListenerService access and never fakes active status.
 */
@Composable
fun NotificationAccessScreen(
    viewModel: ProtectionSetupViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val listenerGranted by viewModel.listenerGranted.collectAsStateWithLifecycle()
    val postGranted by viewModel.postNotificationGranted.collectAsStateWithLifecycle()

    val postPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissionState(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissionState(context)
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
                title = "Notification Access",
                subtitle = "Step 3 of 3 • Android Permission",
                onBackClick = onBack
            )
            LinearProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).height(5.dp),
                color = if (listenerGranted) SafeGreen else SuspiciousAmber,
                trackColor = SurfaceBadge
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            (if (listenerGranted) SafeGreen else SuspiciousAmber).copy(alpha = 0.14f),
                            CircleShape
                        )
                        .border(2.dp, if (listenerGranted) SafeGreen else SuspiciousAmber, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (listenerGranted) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (listenerGranted) SafeGreen else SuspiciousAmber,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = if (listenerGranted) "Notification Access Active" else "Enable Link Monitoring",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (listenerGranted) {
                        "Android confirmed LinkGuard AI Link Shield is enabled. Incoming URLs from selected apps will be analyzed."
                    } else {
                        "To detect scam links inside incoming notifications before you tap, enable \"LinkGuard AI Link Shield\" in Android Notification Access Settings."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                // Real Status Card 1: Notification Listener Service
                SecurityCard(
                    containerColor = if (listenerGranted) SafeGreenBg else DangerousRedBg,
                    borderColor = if (listenerGranted) SafeGreen else DangerousRed
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (listenerGranted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = if (listenerGranted) SafeGreen else DangerousRed
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notification Listener Service", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = if (listenerGranted) "GRANTED • Real-time monitoring ready" else "NOT GRANTED • Monitoring inactive",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (listenerGranted) SafeGreen else DangerousRed
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Real Status Card 2: POST_NOTIFICATIONS
                SecurityCard(
                    containerColor = if (postGranted) SafeGreenBg else SuspiciousAmberBg,
                    borderColor = if (postGranted) SafeGreen else SuspiciousAmber
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (postGranted) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (postGranted) SafeGreen else SuspiciousAmber
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Threat Alert Notifications", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = if (postGranted) "GRANTED • Instant alerts enabled" else "RECOMMENDED • Allow popup alerts",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (postGranted) SafeGreen else SuspiciousAmber
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                PrimaryButton(
                    text = if (listenerGranted) "Review Android Settings" else "Open Notification Access Settings",
                    leadingIcon = Icons.Rounded.Settings,
                    onClick = { NotificationPermissionUtils.openNotificationListenerSettings(context) }
                )

                if (!postGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton(
                        text = "Allow Alert Notifications",
                        borderColor = SuspiciousAmber,
                        contentColor = SuspiciousAmber,
                        onClick = { postPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                    )
                }

                Spacer(Modifier.height(14.dp))

                SecurityCard {
                    Text("Privacy Guarantee", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "LinkGuard AI ignores apps you haven't selected, never stores private chat threads without URLs, and lets you revoke access anytime in Android Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Box(modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp)) {
                SecondaryButton(
                    text = if (listenerGranted) "Finish Setup   →" else "Continue Without Access (Manual Mode)   →",
                    borderColor = if (listenerGranted) SafeGreen else BorderSubtle,
                    contentColor = if (listenerGranted) SafeGreen else TextPrimary,
                    onClick = {
                        viewModel.completeSetup()
                        onContinue()
                    }
                )
            }
        }
    }
}

/**
 * Screen 11: Setup Complete Screen.
 */
@Composable
fun SetupCompleteScreen(
    viewModel: ProtectionSetupViewModel,
    onOpenDashboard: () -> Unit,
    onOpenNotificationAccess: () -> Unit
) {
    val context = LocalContext.current
    val apps by viewModel.protectedApps.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val listenerGranted by viewModel.listenerGranted.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        viewModel.refreshPermissionState(context)
        onDispose {}
    }

    GradientBackground(variant = if (listenerGranted) BackgroundVariant.ALERT_SAFE else BackgroundVariant.ONBOARDING) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            AppLogo(
                modifier = Modifier.size(140.dp),
                accentColor = if (listenerGranted) SafeGreen else SuspiciousAmber
            )

            Spacer(Modifier.height(18.dp))

            StatusBadge(
                text = if (listenerGranted) "SETUP COMPLETE • ACTIVE" else "MANUAL MODE READY",
                backgroundColor = if (listenerGranted) SafeGreenBg else SuspiciousAmberBg,
                textColor = if (listenerGranted) SafeGreen else SuspiciousAmber
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = if (listenerGranted) "You're Protected\nby LinkGuard AI." else "Almost Ready for\nLive Protection.",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (listenerGranted) {
                    "Background notification monitoring is enabled for your selected applications."
                } else {
                    "Manual link scanning is ready. Enable Notification Access anytime to turn on automatic background protection."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            SecurityCard {
                SummaryMetricRow("Protected Apps", "${apps.count { it.isEnabled }} enabled")
                Spacer(Modifier.height(10.dp))
                SummaryMetricRow("AI Sensitivity", prefs.sensitivityMode.displayName)
                Spacer(Modifier.height(10.dp))
                SummaryMetricRow(
                    "Notification Access",
                    if (listenerGranted) "Granted (Live)" else "Not Granted",
                    valueColor = if (listenerGranted) SafeGreen else SuspiciousAmber
                )
                Spacer(Modifier.height(10.dp))
                SummaryMetricRow("Auto-Block High Risk", if (prefs.autoBlockHighRisk) "Enabled" else "Off")
            }

            Spacer(Modifier.weight(1f))

            if (!listenerGranted) {
                SecondaryButton(
                    text = "Grant Notification Access",
                    borderColor = SuspiciousAmber,
                    contentColor = SuspiciousAmber,
                    onClick = onOpenNotificationAccess
                )
                Spacer(Modifier.height(10.dp))
            }

            PrimaryButton(
                text = "Open Protection Dashboard   →",
                onClick = onOpenDashboard
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SummaryMetricRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor)
    }
}
