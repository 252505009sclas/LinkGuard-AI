package com.example.linkguard.presentation.screens.reports

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.presentation.components.AppIconBadge
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.BottomNavigationBar
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.ThreatCard
import com.example.linkguard.presentation.components.appAccentColor
import com.example.linkguard.presentation.navigation.ScreenRoutes
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SurfaceBadge
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.TextMuted
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary
import com.example.linkguard.utils.NotificationPermissionUtils

/**
 * Screen 26: Threat Reports Screen (with data-driven Canvas analytics charts).
 */
@Composable
fun ThreatReportsScreen(
    viewModel: SecurityDashboardViewModel,
    onNavigateBottom: (String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val analytics = state.analytics
    val riskyScans = state.allScans.filter { it.riskLevel != RiskLevel.SAFE }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            CustomTopBar(
                title = "Threat Reports",
                subtitle = "Analytics & security breakdown",
                onBackClick = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            val summary = buildString {
                                appendLine("LINKGUARD AI Threat Report")
                                appendLine("Safety Score: ${analytics.safetyScore}/100")
                                appendLine("Total Scanned: ${analytics.totalScanned}")
                                appendLine("Safe: ${analytics.safeCount}")
                                appendLine("Suspicious: ${analytics.suspiciousCount}")
                                appendLine("Dangerous: ${analytics.dangerousCount}")
                                appendLine("Blocked: ${analytics.blockedCount}")
                            }
                            NotificationPermissionUtils.shareText(context, "LinkGuard AI Report", summary)
                        }
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share report", tint = NeonCyan)
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Distribution Donut Card
                item {
                    SecurityCard {
                        Text("Verdict Distribution", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.size(112.dp)) {
                                    val total = analytics.totalScanned.coerceAtLeast(1).toFloat()
                                    val safeSweep = (analytics.safeCount / total) * 360f
                                    val suspSweep = (analytics.suspiciousCount / total) * 360f
                                    val dangSweep = (analytics.dangerousCount / total) * 360f
                                    val stroke = Stroke(width = 20f, cap = StrokeCap.Butt)

                                    if (analytics.totalScanned == 0) {
                                        drawArc(SurfaceBadge, 0f, 360f, false, style = stroke)
                                    } else {
                                        var start = -90f
                                        drawArc(SafeGreen, start, safeSweep, false, style = stroke)
                                        start += safeSweep
                                        drawArc(SuspiciousAmber, start, suspSweep, false, style = stroke)
                                        start += suspSweep
                                        drawArc(DangerousRed, start, dangSweep, false, style = stroke)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${analytics.totalScanned}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                    Text("scans", fontSize = 10.sp, color = TextMuted)
                                }
                            }
                            Spacer(Modifier.width(20.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                LegendRow(SafeGreen, "Safe Links", analytics.safeCount)
                                LegendRow(SuspiciousAmber, "Suspicious", analytics.suspiciousCount)
                                LegendRow(DangerousRed, "Dangerous", analytics.dangerousCount)
                                LegendRow(NeonCyan, "Blocked", analytics.blockedCount)
                            }
                        }
                    }
                }

                // 7-Day Activity Bar Chart
                item {
                    SecurityCard {
                        Text("7-Day Scan Activity", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("Cyan = total scans • Red = risky detections", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Spacer(Modifier.height(14.dp))
                        val dailyTotal = analytics.dailyScans
                        val dailyRisk = analytics.dailyThreats
                        val maxVal = (dailyTotal.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1).toFloat()

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val count = dailyTotal.size.coerceAtLeast(1)
                            val slotWidth = size.width / count
                            val barWidth = slotWidth * 0.42f
                            dailyTotal.forEachIndexed { idx, (_, scansCount) ->
                                val riskCount = dailyRisk.getOrNull(idx)?.second ?: 0
                                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                                val totalH = (scansCount / maxVal) * (size.height - 16f)
                                val riskH = (riskCount / maxVal) * (size.height - 16f)
                                drawRoundRect(
                                    color = NeonCyan.copy(alpha = 0.65f),
                                    topLeft = Offset(x, size.height - totalH),
                                    size = Size(barWidth, totalH.coerceAtLeast(6f)),
                                    cornerRadius = CornerRadius(6f)
                                )
                                if (riskCount > 0) {
                                    drawRoundRect(
                                        color = DangerousRed,
                                        topLeft = Offset(x, size.height - riskH),
                                        size = Size(barWidth, riskH.coerceAtLeast(6f)),
                                        cornerRadius = CornerRadius(6f)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            dailyTotal.forEach { (day, _) ->
                                Text(day, fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }
                }

                // Top Targeted Apps
                if (analytics.topTargetedApps.isNotEmpty()) {
                    item {
                        SecurityCard {
                            Text("Top Targeted Apps", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(12.dp))
                            val maxAppCount = analytics.topTargetedApps.maxOf { it.second }.coerceAtLeast(1).toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                analytics.topTargetedApps.take(5).forEach { (appType, count) ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AppIconBadge(appType = appType, size = 34.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(appType.displayName, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                                Text("$count scans", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            LinearProgressIndicator(
                                                progress = { count / maxAppCount },
                                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                                color = appAccentColor(appType),
                                                trackColor = SurfaceBadge
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Threat Categories Breakdown
                if (analytics.categoryBreakdown.isNotEmpty()) {
                    item {
                        SecurityCard {
                            Text("Threat Categories", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            analytics.categoryBreakdown.forEach { (category, count) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(category.displayName, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    Text("$count", style = MaterialTheme.typography.titleSmall, color = DangerousRed)
                                }
                            }
                        }
                    }
                }

                // Recent Flagged Threats
                if (riskyScans.isNotEmpty()) {
                    item {
                        Text("Flagged Threats (${riskyScans.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    items(riskyScans.take(6), key = { it.id }) { scan ->
                        ThreatCard(
                            scan = scan,
                            onInspect = { onOpenScan(scan) },
                            onBlockToggle = { viewModel.toggleBlockScan(scan) }
                        )
                    }
                }

                item { Spacer(Modifier.height(6.dp)) }
            }

            BottomNavigationBar(
                currentRoute = ScreenRoutes.THREAT_REPORTS,
                onNavigate = onNavigateBottom
            )
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text("$label: ", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text("$count", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
    }
}
