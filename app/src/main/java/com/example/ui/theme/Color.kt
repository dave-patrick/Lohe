package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

// Lohe Dark-First Theme Palette (Exact Prototype & Screenshot Match)
val LoheBackgroundDark = Color(0xFF121214)
val LoheSurfaceDark = Color(0xFF1C1C1E)
val LoheSurfaceCardDark = Color(0xFF191D24)
val LoheSurfaceElevatedDark = Color(0xFF24262C)
val LoheBorderDark = Color(0xFF2C2C30)
val LoheGlassNavDark = Color(0xFF161B24)
val LoheGlassNavBorderDark = Color(0xFF252D3A)
val LoheMiniPlayerStartDark = Color(0xFF141D2B)
val LoheMiniPlayerEndDark = Color(0xFF1C2533)
val LoheMiniPlayerBorderDark = Color(0xFF2A3E5C)

val LoheDefaultElectricBlue = Color(0xFF008EFF)
val LoheDefaultBrightBlueText = Color(0xFF2997FF)

val LocalLoheAccentColor = staticCompositionLocalOf { LoheDefaultElectricBlue }
val LocalLoheAccentText = staticCompositionLocalOf { LoheDefaultBrightBlueText }

val LoheElectricBlue: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLoheAccentColor.current

val LoheCyanAccent = Color(0xFF9AA3B2)

val LoheBrightBlueText: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLoheAccentText.current

val LoheTextPrimaryDark = Color(0xFFF4F4F5)
val LoheTextMutedDark = Color(0xFF8E8E93)

// Optional Light Theme Palette (Appearance Settings)
val LoheBackgroundLight = Color(0xFFF6F7F9)
val LoheSurfaceLight = Color(0xFFFFFFFF)
val LoheSurfaceElevatedLight = Color(0xFFEEF1F6)
val LoheBorderLight = Color(0xFFDCDFE6)
val LoheTextPrimaryLight = Color(0xFF121214)
val LoheTextMutedLight = Color(0xFF636369)

// Standard App Accent Color Presets (Appearance Settings)
enum class AppAccentColor(val label: String, val hex: String, val color: Color) {
    BLUE("Blue", "#008EFF", Color(0xFF008EFF)),
    INDIGO("Indigo", "#6366F1", Color(0xFF6366F1)),
    PURPLE("Purple", "#A855F7", Color(0xFFA855F7)),
    PINK("Pink", "#EC4899", Color(0xFFEC4899)),
    ROSE("Rose", "#F43F5E", Color(0xFFF43F5E)),
    RED("Red", "#EF4444", Color(0xFFEF4444)),
    ORANGE("Orange", "#F97316", Color(0xFFF97316)),
    AMBER("Amber", "#F59E0B", Color(0xFFF59E0B)),
    GREEN("Green", "#22C55E", Color(0xFF22C55E)),
    TEAL("Teal", "#14B8A6", Color(0xFF14B8A6)),
    CYAN("Cyan", "#06B6D4", Color(0xFF06B6D4)),
    SLATE("Slate", "#64748B", Color(0xFF64748B));

    companion object {
        fun fromHexOrNull(hex: String): AppAccentColor? {
            val normalized = normalizeHexColor(hex, defaultHex = "")
            if (normalized.isBlank()) return null
            return entries.firstOrNull { it.hex.equals(normalized, ignoreCase = true) }
        }
    }
}

// Free Preset Up Next Queue Indicator Colors (FOSS Parity + Appearance Presets)
enum class QueuePresetColor(val label: String, val hex: String, val color: Color) {
    BLUE("Blue", "#008EFF", Color(0xFF008EFF)),
    TEAL("Teal", "#14B8A6", Color(0xFF14B8A6)),
    AMBER("Amber", "#FF9F0A", Color(0xFFFF9F0A)),
    GREEN("Green", "#22C55E", Color(0xFF22C55E)),
    RED("Red", "#EF4444", Color(0xFFEF4444)),
    ORANGE("Orange", "#F97316", Color(0xFFF97316)),
    YELLOW("Yellow", "#EAB308", Color(0xFFEAB308)),
    BROWN("Brown", "#A16207", Color(0xFFA16207)),
    PURPLE("Purple", "#A855F7", Color(0xFFA855F7)),
    GRAY("Gray", "#8E8E93", Color(0xFF8E8E93));

    companion object {
        fun fromName(name: String): QueuePresetColor =
            entries.find { it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true) }
                ?: BLUE
    }
}

fun normalizeHexColor(hex: String, defaultHex: String = "#008EFF"): String {
    val cleaned = hex.trim().removePrefix("#").uppercase()
    return when {
        cleaned.length == 6 && cleaned.all { it in '0'..'9' || it in 'A'..'F' } -> "#$cleaned"
        cleaned.length == 8 && cleaned.all { it in '0'..'9' || it in 'A'..'F' } -> "#${cleaned.substring(2)}"
        else -> defaultHex
    }
}

fun parseHexColorOrDefault(hex: String, defaultColor: Color = LoheDefaultElectricBlue): Color {
    val cleaned = hex.trim().removePrefix("#")
    return try {
        when (cleaned.length) {
            6 -> Color(("FF$cleaned").toLong(16))
            8 -> Color(cleaned.toLong(16))
            else -> defaultColor
        }
    } catch (_: Exception) {
        defaultColor
    }
}

fun colorToHexString(color: Color): String {
    val rgb = color.toArgb() and 0x00FFFFFF
    return String.format("#%06X", rgb)
}

fun hsvToColor(hue: Float, saturation: Float, value: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(floatArrayOf(h, s, v)))
}

fun colorToHsv(color: Color): FloatArray {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    return hsv
}
