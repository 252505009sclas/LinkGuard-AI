package com.example.linkguard.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.GradientBottom
import com.example.linkguard.presentation.theme.GradientMiddle
import com.example.linkguard.presentation.theme.GradientMiddleSplash
import com.example.linkguard.presentation.theme.GradientTopOnboarding
import com.example.linkguard.presentation.theme.GradientTopSplash
import com.example.linkguard.presentation.theme.NeonCyan
import com.example.linkguard.presentation.theme.NeonCyanBright
import com.example.linkguard.presentation.theme.NeonCyanSoft
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.PrimaryPurpleLight
import com.example.linkguard.presentation.theme.SafeGreen
import com.example.linkguard.presentation.theme.ShieldBlue
import com.example.linkguard.presentation.theme.ShieldBlueLight
import com.example.linkguard.presentation.theme.ShieldViolet
import com.example.linkguard.presentation.theme.SuspiciousAmber

enum class BackgroundVariant {
    SPLASH, ONBOARDING, STANDARD, ALERT_DANGER, ALERT_WARNING, ALERT_SAFE
}

@Composable
fun GradientBackground(
    modifier: Modifier = Modifier,
    variant: BackgroundVariant = BackgroundVariant.STANDARD,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = when (variant) {
        BackgroundVariant.SPLASH -> listOf(GradientTopSplash, GradientMiddleSplash, GradientBottom)
        BackgroundVariant.ONBOARDING -> listOf(GradientTopOnboarding, GradientMiddle, GradientBottom)
        BackgroundVariant.STANDARD -> listOf(Color(0xFF1F164B), Color(0xFF121232), GradientBottom)
        BackgroundVariant.ALERT_DANGER -> listOf(Color(0xFF471226), Color(0xFF1D1029), GradientBottom)
        BackgroundVariant.ALERT_WARNING -> listOf(Color(0xFF3F2B14), Color(0xFF1A142E), GradientBottom)
        BackgroundVariant.ALERT_SAFE -> listOf(Color(0xFF0E3A37), Color(0xFF111735), GradientBottom)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors)),
        content = content
    )
}

@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonCyan,
    showGlow: Boolean = true
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f

        if (showGlow) {
            drawCircle(
                color = PrimaryPurple.copy(alpha = 0.22f),
                radius = size.minDimension * 0.48f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.08f),
                radius = size.minDimension * 0.39f,
                center = Offset(cx, cy)
            )
        }

        val shield = Path().apply {
            moveTo(cx, size.height * 0.08f)
            lineTo(size.width * 0.84f, size.height * 0.25f)
            lineTo(size.width * 0.80f, size.height * 0.59f)
            quadraticTo(cx, size.height * 0.93f, size.width * 0.20f, size.height * 0.59f)
            lineTo(size.width * 0.16f, size.height * 0.25f)
            close()
        }

        drawPath(
            path = shield,
            brush = Brush.linearGradient(listOf(ShieldBlue, PrimaryPurpleLight))
        )
        drawPath(
            path = shield,
            color = accentColor,
            style = Stroke(width = (size.minDimension * 0.025f).coerceAtLeast(1.5f))
        )

        rotate(-42f, Offset(cx, cy)) {
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(cx - size.width * 0.20f, cy - size.height * 0.06f),
                size = Size(size.width * 0.28f, size.height * 0.12f),
                cornerRadius = CornerRadius(size.minDimension * 0.06f),
                style = Stroke(width = (size.minDimension * 0.036f).coerceAtLeast(1.8f))
            )
            drawRoundRect(
                color = NeonCyanBright,
                topLeft = Offset(cx - size.width * 0.08f, cy - size.height * 0.06f),
                size = Size(size.width * 0.28f, size.height * 0.12f),
                cornerRadius = CornerRadius(size.minDimension * 0.06f),
                style = Stroke(width = (size.minDimension * 0.036f).coerceAtLeast(1.8f))
            )
        }
    }
}

