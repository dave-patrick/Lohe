package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

private fun buildLoheDarkColorScheme(accentColor: Color): ColorScheme {
    val onAccent = if (accentColor.luminance() > 0.65f) LoheBackgroundDark else Color.White
    val accentContainer = lerp(LoheSurfaceCardDark, accentColor, 0.28f)
    return darkColorScheme(
        primary = accentColor,
        onPrimary = onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = LoheCyanAccent,
        secondary = LoheCyanAccent,
        onSecondary = LoheBackgroundDark,
        secondaryContainer = LoheSurfaceElevatedDark,
        onSecondaryContainer = LoheTextPrimaryDark,
        tertiary = accentColor,
        background = LoheBackgroundDark,
        onBackground = LoheTextPrimaryDark,
        surface = LoheSurfaceDark,
        onSurface = LoheTextPrimaryDark,
        surfaceVariant = LoheSurfaceElevatedDark,
        onSurfaceVariant = LoheTextMutedDark,
        outline = LoheBorderDark,
        outlineVariant = LoheBorderDark
    )
}

private fun buildLoheLightColorScheme(accentColor: Color): ColorScheme {
    val onAccent = if (accentColor.luminance() > 0.65f) LoheTextPrimaryLight else Color.White
    val accentContainer = lerp(Color.White, accentColor, 0.18f)
    val onAccentContainer = lerp(accentColor, Color.Black, 0.55f)
    val secondaryAccent = lerp(accentColor, Color.Black, 0.16f)
    return lightColorScheme(
        primary = accentColor,
        onPrimary = onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = onAccentContainer,
        secondary = secondaryAccent,
        onSecondary = Color.White,
        secondaryContainer = LoheSurfaceElevatedLight,
        onSecondaryContainer = LoheTextPrimaryLight,
        tertiary = accentColor,
        background = LoheBackgroundLight,
        onBackground = LoheTextPrimaryLight,
        surface = LoheSurfaceLight,
        onSurface = LoheTextPrimaryLight,
        surfaceVariant = LoheSurfaceElevatedLight,
        onSurfaceVariant = LoheTextMutedLight,
        outline = LoheBorderLight,
        outlineVariant = LoheBorderLight
    )
}

enum class ThemePreference {
    DARK, LIGHT
}

@Composable
fun LoheTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    accentColor: Color = LoheDefaultElectricBlue,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
    }
    val colorScheme = if (useDark) {
        buildLoheDarkColorScheme(accentColor)
    } else {
        buildLoheLightColorScheme(accentColor)
    }
    val accentText = if (accentColor == LoheDefaultElectricBlue) {
        LoheDefaultBrightBlueText
    } else if (useDark) {
        lerp(accentColor, Color.White, 0.18f)
    } else {
        lerp(accentColor, Color.Black, 0.14f)
    }

    CompositionLocalProvider(
        LocalLoheAccentColor provides accentColor,
        LocalLoheAccentText provides accentText
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    accentColor: Color = LoheDefaultElectricBlue,
    content: @Composable () -> Unit
) {
    LoheTheme(
        themePreference = if (darkTheme) ThemePreference.DARK else ThemePreference.LIGHT,
        accentColor = accentColor,
        content = content
    )
}
