package com.aoimelody.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.Levels
import com.aoimelody.core.MissionProgress
import com.aoimelody.core.Pets
import com.aoimelody.core.Screen
import com.aoimelody.core.SmartList
import com.aoimelody.core.StatsEngine
import com.aoimelody.core.formatListen
import com.aoimelody.core.greeting
import com.aoimelody.core.localDateTime
import com.aoimelody.core.nowMs
import com.aoimelody.model.Track
import com.aoimelody.ui.components.Artwork
import com.aoimelody.ui.components.GhostButton
import com.aoimelody.ui.components.GlassCard
import com.aoimelody.ui.components.GradientButton
import com.aoimelody.ui.components.HoverBox
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.ProgressLine
import com.aoimelody.ui.components.SectionTitle
import com.aoimelody.ui.theme.LocalAoi

@Composable
fun HomeScreen() {
    val ctl = LocalController.current
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(32.dp)) {
        item { HeroRow() }
        if (ctl.tracks.isEmpty()) {
            item { EmptyLibraryCard() }
            return@LazyColumn
        }
        item {
            Spacer(Modifier.height(26.dp))
            MissionsCard()
        }
        val recent = ctl.smartTracks(SmartList.RECENT).take(14)
        if (recent.isNotEmpty()) item {
            Spacer(Modifier.height(30.dp))
            SectionTitle("Continuar escuchando", "最近再生") {
                GhostButton("Ver todo", { ctl.ui.go(Screen.SmartDetail(SmartList.RECENT)) }, small = true)
            }
            Spacer(Modifier.height(12.dp))
            TrackCardRow(recent)
        }
        item {
            val albums = ctl.tracks.groupBy { it.albumKey }.values.sortedByDescending { l -> l.maxOf { it.addedAt } }.take(14)
            Spacer(Modifier.height(30.dp))
            SectionTitle("Añadidos recientemente", "新着アルバム") {
                GhostButton("Álbumes", { ctl.ui.root(Screen.Albums) }, small = true)
            }
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(albums, key = { it.first().albumKey }) { list -> AlbumCard(list, 170.dp) }
            }
        }
        val top = ctl.smartTracks(SmartList.MOST_PLAYED).take(14)
        if (top.isNotEmpty()) item {
            Spacer(Modifier.height(30.dp))
            SectionTitle("Tu rotación pesada", "ヘビロテ") {
                GhostButton("Ver todo", { ctl.ui.go(Screen.SmartDetail(SmartList.MOST_PLAYED)) }, small = true)
            }
            Spacer(Modifier.height(12.dp))
            TrackCardRow(top)
        }
        item {
            Spacer(Modifier.height(30.dp))
            SectionTitle("Descubre", "発見")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MixTile("🎲", "Mix aleatorio", "Toda tu biblioteca", Modifier.weight(1f)) { ctl.playTracks(ctl.tracks.map { it.id }, shuffle = true) }
                MixTile("🌱", "Sin escuchar", "Canciones nuevas para ti", Modifier.weight(1f)) {
                    ctl.playTracks(ctl.smartTracks(SmartList.NEVER).map { it.id }, shuffle = true)
                }
                MixTile("💖", "Favoritas", "Tus canciones con corazón", Modifier.weight(1f)) {
                    ctl.playTracks(ctl.smartTracks(SmartList.FAVORITES).map { it.id }, shuffle = true)
                }
                MixTile("⭐", "Mejor valoradas", "4 y 5 estrellas", Modifier.weight(1f)) {
                    ctl.playTracks(ctl.smartTracks(SmartList.TOP_RATED).map { it.id }, shuffle = true)
                }
            }
        }
    }
}

