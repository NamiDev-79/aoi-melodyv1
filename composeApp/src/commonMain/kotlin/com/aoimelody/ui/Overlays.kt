package com.aoimelody.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.AppController
import com.aoimelody.core.DialogState
import com.aoimelody.core.EqPresets
import com.aoimelody.core.Pets
import com.aoimelody.core.Screen
import com.aoimelody.core.formatSize
import com.aoimelody.core.formatTime
import com.aoimelody.core.localDateTime
import com.aoimelody.core.nowMs
import com.aoimelody.ui.components.AoiIsotipo
import com.aoimelody.ui.components.AoiSwitch
import com.aoimelody.ui.components.AoiTextField
import com.aoimelody.ui.components.AoiWordmark
import com.aoimelody.ui.components.Artwork
import com.aoimelody.ui.components.Chip
import com.aoimelody.ui.components.GhostButton
import com.aoimelody.ui.components.GradientButton
import com.aoimelody.ui.components.IconBtn
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.MiniSpectrum
import com.aoimelody.ui.components.handCursor
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.LocalAoiFonts
import com.aoimelody.ui.theme.Themes

@Composable
fun Modal(onDismiss: () -> Unit, width: Dp = 440.dp, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalAoi.current
    val shape = RoundedCornerShape(AoiRadius.lg)
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.width(width)
                .shadow(24.dp, shape, ambientColor = Color.Black.copy(alpha = 0.24f), spotColor = Color.Black.copy(alpha = 0.24f))
                .clip(shape).background(c.surfaceRaised).border(1.dp, c.line, shape)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .padding(AoiSpace.s5),
            content = content,
        )
    }
}

@Composable
private fun ModalTitle(title: String, jp: String) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    Text(jp, fontFamily = fonts.jp, fontSize = 12.sp, color = c.aoiInk, fontWeight = FontWeight.Medium)
    Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
    Spacer(Modifier.height(AoiSpace.s4))
}

private val playlistEmojis = listOf("🎵", "🌸", "💖", "🌙", "⭐", "🔥", "🎧", "🌈", "🍡", "🎮", "☕", "🌊", "🦊", "🎤", "💤", "🚀")

