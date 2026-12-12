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

private val LightPinoyColorScheme = lightColorScheme(
    primary = JeepneyCrimson,
    onPrimary = Color.White,
    primaryContainer = JeepneyCrimsonContainer,
    onPrimaryContainer = OnJeepneyCrimsonContainer,
    secondary = ManilaSunGoldDark,
    onSecondary = Color.White,
    secondaryContainer = ManilaSunContainer,
    onSecondaryContainer = OnManilaSunContainer,
    tertiary = FiestaRoyalBlue,
    onTertiary = Color.White,
    tertiaryContainer = FiestaRoyalBlueContainer,
    onTertiaryContainer = OnFiestaRoyalBlueContainer,
    background = SampaguitaCream,
    onBackground = EspressoInk,
    surface = CrispCardSurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmSandSurface,
    onSurfaceVariant = WarmSlateInk,
    surfaceContainerLowest = CrispCardSurface,
    surfaceContainerLow = SampaguitaCream,
    surfaceContainer = WarmSandSurface,
    surfaceContainerHigh = WarmSandSurfaceHigh,
    outline = SubtleWarmOutline,
    error = PinoyRed,
    onError = Color.White,
    errorContainer = PinoyRedBg,
    onErrorContainer = Color(0xFF410002)
)

private val DarkPinoyColorScheme = darkColorScheme(
    primary = DarkCrimsonPrimary,
    onPrimary = Color(0xFF5F0010),
    primaryContainer = JeepneyCrimsonDark,
    onPrimaryContainer = JeepneyCrimsonContainer,
    secondary = DarkGoldSecondary,
    onSecondary = Color(0xFF422700),
    secondaryContainer = Color(0xFF5D3A00),
    onSecondaryContainer = ManilaSunContainer,
    tertiary = DarkTealTertiary,
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF005048),
    onTertiaryContainer = TropicalTealContainer,
    background = ManilaNightBg,
    onBackground = WarmCreamInk,
    surface = ManilaNightSurface,
    onSurface = WarmCreamInk,
    surfaceVariant = ManilaNightSurfaceHigh,
    onSurfaceVariant = SoftSandInk,
    surfaceContainerLowest = ManilaNightBg,
    surfaceContainerLow = ManilaNightSurface,
    surfaceContainer = ManilaNightSurfaceHigh,
    surfaceContainerHigh = Color(0xFF3F3029),
    outline = Color(0xFF59473D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

val PinoyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun BuhayPinoyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkPinoyColorScheme else LightPinoyColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = PinoyShapes,
        content = content
    )
}
