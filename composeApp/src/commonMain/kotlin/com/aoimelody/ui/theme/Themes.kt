package com.aoimelody.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class AoiTheme(
    val id: String,
    val name: String,
    val jp: String,
    val emoji: String,
    val dark: Boolean,
    val bg: Color,
    val bg2: Color,
    val surface: Color,
    val surface2: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val petal: Color,
    val unlockLevel: Int = 1,
) {
    val border: Color get() = primary.copy(alpha = if (dark) 0.18f else 0.22f)
    val borderSoft: Color get() = primary.copy(alpha = if (dark) 0.08f else 0.12f)
    val glass: Color get() = if (dark) surface.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.66f)
    val glassStrong: Color get() = if (dark) surface.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.9f)
    val glow: Color get() = primary.copy(alpha = 0.35f)
    val accentBrush: Brush get() = Brush.linearGradient(listOf(primary, secondary))
    val accentBrushH: Brush get() = Brush.horizontalGradient(listOf(primary, secondary))
    val gold: Color get() = Color(0xFFFFD166)
    val success: Color get() = Color(0xFF06D6A0)
    val danger: Color get() = Color(0xFFFF6B6B)

    fun withAccentHue(hue: Float): AoiTheme {
        if (hue < 0f) return this
        val p = Color.hsv(hue, if (dark) 0.72f else 0.78f, if (dark) 1f else 0.92f)
        val s = Color.hsv((hue + 300f) % 360f, if (dark) 0.55f else 0.6f, 1f)
        return copy(primary = p, secondary = s)
    }
}