@Composable
fun DialogHost() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val d = ctl.ui.dialog ?: return
    val close = { ctl.ui.dialog = null }
    when (d) {
        is DialogState.NewPlaylist, is DialogState.RenamePlaylist -> {
            val existing = (d as? DialogState.RenamePlaylist)?.let { r -> ctl.playlists.firstOrNull { it.id == r.id } }
            var name by remember { mutableStateOf(existing?.name ?: "") }
            var emoji by remember { mutableStateOf(existing?.emoji ?: "🎵") }
            Modal(close) {
                ModalTitle(if (existing == null) "Nueva playlist" else "Editar playlist", "プレイリスト")
                AoiTextField(name, { name = it }, "Nombre de la playlist", Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                Text("Icono", fontSize = 12.sp, color = c.text2)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    playlistEmojis.forEach { e ->
                        Box(
                            Modifier.size(38.dp).clip(RoundedCornerShape(10.dp))
                                .background(if (e == emoji) c.primary.copy(alpha = 0.25f) else c.text.copy(alpha = 0.05f))
                                .border(1.dp, if (e == emoji) c.primary else Color.Transparent, RoundedCornerShape(10.dp))
                                .clickable { emoji = e }.handCursor(),
                            contentAlignment = Alignment.Center,
                        ) { Text(e, fontSize = 18.sp) }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
                    GhostButton("Cancelar", close)
                    GradientButton(if (existing == null) "Crear" else "Guardar", {
                        if (existing == null) {
                            val ids = (d as? DialogState.NewPlaylist)?.addIds ?: emptyList()
                            val p = ctl.createPlaylist(name, emoji, ids)
                            ctl.ui.go(Screen.PlaylistDetail(p.id))
                        } else ctl.renamePlaylist(existing.id, name.ifBlank { existing.name }, emoji)
                        close()
                    })
                }
            }
        }
        is DialogState.AddToPlaylist -> Modal(close) {
            ModalTitle("Añadir a playlist", "追加")
            LazyColumn(Modifier.heightIn(max = 320.dp)) {
                item {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { ctl.ui.dialog = DialogState.NewPlaylist(d.ids) }.handCursor().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(c.accentBrush), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, null, tint = Color.White) }
                        Spacer(Modifier.width(12.dp))
                        Text("Nueva playlist…", fontWeight = FontWeight.Bold, color = c.primary)
                    }
                }
                items(ctl.playlists, key = { it.id }) { p ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { ctl.addToPlaylist(p.id, d.ids); close() }.handCursor().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(c.text.copy(alpha = 0.06f)), contentAlignment = Alignment.Center) { Text(p.emoji, fontSize = 18.sp) }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(p.name, fontWeight = FontWeight.SemiBold, color = c.text)
                            Text("${p.trackIds.size} canciones", fontSize = 11.sp, color = c.text2)
                        }
                    }
                }
            }
        }
        is DialogState.ConfirmDeletePlaylist -> {
            val p = ctl.playlists.firstOrNull { it.id == d.id }
            Modal(close) {
                ModalTitle("¿Eliminar playlist?", "削除")
                Text("Se eliminará «${p?.name ?: ""}». Las canciones no se borran de tu biblioteca.", color = c.text2, fontSize = 14.sp)
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
                    GhostButton("Cancelar", close)
                    GhostButton("Eliminar", { ctl.deletePlaylist(d.id); ctl.ui.root(Screen.Playlists); close() }, danger = true)
                }
            }
        }
        DialogState.ResetStats -> Modal(close) {
            ModalTitle("¿Reiniciar estadísticas?", "リセット")
            Text("Se borrará el historial de escucha y los contadores de reproducción. Tu nivel, XP y logros se mantienen.", color = c.text2, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
                GhostButton("Cancelar", close)
                GhostButton("Reiniciar", { ctl.resetStats(); close() }, danger = true)
            }
        }
        DialogState.SleepTimer -> Modal(close, 400.dp) {
            ModalTitle("Temporizador de apagado", "おやすみタイマー")
            val remaining = ctl.sleepAt?.let { ((it - nowMs()) / 60_000).coerceAtLeast(0) }
            if (remaining != null) Text("Activo: se pausará en ~$remaining min", color = c.primary, fontSize = 13.sp, modifier = Modifier.padding(bottom = 10.dp))
            if (ctl.sleepAfterTrack) Text("Activo: al terminar la canción actual", color = c.primary, fontSize = 13.sp, modifier = Modifier.padding(bottom = 10.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 15, 30, 45, 60, 90).forEach { m -> Chip("$m min", false, { ctl.setSleepTimer(m); close() }) }
            }
            Spacer(Modifier.height(10.dp))
            Chip("🎵 Al terminar la canción", ctl.sleepAfterTrack, { ctl.sleepAtEndOfTrack(); close() })
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
                if (remaining != null || ctl.sleepAfterTrack) GhostButton("Desactivar", { ctl.setSleepTimer(null); close() })
                GradientButton("Cerrar", close)
            }
        }
        is DialogState.TrackInfo -> {
            val t = ctl.trackById[d.id]
            if (t == null) { close(); return }
            val u = ctl.user[t.id]
            Modal(close, 520.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Artwork(t.artPath, t.albumKey, Modifier.size(84.dp), RoundedCornerShape(16.dp), sizePx = 256)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(t.title, fontSize = 20.sp, fontWeight = FontWeight.Black, color = c.text, maxLines = 2)
                        Text(t.artistName, color = c.text2)
                    }
                }
                Spacer(Modifier.height(16.dp))
                @Composable
                fun Line(k: String, v: String) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text(k, fontSize = 12.sp, color = c.text3, modifier = Modifier.width(130.dp))
                        Text(v, fontSize = 12.sp, color = c.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
                Line("Álbum", t.albumName)
                Line("Artista del álbum", t.albumArtistName)
                Line("Género", t.genreName)
                Line("Año", if (t.year > 0) t.year.toString() else "—")
                Line("Pista / disco", "${t.trackNo.takeIf { it > 0 } ?: "—"} / ${t.discNo.takeIf { it > 0 } ?: "—"}")
                Line("Duración", formatTime(t.durationMs))
                Line("Formato", "${t.format} · ${t.bitrate} kbps · ${t.sampleRate} Hz")
                Line("Tamaño", formatSize(t.fileSize))
                Line("Reproducciones", "${u?.playCount ?: 0} (saltada ${u?.skipCount ?: 0} veces)")
                Line("Última escucha", u?.lastPlayed?.takeIf { it > 0 }?.let { localDateTime(it).toString().replace('T', ' ').take(16) } ?: "Nunca")
                Line("Ruta", t.path)
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
                    GhostButton("Mostrar en el Explorador", { ctl.platform.revealInExplorer(t.path) })
                    GradientButton("Cerrar", close)
                }
            }
        }
    }
}

