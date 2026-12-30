package com.example.linkguard.presentation.screens.howitworks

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.PageIndicatorDots
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.SecondaryButton
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.SuspiciousAmber
import com.example.linkguard.presentation.theme.TextLavender
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 04: How It Works Screen.
 */
@Composable
fun HowItWorksScreen(
    onCreateAccount: () -> Unit,
    onLogin: () -> Unit,
    onBack: () -> Unit
) {
    GradientBackground(variant = BackgroundVariant.ONBOARDING) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "← Back",
                    color = TextLavender,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onBack() }.padding(4.dp)
                )
                PageIndicatorDots(totalDots = 3, selectedIndex = 2)
                Spacer(Modifier.width(48.dp))
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "03 / HOW IT WORKS",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Three Steps Between\nYou & Phishing.",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "LinkGuard AI intercepts risky links automatically using Android's official notification listener.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            PipelineStepCard(
                stepNumber = "01",
                icon = Icons.Rounded.NotificationsActive,
                accentColor = NeonCyan,
                title = "Capture & Extract URLs",
                description = "When a message arrives on a protected app, our listener reads only the notification preview to extract embedded web links."
            )
            Spacer(Modifier.height(14.dp))
            PipelineStepCard(
                stepNumber = "02",
                icon = Icons.Rounded.Psychology,
                accentColor = SuspiciousAmber,
                title = "AI Risk Analysis Engine",
                description = "Each URL is evaluated for IP hosts, punycode spoofing, brand impersonation, high-abuse TLDs, entropy, and phishing keywords."
            )
            Spacer(Modifier.height(14.dp))
            PipelineStepCard(
                stepNumber = "03",
                icon = Icons.Rounded.Shield,
                accentColor = SafeGreen,
                title = "Instant Warning & History",
                description = "Safe links stay quiet. Suspicious or dangerous links trigger an instant warning popup and save a full report to your device."
            )

            Spacer(Modifier.height(18.dp))

            SecurityCard(containerColor = PrimaryPurple.copy(alpha = 0.16f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Zero Hidden Uploads", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(Modifier.height(2.dp))
                        Text("You control which apps are monitored and can pause anytime.", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusBadge("PRIVATE")
                }
            }

            Spacer(Modifier.height(28.dp))

            PrimaryButton(
                text = "Create Account   →",
                onClick = onCreateAccount
            )
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                text = "Sign In to Existing Account",
                onClick = onLogin
            )
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun PipelineStepCard(
    stepNumber: String,
    icon: ImageVector,
    accentColor: Color,
    title: String,
    description: String
) {
    SecurityCard(borderColor = accentColor.copy(alpha = 0.4f)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(accentColor.copy(alpha = 0.14f), CircleShape)
                    .border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("STEP $stepNumber", style = MaterialTheme.typography.labelSmall, color = accentColor)
                }
                Spacer(Modifier.height(4.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