object Themes {
    val aoi = AoiTheme(
        "aoi", "Aoi Night", "青い夜", "🌌", true,
        bg = Color(0xFF070B14), bg2 = Color(0xFF0D1525), surface = Color(0xFF111D35), surface2 = Color(0xFF162040),
        primary = Color(0xFF1A8CFF), secondary = Color(0xFFFF6EB4), tertiary = Color(0xFFFFD166),
        text = Color(0xFFE8F0FF), text2 = Color(0xFF8BA8D4), text3 = Color(0xFF4A6A9A), petal = Color(0xFFFFB7D5),
    )
    val sakura = AoiTheme(
        "sakura", "Sakura", "桜", "🌸", false,
        bg = Color(0xFFFFF5F8), bg2 = Color(0xFFFFEAF1), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFFFEEF4),
        primary = Color(0xFFFF5C9A), secondary = Color(0xFF8F7CFF), tertiary = Color(0xFFFFB86B),
        text = Color(0xFF3A2433), text2 = Color(0xFF8A6378), text3 = Color(0xFFC29BB0), petal = Color(0xFFFF9CC2),
    )
    val neon = AoiTheme(
        "neon", "Tokyo Neon", "東京ネオン", "🌃", true,
        bg = Color(0xFF0A0614), bg2 = Color(0xFF120A24), surface = Color(0xFF1A1030), surface2 = Color(0xFF24163F),
        primary = Color(0xFFFF2BD6), secondary = Color(0xFF00F0FF), tertiary = Color(0xFFFFF000),
        text = Color(0xFFF5E9FF), text2 = Color(0xFFB59CD6), text3 = Color(0xFF6C5A8C), petal = Color(0xFFFF6BE6),
    )
    val matcha = AoiTheme(
        "matcha", "Matcha", "抹茶", "🍵", true,
        bg = Color(0xFF0B130E), bg2 = Color(0xFF111C15), surface = Color(0xFF17261D), surface2 = Color(0xFF1E3226),
        primary = Color(0xFF7BD389), secondary = Color(0xFFF2A6CB), tertiary = Color(0xFFE9D985),
        text = Color(0xFFEEF7EF), text2 = Color(0xFF9BB8A2), text3 = Color(0xFF5B7A63), petal = Color(0xFFF6C8DC),
    )
    val yuzu = AoiTheme(
        "yuzu", "Yuzu Pop", "柚子", "🍋", false,
        bg = Color(0xFFFFFAF0), bg2 = Color(0xFFFFF2D9), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFFFF6E5),
        primary = Color(0xFFFF8A00), secondary = Color(0xFF2EC4B6), tertiary = Color(0xFFFF5D8F),
        text = Color(0xFF3B2F1E), text2 = Color(0xFF8A7358), text3 = Color(0xFFC4AD8C), petal = Color(0xFFFFD27A),
    )
    val yume = AoiTheme(
        "yume", "Lavender Dream", "夢", "🔮", true,
        bg = Color(0xFF120F1F), bg2 = Color(0xFF1A1530), surface = Color(0xFF221C3D), surface2 = Color(0xFF2C244D),
        primary = Color(0xFFB69CFF), secondary = Color(0xFFFF9ECF), tertiary = Color(0xFF9EF0FF),
        text = Color(0xFFF1ECFF), text2 = Color(0xFFB0A6D6), text3 = Color(0xFF6D6494), petal = Color(0xFFD9C8FF),
        unlockLevel = 5,
    )
    val vapor = AoiTheme(
        "vapor", "Vaporwave", "ヴェイパー", "🌴", true,
        bg = Color(0xFF1B0B2E), bg2 = Color(0xFF241040), surface = Color(0xFF2E1550), surface2 = Color(0xFF3A1D63),
        primary = Color(0xFFFF71CE), secondary = Color(0xFF01CDFE), tertiary = Color(0xFF05FFA1),
        text = Color(0xFFFFF0FB), text2 = Color(0xFFC7A6E0), text3 = Color(0xFF7E5A9E), petal = Color(0xFFB967FF),
        unlockLevel = 10,
    )
    val kitsune = AoiTheme(
        "kitsune", "Kitsune Sunset", "狐の夕焼け", "🦊", true,
        bg = Color(0xFF140A08), bg2 = Color(0xFF1F0F0B), surface = Color(0xFF2A1510), surface2 = Color(0xFF361C15),
        primary = Color(0xFFFF6B35), secondary = Color(0xFFFFC15E), tertiary = Color(0xFFE84A8A),
        text = Color(0xFFFFF1EA), text2 = Color(0xFFD1A594), text3 = Color(0xFF8A6052), petal = Color(0xFFFFB38A),
        unlockLevel = 15,
    )

    val all = listOf(aoi, sakura, neon, matcha, yuzu, yume, vapor, kitsune)
    fun byId(id: String) = all.firstOrNull { it.id == id } ?: aoi
}

val LocalAoi = staticCompositionLocalOf { Themes.aoi }

@Composable
fun AoiMelodyTheme(theme: AoiTheme, content: @Composable () -> Unit) {
    val scheme = if (theme.dark) darkColorScheme(
        primary = theme.primary, onPrimary = Color.White,
        secondary = theme.secondary, onSecondary = Color.White,
        tertiary = theme.tertiary,
        background = theme.bg, onBackground = theme.text,
        surface = theme.surface, onSurface = theme.text,
        surfaceVariant = theme.surface2, onSurfaceVariant = theme.text2,
        surfaceContainer = theme.surface2, surfaceContainerHigh = theme.surface2,
        outline = theme.border,
    ) else lightColorScheme(
        primary = theme.primary, onPrimary = Color.White,
        secondary = theme.secondary, onSecondary = Color.White,
        tertiary = theme.tertiary,
        background = theme.bg, onBackground = theme.text,
        surface = theme.surface, onSurface = theme.text,
        surfaceVariant = theme.surface2, onSurfaceVariant = theme.text2,
        surfaceContainer = theme.surface, surfaceContainerHigh = theme.surface,
        outline = theme.border,
    )
    val base = Typography()
    val typography = base.copy(
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
    MaterialTheme(colorScheme = scheme, typography = typography) {
        CompositionLocalProvider(LocalAoi provides theme, LocalContentColor provides theme.text) {
            content()
        }
    }
}
