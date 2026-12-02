package com.aoimelody.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.DialogState
import com.aoimelody.core.Screen
import com.aoimelody.core.formatListen
import com.aoimelody.core.stableHue
import com.aoimelody.model.Track
import com.aoimelody.ui.components.Artwork
import com.aoimelody.ui.components.Chip
import com.aoimelody.ui.components.EmptyState
import com.aoimelody.ui.components.GhostButton
import com.aoimelody.ui.components.GradientButton
import com.aoimelody.ui.components.HoverBox
import com.aoimelody.ui.components.IconBtn
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.PageHeader
import com.aoimelody.ui.components.SectionTitle
import com.aoimelody.ui.components.TrackList
import com.aoimelody.ui.theme.LocalAoi

private fun List<Track>.totalDuration() = sumOf { it.durationMs }

@Composable
fun SongsScreen() {
    val ctl = LocalController.current
    if (ctl.tracks.isEmpty()) { LibraryEmpty(); return }
    TrackList(ctl.tracks, Modifier.fillMaxSize()) { ids ->
        item {
            PageHeader("Canciones", "曲 · SONGS", "${ctl.tracks.size} canciones · ${formatListen(ctl.tracks.totalDuration())}") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostButton("Reproducir", { ctl.playTracks(ids, 0, shuffle = false) }, icon = Icons.Rounded.PlayArrow)
                    GradientButton("Aleatorio", { ctl.playTracks(ids, shuffle = true) }, icon = Icons.Rounded.Shuffle)
                }
            }
        }
    }
}

@Composable
fun LibraryEmpty() {
    val ctl = LocalController.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EmptyState("📀", "Aún no hay música", "Añade una carpeta o arrastra archivos a la ventana") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GradientButton("Añadir carpeta", { ctl.addFolder() }, icon = Icons.Rounded.CreateNewFolder)
                GhostButton("Abrir archivos…", { ctl.addFilesDialog() })
            }
        }
    }
}

/** Cabecera grande para álbum / artista / playlist / género. */
@Composable
fun DetailHeader(
    artPath: String?,
    seed: String,
    kind: String,
    title: String,
    subtitle: String,
    ids: List<String>,
    roundArt: Boolean = false,
    emoji: String? = null,
    extra: @Composable (() -> Unit)? = null,
) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    Row(Modifier.fillMaxWidth().padding(bottom = 24.dp), verticalAlignment = Alignment.Bottom) {
        val shape = if (roundArt) RoundedCornerShape(50) else RoundedCornerShape(26.dp)
        if (emoji != null && artPath == null) {
            Box(
                Modifier.size(200.dp).shadow(30.dp, shape, ambientColor = c.primary, spotColor = c.secondary).clip(shape)
                    .background(Brush.linearGradient(listOf(c.primary, c.secondary))),
                contentAlignment = Alignment.Center,
            ) { Text(emoji, fontSize = 88.sp) }
        } else {
            Artwork(artPath, seed, Modifier.size(200.dp).shadow(30.dp, shape, ambientColor = c.primary, spotColor = c.secondary), shape, sizePx = 512, iconSize = 64.dp)
        }
        Spacer(Modifier.width(28.dp))
        Column(Modifier.weight(1f)) {
            Text(kind.uppercase(), fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Black, color = c.secondary)
            Text(
                title, maxLines = 2, overflow = TextOverflow.Ellipsis,
                style = TextStyle(brush = Brush.linearGradient(listOf(c.text, c.primary)), fontSize = 40.sp, fontWeight = FontWeight.Black),
            )
            Text(subtitle, fontSize = 14.sp, color = c.text2)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                GradientButton("Reproducir", { ctl.playTracks(ids, 0, shuffle = false) }, icon = Icons.Rounded.PlayArrow)
                GhostButton("Aleatorio", { ctl.playTracks(ids, shuffle = true) }, icon = Icons.Rounded.Shuffle)
                IconBtn(Icons.AutoMirrored.Rounded.QueueMusic, { ctl.addToQueue(ids) }, description = "Añadir a la cola")
                IconBtn(Icons.AutoMirrored.Rounded.PlaylistAdd, { ctl.ui.dialog = DialogState.AddToPlaylist(ids) }, description = "Añadir a playlist")
                extra?.invoke()
            }
        }
    }
}

// ───────────── Álbumes ─────────────

@Composable
fun AlbumsScreen() {
    val ctl = LocalController.current
    if (ctl.tracks.isEmpty()) { LibraryEmpty(); return }
    var sort by remember { mutableStateOf(0) }
    val albums = remember(ctl.tracks, sort) {
        val groups = ctl.tracks.groupBy { it.albumKey }.values.toList()
        when (sort) {
            1 -> groups.sortedBy { it.first().albumArtistName.lowercase() }
            2 -> groups.sortedByDescending { it.first().year }
            3 -> groups.sortedByDescending { l -> l.maxOf { it.addedAt } }
            else -> groups.sortedBy { it.first().albumName.lowercase() }
        }
    }
    LazyVerticalGrid(
        GridCells.Adaptive(184.dp), Modifier.fillMaxSize(),
        contentPadding = PaddingValues(32.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            PageHeader("Álbumes", "アルバム · ALBUMS", "${albums.size} álbumes") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("A-Z", "Artista", "Año", "Recientes").forEachIndexed { i, l -> Chip(l, sort == i, { sort = i }) }
                }
            }
        }
        items(albums, key = { it.first().albumKey }) { list -> AlbumCard(list, 184.dp) }
    }
}