@Composable
private fun HeroRow() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val hour = localDateTime(nowMs()).hour
    val (jp, es) = greeting(hour)
    val todayMs = ctl.todayListenedMs()
    val streak = remember(ctl.events.size) { StatsEngine.streaks(ctl.events).first }
    Row(Modifier.fillMaxWidth().height(230.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Box(
            Modifier.weight(1.6f).fillMaxSize()
                .shadow(24.dp, RoundedCornerShape(28.dp), ambientColor = c.primary, spotColor = c.primary)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(c.primary, c.secondary.copy(alpha = 0.9f), c.tertiary.copy(alpha = 0.7f)))),
        ) {
            Text("♪", fontSize = 220.sp, color = Color.White.copy(alpha = 0.1f), modifier = Modifier.align(Alignment.CenterEnd).offset(x = (-10).dp, y = (-20).dp))
            Column(Modifier.fillMaxSize().padding(28.dp)) {
                Text(jp, fontSize = 15.sp, color = Color.White.copy(alpha = 0.85f), letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
                Text("$es, ${ctl.profile.name.ifBlank { "oyente" }}", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Hoy: ${formatListen(todayMs)} escuchados  ·  🔥 racha de $streak ${if (streak == 1) "día" else "días"}  ·  ${ctl.tracks.size} canciones",
                    fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f),
                )
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HeroButton("Reproducir todo", Icons.Rounded.Shuffle) { ctl.playTracks(ctl.tracks.map { it.id }, shuffle = true) }
                    HeroButton("Favoritas", Icons.Rounded.Favorite) { ctl.ui.go(Screen.SmartDetail(SmartList.FAVORITES)) }
                    HeroButton("Estadísticas", Icons.Rounded.Explore) { ctl.ui.root(Screen.Stats) }
                }
            }
        }
        PetCard(Modifier.weight(1f).fillMaxSize(), todayMs)
    }
}

