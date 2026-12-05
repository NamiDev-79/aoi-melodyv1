package com.aoimelody.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.sin
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.LyricsState
import com.aoimelody.core.Lrc
import com.aoimelody.core.RightPanel
import com.aoimelody.core.formatTime
import com.aoimelody.ui.components.Artwork
import com.aoimelody.ui.components.Chip
import com.aoimelody.ui.components.EmptyState
import com.aoimelody.ui.components.GhostButton
import com.aoimelody.ui.components.GradientButton
import com.aoimelody.ui.components.IconBtn
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.PlayingBars
import com.aoimelody.ui.components.handCursor
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.LocalAoiFonts

@Composable
fun RightPanelHost(modifier: Modifier) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val shape = RoundedCornerShape(AoiRadius.lg)
    Column(
        modifier.padding(start = 6.dp, end = AoiSpace.s3, bottom = AoiSpace.s3)
            .shadow(20.dp, shape, ambientColor = Color.Black.copy(alpha = 0.24f), spotColor = Color.Black.copy(alpha = 0.24f))
            .clip(shape)
            .background(c.surfaceRaised).border(1.dp, c.line, shape)
            .padding(AoiSpace.s4),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chip("次の曲 · Cola", ctl.ui.rightPanel == RightPanel.Queue, { ctl.ui.rightPanel = RightPanel.Queue })
            Spacer(Modifier.width(8.dp))
            Chip("歌詞 · Letra", ctl.ui.rightPanel == RightPanel.Lyrics, { ctl.ui.rightPanel = RightPanel.Lyrics; ctl.noteLyricsViewed() })
            Spacer(Modifier.weight(1f))
            IconBtn(Icons.Rounded.Close, { ctl.ui.rightPanel = RightPanel.None }, size = 30.dp, iconSize = 18.dp)
        }
        Spacer(Modifier.height(12.dp))
        if (ctl.ui.rightPanel == RightPanel.Lyrics) LyricsView(Modifier.fillMaxSize(), big = false) else QueueView(Modifier.fillMaxSize())
    }
}

