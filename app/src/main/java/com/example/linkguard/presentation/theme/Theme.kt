package com.example.linkguard.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LinkGuardColorScheme = darkColorScheme(
    primary = PrimaryPurple,
    onPrimary = TextPrimary,
    primaryContainer = SurfaceCardHighlight,
    onPrimaryContainer = TextLavender,
    secondary = NeonCyan,
    onSecondary = DeepNavy,
    secondaryContainer = SurfaceBadge,
    onSecondaryContainer = BadgeTextCyan,
    tertiary = ShieldViolet,
    onTertiary = TextPrimary,
    background = GradientBottom,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = DangerousRed,
    onError = TextPrimary,
    errorContainer = DangerousRedBg,
    onErrorContainer = DangerousRed
)

@Composable
fun LinkGuardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LinkGuardColorScheme,
        typography = LinkGuardTypography,
        shapes = LinkGuardShapes,
        content = content
    )
}