@Composable
private fun HeroButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    HoverBox(Modifier.clip(RoundedCornerShape(50)), onClick = onClick) { hovered ->
        Row(
            Modifier.background(Color.White.copy(alpha = if (hovered) 0.32f else 0.2f)).padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
fun PetCard(modifier: Modifier, todayMs: Long) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val li = ctl.levelInfo
    val pet = Pets.byId(ctl.profile.petId)
    val (stage, acc) = Pets.stage(li.level)
    val hour = localDateTime(nowMs()).hour
    val mood = remember(ctl.isPlaying, ctl.current?.id, hour, todayMs / 600_000) { Pets.mood(ctl.isPlaying, hour, todayMs) }
    val inf = rememberInfiniteTransition()
    val bounce by inf.animateFloat(
        0f, if (ctl.isPlaying) -12f else -4f,
        infiniteRepeatable(tween(if (ctl.isPlaying) 420 else 1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    val title = Levels.title(li.level)
    GlassCard(modifier, corner = 28.dp, padding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(88.dp).clip(CircleShape).background(Brush.radialGradient(listOf(c.primary.copy(alpha = 0.35f), Color.Transparent))))
                Text(pet.emoji, fontSize = 54.sp, modifier = Modifier.offset(y = bounce.dp))
                Text(acc, fontSize = 22.sp, modifier = Modifier.align(Alignment.TopEnd).offset(y = bounce.dp))
                Text(mood.first, fontSize = 18.sp, modifier = Modifier.align(Alignment.BottomStart))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("${pet.name} ${pet.jp}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = c.text)
                Text("Etapa: $stage", fontSize = 12.sp, color = c.secondary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Box(Modifier.clip(RoundedCornerShape(12.dp, 12.dp, 12.dp, 2.dp)).background(c.text.copy(alpha = 0.06f)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(mood.second, fontSize = 12.sp, color = c.text)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("Lv ${li.level}", style = TextStyle(brush = c.accentBrushH, fontSize = 26.sp, fontWeight = FontWeight.Black))
            Spacer(Modifier.width(8.dp))
            Text("${title.emoji} ${title.jp} · ${title.es}", fontSize = 12.sp, color = c.text2, modifier = Modifier.padding(bottom = 4.dp))
            Spacer(Modifier.weight(1f))
            Text("${li.xpInLevel}/${li.xpForNext} XP", fontSize = 11.sp, color = c.text3, modifier = Modifier.padding(bottom = 4.dp))
        }
        Spacer(Modifier.height(6.dp))
        ProgressLine(li.progress, Modifier.fillMaxWidth(), 9.dp)
    }
}

@Composable
fun MissionsCard() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val missions = remember(ctl.events.size, ctl.profile.counters, ctl.liveListenedMs / 30_000) { ctl.missions() }
    GlassCard(Modifier.fillMaxWidth(), corner = 24.dp, padding = 22.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("デイリーミッション", fontSize = 11.sp, color = c.secondary, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                Text("Misiones diarias", fontSize = 20.sp, fontWeight = FontWeight.Black, color = c.text)
            }
            val done = missions.count { it.done }
            Text("$done/3 completadas", fontSize = 12.sp, color = if (done == 3) c.success else c.text2, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            missions.forEach { MissionItem(it, Modifier.weight(1f)) }
        }
    }
}

@Composable
fun MissionItem(mp: MissionProgress, modifier: Modifier) {
    val c = LocalAoi.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier.clip(shape)
            .background(if (mp.done) c.success.copy(alpha = 0.12f) else c.text.copy(alpha = 0.04f))
            .border(1.dp, if (mp.done) c.success.copy(alpha = 0.5f) else c.borderSoft, shape)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (mp.done) "✅" else mp.mission.emoji, fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Text(mp.mission.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.text, maxLines = 2, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        ProgressLine(mp.fraction, Modifier.fillMaxWidth(), 6.dp, if (mp.done) Brush.horizontalGradient(listOf(c.success, c.success)) else null)
        Spacer(Modifier.height(6.dp))
        Row {
            Text("${mp.current}/${mp.mission.target}", fontSize = 11.sp, color = c.text2, modifier = Modifier.weight(1f))
            Text("+${mp.mission.xp} XP", fontSize = 11.sp, color = c.gold, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyLibraryCard() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    Spacer(Modifier.height(26.dp))
    GlassCard(Modifier.fillMaxWidth(), corner = 28.dp, padding = 40.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📀✨", fontSize = 64.sp)
            Spacer(Modifier.height(10.dp))
            Text("Tu biblioteca está vacía", fontSize = 24.sp, fontWeight = FontWeight.Black, color = c.text)
            Text("Añade la carpeta donde guardas tu música o arrastra archivos a la ventana.", fontSize = 14.sp, color = c.text2)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GradientButton("Añadir carpeta de música", { ctl.addFolder() }, icon = Icons.Rounded.CreateNewFolder)
                GhostButton("Abrir archivos…", { ctl.addFilesDialog() }, icon = Icons.Rounded.PlayArrow)
            }
        }
    }
}

@Composable
private fun MixTile(emoji: String, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalAoi.current
    HoverBox(modifier, onClick = onClick) { hovered ->
        val scale by animateFloatAsState(if (hovered) 1.03f else 1f)
        Row(
            Modifier.fillMaxWidth().scale(scale).clip(RoundedCornerShape(20.dp))
                .background(if (hovered) c.primary.copy(alpha = 0.16f) else c.glass)
                .border(1.dp, if (hovered) c.primary.copy(alpha = 0.6f) else c.border, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(emoji, fontSize = 30.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Black, fontSize = 14.sp, color = c.text)
                Text(subtitle, fontSize = 11.sp, color = c.text2)
            }
        }
    }
}

@Composable
fun TrackCardRow(tracks: List<Track>) {
    val ctl = LocalController.current
    val ids = remember(tracks) { tracks.map { it.id } }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(tracks, key = { it.id }) { t ->
            MediaCard(t.artPath, t.albumKey, t.title, t.artistName, 160.dp, onPlay = { ctl.playTrack(t.id, ids) }) { ctl.playTrack(t.id, ids) }
        }
    }
}

@Composable
fun AlbumCard(list: List<Track>, size: Dp) {
    val ctl = LocalController.current
    val first = list.first()
    MediaCard(
        first.artPath, first.albumKey, first.albumName, first.albumArtistName + if (first.year > 0) " · ${first.year}" else "", size,
        onPlay = { ctl.playTracks(list.sortedWith(compareBy({ it.discNo }, { it.trackNo })).map { it.id }, 0, shuffle = false) },
    ) { ctl.ui.go(Screen.AlbumDetail(first.albumKey)) }
}

@Composable
fun MediaCard(
    artPath: String?,
    seed: String,
    title: String,
    subtitle: String,
    size: Dp,
    round: Boolean = false,
    onPlay: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val c = LocalAoi.current
    HoverBox(Modifier.width(size), onClick = onClick) { hovered ->
        val lift by animateFloatAsState(if (hovered) -6f else 0f)
        Column(Modifier.offset(y = lift.dp)) {
            Box(Modifier.size(size)) {
                val shape = if (round) CircleShape else RoundedCornerShape(20.dp)
                Artwork(
                    artPath, seed,
                    Modifier.fillMaxSize().aspectRatio(1f).shadow(if (hovered) 22.dp else 8.dp, shape, ambientColor = c.primary, spotColor = c.primary),
                    shape, sizePx = 360, iconSize = 42.dp,
                )
                if (hovered && onPlay != null) {
                    HoverBox(
                        Modifier.align(Alignment.BottomEnd).padding(10.dp).size(46.dp)
                            .shadow(12.dp, CircleShape, ambientColor = c.primary, spotColor = c.primary)
                            .clip(CircleShape).background(c.accentBrush),
                        onClick = onPlay,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, "Reproducir", tint = Color.White, modifier = Modifier.size(26.dp).align(Alignment.Center))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 12.sp, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
