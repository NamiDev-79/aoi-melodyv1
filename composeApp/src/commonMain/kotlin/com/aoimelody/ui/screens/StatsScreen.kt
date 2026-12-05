package com.aoimelody.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import com.aoimelody.ui.theme.AoiSquircleShape as RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aoimelody.core.Ranked
import com.aoimelody.core.Screen
import com.aoimelody.core.StatsEngine
import com.aoimelody.core.WEEKDAYS_SHORT
import com.aoimelody.core.formatCount
import com.aoimelody.core.formatListen
import com.aoimelody.core.formatPercent
import com.aoimelody.ui.components.Artwork
import com.aoimelody.ui.components.Chip
import com.aoimelody.ui.components.EmptyState
import com.aoimelody.ui.components.GlassCard
import com.aoimelody.ui.components.LocalController
import com.aoimelody.ui.components.PageHeader
import com.aoimelody.ui.components.ProgressLine
import com.aoimelody.ui.components.SectionTitle
import com.aoimelody.ui.components.StatTile
import com.aoimelody.ui.components.handCursor
import com.aoimelody.ui.theme.AoiRadius
import com.aoimelody.ui.theme.AoiSpace
import com.aoimelody.ui.theme.LocalAoi
import com.aoimelody.ui.theme.LocalAoiFonts

@Composable
fun StatsScreen() {
    val ctl = LocalController.current
    val c = LocalAoi.current
    var period by remember { mutableStateOf(1) } // 0 = 7 días, 1 = 30 días, 2 = todo
    val days = when (period) { 0 -> 7; 1 -> 30; else -> null }
    val s = remember(ctl.events, period) { StatsEngine.compute(ctl.events, days) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(32.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item {
            PageHeader("Estadísticas", "統計 · STATS", "Tu historia musical en números") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("7 días", "30 días", "Siempre").forEachIndexed { i, l -> Chip(l, period == i, { period = i }) }
                }
            }
        }
        if (s.plays == 0 && s.totalMs == 0L) {
            item { EmptyState("📊", "Aún no hay datos", "Escucha algunas canciones y vuelve aquí para ver tus estadísticas") }
            return@LazyColumn
        }
        // KPIs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(AoiSpace.s3)) {
                Row(horizontalArrangement = Arrangement.spacedBy(AoiSpace.s3)) {
                    StatTile("", formatListen(s.totalMs), "Tiempo escuchado", Modifier.weight(1f), icon = Icons.Rounded.Schedule)
                    StatTile("", formatCount(s.plays.toLong()), "Reproducciones", Modifier.weight(1f), icon = Icons.Rounded.PlayArrow)
                    StatTile("", formatCount(s.uniqueTracks.toLong()), "Canciones distintas", Modifier.weight(1f), icon = Icons.Rounded.MusicNote)
                    StatTile("", formatCount(s.uniqueArtists.toLong()), "Artistas", Modifier.weight(1f), icon = Icons.Rounded.Mic)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AoiSpace.s3)) {
                    StatTile("", "${s.currentStreak} días", "Racha actual · mejor ${s.bestStreak}", Modifier.weight(1f), icon = Icons.Rounded.LocalFireDepartment)
                    StatTile("", formatListen(s.avgDailyMs), "Media diaria", Modifier.weight(1f), icon = Icons.Rounded.CalendarToday)
                    StatTile("", formatPercent(s.completionRate), "Canciones completas", Modifier.weight(1f), icon = Icons.Rounded.CheckCircle)
                    StatTile("", "${s.peakHour}:00", "Hora favorita · ${WEEKDAYS_SHORT[s.favoriteWeekday]}", Modifier.weight(1f), icon = Icons.Rounded.AccessTime)
                }
            }
        }
        // Personalidad
        item {
            val fonts = LocalAoiFonts.current
            val (emoji, text) = StatsEngine.personality(s)
            val shape = RoundedCornerShape(AoiRadius.lg)
            Box(
                Modifier.fillMaxWidth().clip(shape)
                    .background(c.gradientTint)
                    .border(1.dp, c.line, shape)
                    .padding(AoiSpace.s5),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 44.sp)
                    Spacer(Modifier.width(AoiSpace.s4))
                    Column {
                        Text("Tu personalidad musical · 音楽タイプ", fontFamily = fonts.jp, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.aoiInk)
                        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
                    }
                }
            }
        }
        // Gráfica diaria
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                SectionTitle("Actividad diaria", "毎日")
                Spacer(Modifier.height(14.dp))
                DailyChart(s.daily.map { it.second }, s.daily.map { it.first.dayOfMonth.toString() })
            }
        }
        // Heatmap + por hora
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                GlassCard(Modifier.weight(1.6f)) {
                    SectionTitle("Cuándo escuchas", "ヒートマップ")
                    Spacer(Modifier.height(14.dp))
                    Heatmap(s.heat)
                }
                GlassCard(Modifier.weight(1f)) {
                    SectionTitle("Por hora", "時間")
                    Spacer(Modifier.height(14.dp))
                    HourChart(s.byHour)
                }
            }
        }
        // Tops
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                TopList("Top canciones", "トップ曲", s.topTracks, Modifier.weight(1f), showArt = true) { r ->
                    r.trackId?.let { id -> ctl.playTrack(id, s.topTracks.mapNotNull { it.trackId }) }
                }
                TopList("Top artistas", "トップアーティスト", s.topArtists, Modifier.weight(1f)) { r -> ctl.ui.go(Screen.ArtistDetail(r.key)) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                TopList("Top álbumes", "トップアルバム", s.topAlbums, Modifier.weight(1f)) { r ->
                    ctl.tracks.firstOrNull { it.albumName == r.key }?.let { ctl.ui.go(Screen.AlbumDetail(it.albumKey)) }
                }
                TopList("Top géneros", "トップジャンル", s.topGenres, Modifier.weight(1f)) { r -> ctl.ui.go(Screen.GenreDetail(r.key)) }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    "Reiniciar estadísticas…", fontSize = 12.sp, color = c.text3,
                    modifier = Modifier.clickable { ctl.ui.dialog = com.aoimelody.core.DialogState.ResetStats }.handCursor().padding(8.dp),
                )
            }
        }
    }
}

