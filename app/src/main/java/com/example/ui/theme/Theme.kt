package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DarkTealPrimary,
    onPrimary = DarkOnTealPrimary,
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = DarkOnTealContainer,
    secondary = DarkMintSecondary,
    onSecondary = DarkOnMintSecondary,
    secondaryContainer = DarkMintContainer,
    onSecondaryContainer = DarkOnMintContainer,
    tertiary = DarkCrimsonTertiary,
    onTertiary = DarkOnCrimsonTertiary,
    tertiaryContainer = DarkCrimsonContainer,
    onTertiaryContainer = DarkOnCrimsonContainer,
    background = DarkCanvasBackground,
    onBackground = LightTextPrimary,
    surface = DarkCardSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = OnTealPrimary,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = OnTealPrimaryContainer,
    secondary = MintSecondary,
    onSecondary = OnMintSecondary,
    secondaryContainer = MintSecondaryContainer,
    onSecondaryContainer = OnMintSecondaryContainer,
    tertiary = CrimsonTertiary,
    onTertiary = OnCrimsonTertiary,
    tertiaryContainer = CrimsonTertiaryContainer,
    onTertiaryContainer = OnCrimsonTertiaryContainer,
    background = LightCanvasBackground,
    onBackground = DarkTextPrimary,
    surface = LightCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = SubtleBorder,
    outlineVariant = SubtleOutlineVariant
)

@Composable
fun TaibaPlanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
