package com.aoimelody.ui.components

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.AppController
import com.aoimelody.core.LocalPlatform
import com.aoimelody.core.stableHue
import com.aoimelody.ui.theme.LocalAoi

val LocalController = staticCompositionLocalOf<AppController> { error("Sin controlador") }

fun Modifier.handCursor() = pointerHoverIcon(PointerIcon.Hand)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    strong: Boolean = false,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalAoi.current
    val shape = RoundedCornerShape(corner)
    Column(
        modifier
            .clip(shape)
            .background(if (strong) c.glassStrong else c.glass)
            .border(1.dp, c.border, shape)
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

@Composable
fun Artwork(
    path: String?,
    seed: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    sizePx: Int = 256,
    iconSize: Dp = 22.dp,
) {
    val bmp = rememberArtwork(path, sizePx)
    Box(modifier.clip(shape).background(seedBrush(seed)), contentAlignment = Alignment.Center) {
        if (bmp != null) {
            Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(Icons.Rounded.MusicNote, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(iconSize))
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
    val bg = when {
        active -> c.primary.copy(alpha = 0.18f)
        hovered -> c.text.copy(alpha = 0.07f)
        else -> Color.Transparent
    }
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
        Icon(
            icon, description,
            tint = tint ?: when {
                !enabled -> c.text3
                active -> c.primary
                hovered -> c.text
                else -> c.text2
            },
            modifier = Modifier.size(iconSize),
        )
    }
}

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
    val scale by animateFloatAsState(if (hovered) 1.04f else 1f)
    Row(
        modifier
            .scale(scale)
            .shadow(if (hovered) 14.dp else 6.dp, RoundedCornerShape(50), ambientColor = c.primary, spotColor = c.primary)
            .clip(RoundedCornerShape(50))
            .background(c.accentBrushH)
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .handCursor()
            .padding(horizontal = if (small) 14.dp else 20.dp, vertical = if (small) 7.dp else 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = Color.White, modifier = Modifier.size(if (small) 16.dp else 19.dp))
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = if (small) 12.sp else 14.sp)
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
    val color = if (danger) c.danger else c.text
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (hovered) color.copy(alpha = 0.1f) else color.copy(alpha = 0.04f))
            .border(1.dp, if (danger) c.danger.copy(alpha = 0.5f) else c.border, RoundedCornerShape(50))
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .handCursor()
            .padding(horizontal = if (small) 12.dp else 18.dp, vertical = if (small) 6.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(if (small) 15.dp else 18.dp))
        Text(text, color = color, fontWeight = FontWeight.SemiBold, fontSize = if (small) 12.sp else 13.sp)
    }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LocalAoi.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .clip(shape)
            .then(if (selected) Modifier.background(c.accentBrushH) else Modifier.background(c.text.copy(alpha = 0.05f)))
            .border(1.dp, if (selected) Color.Transparent else c.border, shape)
            .clickable(onClick = onClick)
            .handCursor()
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else c.text2)
    }
}

@Composable
fun SectionTitle(title: String, jp: String? = null, modifier: Modifier = Modifier, trailing: @Composable (() -> Unit)? = null) {
    val c = LocalAoi.current
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            if (jp != null) Text(jp, fontSize = 11.sp, color = c.primary, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = c.text)
        }
        trailing?.invoke()
    }
}

@Composable
fun PageHeader(title: String, jp: String, subtitle: String? = null, trailing: @Composable (() -> Unit)? = null) {
    val c = LocalAoi.current
    Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(jp, fontSize = 13.sp, color = c.secondary, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
            Text(
                title,
                style = TextStyle(brush = Brush.linearGradient(listOf(c.text, c.primary)), fontSize = 34.sp, fontWeight = FontWeight.Black),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = c.text2)
        }
        trailing?.invoke()
    }
}

@Composable
fun HeartButton(id: String, size: Dp = 32.dp) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val fav = ctl.isFavorite(id)
    val scale by animateFloatAsState(if (fav) 1.15f else 1f, tween(250, easing = FastOutSlowInEasing))
    IconBtn(
        if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
        onClick = { ctl.toggleFavorite(id) },
        size = size, iconSize = size * 0.55f,
        tint = if (fav) c.secondary else null,
        modifier = Modifier.scale(scale),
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
                tint = if (i <= rating) c.gold else c.text3,
                modifier = Modifier.size(size).clickable { onRate(i) }.handCursor(),
            )
        }
    }
}

@Composable
fun ProgressLine(progress: Float, modifier: Modifier = Modifier, height: Dp = 8.dp, brush: Brush? = null) {
    val c = LocalAoi.current
    val anim by animateFloatAsState(progress.coerceIn(0f, 1f), tween(600))
    val b = brush ?: c.accentBrushH
    Box(
        modifier.height(height).clip(RoundedCornerShape(50)).background(c.text.copy(alpha = 0.08f))
            .drawBehind {
                if (anim > 0f) drawRoundRect(b, size = Size(size.width * anim, size.height), cornerRadius = CornerRadius(size.height / 2))
            },
    )
}

@Composable
fun EmptyState(emoji: String, title: String, subtitle: String, modifier: Modifier = Modifier, action: @Composable (() -> Unit)? = null) {
    val c = LocalAoi.current
    val t = rememberInfiniteTransition()
    val bob by t.animateFloat(-6f, 6f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse))
    Column(modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 64.sp, modifier = Modifier.offset(y = bob.dp).padding(bottom = 8.dp))
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = c.text)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, fontSize = 13.sp, color = c.text2)
        if (action != null) { Spacer(Modifier.height(18.dp)); action() }
    }
}

/** Mini ecualizador animado que indica la pista en reproducción. */
@Composable
fun PlayingBars(playing: Boolean, modifier: Modifier = Modifier, color: Color? = null) {
    val c = LocalAoi.current
    val col = color ?: c.primary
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
            checkedThumbColor = Color.White, checkedTrackColor = c.primary,
            uncheckedThumbColor = c.text2, uncheckedTrackColor = c.text.copy(alpha = 0.08f), uncheckedBorderColor = c.border,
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
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = singleLine,
        textStyle = TextStyle(color = c.text, fontSize = 14.sp),
        cursorBrush = SolidColor(c.primary),
        modifier = modifier.onFocusChanged { ctl.ui.textFocused = it.isFocused },
        decorationBox = { inner ->
            Row(
                Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.text.copy(alpha = 0.05f))
                    .border(1.dp, c.border, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leading != null) { leading(); Spacer(Modifier.width(8.dp)) }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, color = c.text3, fontSize = 14.sp)
                    inner()
                }
            }
        },
    )
}

@Composable
fun StatTile(emoji: String, value: String, label: String, modifier: Modifier = Modifier, accent: Color? = null) {
    val c = LocalAoi.current
    GlassCard(modifier, corner = 18.dp, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background((accent ?: c.primary).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) { Text(emoji, fontSize = 20.sp) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(value, fontSize = 22.sp, fontWeight = FontWeight.Black, color = c.text, maxLines = 1)
                Text(label, fontSize = 12.sp, color = c.text2, maxLines = 1)
            }
        }
    }
}

@Composable
fun VDivider(modifier: Modifier = Modifier) {
    val c = LocalAoi.current
    Box(modifier.width(1.dp).fillMaxHeight().background(c.borderSoft))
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
