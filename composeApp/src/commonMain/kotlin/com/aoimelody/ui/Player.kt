package com.aoimelody.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.DialogState
import com.aoimelody.core.LyricsState
import com.aoimelody.core.RightPanel
import com.aoimelody.core.Screen
import com.aoimelody.core.WindowChrome
import com.aoimelody.core.formatTime
import com.aoimelody.model.RepeatMode as Rep
import com.aoimelody.model.Track
import com.aoimelody.ui.components.AoiSlider
import com.aoimelody.ui.components.Artwork
import com.aoimelody.ui.components.Chip
import com.aoimelody.ui.components.HeartButton
import com.aoimelody.ui.components.IconBtn
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.MiniSpectrum
import com.aoimelody.ui.components.SpectrumVisualizer
import com.aoimelody.ui.components.Stars
import com.aoimelody.ui.components.handCursor
import com.aoimelody.ui.components.rememberArtwork
import com.aoimelody.ui.theme.LocalAoi
import kotlin.math.min

@Composable
fun PlayButton(size: Dp = 46.dp) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (hovered) 1.08f else 1f)
    Box(
        Modifier.size(size).scale(scale)
            .shadow(if (hovered) 22.dp else 12.dp, CircleShape, ambientColor = c.primary, spotColor = c.primary)
            .clip(CircleShape).background(c.accentBrush)
            .hoverable(src).clickable(interactionSource = src, indication = null) { ctl.togglePlay() }.handCursor(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (ctl.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Reproducir/Pausa", tint = Color.White, modifier = Modifier.size(size * 0.55f))
    }
}

@Composable
fun TransportControls(big: Boolean = false) {
    val ctl = LocalController.current
    val s = ctl.settings
    val sz = if (big) 46.dp else 36.dp
    val isz = if (big) 26.dp else 20.dp
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (big) 18.dp else 10.dp)) {
        IconBtn(Icons.Rounded.Shuffle, { ctl.toggleShuffle() }, active = s.shuffle, size = sz, iconSize = isz * 0.85f, description = "Aleatorio")
        IconBtn(Icons.Rounded.SkipPrevious, { ctl.previous() }, size = sz, iconSize = isz, description = "Anterior")
        PlayButton(if (big) 68.dp else 46.dp)
        IconBtn(Icons.Rounded.SkipNext, { ctl.next() }, size = sz, iconSize = isz, description = "Siguiente")
        IconBtn(
            if (s.repeat == Rep.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
            { ctl.cycleRepeat() }, active = s.repeat != Rep.OFF, size = sz, iconSize = isz * 0.85f, description = "Repetir",
        )
    }
}