// ───────────────────────── Ecualizador ─────────────────────────

@Composable
fun EqualizerDialog() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val s = ctl.settings
    Modal({ ctl.ui.eqOpen = false }, 820.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("イコライザー", fontSize = 11.sp, color = c.secondary, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                Text("Ecualizador de 10 bandas", fontSize = 22.sp, fontWeight = FontWeight.Black, color = c.text)
            }
            Text(if (s.eqEnabled) "Activado" else "Desactivado", fontSize = 12.sp, color = c.text2)
            Spacer(Modifier.width(8.dp))
            AoiSwitch(s.eqEnabled) { ctl.setEqEnabled(it) }
            Spacer(Modifier.width(8.dp))
            IconBtn(Icons.Rounded.Close, { ctl.ui.eqOpen = false })
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EqPresets.presets.forEach { (name, _) -> Chip(name, s.eqPreset == name, { ctl.applyEqPreset(name) }) }
        }
        Spacer(Modifier.height(18.dp))
        Box(
            Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(20.dp)).background(c.bg.copy(alpha = 0.5f))
                .border(1.dp, c.borderSoft, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 10.dp)
                .alpha(if (s.eqEnabled) 1f else 0.55f),
        ) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                EqBand("Pre", s.eqPreamp, accent = true) { ctl.setPreamp(it) }
                Box(Modifier.width(1.dp).fillMaxHeight().padding(vertical = 20.dp).background(c.border))
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    // Curva de respuesta
                    Canvas(Modifier.fillMaxSize().padding(top = 26.dp, bottom = 26.dp)) {
                        val n = s.eqGains.size
                        val step = size.width / n
                        val pts = s.eqGains.mapIndexed { i, g -> Offset(step * i + step / 2, size.height / 2 - g / 12f * (size.height / 2)) }
                        drawLine(c.text3.copy(alpha = 0.3f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1f)
                        val path = Path()
                        path.moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            val p0 = pts[i - 1]; val p1 = pts[i]
                            path.cubicTo((p0.x + p1.x) / 2, p0.y, (p0.x + p1.x) / 2, p1.y, p1.x, p1.y)
                        }
                        drawPath(path, Brush.horizontalGradient(listOf(c.primary, c.secondary)), style = Stroke(3.dp.toPx()))
                        val fill = Path().apply { addPath(path); lineTo(pts.last().x, size.height / 2); lineTo(pts.first().x, size.height / 2); close() }
                        drawPath(fill, Brush.verticalGradient(listOf(c.primary.copy(alpha = 0.18f), Color.Transparent)))
                    }
                    Row(Modifier.fillMaxSize()) {
                        s.eqGains.forEachIndexed { i, g ->
                            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                EqBand(EqPresets.bands[i], g) { ctl.setEqBand(i, it) }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Arrastra las bandas o elige un preset · Ctrl+E para abrir/cerrar", fontSize = 11.sp, color = c.text3, modifier = Modifier.weight(1f))
            GhostButton("Restablecer", { ctl.applyEqPreset("Plano") }, icon = Icons.Rounded.Refresh, small = true)
        }
    }
}