@Composable
fun AlbumDetailScreen(key: String) {
    val ctl = LocalController.current
    val list = remember(ctl.tracks, key) { ctl.tracks.filter { it.albumKey == key }.sortedWith(compareBy({ it.discNo }, { it.trackNo }, { it.title })) }
    if (list.isEmpty()) { EmptyState("💿", "Álbum no encontrado", ""); return }
    val f = list.first()
    TrackList(list, Modifier.fillMaxSize(), showAlbum = false, numbered = true) { ids ->
        item {
            DetailHeader(
                f.artPath, f.albumKey, "Álbum", f.albumName,
                listOfNotNull(f.albumArtistName, f.year.takeIf { it > 0 }?.toString(), "${list.size} canciones", formatListen(list.totalDuration()), f.genre.ifBlank { null }).joinToString("  ·  "),
                ids,
            )
        }
    }
}

// ───────────── Artistas ─────────────

@Composable
fun ArtistsScreen() {
    val ctl = LocalController.current
    if (ctl.tracks.isEmpty()) { LibraryEmpty(); return }
    val artists = remember(ctl.tracks) { ctl.tracks.groupBy { it.artistName }.toList().sortedBy { it.first.lowercase() } }
    LazyVerticalGrid(
        GridCells.Adaptive(170.dp), Modifier.fillMaxSize(),
        contentPadding = PaddingValues(32.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { PageHeader("Artistas", "アーティスト · ARTISTS", "${artists.size} artistas") }
        items(artists, key = { it.first }) { (name, list) ->
            val art = list.firstOrNull { it.artPath != null }
            MediaCard(
                art?.artPath, name, name, "${list.size} canciones · ${list.map { it.albumKey }.distinct().size} álbumes", 170.dp, round = true,
                onPlay = { ctl.playTracks(list.map { it.id }, shuffle = true) },
            ) { ctl.ui.go(Screen.ArtistDetail(name)) }
        }
    }
}

@Composable
fun ArtistDetailScreen(name: String) {
    val ctl = LocalController.current
    val list = remember(ctl.tracks, name) { ctl.tracks.filter { it.artistName == name || it.albumArtistName == name } }
    if (list.isEmpty()) { EmptyState("🎤", "Artista no encontrado", ""); return }
    val albums = remember(list) { list.groupBy { it.albumKey }.values.sortedByDescending { it.first().year } }
    val top = remember(list, ctl.user.size) { list.sortedByDescending { ctl.user[it.id]?.playCount ?: 0 } }
    val listened = remember(list, ctl.events.size) { val ids = list.map { it.id }.toSet(); ctl.events.filter { it.trackId in ids }.sumOf { it.listenedMs } }
    TrackList(top, Modifier.fillMaxSize()) { ids ->
        item {
            DetailHeader(
                list.firstOrNull { it.artPath != null }?.artPath, name, "Artista", name,
                "${list.size} canciones  ·  ${albums.size} álbumes  ·  escuchado ${formatListen(listened)}",
                ids, roundArt = true,
            )
        }
        albumsRow(albums)
    }
}

private fun LazyListScope.albumsRow(albums: List<List<Track>>) {
    if (albums.isEmpty()) return
    item {
        SectionTitle("Álbumes", "アルバム")
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(albums, key = { it.first().albumKey }) { AlbumCard(it, 150.dp) }
        }
        Spacer(Modifier.height(26.dp))
        SectionTitle("Canciones", "曲")
        Spacer(Modifier.height(8.dp))
    }
}

// ───────────── Géneros ─────────────

@Composable
fun GenresScreen() {
    val ctl = LocalController.current
    if (ctl.tracks.isEmpty()) { LibraryEmpty(); return }
    val genres = remember(ctl.tracks) { ctl.tracks.groupBy { it.genreName }.toList().sortedByDescending { it.second.size } }
    LazyVerticalGrid(
        GridCells.Adaptive(220.dp), Modifier.fillMaxSize(),
        contentPadding = PaddingValues(32.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { PageHeader("Géneros", "ジャンル · GENRES", "${genres.size} géneros") }
        items(genres, key = { it.first }) { (g, list) ->
            HoverBox(Modifier.fillMaxWidth().height(120.dp), onClick = { ctl.ui.go(Screen.GenreDetail(g)) }) { hovered ->
                val scale by animateFloatAsState(if (hovered) 1.04f else 1f)
                val h = stableHue(g)
                Box(
                    Modifier.fillMaxSize().scale(scale)
                        .shadow(if (hovered) 18.dp else 6.dp, RoundedCornerShape(22.dp), ambientColor = Color.hsv(h, 0.7f, 1f), spotColor = Color.hsv(h, 0.7f, 1f))
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(Color.hsv(h, 0.65f, 0.95f), Color.hsv((h + 40f) % 360f, 0.7f, 0.6f))))
                        .padding(18.dp),
                ) {
                    Text(g, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${list.size} canciones", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f), modifier = Modifier.align(Alignment.BottomStart))
                    Text("♫", fontSize = 54.sp, color = Color.White.copy(alpha = 0.18f), modifier = Modifier.align(Alignment.BottomEnd))
                }
            }
        }
    }
}

