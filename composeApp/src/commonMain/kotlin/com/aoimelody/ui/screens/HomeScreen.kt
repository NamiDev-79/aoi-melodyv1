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
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FiberNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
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
import com.aoimelody.ui.components.AoiIsotipo
import com.aoimelody.ui.components.Artwork
import com.aoimelody.ui.components.GhostButton
import com.aoimelody.ui.components.GlassCard
import com.aoimelody.ui.components.GradientButton
import com.aoimelody.ui.components.HoverBox
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.ProgressLine
import com.aoimelody.ui.components.SectionTitle
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.LocalAoiFonts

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
            Row(horizontalArrangement = Arrangement.spacedBy(AoiSpace.s4)) {
                MixTile(Icons.Rounded.Shuffle, "Mix aleatorio", "Toda tu biblioteca", Modifier.weight(1f)) { ctl.playTracks(ctl.tracks.map { it.id }, shuffle = true) }
                MixTile(Icons.Rounded.FiberNew, "Sin escuchar", "Canciones nuevas para ti", Modifier.weight(1f)) {
                    ctl.playTracks(ctl.smartTracks(SmartList.NEVER).map { it.id }, shuffle = true)
                }
                MixTile(Icons.Rounded.Favorite, "Favoritas", "Tus canciones con corazón", Modifier.weight(1f)) {
                    ctl.playTracks(ctl.smartTracks(SmartList.FAVORITES).map { it.id }, shuffle = true)
                }
                MixTile(Icons.Rounded.Star, "Mejor valoradas", "4 y 5 estrellas", Modifier.weight(1f)) {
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
    val fonts = LocalAoiFonts.current
    val hour = localDateTime(nowMs()).hour
    val (jp, es) = greeting(hour)
    val todayMs = ctl.todayListenedMs()
    val streak = remember(ctl.events.size) { StatsEngine.streaks(ctl.events).first }
    val shape = RoundedCornerShape(AoiRadius.lg)
    Row(Modifier.fillMaxWidth().height(220.dp), horizontalArrangement = Arrangement.spacedBy(AoiSpace.s4)) {
        Box(
            Modifier.weight(1.6f).fillMaxSize()
                .clip(shape)
                .background(c.gradientTint)
                .border(1.dp, c.line, shape),
        ) {
            Column(Modifier.fillMaxSize().padding(AoiSpace.s5)) {
                Text(jp, fontFamily = fonts.jp, fontSize = 15.sp, color = c.aoiInk, fontWeight = FontWeight.Medium)
                Text("$es, ${ctl.profile.name.ifBlank { "oyente" }}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Hoy: ${formatListen(todayMs)} escuchados · Racha de $streak ${if (streak == 1) "día" else "días"} · ${ctl.tracks.size} canciones",
                    style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = c.inkMuted, fontFeatureSettings = "tnum"),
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
    val c = LocalAoi.current
    val shape = RoundedCornerShape(AoiRadius.md)
    HoverBox(Modifier.clip(shape), onClick = onClick) { hovered ->
        Row(
            Modifier.background(if (hovered) c.surfaceRaised else c.glassFill)
                .border(1.dp, c.glassBorder, shape)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = c.aoiInk, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp))
            Text(text, color = c.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
fun PetCard(modifier: Modifier, todayMs: Long) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    val li = ctl.levelInfo
    val pet = Pets.byId(ctl.profile.petId)
    val (stage, acc) = Pets.stage(li.level)
    val hour = localDateTime(nowMs()).hour
    val mood = remember(ctl.isPlaying, ctl.current?.id, hour, todayMs / 600_000) { Pets.mood(ctl.isPlaying, hour, todayMs) }
    val inf = rememberInfiniteTransition()
    val bounce by inf.animateFloat(
        0f, if (ctl.isPlaying) -8f else -2f,
        infiniteRepeatable(tween(if (ctl.isPlaying) 480 else 1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    val title = Levels.title(li.level)
    GlassCard(modifier, corner = AoiRadius.lg, padding = AoiSpace.s5) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(80.dp).clip(CircleShape).background(c.surfaceSunken).border(1.dp, c.line, CircleShape))
                Text(pet.emoji, fontSize = 46.sp, modifier = Modifier.offset(y = bounce.dp))
                Text(acc, fontSize = 18.sp, modifier = Modifier.align(Alignment.TopEnd).offset(y = bounce.dp))
                Text(mood.first, fontSize = 16.sp, modifier = Modifier.align(Alignment.BottomStart))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pet.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink)
                    Text(pet.jp, fontFamily = fonts.jp, fontSize = 14.sp, color = c.inkMuted)
                }
                Text("Etapa: $stage", fontSize = 12.sp, color = c.aoiInk, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Box(Modifier.clip(RoundedCornerShape(AoiRadius.md)).background(c.surfaceSunken).padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(mood.second, fontSize = 12.sp, color = c.ink)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "Nivel ${li.level}",
                style = TextStyle(fontFamily = fonts.sans, color = c.aoiInk, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
            )
            Spacer(Modifier.width(8.dp))
            Text("${title.jp} · ${title.es}", fontFamily = fonts.jp, fontSize = 12.sp, color = c.inkMuted, modifier = Modifier.padding(bottom = 3.dp))
            Spacer(Modifier.weight(1f))
            Text(
                "${li.xpInLevel}/${li.xpForNext} XP",
                style = TextStyle(fontFamily = fonts.sans, fontSize = 11.sp, color = c.inkMuted, fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        ProgressLine(li.progress, Modifier.fillMaxWidth(), 6.dp)
    }
}

@Composable
fun MissionsCard() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    val missions = remember(ctl.events.size, ctl.profile.counters, ctl.liveListenedMs / 30_000) { ctl.missions() }
    GlassCard(Modifier.fillMaxWidth(), corner = AoiRadius.lg, padding = AoiSpace.s5) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("デイリーミッション", fontFamily = fonts.jp, fontSize = 12.sp, color = c.aoiInk, fontWeight = FontWeight.Medium)
                Text("Misiones diarias", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
            }
            val done = missions.count { it.done }
            Text(
                "$done/3 completadas",
                style = TextStyle(fontFamily = fonts.sans, fontSize = 12.sp, color = if (done == 3) c.aoiInk else c.inkMuted, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
            )
        }
        Spacer(Modifier.height(AoiSpace.s3))
        Row(horizontalArrangement = Arrangement.spacedBy(AoiSpace.s3)) {
            missions.forEach { MissionItem(it, Modifier.weight(1f)) }
        }
    }
}

@Composable
fun MissionItem(mp: MissionProgress, modifier: Modifier) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    val shape = RoundedCornerShape(AoiRadius.lg)
    Column(
        modifier.clip(shape)
            .background(c.surfaceSunken)
            .border(1.dp, if (mp.done) c.aoiInk else c.line, shape)
            .padding(AoiSpace.s3),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (mp.done) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                null,
                tint = if (mp.done) c.aoiInk else c.inkMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(mp.mission.text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 2, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        ProgressLine(mp.fraction, Modifier.fillMaxWidth(), 6.dp)
        Spacer(Modifier.height(6.dp))
        Row {
            Text(
                "${mp.current}/${mp.mission.target}",
                style = TextStyle(fontFamily = fonts.sans, fontSize = 11.sp, color = c.inkMuted, fontFeatureSettings = "tnum"),
                modifier = Modifier.weight(1f),
            )
            Text(
                "+${mp.mission.xp} XP",
                style = TextStyle(fontFamily = fonts.sans, fontSize = 11.sp, color = c.aoiInk, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
            )
        }
    }
}

@Composable
private fun EmptyLibraryCard() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    Spacer(Modifier.height(AoiSpace.s5))
    GlassCard(Modifier.fillMaxWidth(), corner = AoiRadius.lg, padding = AoiSpace.s6) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AoiIsotipo(Modifier.size(64.dp))
            Spacer(Modifier.height(AoiSpace.s3))
            Text("Tu biblioteca está vacía", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
            Text("Añade la carpeta donde guardas tu música o arrastra archivos a la ventana.", fontSize = 14.sp, color = c.inkMuted)
            Spacer(Modifier.height(AoiSpace.s4))
            Row(horizontalArrangement = Arrangement.spacedBy(AoiSpace.s3)) {
                GradientButton("Añadir carpeta de música", { ctl.addFolder() }, icon = Icons.Rounded.CreateNewFolder)
                GhostButton("Abrir archivos…", { ctl.addFilesDialog() }, icon = Icons.Rounded.PlayArrow)
            }
        }
    }
}

@Composable
private fun MixTile(icon: ImageVector, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalAoi.current
    val shape = RoundedCornerShape(AoiRadius.lg)
    HoverBox(modifier, onClick = onClick) { hovered ->
        Row(
            Modifier.fillMaxWidth().clip(shape)
                .background(if (hovered) c.surfaceSunken else c.surfaceRaised)
                .border(1.dp, if (hovered) c.lineStrong else c.line, shape)
                .padding(AoiSpace.s4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(AoiRadius.md)).background(c.surfaceSunken).border(1.dp, c.line, RoundedCornerShape(AoiRadius.md)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = c.aoiInk, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(AoiSpace.s3))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.ink)
                Text(subtitle, fontSize = 12.sp, color = c.inkMuted)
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
        Column {
            Box(Modifier.size(size)) {
                val shape = if (round) CircleShape else RoundedCornerShape(AoiRadius.lg)
                Artwork(
                    artPath, seed,
                    Modifier.fillMaxSize().aspectRatio(1f),
                    shape, sizePx = 360, iconSize = 42.dp,
                )
                if (hovered && onPlay != null) {
                    HoverBox(
                        Modifier.align(Alignment.BottomEnd).padding(10.dp).size(42.dp)
                            .clip(CircleShape).background(c.aoi),
                        onClick = onPlay,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, "Reproducir", tint = c.onAoi, modifier = Modifier.size(24.dp).align(Alignment.Center))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 12.sp, color = c.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
