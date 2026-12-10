package com.aoimelody.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aoimelody.ui.theme.LocalAoi
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Barra deslizante con degradado, usada para progreso y volumen. */
@Composable
fun AoiSlider(
    value: Float,
    modifier: Modifier = Modifier,
    live: Boolean = true,
    trackHeight: Dp = 4.dp,
    onChange: (Float) -> Unit,
) {
    val c = LocalAoi.current
    var dragValue by remember { mutableStateOf<Float?>(null) }
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val cb by rememberUpdatedState(onChange)
    val liveState by rememberUpdatedState(live)
    val grow by animateFloatAsState(if (hovered || dragValue != null) 1.6f else 1f, tween(160))
    val shown = (dragValue ?: value).coerceIn(0f, 1f)
    Canvas(
        modifier
            .height(18.dp)
            .hoverable(src)
            .handCursor()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var v = (down.position.x / size.width).coerceIn(0f, 1f)
                    dragValue = v
                    if (liveState) cb(v)
                    down.consume()
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull() ?: break
                        if (!ch.pressed) break
                        v = (ch.position.x / size.width).coerceIn(0f, 1f)
                        dragValue = v
                        if (liveState) cb(v)
                        ch.consume()
                    }
                    if (!liveState) cb(v)
                    dragValue = null
                }
            },
    ) {
        val h = trackHeight.toPx() * grow
        val y = (size.height - h) / 2
        drawRoundRect(c.surfaceSunken, Offset(0f, y), Size(size.width, h), CornerRadius(h / 2))
        val w = size.width * shown
        if (w > 0f) drawRoundRect(c.aoiInk, Offset(0f, y), Size(w, h), CornerRadius(h / 2))
        if (hovered || dragValue != null) {
            drawCircle(c.surfaceRaised, radius = 6.dp.toPx(), center = Offset(w, size.height / 2))
            drawCircle(c.aoiInk, radius = 6.dp.toPx(), center = Offset(w, size.height / 2), style = Stroke(2.dp.toPx()))
        }
    }
}

/** Capa reutilizable de imagen de fondo personalizada con opacidad, desenfoque, tinte y velo. */
@Composable
fun CustomBackgroundLayer(
    path: String,
    opacity: Float,
    blurDp: Float,
    dim: Float,
    tint: Float,
    scaleMode: Int,
    maxSizePx: Int = 1920,
) {
    val c = LocalAoi.current
    val bmp = rememberArtwork(path, maxSizePx) ?: return
    val scale = if (scaleMode == 1) ContentScale.Fit else ContentScale.Crop
    val blurMod = if (blurDp > 0.5f) Modifier.blur(blurDp.dp) else Modifier
    Box(Modifier.fillMaxSize()) {
        Image(
            bmp,
            null,
            Modifier.fillMaxSize().then(blurMod).alpha(opacity.coerceIn(0.05f, 1f)),
            contentScale = scale,
        )
        if (tint > 0f) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(c.aoi.copy(alpha = (tint * 0.45f).coerceIn(0f, 0.7f)))
            }
        }
        if (dim > 0f) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(c.surfaceBase.copy(alpha = dim.coerceIn(0f, 0.9f)))
            }
        }
    }
}