@Composable
fun GenreDetailScreen(name: String) {
    val ctl = LocalController.current
    val list = remember(ctl.tracks, name) { ctl.tracks.filter { it.genreName == name } }
    TrackList(list, Modifier.fillMaxSize()) { ids ->
        item { DetailHeader(null, name, "Género", name, "${list.size} canciones · ${formatListen(list.totalDuration())}", ids, emoji = "🎼") }
    }
}

// ───────────── Carpetas ─────────────

@Composable
fun FoldersScreen() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val folders = remember(ctl.tracks) { ctl.tracks.groupBy { it.folder }.toList().sortedBy { it.first.lowercase() } }
    androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(32.dp)) {
        item {
            PageHeader("Carpetas", "フォルダ · FOLDERS", "${ctl.settings.folders.size} carpetas raíz · ${folders.size} subcarpetas con música") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostButton("Re-escanear", { ctl.rescan() }, icon = Icons.Rounded.Refresh)
                    GradientButton("Añadir carpeta", { ctl.addFolder() }, icon = Icons.Rounded.CreateNewFolder)
                }
            }
        }
        if (folders.isEmpty()) item { LibraryEmpty() }
        items(folders, key = { it.first }) { (path, list) ->
            HoverBox(Modifier.fillMaxWidth().padding(vertical = 3.dp), onClick = { ctl.ui.go(Screen.FolderDetail(path)) }) { hovered ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(if (hovered) c.text.copy(alpha = 0.06f) else c.glass)
                        .border(1.dp, c.borderSoft, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Folder, null, tint = c.primary, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(path.substringAfterLast('\\').substringAfterLast('/'), fontWeight = FontWeight.Bold, color = c.text, fontSize = 14.sp)
                        Text(path, fontSize = 11.sp, color = c.text3, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("${list.size} canciones", fontSize = 12.sp, color = c.text2)
                    Spacer(Modifier.width(8.dp))
                    IconBtn(Icons.Rounded.FolderOpen, { list.firstOrNull()?.let { ctl.platform.revealInExplorer(it.path) } }, size = 30.dp, iconSize = 17.dp)
                }
            }
        }
    }
}

@Composable
fun FolderDetailScreen(path: String) {
    val ctl = LocalController.current
    val list = remember(ctl.tracks, path) { ctl.tracks.filter { it.folder == path }.sortedWith(compareBy({ it.discNo }, { it.trackNo }, { it.title })) }
    TrackList(list, Modifier.fillMaxSize()) { ids ->
        item {
            DetailHeader(list.firstOrNull { it.artPath != null }?.artPath, path, "Carpeta", path.substringAfterLast('\\').substringAfterLast('/'), path, ids, emoji = "📁")
        }
    }
}

// ───────────── Búsqueda ─────────────

@Composable
fun SearchScreen() {
    val ctl = LocalController.current
    val q = ctl.search.trim().lowercase()
    if (q.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyState("🔎", "Busca en tu biblioteca", "Escribe en la barra superior: títulos, artistas, álbumes o géneros")
        }
        return
    }
    val terms = q.split(' ').filter { it.isNotBlank() }
    val songs = remember(ctl.tracks, q) {
        ctl.tracks.filter { t ->
            val hay = (t.title + " " + t.artistName + " " + t.albumName + " " + t.genre).lowercase()
            terms.all { it in hay }
        }
    }
    val artists = remember(songs) { songs.groupBy { it.artistName }.filterKeys { k -> terms.all { it in k.lowercase() } }.toList().take(12) }
    val albums = remember(songs) { songs.groupBy { it.albumKey }.values.filter { l -> terms.all { it in l.first().albumName.lowercase() || it in l.first().albumArtistName.lowercase() } }.take(12) }
    if (songs.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { EmptyState("🥲", "Sin resultados", "No encontramos nada para «${ctl.search}»") }
        return
    }
    TrackList(songs, Modifier.fillMaxSize()) { _ ->
        item { PageHeader("Resultados", "検索 · SEARCH", "${songs.size} canciones para «${ctl.search}»") }
        if (artists.isNotEmpty()) item {
            SectionTitle("Artistas", "アーティスト")
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(artists, key = { it.first }) { (name, list) ->
                    MediaCard(list.firstOrNull { it.artPath != null }?.artPath, name, name, "${list.size} canciones", 130.dp, round = true) { ctl.ui.go(Screen.ArtistDetail(name)) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        if (albums.isNotEmpty()) item {
            SectionTitle("Álbumes", "アルバム")
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(albums, key = { it.first().albumKey }) { AlbumCard(it, 140.dp) }
            }
            Spacer(Modifier.height(24.dp))
        }
        item { SectionTitle("Canciones", "曲") }
    }
}
