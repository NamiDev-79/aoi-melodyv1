package com.aoimelody.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.DialogState
import com.aoimelody.core.Levels
import com.aoimelody.core.Pets
import com.aoimelody.core.Screen
import com.aoimelody.core.SmartList
import com.aoimelody.core.StatsEngine
import com.aoimelody.core.WindowChrome
import com.aoimelody.ui.components.AoiIsotipo
import com.aoimelody.ui.components.AoiTextField
import com.aoimelody.ui.components.AoiWordmark
import com.aoimelody.ui.components.GhostButton
import com.aoimelody.ui.components.IconBtn
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.ProgressLine
import com.aoimelody.ui.components.handCursor
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.LocalAoiFonts

@Composable
fun TitleBar(chrome: WindowChrome) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    Box(Modifier.fillMaxWidth().height(54.dp)) {
        chrome.dragArea(Modifier.fillMaxSize()) { Box(Modifier.fillMaxSize()) }
        Row(Modifier.fillMaxSize().padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(236.dp), contentAlignment = Alignment.CenterStart) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AoiIsotipo(Modifier.size(30.dp), compact = true)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        AoiWordmark(fontSize = 20.sp)
                        Text("青い旋律", fontFamily = fonts.jp, fontSize = 10.sp, color = c.inkMuted)
                    }
                }
            }
            IconBtn(Icons.AutoMirrored.Rounded.ArrowBack, { ctl.ui.back() }, enabled = ctl.ui.backStack.size > 1 || ctl.ui.nowPlayingOpen, size = 34.dp, iconSize = 18.dp)
            Spacer(Modifier.width(10.dp))
            AoiTextField(
                value = ctl.search,
                onChange = {
                    ctl.search = it
                    if (it.isNotBlank() && ctl.ui.screen != Screen.Search) ctl.ui.go(Screen.Search)
                },
                placeholder = "Buscar canciones, artistas, álbumes (Ctrl+F)",
                modifier = Modifier.width(400.dp).focusRequester(ctl.ui.searchFocus),
                leading = { Icon(Icons.Rounded.Search, null, tint = c.inkMuted, modifier = Modifier.size(18.dp)) },
            )
            Spacer(Modifier.width(8.dp))
            GhostButton(
                text = if (ctl.scanning) "Escaneando…" else "Re-escanear",
                onClick = { ctl.rescan() },
                icon = Icons.Rounded.Refresh,
                small = true,
            )
            Spacer(Modifier.weight(1f))
            val streak = remember(ctl.events.size) { StatsEngine.streaks(ctl.events).first }
            Row(
                Modifier.clip(CircleShape)
                    .background(c.surfaceRaised)
                    .border(1.dp, c.line, CircleShape)
                    .clickable { ctl.ui.go(Screen.Stats) }.handCursor()
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, null, tint = c.aoiInk, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    "$streak ${if (streak == 1) "día" else "días"}",
                    style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = c.ink, fontFeatureSettings = "tnum"),
                )
            }
            Spacer(Modifier.width(8.dp))
            val li = ctl.levelInfo
            val title = Levels.title(li.level)
            Row(
                Modifier.clip(CircleShape)
                    .background(c.surfaceRaised)
                    .border(1.dp, c.line, CircleShape)
                    .clickable { ctl.ui.go(Screen.Achievements) }.handCursor()
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Nivel ${li.level}",
                    style = TextStyle(fontFamily = fonts.sans, color = c.aoiInk, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFeatureSettings = "tnum"),
                )
                Spacer(Modifier.width(6.dp))
                Text(title.jp, fontFamily = fonts.jp, color = c.inkMuted, fontSize = 11.sp)
            }
            Spacer(Modifier.width(14.dp))
            WindowButton(Icons.Rounded.Remove, onClick = chrome.minimize)
            WindowButton(if (chrome.isMaximized()) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare, onClick = chrome.toggleMaximize)
            WindowButton(Icons.Rounded.Close, onClick = chrome.close, danger = true)
        }
    }
}

