package com.example.linkguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.domain.model.SupportedAppType
import com.example.linkguard.presentation.theme.BorderSubtle
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.DeepNavy
import com.example.linkguard.presentation.theme.FacebookBlue
import com.example.linkguard.presentation.theme.GmailRed
import com.example.linkguard.presentation.theme.InstagramPink
import com.example.linkguard.presentation.theme.LinkedInBlue
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SmsCyan
import com.example.linkguard.presentation.theme.SurfaceCard
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.TelegramBlue
import com.example.linkguard.presentation.theme.TextMuted
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary
import com.example.linkguard.presentation.theme.WhatsAppGreen
import com.example.linkguard.presentation.theme.XWhite
import com.example.linkguard.utils.TimeUtils

fun appAccentColor(appType: SupportedAppType): Color = when (appType) {
    SupportedAppType.WHATSAPP -> WhatsAppGreen
    SupportedAppType.INSTAGRAM -> InstagramPink
    SupportedAppType.FACEBOOK -> FacebookBlue
    SupportedAppType.X_TWITTER -> XWhite
    SupportedAppType.LINKEDIN -> LinkedInBlue
    SupportedAppType.SMS -> SmsCyan
    SupportedAppType.TELEGRAM -> TelegramBlue
    SupportedAppType.GMAIL -> GmailRed
}

fun riskColor(level: RiskLevel): Color = when (level) {
    RiskLevel.SAFE -> SafeGreen
    RiskLevel.SUSPICIOUS -> SuspiciousAmber
    RiskLevel.DANGEROUS -> DangerousRed
}

@Composable
fun AppIconBadge(
    appType: SupportedAppType,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val accent = appAccentColor(appType)
    Box(
        modifier = modifier
            .size(size)
            .background(accent.copy(alpha = 0.16f), RoundedCornerShape(13.dp))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(13.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = appType.shortLabel,
            color = accent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (size >= 44.dp) 13.sp else 11.sp
        )
    }
}

@Composable
fun NotificationCard(
    scan: ScanRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appType = SupportedAppType.fromId(scan.sourceAppId)
    val accent = riskColor(scan.riskLevel)
    SecurityCard(
        modifier = modifier,
        borderColor = if (scan.riskLevel == RiskLevel.DANGEROUS) DangerousRed.copy(alpha = 0.45f) else BorderSubtle,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconBadge(appType = appType, size = 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = scan.sourceAppName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = TimeUtils.formatRelative(scan.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = scan.domain,
                    style = MaterialTheme.typography.bodyMedium,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = scan.messagePreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RiskLevelBadge(scan.riskLevel)
                if (scan.isBlocked) {
                    StatusBadge(
                        text = "Blocked",
                        backgroundColor = DangerousRed.copy(alpha = 0.16f),
                        textColor = DangerousRed
                    )
                }
                if (scan.isSimulated) {
                    StatusBadge(
                        text = "Sample",
                        backgroundColor = PrimaryPurple.copy(alpha = 0.22f),
                        textColor = NeonCyan
                    )
                }
            }
            Text(
                text = "Risk ${scan.riskScore}/100",
                style = MaterialTheme.typography.bodySmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ThreatCard(
    scan: ScanRecord,
    onInspect: () -> Unit,
    onBlockToggle: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = riskColor(scan.riskLevel)
    SecurityCard(
        modifier = modifier,
        containerColor = if (scan.riskLevel == RiskLevel.DANGEROUS) Color(0xFF28132B) else SurfaceCard,
        borderColor = accent.copy(alpha = 0.55f),
        onClick = onInspect
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accent.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scan.threatCategory.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = scan.defangedUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${scan.sourceAppName} • Score ${scan.riskScore}/100 • ${TimeUtils.formatRelative(scan.timestamp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
        if (onBlockToggle != null) {
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = if (scan.isBlocked) "Domain Blocked ✓" else "Block Domain",
                    color = if (scan.isBlocked) SafeGreen else DangerousRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onBlockToggle() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

enum class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("dashboard", "Home", Icons.Rounded.Home),
    LIVE("live_monitor", "Live", Icons.Rounded.Radar),
    HISTORY("history", "History", Icons.Rounded.History),
    REPORTS("reports", "Reports", Icons.Rounded.Assessment),
    PROFILE("profile", "Profile", Icons.Rounded.Person)
}

@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeepNavy.copy(alpha = 0.96f),
        tonalElevation = 8.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderSubtle.copy(alpha = 0.65f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onNavigate(tab.route) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) NeonCyan else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) NeonCyan else TextMuted
                        )
                    }
                }
            }
        }
    }
}
