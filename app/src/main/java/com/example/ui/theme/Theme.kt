package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SwiftVpnColorScheme = darkColorScheme(
    primary = ImmersiveGreen,
    onPrimary = Color(0xFF003912),
    primaryContainer = Color(0xFF00531D),
    onPrimaryContainer = Color(0xFF75FA8D),
    secondary = ImmersiveCyan,
    onSecondary = Color(0xFF003549),
    secondaryContainer = Color(0xFF004D68),
    onSecondaryContainer = Color(0xFFC2E8FF),
    tertiary = ImmersiveAmber,
    onTertiary = Color(0xFF432C00),
    tertiaryContainer = Color(0xFF604100),
    onTertiaryContainer = Color(0xFFFFDF9E),
    background = ImmersiveBackground,
    onBackground = TextPrimary,
    surface = ImmersiveSurface,
    onSurface = TextPrimary,
    surfaceVariant = ImmersiveSurfaceElevated,
    onSurfaceVariant = TextMuted,
    outline = ImmersiveBorder,
    outlineVariant = Color(0xFF232730),
    error = ImmersiveRed,
    onError = Color.White
)

@Composable
fun SwiftVpnTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SwiftVpnColorScheme,
        typography = Typography,
        content = content
    )
}

// Keep alias for compatibility with template
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    SwiftVpnTheme(content = content)
}

