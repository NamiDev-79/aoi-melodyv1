package com.aoimelody.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.AppController
import com.aoimelody.core.LocalPlatform
import com.aoimelody.core.stableHue
import com.aoimelody.ui.theme.AoiMotion
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.LocalAoiFonts

val LocalController = staticCompositionLocalOf<AppController> { error("Sin controlador") }

fun Modifier.handCursor() = pointerHoverIcon(PointerIcon.Hand)

/**
 * Tarjeta de superficie plana por defecto (`surface-raised` + contorno `line` de 1dp).
 * Cuando `floating = true` aplica vidrio translúcido (`glass-fill` + `glass-border` + `shadow-2`).
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = AoiRadius.lg,
    strong: Boolean = false,
    padding: Dp = AoiSpace.s4,
    floating: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalAoi.current
    val shape = RoundedCornerShape(corner.coerceAtMost(AoiRadius.lg))
    val bgColor = if (floating || strong) c.glassFill else c.surfaceRaised
    val borderColor = if (floating) c.glassBorder else c.line
    val shadowMod = if (floating) Modifier.shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.24f), spotColor = Color.Black.copy(alpha = 0.24f)) else Modifier
    Column(
        modifier
            .then(shadowMod)
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .padding(padding),
        content = content,
    )
}

@Composable
fun rememberArtwork(path: String?, size: Int): ImageBitmap? {
    val platform = LocalPlatform.current
    val state = produceState(initialValue = path?.let { platform.cachedArtwork(it, size) }, path, size) {
        value = if (path == null) null else platform.loadArtwork(path, size)
    }
    return state.value
}

fun seedBrush(seed: String, alt: Boolean = false): Brush {
    val h = stableHue(seed)
    val a = Color.hsv(h, 0.55f, if (alt) 0.55f else 0.85f)
    val b = Color.hsv((h + 48f) % 360f, 0.6f, if (alt) 0.35f else 0.6f)
    return Brush.linearGradient(listOf(a, b))
}

/**
 * Carátula de pista/álbum. Si no hay imagen, muestra el glifo oficial `青` en Stick
 * sobre `surface-sunken` con contorno `line`.
 */
@Composable
fun Artwork(
    path: String?,
    seed: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(AoiRadius.lg),
    sizePx: Int = 256,
    iconSize: Dp = 22.dp,
) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    val density = LocalDensity.current
    val bmp = rememberArtwork(path, sizePx)
    Box(
        modifier
            .clip(shape)
            .background(c.surfaceSunken)
            .border(1.dp, c.line, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (bmp != null) {
            Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            val glyphSp = with(density) { (iconSize.toPx() * 1.15f).toSp() }
            Text(
                text = "青",
                fontFamily = fonts.glyph,
                fontSize = glyphSp,
                color = c.aoiInk,
            )
        }
    }
}

@Composable
fun IconBtn(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 20.dp,
    active: Boolean = false,
    tint: Color? = null,
    enabled: Boolean = true,
    description: String? = null,
) {
    val c = LocalAoi.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val bg by animateColorAsState(
        when {
            active -> c.aoi.copy(alpha = 0.14f)
            hovered -> c.ink.copy(alpha = 0.06f)
            else -> Color.Transparent
        },
        tween(AoiMotion.durationMs),
    )
    val fg by animateColorAsState(
        tint ?: when {
            !enabled -> c.text3
            active -> c.aoiInk
            hovered -> c.ink
            else -> c.inkMuted
        },
        tween(AoiMotion.durationMs),
    )
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .hoverable(src)
            .clickable(enabled = enabled, interactionSource = src, indication = null, onClick = onClick)
            .handCursor(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = fg, modifier = Modifier.size(iconSize))
    }
}

