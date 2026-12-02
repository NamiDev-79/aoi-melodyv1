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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Remove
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
import com.aoimelody.ui.components.AoiTextField
import com.aoimelody.ui.components.rememberAppIcon
import com.aoimelody.ui.components.IconBtn
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.ProgressLine
import com.aoimelody.ui.components.handCursor
import com.aoimelody.ui.theme.LocalAoi

@Composable
fun TitleBar(chrome: WindowChrome) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    Box(Modifier.fillMaxWidth().height(54.dp)) {
        chrome.dragArea(Modifier.fillMaxSize()) { Box(Modifier.fillMaxSize()) }
        Row(Modifier.fillMaxSize().padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(236.dp), contentAlignment = Alignment.CenterStart) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val icon = rememberAppIcon()
                    androidx.compose.foundation.Image(icon, null, Modifier.size(30.dp).shadow(10.dp, RoundedCornerShape(9.dp), ambientColor = c.primary, spotColor = c.primary))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "AoiMelody",
                            style = TextStyle(brush = c.accentBrushH, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp),
                        )
                        Text("青い旋律 · J-POP PLAYER", fontSize = 8.sp, letterSpacing = 2.sp, color = c.text3, fontWeight = FontWeight.Bold)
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
                placeholder = "Buscar canciones, artistas, álbumes…  (Ctrl+F)",
                modifier = Modifier.width(400.dp).focusRequester(ctl.ui.searchFocus),
                leading = { Icon(Icons.Rounded.Search, null, tint = c.text3, modifier = Modifier.size(18.dp)) },
            )
            Spacer(Modifier.weight(1f))
            val streak = remember(ctl.events.size) { StatsEngine.streaks(ctl.events).first }
            Row(
                Modifier.clip(RoundedCornerShape(50))
                    .background(Brush.linearGradient(listOf(Color(0xFFFF6B35), Color(0xFFF7B731))))
                    .clickable { ctl.ui.go(Screen.Stats) }.handCursor()
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🔥 $streak", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                Text(if (streak == 1) " día" else " días", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
            }
            Spacer(Modifier.width(8.dp))
            val li = ctl.levelInfo
            val title = Levels.title(li.level)
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(c.primary.copy(alpha = 0.14f))
                    .border(1.dp, c.border, RoundedCornerShape(50))
                    .clickable { ctl.ui.go(Screen.Achievements) }.handCursor()
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Lv ${li.level}", color = c.primary, fontWeight = FontWeight.Black, fontSize = 12.sp)
                Spacer(Modifier.width(6.dp))
                Text(title.jp, color = c.text2, fontSize = 11.sp)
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
        NavItem(Icons.Rounded.Home, "Inicio", "ホーム", screen == Screen.Home) { ctl.ui.root(Screen.Home) }
        SideLabel("Biblioteca", "ライブラリ")
        NavItem(Icons.Rounded.MusicNote, "Canciones", "曲", screen == Screen.Songs, badge = ctl.tracks.size.takeIf { it > 0 }?.toString()) { ctl.ui.root(Screen.Songs) }
        NavItem(Icons.Rounded.Album, "Álbumes", "アルバム", screen == Screen.Albums || screen is Screen.AlbumDetail) { ctl.ui.root(Screen.Albums) }
        NavItem(Icons.Rounded.Mic, "Artistas", "アーティスト", screen == Screen.Artists || screen is Screen.ArtistDetail) { ctl.ui.root(Screen.Artists) }
        NavItem(Icons.Rounded.Category, "Géneros", "ジャンル", screen == Screen.Genres || screen is Screen.GenreDetail) { ctl.ui.root(Screen.Genres) }
        NavItem(Icons.Rounded.Folder, "Carpetas", "フォルダ", screen == Screen.Folders || screen is Screen.FolderDetail) { ctl.ui.root(Screen.Folders) }
        SideLabel("Tú", "あなた")
        NavItem(Icons.Rounded.BarChart, "Estadísticas", "統計", screen == Screen.Stats) { ctl.ui.root(Screen.Stats) }
        NavItem(Icons.Rounded.EmojiEvents, "Logros", "実績", screen == Screen.Achievements) { ctl.ui.root(Screen.Achievements) }
        NavItem(Icons.Rounded.Settings, "Ajustes", "設定", screen == Screen.Settings) { ctl.ui.root(Screen.Settings) }
        Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp, start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("PLAYLISTS", fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Black, color = c.text3, modifier = Modifier.weight(1f).clickable { ctl.ui.root(Screen.Playlists) }.handCursor())
            IconBtn(Icons.Rounded.Add, { ctl.ui.dialog = DialogState.NewPlaylist() }, size = 26.dp, iconSize = 16.dp)
        }
        LazyColumn(Modifier.weight(1f)) {
            item {
                PlaylistNav("💖", "Favoritas", screen == Screen.SmartDetail(SmartList.FAVORITES)) { ctl.ui.go(Screen.SmartDetail(SmartList.FAVORITES)) }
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
    Row(Modifier.padding(start = 12.dp, top = 14.dp, bottom = 4.dp), verticalAlignment = Alignment.Bottom) {
        Text(text.uppercase(), fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Black, color = c.text3)
        Spacer(Modifier.width(6.dp))
        Text(jp, fontSize = 9.sp, color = c.text3.copy(alpha = 0.7f))
    }
}

@Composable
private fun NavItem(icon: ImageVector, label: String, jp: String, selected: Boolean, badge: String? = null, onClick: () -> Unit) {
    val c = LocalAoi.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 1.dp)
            .then(if (selected) Modifier.shadow(10.dp, shape, ambientColor = c.primary, spotColor = c.primary) else Modifier)
            .clip(shape)
            .then(
                when {
                    selected -> Modifier.background(Brush.horizontalGradient(listOf(c.primary.copy(alpha = 0.95f), c.secondary.copy(alpha = 0.8f))))
                    hovered -> Modifier.background(c.text.copy(alpha = 0.06f))
                    else -> Modifier
                },
            )
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .handCursor()
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (selected) Color.White else c.text2, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) Color.White else c.text, modifier = Modifier.weight(1f))
        if (badge != null) Text(badge, fontSize = 10.sp, color = if (selected) Color.White.copy(alpha = 0.85f) else c.text3)
        else if (hovered || selected) Text(jp, fontSize = 9.sp, color = if (selected) Color.White.copy(alpha = 0.8f) else c.text3)
    }
}

@Composable
private fun PlaylistNav(emoji: String, name: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalAoi.current
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(if (selected) c.primary.copy(alpha = 0.16f) else if (hovered) c.text.copy(alpha = 0.05f) else Color.Transparent)
            .hoverable(src).clickable(interactionSource = src, indication = null, onClick = onClick).handCursor()
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 14.sp)
        Spacer(Modifier.width(10.dp))
        Text(name, fontSize = 13.sp, color = if (selected) c.primary else c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ProfileCard() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    val li = ctl.levelInfo
    val pet = Pets.byId(ctl.profile.petId)
    val (_, acc) = Pets.stage(li.level)
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(16.dp))
            .background(c.glass).border(1.dp, c.border, RoundedCornerShape(16.dp))
            .clickable { ctl.ui.root(Screen.Achievements) }.handCursor()
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(c.accentBrush), contentAlignment = Alignment.Center) {
            Text(pet.emoji, fontSize = 22.sp)
            Text(acc, fontSize = 11.sp, modifier = Modifier.align(Alignment.TopEnd))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(ctl.profile.name.ifBlank { "Oyente" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("Lv ${li.level} · ${Levels.title(li.level).es}", fontSize = 10.sp, color = c.text2)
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
