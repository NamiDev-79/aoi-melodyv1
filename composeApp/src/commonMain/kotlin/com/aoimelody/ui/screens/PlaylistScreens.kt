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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.DialogState
import com.aoimelody.core.Screen
import com.aoimelody.core.SmartList
import com.aoimelody.core.formatListen
import com.aoimelody.core.stableHue
import com.aoimelody.model.Track
import com.aoimelody.ui.components.Artwork
import com.aoimelody.ui.components.EmptyState
import com.aoimelody.ui.components.GhostButton
import com.aoimelody.ui.components.HoverBox
import com.aoimelody.ui.components.IconBtn
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.PageHeader
import com.aoimelody.ui.components.SectionTitle
import com.aoimelody.ui.components.TrackList
import com.aoimelody.ui.theme.LocalAoi

@Composable
fun PlaylistsScreen() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    LazyVerticalGrid(
        GridCells.Adaptive(190.dp), Modifier.fillMaxSize(),
        contentPadding = PaddingValues(32.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            PageHeader("Playlists", "プレイリスト · PLAYLISTS", "${ctl.playlists.size} playlists propias · 6 inteligentes") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GhostButton("Importar M3U", { ctl.importPlaylist() }, icon = Icons.Rounded.FileDownload)
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { SectionTitle("Inteligentes", "スマート") }
        items(SmartList.entries.toList(), key = { it.name }) { s ->
            val n = ctl.smartTracks(s).size
            PlaylistTile(s.emoji, s.title, "${s.jp} · $n canciones", seed = s.name) { ctl.ui.go(Screen.SmartDetail(s)) }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(6.dp)); SectionTitle("Tus playlists", "マイリスト") }
        item {
            HoverBox(Modifier.fillMaxWidth().aspectRatio(1f), onClick = { ctl.ui.dialog = DialogState.NewPlaylist() }) { hovered ->
                Column(
                    Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))
                        .background(if (hovered) c.primary.copy(alpha = 0.12f) else c.glass)
                        .border(2.dp, if (hovered) c.primary else c.border, RoundedCornerShape(22.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Rounded.Add, null, tint = c.primary, modifier = Modifier.padding(bottom = 6.dp))
                    Text("Nueva playlist", fontWeight = FontWeight.Bold, color = c.text)
                    Text("Ctrl+Shift+N", fontSize = 11.sp, color = c.text3)
                }
            }
        }
        items(ctl.playlists, key = { it.id }) { p ->
            val tracks = p.trackIds.mapNotNull { ctl.trackById[it] }
            PlaylistTile(p.emoji, p.name, "${tracks.size} canciones · ${formatListen(tracks.sumOf { it.durationMs })}", seed = p.id, mosaic = tracks) {
                ctl.ui.go(Screen.PlaylistDetail(p.id))
            }
        }
    }
}

@Composable
private fun PlaylistTile(emoji: String, title: String, subtitle: String, seed: String, mosaic: List<Track> = emptyList(), onClick: () -> Unit) {
    val c = LocalAoi.current
    HoverBox(Modifier.fillMaxWidth(), onClick = onClick) { hovered ->
        val scale by animateFloatAsState(if (hovered) 1.03f else 1f)
        Column(Modifier.scale(scale)) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f)
                    .shadow(if (hovered) 20.dp else 8.dp, RoundedCornerShape(22.dp), ambientColor = c.primary, spotColor = c.primary)
                    .clip(RoundedCornerShape(22.dp)),
            ) {
                val arts = mosaic.mapNotNull { it.artPath }.distinct().take(4)
                if (arts.size >= 4) {
                    Column {
                        Row(Modifier.weight(1f)) {
                            Artwork(arts[0], arts[0], Modifier.weight(1f).fillMaxSize(), RoundedCornerShape(0.dp), sizePx = 200)
                            Artwork(arts[1], arts[1], Modifier.weight(1f).fillMaxSize(), RoundedCornerShape(0.dp), sizePx = 200)
                        }
                        Row(Modifier.weight(1f)) {
                            Artwork(arts[2], arts[2], Modifier.weight(1f).fillMaxSize(), RoundedCornerShape(0.dp), sizePx = 200)
                            Artwork(arts[3], arts[3], Modifier.weight(1f).fillMaxSize(), RoundedCornerShape(0.dp), sizePx = 200)
                        }
                    }
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)))))
                    Text(emoji, fontSize = 34.sp, modifier = Modifier.align(Alignment.BottomStart).padding(12.dp))
                } else {
                    val h = stableHue(seed)
                    Box(
                        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color.hsv(h, 0.55f, 0.95f), c.secondary, c.primary))),
                        contentAlignment = Alignment.Center,
                    ) { Text(emoji, fontSize = 64.sp) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 12.sp, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun PlaylistDetailScreen(id: String) {
    val ctl = LocalController.current
    val p = ctl.playlists.firstOrNull { it.id == id }
    if (p == null) { EmptyState("🫥", "Playlist no encontrada", ""); return }
    val tracks = p.trackIds.mapNotNull { ctl.trackById[it] }
    TrackList(tracks, Modifier.fillMaxSize(), playlistId = p.id, sortable = false) { ids ->
        item {
            DetailHeader(
                tracks.firstOrNull { it.artPath != null }?.takeIf { false }?.artPath, p.id, "Playlist", p.name,
                "${tracks.size} canciones · ${formatListen(tracks.sumOf { it.durationMs })}", ids, emoji = p.emoji,
            ) {
                IconBtn(Icons.Rounded.Edit, { ctl.ui.dialog = DialogState.RenamePlaylist(p.id) }, description = "Editar")
                IconBtn(Icons.Rounded.FileUpload, { ctl.exportPlaylist(p.name, p.trackIds) }, description = "Exportar M3U")
                IconBtn(Icons.Rounded.Delete, { ctl.ui.dialog = DialogState.ConfirmDeletePlaylist(p.id) }, description = "Eliminar")
            }
        }
        if (tracks.isEmpty()) item {
            EmptyState("🎶", "Playlist vacía", "Añade canciones con clic derecho → «Añadir a playlist…»")
        }
    }
}

@Composable
fun SmartDetailScreen(list: SmartList) {
    val ctl = LocalController.current
    val tracks = ctl.smartTracks(list)
    TrackList(tracks, Modifier.fillMaxSize()) { ids ->
        item {
            DetailHeader(null, list.name, "Playlist inteligente · ${list.jp}", list.title, "${tracks.size} canciones · ${formatListen(tracks.sumOf { it.durationMs })}", ids, emoji = list.emoji) {
                IconBtn(Icons.Rounded.FileUpload, { ctl.exportPlaylist(list.title, ids) }, description = "Exportar M3U")
            }
        }
        if (tracks.isEmpty()) item { EmptyState(list.emoji, "Nada por aquí todavía", "Escucha, valora y marca favoritas para llenar esta lista") }
    }
}