/** Botón primario plano en `aoi` (#03A9F4) con texto en `onAoi` (#0A0F2C) y radio `radius-md`. */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    small: Boolean = false,
) {
    val c = LocalAoi.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val bg by animateColorAsState(if (hovered) c.aoiCyan else c.aoi, tween(AoiMotion.durationMs))
    val shape = RoundedCornerShape(AoiRadius.md)
    Row(
        modifier
            .clip(shape)
            .background(bg)
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .handCursor()
            .padding(horizontal = if (small) AoiSpace.s3 else AoiSpace.s4, vertical = if (small) 7.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AoiSpace.s2),
    ) {
        if (icon != null) Icon(icon, null, tint = c.onAoi, modifier = Modifier.size(if (small) 16.dp else 18.dp))
        Text(text, color = c.onAoi, fontWeight = FontWeight.Bold, fontSize = if (small) 12.sp else 13.sp)
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    small: Boolean = false,
    danger: Boolean = false,
) {
    val c = LocalAoi.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val color = c.ink
    val bg by animateColorAsState(if (hovered) c.surfaceSunken else Color.Transparent, tween(AoiMotion.durationMs))
    val shape = RoundedCornerShape(AoiRadius.md)
    Row(
        modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, if (danger) c.lineStrong else c.line, shape)
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .handCursor()
            .padding(horizontal = if (small) AoiSpace.s3 else AoiSpace.s4, vertical = if (small) 6.dp else 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AoiSpace.s2),
    ) {
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(if (small) 15.dp else 18.dp))
        Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = if (small) 12.sp else 13.sp)
    }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LocalAoi.current
    val shape = CircleShape
    val bg by animateColorAsState(if (selected) c.aoi else c.surfaceSunken, tween(AoiMotion.durationMs))
    Box(
        modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, if (selected) Color.Transparent else c.line, shape)
            .clickable(onClick = onClick)
            .handCursor()
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) c.onAoi else c.inkMuted,
        )
    }
}

@Composable
fun SectionTitle(title: String, jp: String? = null, modifier: Modifier = Modifier, trailing: @Composable (() -> Unit)? = null) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            if (jp != null) Text(jp, fontFamily = fonts.jp, fontSize = 12.sp, color = c.aoiInk, fontWeight = FontWeight.Medium)
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
        }
        trailing?.invoke()
    }
}

@Composable
fun PageHeader(title: String, jp: String, subtitle: String? = null, trailing: @Composable (() -> Unit)? = null) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    Row(Modifier.fillMaxWidth().padding(bottom = AoiSpace.s4), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(jp, fontFamily = fonts.jp, fontSize = 13.sp, color = c.aoiInk, fontWeight = FontWeight.Medium)
            Text(
                title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = c.inkMuted)
        }
        trailing?.invoke()
    }
}

@Composable
fun HeartButton(id: String, size: Dp = 32.dp) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val fav = ctl.isFavorite(id)
    IconBtn(
        if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
        onClick = { ctl.toggleFavorite(id) },
        size = size, iconSize = size * 0.55f,
        tint = if (fav) c.aoiInk else null,
        description = "Favorito",
    )
}

@Composable
fun Stars(rating: Int, onRate: (Int) -> Unit, size: Dp = 16.dp) {
    val c = LocalAoi.current
    Row {
        for (i in 1..5) {
            Icon(
                if (i <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder, null,
                tint = if (i <= rating) c.aoiInk else c.text3,
                modifier = Modifier.size(size).clickable { onRate(i) }.handCursor(),
            )
        }
    }
}

@Composable
fun ProgressLine(progress: Float, modifier: Modifier = Modifier, height: Dp = 6.dp, brush: Brush? = null) {
    val c = LocalAoi.current
    val anim by animateFloatAsState(progress.coerceIn(0f, 1f), tween(300))
    Box(
        modifier.height(height).clip(CircleShape).background(c.surfaceSunken)
            .drawBehind {
                if (anim > 0f) {
                    if (brush != null) {
                        drawRoundRect(brush, size = Size(size.width * anim, size.height), cornerRadius = CornerRadius(size.height / 2))
                    } else {
                        drawRoundRect(c.aoiInk, size = Size(size.width * anim, size.height), cornerRadius = CornerRadius(size.height / 2))
                    }
                }
            },
    )
}

@Composable
fun EmptyState(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    action: @Composable (() -> Unit)? = null,
) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    Column(modifier.fillMaxWidth().padding(AoiSpace.s6), horizontalAlignment = Alignment.CenterHorizontally) {
        if (icon != null) {
            Icon(icon, null, tint = c.inkMuted, modifier = Modifier.size(40.dp))
        } else {
            Text("青", fontFamily = fonts.glyph, fontSize = 56.sp, color = c.aoiInk)
        }
        Spacer(Modifier.height(AoiSpace.s3))
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(AoiSpace.s1))
        Text(subtitle, fontSize = 13.sp, color = c.inkMuted, textAlign = TextAlign.Center)
        if (action != null) { Spacer(Modifier.height(AoiSpace.s4)); action() }
    }
}