@Composable
fun SeekRow(modifier: Modifier = Modifier) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val dur = ctl.durationMs
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(formatTime(ctl.positionMs), fontSize = 11.sp, color = c.text2, modifier = Modifier.width(48.dp))
        AoiSlider(
            value = if (dur > 0) ctl.positionMs.toFloat() / dur else 0f,
            live = false,
            modifier = Modifier.weight(1f),
        ) { v -> if (dur > 0) ctl.seek((v * dur).toLong()) }
        Text(formatTime(dur), fontSize = 11.sp, color = c.text2, modifier = Modifier.width(48.dp).padding(start = 8.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerBar() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val t = ctl.current
    Box(
        Modifier.fillMaxWidth().height(96.dp).background(c.glassStrong)
            .drawBehind {
                drawLine(Brush.horizontalGradient(listOf(Color.Transparent, c.primary.copy(alpha = 0.7f), c.secondary.copy(alpha = 0.7f), Color.Transparent)), Offset(0f, 0f), Offset(size.width, 0f), 1.5f)
            },
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            // Pista actual
            Row(Modifier.weight(0.3f), verticalAlignment = Alignment.CenterVertically) {
                if (t != null) {
                    val src = remember { MutableInteractionSource() }
                    val hovered by src.collectIsHoveredAsState()
                    Box(
                        Modifier.size(62.dp).shadow(12.dp, RoundedCornerShape(14.dp), ambientColor = c.primary, spotColor = c.primary)
                            .hoverable(src).clickable(interactionSource = src, indication = null) { ctl.ui.nowPlayingOpen = true }.handCursor(),
                    ) {
                        Artwork(t.artPath, t.albumKey, Modifier.fillMaxSize(), RoundedCornerShape(14.dp), sizePx = 160)
                        if (hovered) Box(Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)).background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.OpenInFull, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f, fill = false).widthIn(max = 260.dp)) {
                        Text(t.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.text, maxLines = 1, modifier = Modifier.basicMarquee())
                        Text(
                            t.artistName, fontSize = 12.sp, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { ctl.ui.go(Screen.ArtistDetail(t.artistName)) }.handCursor(),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    HeartButton(t.id, 34.dp)
                } else {
                    Text("🎧", fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Nada sonando", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.text)
                        Text("Elige una canción para empezar ♪", fontSize = 12.sp, color = c.text2)
                    }
                }
            }
            // Controles
            Column(Modifier.weight(0.4f), horizontalAlignment = Alignment.CenterHorizontally) {
                TransportControls()
                SeekRow(Modifier.fillMaxWidth().widthIn(max = 620.dp))
            }
            // Extras
            Row(Modifier.weight(0.3f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                if (ctl.settings.showVisualizerInBar) {
                    MiniSpectrum(ctl.isPlaying, Modifier.width(64.dp).height(30.dp).clickable { ctl.ui.nowPlayingOpen = true })
                    Spacer(Modifier.width(6.dp))
                }
                IconBtn(Icons.Rounded.Lyrics, { ctl.ui.togglePanel(RightPanel.Lyrics); ctl.noteLyricsViewed() }, active = ctl.ui.rightPanel == RightPanel.Lyrics, description = "Letras (Ctrl+L)")
                IconBtn(Icons.AutoMirrored.Rounded.QueueMusic, { ctl.ui.togglePanel(RightPanel.Queue) }, active = ctl.ui.rightPanel == RightPanel.Queue, description = "Cola (Ctrl+Q)")
                IconBtn(Icons.Rounded.Equalizer, { ctl.ui.eqOpen = true }, active = ctl.settings.eqEnabled, description = "Ecualizador (Ctrl+E)")
                IconBtn(Icons.Rounded.Bedtime, { ctl.ui.dialog = DialogState.SleepTimer }, active = ctl.sleepAt != null || ctl.sleepAfterTrack, description = "Temporizador")
                val vol = ctl.settings.volume
                IconBtn(
                    when {
                        ctl.muted || vol == 0f -> Icons.AutoMirrored.Rounded.VolumeOff
                        vol < 0.5f -> Icons.AutoMirrored.Rounded.VolumeDown
                        else -> Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    { ctl.toggleMute() }, description = "Silenciar",
                )
                AoiSlider(if (ctl.muted) 0f else vol, Modifier.width(96.dp)) { ctl.setVolume(it) }
                Spacer(Modifier.width(4.dp))
                IconBtn(Icons.Rounded.PictureInPictureAlt, { ctl.miniMode = true; ctl.noteMiniUsed() }, description = "Mini reproductor (Ctrl+M)")
                IconBtn(Icons.Rounded.OpenInFull, { ctl.ui.nowPlayingOpen = true }, description = "Pantalla completa (F11)")
            }
        }
    }
}

// ───────────────────────── Pantalla "Reproduciendo" ─────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingScreen(chrome: WindowChrome) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val t = ctl.current
    var tab by remember { mutableStateOf(if (ctl.lyrics is LyricsState.None) 1 else 0) }
    Box(Modifier.fillMaxSize().background(c.bg)) {
        val bmp = rememberArtwork(t?.artPath, 256)
        if (bmp != null) Image(bmp, null, Modifier.fillMaxSize().blur(110.dp).alpha(if (c.dark) 0.5f else 0.4f), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(c.bg.copy(alpha = 0.25f), c.bg.copy(alpha = 0.6f), c.bg.copy(alpha = 0.95f)))))
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(54.dp)) {
                chrome.dragArea(Modifier.fillMaxSize()) { Box(Modifier.fillMaxSize()) }
                Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBtn(Icons.Rounded.KeyboardArrowDown, { ctl.ui.nowPlayingOpen = false }, size = 38.dp, iconSize = 26.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("再生中", fontSize = 11.sp, color = c.secondary, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
                        Text("NOW PLAYING", fontSize = 13.sp, color = c.text, letterSpacing = 3.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.weight(1f))
                    IconBtn(Icons.Rounded.GraphicEq, { ctl.updateSettings { it.copy(visualizerStyle = (it.visualizerStyle + 1) % 4) } }, description = "Estilo del visualizador")
                    IconBtn(Icons.Rounded.Album, { ctl.updateSettings { it.copy(nowPlayingStyle = (it.nowPlayingStyle + 1) % 2) } }, active = ctl.settings.nowPlayingStyle == 0, description = "Vinilo / portada")
                    IconBtn(Icons.Rounded.Equalizer, { ctl.ui.eqOpen = true }, active = ctl.settings.eqEnabled)
                    Spacer(Modifier.width(120.dp))
                }
            }
            if (t == null) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Nada sonando todavía 🎧", fontSize = 22.sp, color = c.text2)
                }
            } else {
                Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 48.dp, vertical = 8.dp)) {
                    BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        val art = min(maxWidth.value, maxHeight.value - 190f).coerceIn(180f, 460f).dp
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (ctl.settings.nowPlayingStyle == 0) Vinyl(t, ctl.isPlaying, Modifier.size(art))
                            else CoverArt(t, ctl.isPlaying, Modifier.size(art))
                            Spacer(Modifier.height(22.dp))
                            Text(
                                t.title, maxLines = 1, modifier = Modifier.widthIn(max = art + 120.dp).basicMarquee(),
                                style = TextStyle(brush = Brush.horizontalGradient(listOf(c.text, c.primary, c.secondary)), fontSize = 30.sp, fontWeight = FontWeight.Black),
                            )
                            Text(
                                t.artistName + "  ·  " + t.albumName + if (t.year > 0) "  ·  ${t.year}" else "",
                                fontSize = 14.sp, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = art + 120.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Badge(t.format.ifBlank { "AUDIO" })
                                if (t.sampleRate > 0) Badge("${t.sampleRate / 1000.0} kHz")
                                if (t.bitrate > 0) Badge("${t.bitrate} kbps")
                                HeartButton(t.id, 34.dp)
                                Stars(ctl.user[t.id]?.rating ?: 0, { ctl.setRating(t.id, it) }, 18.dp)
                                IconBtn(Icons.AutoMirrored.Rounded.PlaylistAdd, { ctl.ui.dialog = DialogState.AddToPlaylist(listOf(t.id)) }, size = 32.dp, iconSize = 18.dp)
                            }
                        }
                    }
                    Spacer(Modifier.width(36.dp))
                    Column(
                        Modifier.weight(1f).fillMaxHeight().padding(vertical = 10.dp)
                            .clip(RoundedCornerShape(26.dp)).background(c.glass).border(1.dp, c.border, RoundedCornerShape(26.dp))
                            .padding(18.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip("歌詞 · Letra", tab == 0, { tab = 0; ctl.noteLyricsViewed() })
                            Chip("次 · A continuación", tab == 1, { tab = 1 })
                        }
                        Spacer(Modifier.height(10.dp))
                        if (tab == 0) LyricsView(Modifier.fillMaxSize(), big = true) else QueueView(Modifier.fillMaxSize())
                    }
                }
            }
            SpectrumVisualizer(ctl.settings.visualizerStyle.let { if (it == 2) 1 else it }, Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 48.dp), bands = 64, playing = ctl.isPlaying)
            Column(Modifier.fillMaxWidth().padding(horizontal = 48.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                SeekRow(Modifier.fillMaxWidth().widthIn(max = 900.dp))
                Spacer(Modifier.height(6.dp))
                TransportControls(big = true)
            }
        }
    }
}

