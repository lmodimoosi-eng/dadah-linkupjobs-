package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DadahColors = darkColorScheme(
    primary = DadahBrightGold,
    onPrimary = DadahInk,
    primaryContainer = DadahRoyalBlueMid,
    onPrimaryContainer = Color.White,
    secondary = DadahEmerald,
    onSecondary = Color.White,
    secondaryContainer = DadahDeepGreen,
    onSecondaryContainer = Color.White,
    tertiary = DadahGold,
    onTertiary = DadahInk,
    background = DadahNavyBg,
    onBackground = Color.White,
    surface = DadahNavyCard,
    onSurface = Color.White,
    surfaceVariant = DadahDarkCard,
    onSurfaceVariant = DadahMuted,
    outline = DadahGoldBorder,
    error = DadahErrorRed,
    onError = Color.White,
    errorContainer = DadahErrorSoft,
    onErrorContainer = Color(0xFFFFB4AB)
)

val DadahShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DadahLinkupTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DadahColors,
        typography = DadahTypography,
        shapes = DadahShapes,
        content = content
    )
}