@Composable
private fun WindowButton(icon: ImageVector, onClick: () -> Unit, danger: Boolean = false) {
    val c = LocalAoi.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Box(
        Modifier.width(48.dp).fillMaxHeight()
            .background(if (hovered) (if (danger) Color(0xFFE81123) else c.text.copy(alpha = 0.08f)) else Color.Transparent)
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (hovered && danger) Color.White else c.text2, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun Sidebar(modifier: Modifier) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val screen = ctl.ui.screen
    Column(modifier.padding(start = 12.dp, end = 8.dp, top = 4.dp, bottom = 10.dp)) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            item {
                NavItem(Icons.Rounded.Home, "Inicio", "ホーム", screen == Screen.Home) { ctl.ui.root(Screen.Home) }
                SideLabel("Biblioteca", "ライブラリ")
                NavItem(Icons.Rounded.MusicNote, "Canciones", "曲", screen == Screen.Songs, badge = ctl.tracks.size.takeIf { it > 0 }?.toString()) { ctl.ui.root(Screen.Songs) }
                NavItem(Icons.Rounded.Album, "Álbumes", "アルバム", screen == Screen.Albums || screen is Screen.AlbumDetail) { ctl.ui.root(Screen.Albums) }
                NavItem(Icons.Rounded.Mic, "Artistas", "アーティスト", screen == Screen.Artists || screen is Screen.ArtistDetail) { ctl.ui.root(Screen.Artists) }
                NavItem(Icons.Rounded.Category, "Géneros", "ジャンル", screen == Screen.Genres || screen is Screen.GenreDetail) { ctl.ui.root(Screen.Genres) }
                NavItem(Icons.Rounded.Folder, "Carpetas", "フォルダ", screen == Screen.Folders || screen is Screen.FolderDetail) { ctl.ui.root(Screen.Folders) }
                val activeDownloads = ctl.downloads.count { it.active }
                NavItem(Icons.Rounded.Download, "Descargas", "ダウンロード", screen == Screen.Downloads, badge = activeDownloads.takeIf { it > 0 }?.toString()) { ctl.ui.root(Screen.Downloads) }
                SideLabel("Tú", "あなた")
                NavItem(Icons.Rounded.BarChart, "Estadísticas", "統計", screen == Screen.Stats) { ctl.ui.root(Screen.Stats) }
                NavItem(Icons.Rounded.EmojiEvents, "Logros", "実績", screen == Screen.Achievements) { ctl.ui.root(Screen.Achievements) }
                NavItem(Icons.Rounded.Settings, "Ajustes", "設定", screen == Screen.Settings) { ctl.ui.root(Screen.Settings) }
                Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp, start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Playlists", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.inkMuted, modifier = Modifier.weight(1f).clickable { ctl.ui.root(Screen.Playlists) }.handCursor())
                    IconBtn(Icons.Rounded.Add, { ctl.ui.dialog = DialogState.NewPlaylist() }, size = 26.dp, iconSize = 16.dp)
                }
            }
            item {
                PlaylistNav(null, "Favoritas", screen == Screen.SmartDetail(SmartList.FAVORITES), icon = Icons.Rounded.Favorite) { ctl.ui.go(Screen.SmartDetail(SmartList.FAVORITES)) }
            }
            items(ctl.playlists, key = { it.id }) { p ->
                PlaylistNav(p.emoji, p.name, screen == Screen.PlaylistDetail(p.id)) { ctl.ui.go(Screen.PlaylistDetail(p.id)) }
            }
        }
        if (ctl.scanning) {
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 6.dp)) {
                Text("Escaneando… ${ctl.scanDone}/${ctl.scanTotal}", fontSize = 11.sp, color = c.text2)
                Spacer(Modifier.height(4.dp))
                ProgressLine(if (ctl.scanTotal == 0) 0f else ctl.scanDone.toFloat() / ctl.scanTotal, Modifier.fillMaxWidth(), 5.dp)
                Text(ctl.scanCurrent, fontSize = 10.sp, color = c.text3, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        ProfileCard()
    }
}