@Composable
fun LyricsView(modifier: Modifier, big: Boolean) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    when (val l = ctl.lyrics) {
        LyricsState.Loading -> Box(modifier, contentAlignment = Alignment.Center) { Text("Cargando letra…", color = c.inkMuted) }
        LyricsState.None -> Box(modifier, contentAlignment = Alignment.Center) {
            EmptyState(
                "", "Sin letra local",
                "No se encontró un archivo .lrc ni letra incrustada.",
                icon = Icons.Rounded.Lyrics,
            ) {
                if (ctl.current != null) {
                    GradientButton("Buscar en LRCLIB", { ctl.fetchOnlineLyrics() }, icon = Icons.Rounded.CloudDownload)
                }
            }
        }
        is LyricsState.NotFound -> Box(modifier, contentAlignment = Alignment.Center) {
            EmptyState(
                "", "Sin resultados",
                l.message,
                icon = Icons.Rounded.Lyrics,
            ) {
                if (ctl.current != null) {
                    GhostButton("Reintentar en LRCLIB", { ctl.fetchOnlineLyrics() }, icon = Icons.Rounded.Refresh)
                }
            }
        }
        is LyricsState.Plain -> Column(modifier.verticalScroll(rememberScrollState())) {
            Text(l.text, fontSize = if (big) 18.sp else 14.sp, lineHeight = if (big) 30.sp else 22.sp, color = c.text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        is LyricsState.Synced -> {
            val idx = Lrc.currentIndex(l.lines, ctl.positionMs + 250)
            val state = rememberLazyListState()
            BoxWithConstraints(modifier) {
                val pad = maxHeight * 0.38f
                LaunchedEffect(idx) {
                    if (idx >= 0) state.animateScrollToItem(idx)
                }
                LazyColumn(Modifier.fillMaxSize(), state = state, contentPadding = PaddingValues(top = pad, bottom = maxHeight - pad)) {
                    itemsIndexed(l.lines) { i, line ->
                        val active = i == idx
                        val scale by animateFloatAsState(if (active) 1f else 0.92f)
                        val col by animateColorAsState(
                            when {
                                active -> c.text
                                i < idx -> c.text3
                                else -> c.text2
                            },
                        )
                        Text(
                            line.text.ifBlank { "—" },
                            style = if (active) TextStyle(color = c.aoiInk, fontSize = if (big) 24.sp else 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            else TextStyle(color = col, fontSize = if (big) 18.sp else 14.sp, fontWeight = FontWeight.Normal, textAlign = TextAlign.Center),
                            modifier = Modifier.fillMaxWidth().scale(scale).padding(vertical = if (big) 9.dp else 6.dp)
                                .clickable { ctl.seek(line.timeMs) }.handCursor(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QueueView(modifier: Modifier) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    if (ctl.queue.isEmpty()) {
        Box(modifier, contentAlignment = Alignment.Center) { EmptyState("📭", "La cola está vacía", "Reproduce un álbum o una playlist") }
        return
    }
    val state = rememberLazyListState(initialFirstVisibleItemIndex = ctl.queueIndex.coerceAtLeast(0))
    // Claves estables (id + nº de aparición) para que un ítem conserve su gesto mientras se arrastra.
    val snapshot = ctl.queue.toList()
    val keys = remember(snapshot) {
        val seen = HashMap<String, Int>()
        snapshot.map { id -> val n = (seen[id] ?: 0) + 1; seen[id] = n; "$id#$n" }
    }
    var dragKey by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    /** Si el ítem arrastrado cruza el centro de un vecino, lo mueve en la cola. */
    fun trySwap() {
        val key = dragKey ?: return
        val visible = state.layoutInfo.visibleItemsInfo
        val item = visible.firstOrNull { it.key == key } ?: return
        val center = item.offset + dragOffset + item.size / 2f
        val target = visible.firstOrNull { it.key != key && center >= it.offset && center <= it.offset + it.size } ?: return
        val targetCenter = target.offset + target.size / 2f
        val down = target.index > item.index
        if ((down && center < targetCenter) || (!down && center > targetCenter)) return
        val newTop = if (down) target.offset + target.size - item.size else target.offset
        if (item.index == state.firstVisibleItemIndex || target.index == state.firstVisibleItemIndex) {
            state.requestScrollToItem(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset)
        }
        ctl.moveInQueue(item.index, target.index)
        dragOffset += (item.offset - newTop)
    }

    // Auto-desplazamiento al acercar el ítem arrastrado a los bordes de la lista.
    LaunchedEffect(dragKey) {
        while (dragKey != null) {
            withFrameNanos { }
            val info = state.layoutInfo
            val item = info.visibleItemsInfo.firstOrNull { it.key == dragKey } ?: continue
            val top = item.offset + dragOffset
            val bottom = top + item.size
            val edge = item.size * 0.6f
            val delta = when {
                dragOffset > 0 && bottom > info.viewportEndOffset - edge -> 14f
                dragOffset < 0 && top < info.viewportStartOffset + edge -> -14f
                else -> 0f
            }
            if (delta != 0f) {
                val consumed = state.scrollBy(delta)
                dragOffset += consumed
                trySwap()
            }
        }
    }

    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val remaining = ctl.queue.drop(ctl.queueIndex + 1).sumOf { ctl.trackById[it]?.durationMs ?: 0L }
            Text("${ctl.queue.size} canciones · quedan ${formatTime(remaining)}", fontSize = 12.sp, color = c.text2, modifier = Modifier.weight(1f))
            IconBtn(Icons.Rounded.Casino, { ctl.shuffleQueue() }, size = 32.dp, iconSize = 18.dp, enabled = ctl.queue.size > 1, description = "Barajar cola")
            IconBtn(Icons.Rounded.DeleteSweep, { ctl.clearQueue() }, size = 32.dp, iconSize = 18.dp, description = "Vaciar cola y detener")
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.fillMaxSize(), state = state) {
            itemsIndexed(ctl.queue, key = { i, id -> keys.getOrElse(i) { "$id@$i" } }) { i, id ->
                val t = ctl.trackById[id] ?: return@itemsIndexed
                val key = keys.getOrElse(i) { "$id@$i" }
                val dragging = key == dragKey
                val isCur = i == ctl.queueIndex
                val src = remember { MutableInteractionSource() }
                val hovered by src.collectIsHoveredAsState()
                val shape = RoundedCornerShape(18.dp)
                Row(
                    Modifier
                        .then(
                            if (dragging) Modifier.zIndex(1f).graphicsLayer { translationY = dragOffset; scaleX = 1.02f; scaleY = 1.02f }
                            else Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null),
                        )
                        .fillMaxWidth().padding(vertical = 3.dp)
                        .shadow(if (dragging) 14.dp else 0.dp, shape)
                        .clip(shape)
                        .background(
                            when {
                                isCur -> Brush.horizontalGradient(listOf(c.primary.copy(alpha = 0.20f), c.primary.copy(alpha = 0.08f)))
                                dragging -> Brush.horizontalGradient(listOf(c.glassStrong, c.glassStrong))
                                hovered -> Brush.horizontalGradient(listOf(c.text.copy(alpha = 0.05f), c.text.copy(alpha = 0.05f)))
                                else -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                        )
                        .then(if (isCur) Modifier.border(1.dp, c.primary.copy(alpha = 0.22f), shape) else Modifier)
                        .hoverable(src).clickable(interactionSource = src, indication = null) { ctl.playQueueIndex(i) }.handCursor()
                        .padding(start = 2.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Asa para arrastrar y reordenar
                    Box(
                        Modifier.size(width = 30.dp, height = 52.dp)
                            .pointerInput(key) {
                                detectDragGestures(
                                    onDragStart = { dragKey = key; dragOffset = 0f },
                                    onDragEnd = { dragKey = null; dragOffset = 0f },
                                    onDragCancel = { dragKey = null; dragOffset = 0f },
                                    onDrag = { change, amount -> change.consume(); dragOffset += amount.y; trySwap() },
                                )
                            }.handCursor(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.DragHandle, "Arrastrar", tint = if (dragging) c.primary else c.text3, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Artwork(t.artPath, t.albumKey, Modifier.size(52.dp), RoundedCornerShape(14.dp), sizePx = 120, iconSize = 18.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            t.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = if (isCur) c.primary else if (i < ctl.queueIndex) c.text3 else c.text,
                        )
                        Spacer(Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.artistName, fontSize = 12.sp, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            if (t.album.isNotBlank()) {
                                Box(Modifier.padding(horizontal = 8.dp).size(width = 1.dp, height = 12.dp).background(c.text3))
                                Text(t.album, fontSize = 12.sp, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    when {
                        isCur -> QueueWave(ctl.isPlaying, c.primary)
                        hovered -> IconBtn(Icons.Rounded.Close, { ctl.removeFromQueue(i) }, size = 28.dp, iconSize = 16.dp, description = "Quitar de la cola")
                        else -> Text(formatTime(t.durationMs), fontSize = 11.sp, color = c.text3)
                    }
                }
            }
        }
    }
}

/** Onda de audio animada (barras centradas) para la canción en reproducción. */
@Composable
private fun QueueWave(playing: Boolean, color: Color) {
    val tr = rememberInfiniteTransition()
    val phase by tr.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(900, easing = LinearEasing)))
    val base = floatArrayOf(0.35f, 0.65f, 0.95f, 0.55f, 0.85f, 0.5f, 0.3f)
    Box(Modifier.size(width = 28.dp, height = 26.dp).drawBehind {
        val n = base.size
        val w = size.width / (n * 2 - 1)
        for (k in 0 until n) {
            val h = if (playing) (base[k] * (0.55f + 0.45f * sin(phase + k * 0.9f).absoluteValue)) else base[k] * 0.4f
            val bh = (size.height * h).coerceAtLeast(w)
            drawRoundRect(color, Offset(k * w * 2, (size.height - bh) / 2), Size(w, bh), CornerRadius(w / 2))
        }
    })
}
