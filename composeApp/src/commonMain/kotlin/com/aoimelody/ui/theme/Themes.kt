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
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.AoiFonts

/** Escala de espaciado en pasos de 4dp (atributos.md). */
object AoiSpace {
    val s1 = 4.dp
    val s2 = 8.dp
    val s3 = 12.dp
    val s4 = 16.dp
    val s5 = 24.dp
    val s6 = 32.dp
    val s8 = 48.dp
}

/** Radios de esquina del sistema de diseño (atributos.md). */
object AoiRadius {
    val sm = 4.dp
    val md = 8.dp
    val lg = 12.dp
    val full = 999.dp
}

@Immutable
data class AoiSquircleShape(val cornerRadius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = with(density) { cornerRadius.toPx() }
            .coerceIn(0f, minOf(size.width, size.height) / 2f)
        val control = radius * 0.85f
        val inset = radius - control
        val path = Path().apply {
            moveTo(radius, 0f)
            lineTo(size.width - radius, 0f)
            cubicTo(size.width - inset, 0f, size.width, inset, size.width, radius)
            lineTo(size.width, size.height - radius)
            cubicTo(size.width, size.height - inset, size.width - inset, size.height, size.width - radius, size.height)
            lineTo(radius, size.height)
            cubicTo(inset, size.height, 0f, size.height - inset, 0f, size.height - radius)
            lineTo(0f, radius)
            cubicTo(0f, inset, inset, 0f, radius, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Duración estándar de transiciones (150ms). */
object AoiMotion {
    const val durationMs = 150
}

@Immutable
data class AoiTheme(
    val id: String,
    val name: String,
    val jp: String,
    val dark: Boolean,
    val paper: Color = Color(0xFFF3F6FF),
    val night: Color = Color(0xFF0A0F2C),
    val focus: Color,
    val aoi: Color,
    val aoiInk: Color,
    val aoiCyan: Color,
    val aoiAzure: Color,
    val onAoi: Color = Color(0xFF0A0F2C),
    val surfaceBase: Color,
    val surfaceRaised: Color,
    val surfaceSunken: Color,
    val ink: Color,
    val inkMuted: Color,
    val line: Color,
    val lineStrong: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val petal: Color,
    val unlockLevel: Int = 1,
) {
    // Alias compatibles para preservar toda la personalización y vistas existentes
    val bg: Color get() = surfaceBase
    val bg2: Color get() = surfaceSunken
    val surface: Color get() = surfaceRaised
    val surface2: Color get() = surfaceSunken
    val primary: Color get() = aoiInk
    val secondary: Color get() = aoiAzure
    val tertiary: Color get() = aoiCyan
    val text: Color get() = ink
    val text2: Color get() = inkMuted
    val text3: Color get() = inkMuted.copy(alpha = 0.72f)
    val border: Color get() = line
    val borderSoft: Color get() = line
    val glass: Color get() = glassFill
    val glassStrong: Color get() = glassFill
    val glow: Color get() = aoi.copy(alpha = 0.18f)

    // Degradados análogos oficiales (atributos.md)
    val gradientAoi: Brush get() = Brush.linearGradient(listOf(aoiCyan, aoi, aoiAzure))
    val gradientAoiH: Brush get() = Brush.horizontalGradient(listOf(aoiCyan, aoi, aoiAzure))
    val gradientTint: Brush
        get() = if (dark) {
            Brush.linearGradient(listOf(Color(0xFF0D3150), Color(0xFF0A1D4A), surfaceBase))
        } else {
            Brush.linearGradient(listOf(Color(0xFFD9F4FB), Color(0xFFDCECFD), Color(0xFFE3E9FD)))
        }

    val accentBrush: Brush get() = gradientAoi
    val accentBrushH: Brush get() = gradientAoiH

    // Sin colores complementarios de estado en la marca: todo en tokens de tinta/acento
    val gold: Color get() = aoiInk
    val success: Color get() = aoiInk
    val danger: Color get() = ink

    fun withAccentHue(hue: Float): AoiTheme {
        if (hue < 0f) return this
        val fill = Color.hsv(hue, 0.85f, 0.96f)
        val inkAccent = if (dark) fill else Color.hsv(hue, 0.92f, 0.65f)
        val cyan = Color.hsv((hue + 345f) % 360f, 0.82f, 0.90f)
        val azure = Color.hsv((hue + 18f) % 360f, 0.78f, 0.95f)
        return copy(
            aoi = fill,
            aoiInk = inkAccent,
            aoiCyan = cyan,
            aoiAzure = azure,
            focus = inkAccent,
        )
    }
}

object Themes {
    val aoi = AoiTheme(
        id = "aoi",
        name = "AoiMelody Oscuro",
        jp = "青い旋律",
        dark = true,
        focus = Color(0xFF03A9F4),
        aoi = Color(0xFF03A9F4),
        aoiInk = Color(0xFF03A9F4),
        aoiCyan = Color(0xFF1FC8E3),
        aoiAzure = Color(0xFF3D8BF2),
        onAoi = Color(0xFF0A0F2C),
        surfaceBase = Color(0xFF0A0F2C),
        surfaceRaised = Color(0xFF131A3D),
        surfaceSunken = Color(0xFF060A1F),
        ink = Color(0xFFF3F6FF),
        inkMuted = Color(0xFFA9B2D6),
        line = Color(0xFF2A3366),
        lineStrong = Color(0xFF6C77AD),
        glassFill = Color(0x8F131A3D), // #131A3D 56%
        glassBorder = Color(0x29F3F6FF), // #F3F6FF 16%
        petal = Color(0xFF1FC8E3),
    )

    val aoiLight = AoiTheme(
        id = "aoi_light",
        name = "AoiMelody Claro",
        jp = "青い紙",
        dark = false,
        focus = Color(0xFF026AA7),
        aoi = Color(0xFF03A9F4),
        aoiInk = Color(0xFF026AA7),
        aoiCyan = Color(0xFF1FC8E3),
        aoiAzure = Color(0xFF3D8BF2),
        onAoi = Color(0xFF0A0F2C),
        surfaceBase = Color(0xFFF3F6FF),
        surfaceRaised = Color(0xFFFFFFFF),
        surfaceSunken = Color(0xFFE6ECFA),
        ink = Color(0xFF0A0F2C),
        inkMuted = Color(0xFF4A5170),
        line = Color(0xFFC9D2EC),
        lineStrong = Color(0xFF6B7499),
        glassFill = Color(0xA3FFFFFF), // #FFFFFF 64%
        glassBorder = Color(0xB8FFFFFF), // #FFFFFF 72%
        petal = Color(0xFF3D8BF2),
    )

    val sakura = AoiTheme(
        id = "sakura",
        name = "Sakura",
        jp = "桜",
        dark = false,
        focus = Color(0xFFB52B65),
        aoi = Color(0xFFE85D93),
        aoiInk = Color(0xFFB52B65),
        aoiCyan = Color(0xFFF48FB1),
        aoiAzure = Color(0xFFC2599A),
        onAoi = Color(0xFFFFFFFF),
        surfaceBase = Color(0xFFFFF5F8),
        surfaceRaised = Color(0xFFFFFFFF),
        surfaceSunken = Color(0xFFFCE6EE),
        ink = Color(0xFF2E1B27),
        inkMuted = Color(0xFF6E4B5E),
        line = Color(0xFFEBC8D6),
        lineStrong = Color(0xFF9C6D82),
        glassFill = Color(0xA3FFFFFF),
        glassBorder = Color(0xB8FFFFFF),
        petal = Color(0xFFFF9CC2),
    )

    val neon = AoiTheme(
        id = "neon",
        name = "Tokyo Neon",
        jp = "東京ネオン",
        dark = true,
        focus = Color(0xFF00E5FF),
        aoi = Color(0xFF00E5FF),
        aoiInk = Color(0xFF00E5FF),
        aoiCyan = Color(0xFF38F9D7),
        aoiAzure = Color(0xFF7B61FF),
        onAoi = Color(0xFF0A0614),
        surfaceBase = Color(0xFF0A0614),
        surfaceRaised = Color(0xFF140D26),
        surfaceSunken = Color(0xFF06030D),
        ink = Color(0xFFF5E9FF),
        inkMuted = Color(0xFFB59CD6),
        line = Color(0xFF2D1E52),
        lineStrong = Color(0xFF6C5A8C),
        glassFill = Color(0x8F140D26),
        glassBorder = Color(0x29F5E9FF),
        petal = Color(0xFF00E5FF),
    )

    val matcha = AoiTheme(
        id = "matcha",
        name = "Matcha",
        jp = "抹茶",
        dark = true,
        focus = Color(0xFF7BD389),
        aoi = Color(0xFF7BD389),
        aoiInk = Color(0xFF7BD389),
        aoiCyan = Color(0xFF9BE7A8),
        aoiAzure = Color(0xFF52B788),
        onAoi = Color(0xFF0B130E),
        surfaceBase = Color(0xFF0B130E),
        surfaceRaised = Color(0xFF142219),
        surfaceSunken = Color(0xFF070D09),
        ink = Color(0xFFEEF7EF),
        inkMuted = Color(0xFF9BB8A2),
        line = Color(0xFF233A2B),
        lineStrong = Color(0xFF5B7A63),
        glassFill = Color(0x8F142219),
        glassBorder = Color(0x29EEF7EF),
        petal = Color(0xFF7BD389),
    )

    val yuzu = AoiTheme(
        id = "yuzu",
        name = "Yuzu Pop",
        jp = "柚子",
        dark = false,
        focus = Color(0xFFB35900),
        aoi = Color(0xFFF59E0B),
        aoiInk = Color(0xFFB35900),
        aoiCyan = Color(0xFFFBBF24),
        aoiAzure = Color(0xFFD97706),
        onAoi = Color(0xFF2B1D0E),
        surfaceBase = Color(0xFFFFFAF0),
        surfaceRaised = Color(0xFFFFFFFF),
        surfaceSunken = Color(0xFFF7ECD6),
        ink = Color(0xFF2B1D0E),
        inkMuted = Color(0xFF6E5840),
        line = Color(0xFFE6D5B8),
        lineStrong = Color(0xFF8C7355),
        glassFill = Color(0xA3FFFFFF),
        glassBorder = Color(0xB8FFFFFF),
        petal = Color(0xFFF59E0B),
    )

    val yume = AoiTheme(
        id = "yume",
        name = "Lavender Dream",
        jp = "夢",
        dark = true,
        focus = Color(0xFFB69CFF),
        aoi = Color(0xFFB69CFF),
        aoiInk = Color(0xFFB69CFF),
        aoiCyan = Color(0xFFD0BFFF),
        aoiAzure = Color(0xFF8F7CFF),
        onAoi = Color(0xFF120F1F),
        surfaceBase = Color(0xFF120F1F),
        surfaceRaised = Color(0xFF1E1933),
        surfaceSunken = Color(0xFF0B0914),
        ink = Color(0xFFF1ECFF),
        inkMuted = Color(0xFFB0A6D6),
        line = Color(0xFF332B54),
        lineStrong = Color(0xFF6D6494),
        glassFill = Color(0x8F1E1933),
        glassBorder = Color(0x29F1ECFF),
        petal = Color(0xFFB69CFF),
        unlockLevel = 5,
    )

    val vapor = AoiTheme(
        id = "vapor",
        name = "Vaporwave",
        jp = "ヴェイパー",
        dark = true,
        focus = Color(0xFF01CDFE),
        aoi = Color(0xFF01CDFE),
        aoiInk = Color(0xFF01CDFE),
        aoiCyan = Color(0xFF05FFA1),
        aoiAzure = Color(0xFFB967FF),
        onAoi = Color(0xFF1B0B2E),
        surfaceBase = Color(0xFF1B0B2E),
        surfaceRaised = Color(0xFF291345),
        surfaceSunken = Color(0xFF120720),
        ink = Color(0xFFFFF0FB),
        inkMuted = Color(0xFFC7A6E0),
        line = Color(0xFF42226B),
        lineStrong = Color(0xFF7E5A9E),
        glassFill = Color(0x8F291345),
        glassBorder = Color(0x29FFF0FB),
        petal = Color(0xFF01CDFE),
        unlockLevel = 10,
    )

    val kitsune = AoiTheme(
        id = "kitsune",
        name = "Kitsune Sunset",
        jp = "狐の夕焼け",
        dark = true,
        focus = Color(0xFFFF8A5B),
        aoi = Color(0xFFFF8A5B),
        aoiInk = Color(0xFFFF8A5B),
        aoiCyan = Color(0xFFFFB38A),
        aoiAzure = Color(0xFFE86A3D),
        onAoi = Color(0xFF140A08),
        surfaceBase = Color(0xFF140A08),
        surfaceRaised = Color(0xFF24120E),
        surfaceSunken = Color(0xFF0D0605),
        ink = Color(0xFFFFF1EA),
        inkMuted = Color(0xFFD1A594),
        line = Color(0xFF42231B),
        lineStrong = Color(0xFF8A6052),
        glassFill = Color(0x8F24120E),
        glassBorder = Color(0x29FFF1EA),
        petal = Color(0xFFFF8A5B),
        unlockLevel = 15,
    )

    val all = listOf(aoi, aoiLight, sakura, neon, matcha, yuzu, yume, vapor, kitsune)
    fun byId(id: String) = all.firstOrNull { it.id == id } ?: aoi
}

val LocalAoi = staticCompositionLocalOf { Themes.aoi }
val LocalAoiFonts = staticCompositionLocalOf { AoiFonts() }

@Composable
fun AoiMelodyTheme(theme: AoiTheme, fonts: AoiFonts = AoiFonts(), content: @Composable () -> Unit) {
    val scheme = if (theme.dark) darkColorScheme(
        primary = theme.aoi, onPrimary = theme.onAoi,
        secondary = theme.aoiAzure, onSecondary = theme.onAoi,
        tertiary = theme.aoiCyan,
        background = theme.surfaceBase, onBackground = theme.ink,
        surface = theme.surfaceRaised, onSurface = theme.ink,
        surfaceVariant = theme.surfaceSunken, onSurfaceVariant = theme.inkMuted,
        surfaceContainer = theme.surfaceRaised, surfaceContainerHigh = theme.surfaceRaised,
        outline = theme.line,
    ) else lightColorScheme(
        primary = theme.aoi, onPrimary = theme.onAoi,
        secondary = theme.aoiAzure, onSecondary = theme.onAoi,
        tertiary = theme.aoiCyan,
        background = theme.surfaceBase, onBackground = theme.ink,
        surface = theme.surfaceRaised, onSurface = theme.ink,
        surfaceVariant = theme.surfaceSunken, onSurfaceVariant = theme.inkMuted,
        surfaceContainer = theme.surfaceRaised, surfaceContainerHigh = theme.surfaceRaised,
        outline = theme.line,
    )
    val sans = fonts.sans
    val typography = Typography(
        displaySmall = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 32.sp, fontFeatureSettings = "tnum"),
        headlineMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 28.sp),
        titleLarge = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 20.sp),
        titleMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 15.sp),
        bodyLarge = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 15.sp),
        bodyMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 14.sp),
        bodySmall = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light, fontSize = 12.sp),
        labelLarge = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 13.sp),
        labelMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 12.sp),
        labelSmall = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light, fontSize = 11.sp),
    )
    MaterialTheme(colorScheme = scheme, typography = typography) {
        CompositionLocalProvider(
            LocalAoi provides theme,
            LocalAoiFonts provides fonts,
            LocalContentColor provides theme.ink,
        ) {
            content()
        }
    }
}
