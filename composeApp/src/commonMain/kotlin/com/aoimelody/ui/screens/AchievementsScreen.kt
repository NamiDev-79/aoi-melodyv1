package com.aoimelody.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.Achievement
import com.aoimelody.core.Achievements
import com.aoimelody.core.Levels
import com.aoimelody.core.Tier
import com.aoimelody.core.formatListen
import com.aoimelody.ui.components.Chip
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.PageHeader
import com.aoimelody.ui.components.ProgressLine
import com.aoimelody.ui.components.SectionTitle
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.LocalAoiFonts
import com.aoimelody.ui.theme.Themes

@Composable
fun AchievementsScreen() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    var filter by remember { mutableStateOf(0) } // 0 todos, 1 desbloqueados, 2 pendientes
    val ctx = remember(ctl.events, ctl.user.size, ctl.playlists.size, ctl.tracks.size, ctl.profile) {
        Achievements.build(ctl.events, ctl.user, ctl.playlists.size, ctl.tracks.size, ctl.profile)
    }
    val unlocked = ctl.profile.unlocked
    val list = Achievements.all.filter {
        when (filter) { 1 -> it.id in unlocked; 2 -> it.id !in unlocked; else -> true }
    }.sortedWith(compareBy({ it.id !in unlocked }, { -(it.progress(ctx).toFloat() / it.target) }))
    val li = ctl.levelInfo

    LazyVerticalGrid(
        GridCells.Adaptive(250.dp), Modifier.fillMaxSize(),
        contentPadding = PaddingValues(32.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            PageHeader("Logros", "実績 · ACHIEVEMENTS", "${unlocked.size}/${Achievements.all.size} desbloqueados · ${ctl.profile.xp} XP totales")
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                PetCard(Modifier.weight(1f).height(230.dp), ctl.todayListenedMs())
                Column(Modifier.weight(1.4f)) { MissionsCard() }
            }
        }
        // Ruta de niveles
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Spacer(Modifier.height(8.dp))
                SectionTitle("Camino al estrellato", "スターへの道")
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(Levels.titles) { t ->
                        val fonts = LocalAoiFonts.current
                        val reached = li.level >= t.minLevel
                        val themesHere = Themes.all.filter { it.unlockLevel in t.minLevel until (Levels.titles.firstOrNull { n -> n.minLevel > t.minLevel }?.minLevel ?: 999) && it.unlockLevel > 1 }
                        val shape = RoundedCornerShape(AoiRadius.lg)
                        Column(
                            Modifier.width(150.dp).clip(shape)
                                .background(if (reached) c.surfaceRaised else c.surfaceSunken)
                                .border(1.dp, if (reached) c.aoiInk else c.line, shape)
                                .padding(14.dp).alpha(if (reached) 1f else 0.65f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (reached) {
                                Text(t.emoji, fontSize = 26.sp)
                            } else {
                                Icon(Icons.Rounded.Lock, null, tint = c.inkMuted, modifier = Modifier.size(26.dp).padding(vertical = 3.dp))
                            }
                            Text(t.jp, fontFamily = fonts.jp, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.ink)
                            Text(t.es, fontSize = 12.sp, color = c.inkMuted)
                            Text("Nivel ${t.minLevel}", fontSize = 11.sp, color = c.aoiInk, fontWeight = FontWeight.Bold)
                            themesHere.forEach { th -> Text("Tema ${th.name}", fontSize = 10.sp, color = c.aoiInk, textAlign = TextAlign.Center) }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Logros", "トロフィー", Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Todos", "Desbloqueados", "Pendientes").forEachIndexed { i, l -> Chip(l, filter == i, { filter = i }) }
                    }
                }
            }
        }
        items(list, key = { it.id }) { a -> AchievementCard(a, a.progress(ctx), unlocked[a.id]) }
    }
}

private fun tierColors(t: Tier): List<Color> = when (t) {
    Tier.BRONZE -> listOf(Color(0xFFE0A070), Color(0xFFB0683A))
    Tier.SILVER -> listOf(Color(0xFFE8EEF5), Color(0xFF9AA7B8))
    Tier.GOLD -> listOf(Color(0xFFFFE07A), Color(0xFFE0A21C))
    Tier.PLATINUM -> listOf(Color(0xFFB8F3FF), Color(0xFFC6A8FF), Color(0xFFFFB3E0))
}

@Composable
private fun AchievementCard(a: Achievement, progress: Long, unlockedAt: Long?) {
    val c = LocalAoi.current
    val done = unlockedAt != null
    val frac = (progress.toFloat() / a.target).coerceIn(0f, 1f)
    val shape = RoundedCornerShape(AoiRadius.lg)
    Row(
        Modifier.fillMaxWidth().height(110.dp).clip(shape)
            .background(if (done) c.surfaceRaised else c.surfaceSunken)
            .border(1.dp, if (done) c.aoiInk else c.line, shape)
            .padding(AoiSpace.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(52.dp).clip(CircleShape)
                .background(if (done) c.aoi.copy(alpha = 0.14f) else c.surfaceRaised)
                .border(1.dp, if (done) c.aoiInk else c.line, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Text(a.emoji, fontSize = 24.sp, modifier = Modifier.alpha(if (done) 1f else 0.45f)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(a.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(6.dp))
                Text(a.tier.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = c.aoiInk)
            }
            Text(a.desc, fontSize = 12.sp, color = c.inkMuted, maxLines = 2)
            Spacer(Modifier.weight(1f))
            if (done) {
                Text("Desbloqueado · +${a.xp} XP", fontSize = 11.sp, color = c.aoiInk, fontWeight = FontWeight.Bold)
            } else {
                ProgressLine(frac, Modifier.fillMaxWidth(), 5.dp)
                Spacer(Modifier.height(3.dp))
                Row {
                    val cur = if (a.isTime) formatListen(progress.coerceAtMost(a.target)) else progress.coerceAtMost(a.target).toString()
                    val tgt = if (a.isTime) formatListen(a.target) else a.target.toString()
                    Text("$cur / $tgt", fontSize = 10.sp, color = c.text3, modifier = Modifier.weight(1f))
                    Text("+${a.xp} XP", fontSize = 10.sp, color = c.gold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