/** Mini ecualizador animado que indica la pista en reproducción. */
@Composable
fun PlayingBars(playing: Boolean, modifier: Modifier = Modifier, color: Color? = null) {
    val c = LocalAoi.current
    val col = color ?: c.aoiInk
    val t = rememberInfiniteTransition()
    val a by t.animateFloat(0.2f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse))
    val b by t.animateFloat(1f, 0.3f, infiniteRepeatable(tween(530), RepeatMode.Reverse))
    val d by t.animateFloat(0.4f, 0.9f, infiniteRepeatable(tween(370), RepeatMode.Reverse))
    Box(modifier.size(16.dp).drawBehind {
        val hs = if (playing) listOf(a, b, d) else listOf(0.3f, 0.5f, 0.35f)
        val w = size.width / 5
        hs.forEachIndexed { i, h ->
            val bh = size.height * h
            drawRoundRect(col, Offset(i * w * 2f, size.height - bh), Size(w, bh), CornerRadius(w / 2))
        }
    })
}

@Composable
fun AoiSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = LocalAoi.current
    Switch(
        checked, onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = c.onAoi,
            checkedTrackColor = c.aoi,
            uncheckedThumbColor = c.inkMuted,
            uncheckedTrackColor = c.surfaceSunken,
            uncheckedBorderColor = c.lineStrong,
        ),
        modifier = Modifier.handCursor(),
    )
}

@Composable
fun AoiTextField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
) {
    val c = LocalAoi.current
    val ctl = LocalController.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(AoiRadius.md)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = singleLine,
        textStyle = TextStyle(color = c.ink, fontSize = 14.sp),
        cursorBrush = SolidColor(c.aoiInk),
        modifier = modifier.onFocusChanged {
            focused = it.isFocused
            ctl.ui.textFocused = it.isFocused
        },
        decorationBox = { inner ->
            Row(
                Modifier
                    .clip(shape)
                    .background(c.surfaceSunken)
                    .border(if (focused) 2.dp else 1.dp, if (focused) c.focus else c.line, shape)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leading != null) { leading(); Spacer(Modifier.width(8.dp)) }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, color = c.inkMuted, fontSize = 14.sp)
                    inner()
                }
            }
        },
    )
}

@Composable
fun StatTile(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color? = null,
    icon: ImageVector? = null,
) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    GlassCard(modifier, corner = AoiRadius.lg, padding = AoiSpace.s4) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(AoiRadius.md)).background(c.surfaceSunken).border(1.dp, c.line, RoundedCornerShape(AoiRadius.md)),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    Icon(icon, null, tint = accent ?: c.aoiInk, modifier = Modifier.size(20.dp))
                } else {
                    Text(emoji, fontSize = 18.sp, color = accent ?: c.aoiInk)
                }
            }
            Spacer(Modifier.width(AoiSpace.s3))
            Column {
                Text(
                    value,
                    style = TextStyle(
                        fontFamily = fonts.sans,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = c.ink,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
                Text(label, fontSize = 12.sp, color = c.inkMuted, maxLines = 1)
            }
        }
    }
}

@Composable
fun VDivider(modifier: Modifier = Modifier) {
    val c = LocalAoi.current
    Box(modifier.width(1.dp).fillMaxHeight().background(c.line))
}

@Composable
fun HoverBox(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable BoxScope.(hovered: Boolean) -> Unit) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Box(
        modifier.hoverable(src).then(
            if (onClick != null) Modifier.clickable(interactionSource = src, indication = null, onClick = onClick).handCursor() else Modifier,
        ),
    ) { content(hovered) }
}