/** Fondo plano por defecto; con opción de imagen personalizada, carátula difuminada, manchas o pétalos. */
@Composable
fun AppBackground(
    artPath: String?,
    artBackdrop: Boolean,
    animated: Boolean,
    sakura: Boolean,
    petals: Int,
    customBgPath: String = "",
    customBgOpacity: Float = 0.35f,
    customBgBlur: Float = 18f,
    customBgDim: Float = 0.40f,
    customBgTint: Float = 0.15f,
    customBgScale: Int = 0,
) {
    val c = LocalAoi.current
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) { drawRect(c.surfaceBase) }
        if (customBgPath.isNotBlank()) {
            CustomBackgroundLayer(customBgPath, customBgOpacity, customBgBlur, customBgDim, customBgTint, customBgScale)
        } else if (artBackdrop && artPath != null) {
            val bmp = rememberArtwork(artPath, 256)
            if (bmp != null) {
                Image(
                    bmp, null,
                    Modifier.fillMaxSize().blur(90.dp).alpha(if (c.dark) 0.16f else 0.12f),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        if (animated) Blobs(animated)
        if (sakura) SakuraLayer(petals, c.petal)
    }
}

@Composable
private fun Blobs(animated: Boolean) {
    val c = LocalAoi.current
    val t = rememberInfiniteTransition()
    val phase by if (animated) t.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(26000, easing = LinearEasing)))
    else remember { mutableStateOf(0.8f) }
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        fun blob(cx: Float, cy: Float, r: Float, col: Color) {
            drawCircle(Brush.radialGradient(listOf(col, Color.Transparent), Offset(cx, cy), r), r, Offset(cx, cy))
        }
        val a = if (c.dark) 0.16f else 0.22f
        blob(w * (0.15f + 0.08f * sin(phase)), h * (0.1f + 0.06f * cos(phase)), w * 0.45f, c.primary.copy(alpha = a))
        blob(w * (0.9f + 0.05f * cos(phase * 2)), h * (0.85f + 0.07f * sin(phase)), w * 0.4f, c.secondary.copy(alpha = a * 0.9f))
        blob(w * (0.6f + 0.1f * sin(phase + 2)), h * (0.4f + 0.1f * cos(phase + 1)), w * 0.28f, c.tertiary.copy(alpha = a * 0.35f))
    }
}

private class Petal(r: Random) {
    val x = r.nextFloat()
    val startY = r.nextFloat() * 1.2f
    val speed = 0.03f + r.nextFloat() * 0.05f
    val sway = 0.015f + r.nextFloat() * 0.04f
    val swayFreq = 0.4f + r.nextFloat() * 0.8f
    val phase = r.nextFloat() * 6.28f
    val spin = 20f + r.nextFloat() * 60f
    val flip = 0.6f + r.nextFloat() * 1.4f
    val scale = 0.6f + r.nextFloat() * 0.9f
    val alpha = 0.35f + r.nextFloat() * 0.45f
}

private val petalPath = Path().apply {
    moveTo(0f, -9f)
    cubicTo(7f, -9f, 10f, 1f, 0f, 10f)
    cubicTo(-10f, 1f, -7f, -9f, 0f, -9f)
    close()
}

@Composable
fun SakuraLayer(count: Int, color: Color, modifier: Modifier = Modifier) {
    var time by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time = (it - start) / 1e9f }
    }
    val petals = remember(count) { val r = Random(42); List(count.coerceIn(0, 80)) { Petal(r) } }
    Canvas(modifier.fillMaxSize()) {
        val t = time
        for (p in petals) {
            val fall = ((p.startY + t * p.speed) % 1.2f) - 0.1f
            val y = fall * size.height
            val x = (p.x + sin(t * p.swayFreq + p.phase) * p.sway) * size.width
            val sy = max(0.25f, abs(cos(t * p.flip + p.phase)))
            withTransform({
                translate(x, y)
                rotate(p.phase * 57f + t * p.spin, Offset.Zero)
                scale(p.scale, p.scale * sy, Offset.Zero)
            }) {
                drawPath(petalPath, color.copy(alpha = p.alpha))
                drawPath(petalPath, Color.White.copy(alpha = p.alpha * 0.25f), style = Stroke(1f))
            }
        }
    }
}