@Composable
private fun Badge(text: String) {
    val c = LocalAoi.current
    Text(
        text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = c.primary, letterSpacing = 1.sp,
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).border(1.dp, c.primary.copy(alpha = 0.5f), RoundedCornerShape(6.dp)).padding(horizontal = 7.dp, vertical = 3.dp),
    )
}

@Composable
fun CoverArt(t: Track, playing: Boolean, modifier: Modifier) {
    val c = LocalAoi.current
    val inf = rememberInfiniteTransition()
    val breathe by inf.animateFloat(1f, 1.025f, infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse))
    Box(modifier.scale(if (playing) breathe else 1f)) {
        Artwork(
            t.artPath, t.albumKey,
            Modifier.fillMaxSize().shadow(40.dp, RoundedCornerShape(28.dp), ambientColor = c.primary, spotColor = c.secondary),
            RoundedCornerShape(28.dp), sizePx = 900, iconSize = 80.dp,
        )
    }
}

@Composable
fun Vinyl(t: Track, playing: Boolean, modifier: Modifier) {
    val c = LocalAoi.current
    var angle by remember { mutableStateOf(0f) }
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                angle = (angle + (now - last) / 1e9f * 45f) % 360f
                last = now
            }
        }
    }
    val arm by animateFloatAsState(if (playing) 24f else 0f, tween(700, easing = FastOutSlowInEasing))
    Box(modifier.aspectRatio(1f)) {
        // Sombra de brillo de fondo
        Box(Modifier.fillMaxSize().padding(10.dp).shadow(50.dp, CircleShape, ambientColor = c.primary, spotColor = c.secondary))
        Box(
            Modifier.fillMaxSize().padding(10.dp).graphicsLayer { rotationZ = angle }.drawBehind {
                val r = size.minDimension / 2
                val center = Offset(size.width / 2, size.height / 2)
                drawCircle(Brush.radialGradient(listOf(Color(0xFF1C1C24), Color(0xFF09090D)), center, r), r, center)
                var gr = r * 0.97f
                var i = 0
                while (gr > r * 0.4f) {
                    drawCircle(Color.White.copy(alpha = if (i % 3 == 0) 0.06f else 0.025f), gr, center, style = Stroke(1f))
                    gr -= r * 0.018f
                    i++
                }
                drawCircle(c.primary.copy(alpha = 0.5f), r * 0.395f, center, style = Stroke(3f))
            },
            contentAlignment = Alignment.Center,
        ) {
            Artwork(t.artPath, t.albumKey, Modifier.fillMaxSize(0.38f), CircleShape, sizePx = 400, iconSize = 40.dp)
            Box(Modifier.size(14.dp).clip(CircleShape).background(c.bg))
        }
        // Reflejo fijo
        Canvas(Modifier.fillMaxSize().padding(10.dp)) {
            val r = size.minDimension / 2
            val center = Offset(size.width / 2, size.height / 2)
            drawCircle(
                Brush.sweepGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.10f), Color.Transparent, Color.Transparent, Color.White.copy(alpha = 0.07f), Color.Transparent),
                    center,
                ),
                r, center,
            )
        }
        // Brazo
        Canvas(Modifier.fillMaxSize()) {
            val pivot = Offset(size.width * 0.97f, size.height * 0.04f)
            rotate(arm, pivot) {
                drawCircle(c.text2, size.width * 0.035f, pivot)
                drawLine(Color(0xFFCFD6E6), pivot, Offset(size.width * 0.83f, size.height * 0.62f), size.width * 0.014f, StrokeCap.Round)
                drawLine(Color(0xFFCFD6E6), Offset(size.width * 0.83f, size.height * 0.62f), Offset(size.width * 0.74f, size.height * 0.72f), size.width * 0.014f, StrokeCap.Round)
                drawCircle(c.secondary, size.width * 0.022f, Offset(size.width * 0.74f, size.height * 0.72f))
            }
        }
    }
}
