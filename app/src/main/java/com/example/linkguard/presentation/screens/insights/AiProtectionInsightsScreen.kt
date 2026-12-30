package com.example.linkguard.presentation.screens.insights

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.RiskLevelBadge
import com.example.linkguard.presentation.components.RiskScoreCard
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.riskColor
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 27: AI Protection Insights Screen.
 */
@Composable
fun AiProtectionInsightsScreen(
    viewModel: SecurityDashboardViewModel,
    onOpenNotificationAccess: () -> Unit,
    onOpenAppsManagement: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAppDetection: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CustomTopBar(
                title = "AI Protection Insights",
                subtitle = "Personalized defense intelligence",
                onBackClick = onBack
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    RiskScoreCard(
                        score = state.analytics.safetyScore,
                        label = "Security Posture Score",
                        subtitle = "Computed from real scan outcomes, blocked threats & active permissions.",
                        isSafetyScore = true
                    )
                }

                item {
                    Text("Actionable Recommendations", style = MaterialTheme.typography.titleMedium)
                }

                items(state.insights, key = { it.id }) { insight ->
                    val accent = riskColor(insight.severity)
                    SecurityCard(borderColor = accent.copy(alpha = 0.4f)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(accent.copy(alpha = 0.16f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(insight.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    RiskLevelBadge(insight.severity)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(insight.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                if (insight.actionLabel != null) {
                                    Spacer(Modifier.height(10.dp))
                                    SecondaryButton(
                                        text = insight.actionLabel,
                                        borderColor = accent.copy(alpha = 0.6f),
                                        contentColor = accent,
                                        height = 40.dp,
                                        onClick = {
                                            when (insight.id) {
                                                "listener_missing" -> onOpenNotificationAccess()
                                                "top_target_app" -> insight.actionAppId?.let(onOpenAppDetection)
                                                "disabled_critical_apps" -> onOpenAppsManagement()
                                                "upgrade_sensitivity" -> onOpenProfile()
                                                "unblocked_threats" -> onOpenHistory()
                                                else -> onBack()
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Engine transparency weights card
                item {
                    SecurityCard {
                        Text("AI Scoring Model Weights", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                        Spacer(Modifier.height(8.dp))
                        WeightRow("Brand Impersonation / Spoof", "+34 max")
                        WeightRow("Raw IPv4 Address Host", "+32")
                        WeightRow("Homograph / Punycode (xn--)", "+30")
                        WeightRow("@ Redirection Trick", "+28")
                        WeightRow("Phishing / Scam Keywords", "+24 max")
                        WeightRow("High-Abuse TLD (.xyz/.top/.click)", "+20")
                        WeightRow("Shortened Redirect (bit.ly/t.co)", "+18")
                        WeightRow("Unencrypted HTTP Scheme", "+15")
                        WeightRow("Verified Official Domain", "-18")
                    }
                }
            }
        }
    }
}

@Composable
private fun WeightRow(label: String, weight: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(weight, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}