@Composable
private fun EqBand(label: String, value: Float, accent: Boolean = false, onChange: (Float) -> Unit) {
    val c = LocalAoi.current
    val cb by rememberUpdatedState(onChange)
    Column(Modifier.width(46.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text((if (value > 0) "+" else "") + ((value * 10).toInt() / 10f).toString(), fontSize = 10.sp, color = if (accent) c.secondary else c.primary, fontWeight = FontWeight.Bold)
        Canvas(
            Modifier.weight(1f).width(36.dp).padding(vertical = 8.dp).handCursor()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        fun valueAt(y: Float) = ((1f - (y / size.height)) * 24f - 12f).coerceIn(-12f, 12f).let { (it * 2).toInt() / 2f }
                        cb(valueAt(down.position.y)); down.consume()
                        while (true) {
                            val ev = awaitPointerEvent()
                            val ch = ev.changes.firstOrNull() ?: break
                            if (!ch.pressed) break
                            cb(valueAt(ch.position.y)); ch.consume()
                        }
                    }
                },
        ) {
            val cx = size.width / 2
            val tw = 4.dp.toPx()
            drawRoundRect(c.text.copy(alpha = 0.1f), Offset(cx - tw / 2, 0f), Size(tw, size.height), CornerRadius(tw / 2))
            val y = (1f - (value + 12f) / 24f) * size.height
            val mid = size.height / 2
            drawRoundRect(
                if (accent) Brush.verticalGradient(listOf(c.secondary, c.tertiary)) else Brush.verticalGradient(listOf(c.secondary, c.primary)),
                Offset(cx - tw / 2, minOf(y, mid)), Size(tw, kotlin.math.abs(mid - y)), CornerRadius(tw / 2),
            )
            drawCircle(c.primary.copy(alpha = 0.3f), 11.dp.toPx(), Offset(cx, y))
            drawCircle(Color.White, 7.dp.toPx(), Offset(cx, y))
        }
        Text(label, fontSize = 10.sp, color = c.text2, fontWeight = FontWeight.SemiBold)
    }
}

// ───────────────────────── Toasts ─────────────────────────

