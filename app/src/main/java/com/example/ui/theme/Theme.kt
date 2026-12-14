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
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = RoyalIndigo,
    onSecondary = Color.White,
    secondaryContainer = RoyalIndigoContainer,
    onSecondaryContainer = OnRoyalIndigoContainer,
    tertiary = ExpressEmerald,
    onTertiary = Color.White,
    tertiaryContainer = ExpressEmeraldContainer,
    onTertiaryContainer = OnExpressEmeraldContainer,
    background = WarmIvoryBackground,
    onBackground = InkDark,
    surface = WarmSurface,
    onSurface = InkDark,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline,
    error = StatusDanger,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SaffronDarkPrimary,
    onPrimary = Color(0xFF3E1000),
    primaryContainer = SaffronDeep,
    onPrimaryContainer = Color(0xFFFFEDE6),
    secondary = IndigoDarkSecondary,
    onSecondary = Color(0xFF0A1D5C),
    secondaryContainer = RoyalIndigo,
    onSecondaryContainer = Color(0xFFE4EBFF),
    tertiary = EmeraldDarkTertiary,
    onTertiary = Color(0xFF003824),
    tertiaryContainer = Color(0xFF065F46),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = DarkCanvas,
    onBackground = Color(0xFFF6EDE7),
    surface = DarkSurface,
    onSurface = Color(0xFFF6EDE7),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBBDB4),
    outline = DarkOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

val ShankarBhaiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShankarBhaiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShankarBhaiTypography,
        shapes = ShankarBhaiShapes,
        content = content
    )
}
