package com.example.linkguard.presentation.screens.success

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.presentation.components.AppLogo
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.RadarShieldIllustration
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SafeGreenBg
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.SuspiciousAmberBg
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary
import com.example.linkguard.utils.NotificationPermissionUtils

/**
 * Screen 30: Final Protection Success Screen.
 */
@Composable
fun FinalProtectionSuccessScreen(
    viewModel: SecurityDashboardViewModel,
    onReturnToDashboard: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenNotificationAccess: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        viewModel.refreshPermissions(context)
        onDispose {}
    }

    val liveActive = state.isListenerGranted && state.preferences.isMonitoringEnabled

    GradientBackground(
        variant = if (liveActive) BackgroundVariant.ALERT_SAFE else BackgroundVariant.ONBOARDING
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
                RadarShieldIllustration(
                    modifier = Modifier.fillMaxSize(),
                    ringColor = if (liveActive) SafeGreen else NeonCyan,
                    animate = true
                )
                AppLogo(
                    modifier = Modifier.size(104.dp),
                    accentColor = if (liveActive) SafeGreen else SuspiciousAmber,
                    showGlow = false
                )
            }

            Spacer(Modifier.height(14.dp))

            StatusBadge(
                text = if (liveActive) "SHIELD ACTIVE • PROTECTED" else "PROTECTION CONFIGURED",
                backgroundColor = if (liveActive) SafeGreenBg else SuspiciousAmberBg,
                textColor = if (liveActive) SafeGreen else SuspiciousAmber
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = if (liveActive) "Your Digital World\nIs Protected." else "LinkGuard AI\nIs Ready.",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (liveActive) {
                    "Live notification protection, explainable AI scoring, and instant threat alerts are running smoothly."
                } else {
                    "Your AI engine, local database, and app shields are ready. Enable Notification Access anytime for automatic live protection."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            SecurityCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    FinalStat("Score", "${state.analytics.safetyScore}", SafeGreen)
                    FinalStat("Scanned", "${state.analytics.totalScanned}", NeonCyan)
                    FinalStat("Blocked", "${state.analytics.blockedCount}", SuspiciousAmber)
                    FinalStat("Apps", "${state.protectedApps.count { it.isEnabled }}", TextPrimary)
                }
            }

            Spacer(Modifier.weight(1f))

            if (!state.isListenerGranted) {
                SecondaryButton(
                    text = "Enable Notification Access",
                    borderColor = SuspiciousAmber,
                    contentColor = SuspiciousAmber,
                    onClick = onOpenNotificationAccess
                )
                Spacer(Modifier.height(10.dp))
            }

            SecondaryButton(
                text = "Share Protection Status",
                leadingIcon = Icons.Rounded.Share,
                borderColor = NeonCyan.copy(alpha = 0.6f),
                contentColor = NeonCyan,
                onClick = {
                    NotificationPermissionUtils.shareText(
                        context,
                        "LINKGUARD AI Status",
                        "Protected by LINKGUARD AI — Safety Score: ${state.analytics.safetyScore}/100, " +
                            "${state.analytics.totalScanned} links scanned, ${state.analytics.blockedCount} threats blocked."
                    )
                }
            )
            Spacer(Modifier.height(10.dp))
            SecondaryButton(
                text = "Open Threat Reports",
                leadingIcon = Icons.Rounded.Assessment,
                onClick = onOpenReports
            )
            Spacer(Modifier.height(10.dp))
            PrimaryButton(
                text = "Back to Protection Dashboard",
                onClick = onReturnToDashboard
            )

            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun FinalStat(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