@Composable
fun ToastHost(modifier: Modifier) {
    val ctl = LocalController.current
    Column(modifier.width(340.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ctl.toasts.forEach { t -> key(t.id) { ToastCard(t) } }
    }
}

@Composable
private fun ToastCard(t: com.aoimelody.core.Toast) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)) }
    val shape = RoundedCornerShape(AoiRadius.lg)
    Row(
        Modifier.fillMaxWidth()
            .graphicsLayer { translationX = (1f - anim.value) * 380f; alpha = anim.value.coerceIn(0f, 1f) }
            .shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.24f), spotColor = Color.Black.copy(alpha = 0.24f))
            .clip(shape).background(c.surfaceRaised)
            .border(1.dp, c.line, shape)
            .clickable { ctl.toasts.remove(t) }
            .padding(AoiSpace.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(AoiRadius.md)).background(c.surfaceSunken).border(1.dp, c.line, RoundedCornerShape(AoiRadius.md)), contentAlignment = Alignment.Center) {
            Text(t.emoji, fontSize = 18.sp)
        }
        Spacer(Modifier.width(AoiSpace.s3))
        Column {
            Text(t.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = c.ink)
            if (t.message.isNotBlank()) Text(t.message, fontSize = 12.sp, color = c.inkMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ───────────────────────── Bienvenida ─────────────────────────

@Composable
fun Onboarding() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    var step by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf(ctl.profile.name) }
    val shape = RoundedCornerShape(AoiRadius.lg)
    Box(
        Modifier.fillMaxSize().background(c.surfaceBase.copy(alpha = 0.92f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.width(620.dp)
                .shadow(24.dp, shape, ambientColor = Color.Black.copy(alpha = 0.24f), spotColor = Color.Black.copy(alpha = 0.24f))
                .clip(shape).background(c.surfaceRaised).border(1.dp, c.line, shape).padding(AoiSpace.s6),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(4) { i -> Box(Modifier.width(36.dp).height(4.dp).clip(CircleShape).background(if (i <= step) c.aoiInk else c.surfaceSunken)) }
            }
            Spacer(Modifier.height(AoiSpace.s5))
            when (step) {
                0 -> {
                    AoiIsotipo(Modifier.size(96.dp))
                    Spacer(Modifier.height(AoiSpace.s4))
                    AoiWordmark(fontSize = 44.sp)
                    Text("青い旋律 · Tu reproductor J-pop", fontFamily = fonts.jp, fontSize = 14.sp, color = c.inkMuted)
                    Spacer(Modifier.height(AoiSpace.s5))
                    Text("¿Cómo te llamamos?", fontSize = 14.sp, color = c.inkMuted, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    AoiTextField(name, { name = it.take(24) }, "Tu nombre o apodo", Modifier.fillMaxWidth())
                }
                1 -> {
                    Text("Elige tu compañero", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.ink)
                    Text("相棒 · Evolucionará mientras escuchas música", fontFamily = fonts.jp, fontSize = 13.sp, color = c.inkMuted)
                    Spacer(Modifier.height(AoiSpace.s5))
                    Pets.all.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                            row.forEach { p ->
                                val sel = ctl.profile.petId == p.id
                                Column(
                                    Modifier.size(96.dp).clip(RoundedCornerShape(AoiRadius.lg))
                                        .background(if (sel) c.aoi.copy(alpha = 0.14f) else c.surfaceSunken)
                                        .border(if (sel) 2.dp else 1.dp, if (sel) c.aoiInk else c.line, RoundedCornerShape(AoiRadius.lg))
                                        .clickable { ctl.updateProfile { it.copy(petId = p.id) } }.handCursor(),
                                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(p.emoji, fontSize = 36.sp)
                                    Text(p.name, fontSize = 11.sp, color = if (sel) c.aoiInk else c.inkMuted, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                2 -> {
                    Text("Elige tu estética", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.ink)
                    Text("テーマ · Puedes cambiarla cuando quieras en Ajustes", fontFamily = fonts.jp, fontSize = 13.sp, color = c.inkMuted)
                    Spacer(Modifier.height(AoiSpace.s5))
                    Themes.all.filter { it.unlockLevel <= 1 }.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                            row.forEach { th ->
                                val sel = ctl.settings.themeId == th.id
                                Column(
                                    Modifier.width(160.dp).clip(RoundedCornerShape(AoiRadius.lg)).background(th.surfaceBase)
                                        .border(if (sel) 2.dp else 1.dp, if (sel) th.aoiInk else th.line, RoundedCornerShape(AoiRadius.lg))
                                        .clickable { ctl.updateSettings { it.copy(themeId = th.id, accentHue = -1f) } }.handCursor().padding(12.dp),
                                ) {
                                    Box(Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(AoiRadius.md)).background(th.gradientAoi))
                                    Spacer(Modifier.height(8.dp))
                                    Text(th.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = th.ink)
                                    Text(th.jp, fontFamily = fonts.jp, fontSize = 11.sp, color = th.inkMuted)
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text("Tu música", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.ink)
                    Text("ライブラリ · Elige la carpeta donde guardas tus canciones", fontFamily = fonts.jp, fontSize = 13.sp, color = c.inkMuted, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(AoiSpace.s5))
                    if (ctl.settings.folders.isEmpty()) {
                        GradientButton("Elegir carpeta de música", { ctl.addFolder() }, icon = Icons.Rounded.CreateNewFolder)
                    } else {
                        ctl.settings.folders.forEach { Text(it, color = c.ink, fontSize = 13.sp) }
                        Spacer(Modifier.height(10.dp))
                        GhostButton("Añadir otra carpeta", { ctl.addFolder() }, icon = Icons.Rounded.Add, small = true)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Formatos: MP3 · M4A/AAC · FLAC · OGG · Opus · WAV · WMA y más · También puedes arrastrar archivos a la ventana", fontSize = 11.sp, color = c.inkMuted, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(AoiSpace.s6))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (step > 0) GhostButton("Atrás", { step-- })
                Spacer(Modifier.weight(1f))
                if (step == 3) GhostButton("Omitir", { finishOnboarding(ctl, name) })
                Spacer(Modifier.width(10.dp))
                GradientButton(if (step == 3) "Empezar" else "Siguiente", {
                    if (step == 0) ctl.updateProfile { it.copy(name = name.trim()) }
                    if (step < 3) step++ else finishOnboarding(ctl, name)
                })
            }
        }
    }
}

private fun finishOnboarding(ctl: AppController, name: String) {
    ctl.updateProfile { it.copy(name = name.trim()) }
    ctl.updateSettings { it.copy(onboarded = true) }
    ctl.toast("青", "Bienvenido a AoiMelody", "Escucha música para ganar XP y subir de nivel", 2)
}

// ───────────────────────── Mini reproductor ─────────────────────────

@Composable
fun MiniPlayer(
    ctl: AppController,
    dragArea: @Composable (Modifier, @Composable () -> Unit) -> Unit,
    onExpand: () -> Unit,
    onClose: () -> Unit,
) {
    AoiProviders(ctl) {
        val c = LocalAoi.current
        val t = ctl.current
        val shape = RoundedCornerShape(AoiRadius.lg)
        Box(
            Modifier.fillMaxSize().padding(6.dp)
                .shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.24f), spotColor = Color.Black.copy(alpha = 0.24f))
                .clip(shape)
                .background(c.glassFill)
                .border(1.dp, c.glassBorder, shape),
        ) {
            dragArea(Modifier.fillMaxSize()) { Box(Modifier.fillMaxSize()) }
            Row(Modifier.fillMaxSize().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Artwork(t?.artPath, t?.albumKey ?: "x", Modifier.size(72.dp), RoundedCornerShape(AoiRadius.md), sizePx = 160)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(t?.title ?: "AoiMelody", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(t?.artistName ?: "Nada sonando", fontSize = 12.sp, color = c.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBtn(Icons.Rounded.SkipPrevious, { ctl.previous() }, size = 30.dp, iconSize = 20.dp)
                        Box(
                            Modifier.size(36.dp).clip(CircleShape).background(c.aoi).clickable { ctl.togglePlay() }.handCursor(),
                            contentAlignment = Alignment.Center,
                        ) { Icon(if (ctl.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = c.onAoi, modifier = Modifier.size(22.dp)) }
                        IconBtn(Icons.Rounded.SkipNext, { ctl.next() }, size = 30.dp, iconSize = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        PlaybackSpeedControl()
                        MiniSpectrum(ctl.isPlaying, Modifier.width(64.dp).height(34.dp))
                        Spacer(Modifier.weight(1f))
                        IconBtn(Icons.Rounded.OpenInFull, onExpand, size = 28.dp, iconSize = 15.dp)
                        IconBtn(Icons.Rounded.Close, onClose, size = 28.dp, iconSize = 15.dp)
                    }
                }
            }
            val dur = ctl.durationMs
            Box(Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp, vertical = 5.dp).fillMaxWidth().height(3.dp).clip(CircleShape).background(c.surfaceSunken)) {
                Box(Modifier.fillMaxWidth(if (dur > 0) (ctl.positionMs.toFloat() / dur).coerceIn(0f, 1f) else 0f).fillMaxHeight().background(c.aoiInk))
            }
        }
    }
}

@Suppress("unused")
private val lockIcon = Icons.Rounded.Lock
