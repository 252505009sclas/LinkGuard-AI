package com.example.linkguard.presentation.screens.onboarding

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.linkguard.presentation.components.AppLogo
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.PageIndicatorDots
import com.example.linkguard.presentation.components.PhoneSecurityIllustration
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.RadarShieldIllustration
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.TextLavender
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 02: Get Started Screen (preserved from original LinkGuard AI design).
 */
@Composable
fun GetStartedScreen(
    onGetStarted: () -> Unit,
    onLogin: () -> Unit
) {
    GradientBackground(variant = BackgroundVariant.ONBOARDING) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppLogo(modifier = Modifier.size(36.dp), showGlow = false)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "LINKGUARD AI",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                PageIndicatorDots(totalDots = 3, selectedIndex = 0)
            }

            Spacer(Modifier.height(18.dp))

            PhoneSecurityIllustration(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(265.dp)
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "01 / GET STARTED",
                color = NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Stay Protected\nFrom Digital Scams.",
                color = TextPrimary,
                fontSize = 29.sp,
                lineHeight = 35.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "AI checks links as notifications arrive, so you\ncan spot a scam before you tap.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = "Get Started   →",
                onClick = onGetStarted
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "I already have an account",
                color = TextLavender,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable { onLogin() }
                    .padding(10.dp)
            )

            Spacer(Modifier.height(18.dp))
        }
    }
}

/**
 * Screen 03: Original Figma Frame 03 (AI Threat Radar & Real-Time Intelligence).
 * Note: Live Figma access was restricted when building; designed to seamlessly
 * extend the exact Frame 01/02 style and ready for visual tweaks once shared.
 */
@Composable
fun Frame03Screen(
    onContinue: () -> Unit,
    onSkipToAuth: () -> Unit,
    onBack: () -> Unit
) {
    GradientBackground(variant = BackgroundVariant.ONBOARDING) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "← Back",
                    color = TextLavender,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onBack() }.padding(4.dp)
                )
                PageIndicatorDots(totalDots = 3, selectedIndex = 1)
                Text(
                    text = "Skip",
                    color = NeonCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onSkipToAuth() }.padding(4.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center
            ) {
                RadarShieldIllustration(modifier = Modifier.fillMaxSize())
                AppLogo(modifier = Modifier.size(96.dp), showGlow = false)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "02 / AI INTELLIGENCE",
                color = NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Multi-Layer Link\nThreat Radar.",
                color = TextPrimary,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Every incoming URL is scored across protocol, domain reputation, homographs, and phishing cues.",
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Frame03FeatureTile(
                icon = Icons.Rounded.Bolt,
                title = "Instant Notification Scanning",
                subtitle = "WhatsApp, Instagram, Facebook, X, LinkedIn & SMS."
            )
            Spacer(Modifier.height(10.dp))
            Frame03FeatureTile(
                icon = Icons.Rounded.AutoAwesome,
                title = "Explainable AI Risk Score",
                subtitle = "Clear 0–100 rating showing exact reasons a link is risky."
            )
            Spacer(Modifier.height(10.dp))
            Frame03FeatureTile(
                icon = Icons.Rounded.VerifiedUser,
                title = "Privacy-First On-Device Engine",
                subtitle = "Analysis runs locally with optional threat reputation lookup."
            )

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge("PHISHING SHIELD", textColor = NeonCyan)
                StatusBadge("SMISHING GUARD", textColor = SafeGreen)
            }

            Spacer(Modifier.height(24.dp))

            PrimaryButton(
                text = "See How It Works   →",
                onClick = onContinue
            )

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Frame03FeatureTile(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    SecurityCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