@Composable
fun PhoneSecurityIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val scale = size.minDimension / 280f

        drawCircle(
            color = Color(0xFF5738B5).copy(alpha = 0.20f),
            radius = 112f * scale,
            center = Offset(cx, cy)
        )

        rotate(-12f, Offset(cx, cy)) {
            drawRoundRect(
                color = Color(0xFF8065FF),
                topLeft = Offset(cx - 65f * scale, cy - 122f * scale),
                size = Size(130f * scale, 244f * scale),
                cornerRadius = CornerRadius(14f * scale),
                style = Stroke(width = 4.5f * scale)
            )
            drawRoundRect(
                color = Color(0xFF17184D),
                topLeft = Offset(cx - 56f * scale, cy - 113f * scale),
                size = Size(112f * scale, 226f * scale),
                cornerRadius = CornerRadius(11f * scale)
            )
        }

        val shield = Path().apply {
            moveTo(cx, cy - 64f * scale)
            lineTo(cx + 54f * scale, cy - 42f * scale)
            lineTo(cx + 49f * scale, cy + 24f * scale)
            quadraticTo(cx, cy + 80f * scale, cx - 49f * scale, cy + 24f * scale)
            lineTo(cx - 54f * scale, cy - 42f * scale)
            close()
        }

        drawPath(
            path = shield,
            brush = Brush.linearGradient(listOf(ShieldBlueLight, ShieldViolet))
        )
        drawPath(
            path = shield,
            color = NeonCyan,
            style = Stroke(width = 3f * scale)
        )

        rotate(-42f, Offset(cx, cy)) {
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(cx - 28f * scale, cy - 9f * scale),
                size = Size(39f * scale, 18f * scale),
                cornerRadius = CornerRadius(9f * scale),
                style = Stroke(width = 4.5f * scale)
            )
            drawRoundRect(
                color = NeonCyanBright,
                topLeft = Offset(cx - 10f * scale, cy - 9f * scale),
                size = Size(39f * scale, 18f * scale),
                cornerRadius = CornerRadius(9f * scale),
                style = Stroke(width = 4.5f * scale)
            )
        }

        rotate(-12f, Offset(cx, cy)) {
            drawOval(
                color = NeonCyan.copy(alpha = 0.85f),
                topLeft = Offset(cx - 142f * scale, cy - 35f * scale),
                size = Size(284f * scale, 88f * scale),
                style = Stroke(width = 2.2f * scale)
            )
        }

        drawRoundRect(
            color = Color(0xFF6254A8),
            topLeft = Offset(cx - 122f * scale, cy - 18f * scale),
            size = Size(40f * scale, 40f * scale),
            cornerRadius = CornerRadius(9f * scale)
        )
        drawCircle(
            color = NeonCyanSoft,
            radius = 7f * scale,
            center = Offset(cx - 102f * scale, cy + 2f * scale),
            style = Stroke(width = 2.5f * scale)
        )

        drawRoundRect(
            color = Color(0xFF6254A8),
            topLeft = Offset(cx + 84f * scale, cy + 18f * scale),
            size = Size(40f * scale, 40f * scale),
            cornerRadius = CornerRadius(9f * scale)
        )
        drawLine(
            color = NeonCyanSoft,
            start = Offset(cx + 93f * scale, cy + 38f * scale),
            end = Offset(cx + 102f * scale, cy + 47f * scale),
            strokeWidth = 4f * scale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = NeonCyanSoft,
            start = Offset(cx + 102f * scale, cy + 47f * scale),
            end = Offset(cx + 117f * scale, cy + 29f * scale),
            strokeWidth = 4f * scale,
            cap = StrokeCap.Round
        )

        drawCircle(NeonCyan, radius = 4f * scale, center = Offset(cx - 98f * scale, cy - 106f * scale))
        drawCircle(Color(0xFF9D83FF), radius = 4.5f * scale, center = Offset(cx + 132f * scale, cy - 108f * scale))
        drawCircle(NeonCyan, radius = 3.5f * scale, center = Offset(cx - 68f * scale, cy + 94f * scale))
    }
}

@Composable
fun RadarShieldIllustration(
    modifier: Modifier = Modifier,
    ringColor: Color = NeonCyan,
    animate: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "radar")
    val pulse by if (animate) {
        transition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        transition.animateFloat(
            initialValue = 0.9f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(tween(1000)),
            label = "static"
        )
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension * 0.46f

        drawCircle(
            color = ringColor.copy(alpha = 0.08f),
            radius = maxR * pulse,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = ringColor.copy(alpha = 0.25f),
            radius = maxR,
            center = Offset(cx, cy),
            style = Stroke(width = 2f)
        )
        drawCircle(
            color = ringColor.copy(alpha = 0.40f),
            radius = maxR * 0.72f,
            center = Offset(cx, cy),
            style = Stroke(width = 2f)
        )
        drawCircle(
            color = PrimaryPurpleLight.copy(alpha = 0.55f),
            radius = maxR * 0.46f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.5f)
        )

        // Orbital threat nodes
        drawCircle(SafeGreen, radius = 7f, center = Offset(cx - maxR * 0.65f, cy - maxR * 0.30f))
        drawCircle(SuspiciousAmber, radius = 6f, center = Offset(cx + maxR * 0.68f, cy - maxR * 0.22f))
        drawCircle(DangerousRed, radius = 7f, center = Offset(cx + maxR * 0.42f, cy + maxR * 0.60f))
        drawCircle(NeonCyan, radius = 5f, center = Offset(cx - maxR * 0.46f, cy + maxR * 0.56f))
    }
}