@Composable
private fun SideLabel(text: String, jp: String) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    Row(Modifier.padding(start = 12.dp, top = 14.dp, bottom = 4.dp), verticalAlignment = Alignment.Bottom) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.inkMuted)
        Spacer(Modifier.width(6.dp))
        Text(jp, fontFamily = fonts.jp, fontSize = 10.sp, color = c.inkMuted.copy(alpha = 0.72f))
    }
}

@Composable
private fun NavItem(icon: ImageVector, label: String, jp: String, selected: Boolean, badge: String? = null, onClick: () -> Unit) {
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val shape = RoundedCornerShape(AoiRadius.md)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 1.dp)
            .clip(shape)
            .then(
                when {
                    selected -> Modifier.background(c.aoi)
                    hovered -> Modifier.background(c.surfaceSunken)
                    else -> Modifier
                },
            )
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .handCursor()
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (selected) c.onAoi else c.inkMuted, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) c.onAoi else c.ink, modifier = Modifier.weight(1f))
        if (badge != null) Text(
            badge,
            style = TextStyle(fontFamily = fonts.sans, fontSize = 11.sp, color = if (selected) c.onAoi.copy(alpha = 0.85f) else c.inkMuted, fontFeatureSettings = "tnum"),
        )
        else if (hovered || selected) Text(jp, fontFamily = fonts.jp, fontSize = 10.sp, color = if (selected) c.onAoi.copy(alpha = 0.85f) else c.inkMuted)
    }
}

@Composable
private fun PlaylistNav(emoji: String?, name: String, selected: Boolean, icon: ImageVector? = null, onClick: () -> Unit) {
    val c = LocalAoi.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(AoiRadius.md))
            .background(if (selected) c.surfaceRaised else if (hovered) c.surfaceSunken else Color.Transparent)
            .then(if (selected) Modifier.border(1.dp, c.line, RoundedCornerShape(AoiRadius.md)) else Modifier)
            .hoverable(src).clickable(interactionSource = src, indication = null, onClick = onClick).handCursor()
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (selected) c.aoiInk else c.inkMuted, modifier = Modifier.size(16.dp))
        } else {
            Text(emoji ?: "", fontSize = 14.sp)
        }
        Spacer(Modifier.width(10.dp))
        Text(name, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) c.aoiInk else c.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ProfileCard() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val fonts = LocalAoiFonts.current
    val li = ctl.levelInfo
    val pet = Pets.byId(ctl.profile.petId)
    val (_, acc) = Pets.stage(li.level)
    val shape = RoundedCornerShape(AoiRadius.lg)
    Row(
        Modifier.fillMaxWidth().padding(top = AoiSpace.s2).clip(shape)
            .background(c.surfaceRaised).border(1.dp, c.line, shape)
            .clickable { ctl.ui.root(Screen.Achievements) }.handCursor()
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(c.surfaceSunken).border(1.dp, c.line, CircleShape), contentAlignment = Alignment.Center) {
            Text(pet.emoji, fontSize = 20.sp)
            Text(acc, fontSize = 10.sp, modifier = Modifier.align(Alignment.TopEnd))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(ctl.profile.name.ifBlank { "Oyente" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("Nivel ${li.level} · ${Levels.title(li.level).es}", fontFamily = fonts.sans, fontSize = 11.sp, color = c.inkMuted)
            Spacer(Modifier.height(4.dp))
            ProgressLine(li.progress, Modifier.fillMaxWidth(), 4.dp)
        }
    }
}

@Suppress("unused")
@Composable
private fun unusedPainter() = rememberVectorPainter(Icons.Rounded.MusicNote)

@Suppress("unused")
private val spacing = Arrangement.spacedBy(4.dp)
