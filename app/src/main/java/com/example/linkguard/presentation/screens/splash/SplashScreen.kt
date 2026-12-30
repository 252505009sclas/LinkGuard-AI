package com.example.linkguard.presentation.screens.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.linkguard.presentation.components.AppLogo
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.PrimaryButton
import com.example.linkguard.presentation.components.StatusBadge
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.TextLavender
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 01: Splash Screen (preserved from original LinkGuard AI design).
 */
@Composable
fun SplashScreen(
    onLaunch: () -> Unit
) {
    GradientBackground(variant = BackgroundVariant.SPLASH) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))

            Text(
                text = "L / G  •  SECURITY SYSTEMS",
                color = TextLavender,
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.weight(1f))

            AppLogo(modifier = Modifier.size(220.dp))

            Spacer(Modifier.height(15.dp))

            Text(
                text = "AI LINK INTELLIGENCE",
                color = NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "LINKGUARD AI",
                color = TextPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Your Digital World. Our Protection.",
                color = TextSecondary,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatusBadge(text = "REAL-TIME")
                StatusBadge(text = "ANDROID")
            }

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = "Launch Experience   →",
                onClick = onLaunch
            )

            Spacer(Modifier.height(26.dp))
        }
    }
}