/** Visualizador del espectro en tiempo real a partir del motor de audio. */
@Composable
fun SpectrumVisualizer(
    style: Int,
    modifier: Modifier = Modifier,
    bands: Int = 48,
    playing: Boolean,
) {
    val c = LocalAoi.current
    val ctl = LocalController.current
    val raw = remember(bands) { FloatArray(bands) }
    val shown = remember(bands) { FloatArray(bands) }
    var frame by remember { mutableStateOf(0L) }
    var time by remember { mutableStateOf(0f) }
    // El bucle vive mientras exista el composable: leer siempre el valor actual de `playing`.
    val isPlaying by rememberUpdatedState(playing)
    LaunchedEffect(bands) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                if (isPlaying) ctl.audio.spectrum(raw) else raw.fill(0f)
                for (i in 0 until bands) {
                    val target = raw[i]
                    shown[i] = if (target > shown[i]) shown[i] + (target - shown[i]) * 0.55f else shown[i] * 0.9f + target * 0.1f
                }
                time = (now - start) / 1e9f
                frame++
            }
        }
    }
    Canvas(modifier) {
        if (frame < 0) return@Canvas
        val brush = Brush.verticalGradient(listOf(c.secondary, c.primary), 0f, size.height)
        when (style) {
            1 -> { // espejo
                val gap = size.width / bands
                val bw = gap * 0.62f
                val mid = size.height / 2
                for (i in 0 until bands) {
                    val v = shown[i]
                    val bh = max(2f, v * size.height * 0.48f)
                    drawRoundRect(brush, Offset(i * gap + (gap - bw) / 2, mid - bh), Size(bw, bh * 2), CornerRadius(bw / 2))
                }
            }
            2 -> { // circular
                val cx = size.width / 2
                val cy = size.height / 2
                val r0 = min(size.width, size.height) * 0.28f
                val maxLen = min(size.width, size.height) * 0.2f
                val n = bands * 2
                for (k in 0 until n) {
                    val i = if (k < bands) k else n - 1 - k
                    val v = shown[i]
                    val ang = (k.toFloat() / n) * 2f * PI.toFloat() + time * 0.15f
                    val len = 3f + v * maxLen
                    val sx = cx + cos(ang) * r0
                    val sy = cy + sin(ang) * r0
                    val ex = cx + cos(ang) * (r0 + len)
                    val ey = cy + sin(ang) * (r0 + len)
                    val col = lerpColor(c.primary, c.secondary, k.toFloat() / n)
                    drawLine(col, Offset(sx, sy), Offset(ex, ey), strokeWidth = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
                drawCircle(Brush.radialGradient(listOf(c.primary.copy(alpha = 0.25f), Color.Transparent), Offset(cx, cy), r0), r0, Offset(cx, cy))
            }
            3 -> { // onda
                val path = Path()
                val step = size.width / (bands - 1)
                path.moveTo(0f, size.height)
                var px = 0f
                var py = size.height - shown[0] * size.height * 0.9f
                path.lineTo(px, py)
                for (i in 1 until bands) {
                    val x = i * step
                    val y = size.height - shown[i] * size.height * 0.9f - 2f
                    path.cubicTo((px + x) / 2, py, (px + x) / 2, y, x, y)
                    px = x; py = y
                }
                path.lineTo(size.width, size.height)
                path.close()
                drawPath(path, Brush.verticalGradient(listOf(c.secondary.copy(alpha = 0.75f), c.primary.copy(alpha = 0.08f)), 0f, size.height))
                drawPath(path, c.secondary, style = Stroke(2.dp.toPx()))
            }
            else -> { // barras con reflejo
                val gap = size.width / bands
                val bw = gap * 0.66f
                val base = size.height * 0.78f
                for (i in 0 until bands) {
                    val v = shown[i]
                    val bh = max(3f, v * base)
                    val x = i * gap + (gap - bw) / 2
                    drawRoundRect(brush, Offset(x, base - bh), Size(bw, bh), CornerRadius(bw / 2))
                    drawRoundRect(c.primary.copy(alpha = 0.16f), Offset(x, base + 3f), Size(bw, bh * 0.25f), CornerRadius(bw / 2))
                }
            }
        }
    }
}

fun lerpColor(a: Color, b: Color, t: Float): Color = Color(
    a.red + (b.red - a.red) * t,
    a.green + (b.green - a.green) * t,
    a.blue + (b.blue - a.blue) * t,
    a.alpha + (b.alpha - a.alpha) * t,
)

@Composable
fun MiniSpectrum(playing: Boolean, modifier: Modifier = Modifier) {
    SpectrumVisualizer(0, modifier.fillMaxWidth(), bands = 24, playing = playing)
}
