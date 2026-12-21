package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = SaffronPrimary,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = EmeraldPrimary,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = WarmBackground,
    onBackground = InkPrimary,
    surface = WarmSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmSurfaceContainer,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = WarmSurface,
    surfaceContainer = WarmSurfaceContainer,
    outline = WarmOutline,
    outlineVariant = WarmOutline.copy(alpha = 0.7f),
    error = LiveCrimson,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = OnLiveCrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9BB4F0),
    onPrimary = NavyDark,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = NavyContainer,
    secondary = SaffronBright,
    onSecondary = OnSaffronContainer,
    secondaryContainer = Color(0xFF4F3002),
    onSecondaryContainer = SaffronContainer,
    tertiary = Color(0xFF5EEAD4),
    onTertiary = OnEmeraldContainer,
    tertiaryContainer = Color(0xFF0A3D39),
    onTertiaryContainer = EmeraldContainer,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = DarkSurface,
    surfaceContainer = DarkSurfaceContainer,
    outline = Color(0xFF33415C),
    outlineVariant = Color(0xFF28344A),
    error = Color(0xFFFCA5A5),
    errorContainer = Color(0xFF5C1111),
    onErrorContainer = LiveCrimsonContainer
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MargdarshanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