@Composable
private fun DailyChart(values: List<Long>, labels: List<String>) {
    val c = LocalAoi.current
    val max = (values.maxOrNull() ?: 0L).coerceAtLeast(60_000L)
    Column {
        Canvas(Modifier.fillMaxWidth().height(160.dp)) {
            val n = values.size.coerceAtLeast(1)
            val slot = size.width / n
            val bw = (slot * 0.62f).coerceAtMost(28f)
            // líneas guía
            for (g in 1..3) {
                val y = size.height * (1 - g / 4f)
                drawLine(c.text.copy(alpha = 0.06f), Offset(0f, y), Offset(size.width, y), 1f)
            }
            values.forEachIndexed { i, v ->
                val h = (v.toFloat() / max) * (size.height - 4f)
                val x = i * slot + (slot - bw) / 2
                if (v > 0) {
                    drawRoundRect(
                        Brush.verticalGradient(listOf(c.secondary, c.primary), startY = size.height - h, endY = size.height),
                        Offset(x, size.height - h), Size(bw, h), CornerRadius(bw / 2.5f),
                    )
                } else {
                    drawRoundRect(c.text.copy(alpha = 0.07f), Offset(x, size.height - 4f), Size(bw, 4f), CornerRadius(2f))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            val step = if (labels.size > 14) 5 else 1
            labels.forEachIndexed { i, l ->
                Text(if (i % step == 0 || i == labels.lastIndex) l else "", fontSize = 10.sp, color = c.text3, modifier = Modifier.weight(1f), maxLines = 1)
            }
        }
        Text("Máximo: ${formatListen(max)}", fontSize = 11.sp, color = c.text3, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun Heatmap(heat: Array<LongArray>) {
    val c = LocalAoi.current
    val max = heat.maxOf { row -> row.maxOrNull() ?: 0L }.coerceAtLeast(1L)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (d in 0 until 7) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(WEEKDAYS_SHORT[d], fontSize = 10.sp, color = c.text3, modifier = Modifier.width(34.dp))
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (h in 0 until 24) {
                        val v = heat[d][h]
                        val f = (v.toFloat() / max)
                        Box(
                            Modifier.weight(1f).height(16.dp).clip(RoundedCornerShape(4.dp))
                                .background(if (v == 0L) c.text.copy(alpha = 0.05f) else lerpC(c.primary.copy(alpha = 0.25f), c.secondary, f)),
                        )
                    }
                }
            }
        }
        Row(Modifier.padding(start = 34.dp)) {
            listOf("0h", "6h", "12h", "18h", "23h").forEachIndexed { i, l ->
                Text(l, fontSize = 10.sp, color = c.text3, modifier = Modifier.weight(if (i == 4) 0.5f else 1f))
            }
        }
    }
}

private fun lerpC(a: Color, b: Color, t: Float): Color {
    val f = t.coerceIn(0f, 1f)
    return Color(a.red + (b.red - a.red) * f, a.green + (b.green - a.green) * f, a.blue + (b.blue - a.blue) * f, a.alpha + (b.alpha - a.alpha) * f)
}

@Composable
private fun HourChart(byHour: LongArray) {
    val c = LocalAoi.current
    val max = (byHour.maxOrNull() ?: 0L).coerceAtLeast(1L)
    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
        val cx = size.width / 2
        val cy = size.height / 2
        val r0 = size.minDimension * 0.18f
        val r1 = size.minDimension * 0.48f
        drawCircle(c.text.copy(alpha = 0.06f), r0, Offset(cx, cy))
        for (h in 0 until 24) {
            val ang = (h / 24f) * 2 * kotlin.math.PI - kotlin.math.PI / 2
            val len = r0 + (r1 - r0) * (byHour[h].toFloat() / max).coerceAtLeast(0.03f)
            val cos = kotlin.math.cos(ang).toFloat()
            val sin = kotlin.math.sin(ang).toFloat()
            drawLine(
                Brush.linearGradient(listOf(c.primary, c.secondary), Offset(cx + cos * r0, cy + sin * r0), Offset(cx + cos * len, cy + sin * len)),
                Offset(cx + cos * r0, cy + sin * r0), Offset(cx + cos * len, cy + sin * len),
                strokeWidth = 7f, cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun TopList(title: String, jp: String, items: List<Ranked>, modifier: Modifier, showArt: Boolean = false, onClick: (Ranked) -> Unit) {
    val ctl = LocalController.current
    val c = LocalAoi.current
    GlassCard(modifier) {
        SectionTitle(title, jp)
        Spacer(Modifier.height(10.dp))
        if (items.isEmpty()) Text("Sin datos todavía", fontSize = 13.sp, color = c.text3)
        val maxMs = items.maxOfOrNull { it.ms }?.coerceAtLeast(1L) ?: 1L
        items.take(8).forEachIndexed { i, r ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onClick(r) }.handCursor().padding(vertical = 6.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${i + 1}", fontSize = 15.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(26.dp),
                    color = when (i) { 0 -> c.gold; 1 -> c.text2; 2 -> c.secondary; else -> c.text3 },
                )
                if (showArt) {
                    val t = r.trackId?.let { ctl.trackById[it] }
                    Artwork(t?.artPath, t?.albumKey ?: r.key, Modifier.size(36.dp), RoundedCornerShape(8.dp), sizePx = 96, iconSize = 14.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(r.key, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (r.sub.isNotBlank()) Text(r.sub, fontSize = 11.sp, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    ProgressLine(r.ms.toFloat() / maxMs, Modifier.fillMaxWidth().padding(top = 4.dp), height = 4.dp)
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("${r.plays}×", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.text)
                    Text(formatListen(r.ms), fontSize = 10.sp, color = c.text3)
                }
            }
        }
    }
}
