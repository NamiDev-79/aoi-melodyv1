package com.aoimelody.core

import com.aoimelody.model.PlayEvent
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

data class Ranked(val key: String, val sub: String, val plays: Int, val ms: Long, val trackId: String? = null)

class StatsSummary(
    val totalMs: Long,
    val plays: Int,
    val uniqueTracks: Int,
    val uniqueArtists: Int,
    val uniqueAlbums: Int,
    val topTracks: List<Ranked>,
    val topArtists: List<Ranked>,
    val topAlbums: List<Ranked>,
    val topGenres: List<Ranked>,
    val byHour: LongArray,
    val heat: Array<LongArray>,
    val daily: List<Pair<LocalDate, Long>>,
    val completionRate: Float,
    val activeDays: Int,
    val avgDailyMs: Long,
    val peakHour: Int,
    val favoriteWeekday: Int,
    val currentStreak: Int,
    val bestStreak: Int,
)

object StatsEngine {

    fun dailyTotals(events: List<PlayEvent>): Map<LocalDate, Long> {
        val m = HashMap<LocalDate, Long>()
        for (e in events) {
            val d = localDate(e.at)
            m[d] = (m[d] ?: 0L) + e.listenedMs
        }
        return m
    }

    /** Racha actual y mejor racha de días con al menos 1 minuto de escucha. */
    fun streaks(events: List<PlayEvent>): Pair<Int, Int> {
        val days = dailyTotals(events).filterValues { it >= 60_000 }.keys
        if (days.isEmpty()) return 0 to 0
        val sorted = days.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            run = if (sorted[i - 1].plus(DatePeriod(days = 1)) == sorted[i]) run + 1 else 1
            if (run > best) best = run
        }
        val t = today()
        var cur = 0
        var d = if (t in days) t else t.minus(DatePeriod(days = 1))
        while (d in days) {
            cur++
            d = d.minus(DatePeriod(days = 1))
        }
        return cur to best
    }

    fun compute(all: List<PlayEvent>, periodDays: Int?): StatsSummary {
        val t = today()
        val events = if (periodDays == null) all else {
            val from = t.minus(DatePeriod(days = periodDays - 1))
            all.filter { localDate(it.at) >= from }
        }
        val totalMs = events.sumOf { it.listenedMs }
        val tracks = HashMap<String, Ranked>()
        val artists = HashMap<String, Ranked>()
        val albums = HashMap<String, Ranked>()
        val genres = HashMap<String, Ranked>()
        val byHour = LongArray(24)
        val heat = Array(7) { LongArray(24) }
        var completed = 0
        for (e in events) {
            fun bump(map: HashMap<String, Ranked>, key: String, sub: String, id: String? = null) {
                val k = key.ifBlank { "—" }
                val r = map[k]
                map[k] = if (r == null) Ranked(k, sub, 1, e.listenedMs, id) else r.copy(plays = r.plays + 1, ms = r.ms + e.listenedMs)
            }
            val tr = tracks[e.trackId]
            tracks[e.trackId] = if (tr == null) Ranked(e.title.ifBlank { e.trackId.substringAfterLast('\\').substringAfterLast('/') }, e.artist, 1, e.listenedMs, e.trackId)
            else tr.copy(plays = tr.plays + 1, ms = tr.ms + e.listenedMs)
            bump(artists, e.artist, "")
            bump(albums, e.album, e.artist)
            bump(genres, e.genre, "")
            val ldt = localDateTime(e.at)
            byHour[ldt.hour] += e.listenedMs
            heat[ldt.dayOfWeek.ordinal][ldt.hour] += e.listenedMs
            if (e.completed) completed++
        }
        val daysWindow = periodDays ?: 30
        val totals = dailyTotals(events)
        val daily = (daysWindow - 1 downTo 0).map { back ->
            val d = t.minus(DatePeriod(days = back))
            d to (totals[d] ?: 0L)
        }
        val activeDays = totals.count { it.value > 0 }
        val weekdayTotals = LongArray(7)
        for (r in 0 until 7) weekdayTotals[r] = heat[r].sum()
        val (cur, best) = streaks(all)
        return StatsSummary(
            totalMs = totalMs,
            plays = events.size,
            uniqueTracks = tracks.size,
            uniqueArtists = artists.size,
            uniqueAlbums = albums.size,
            topTracks = tracks.values.sortedWith(compareByDescending<Ranked> { it.plays }.thenByDescending { it.ms }).take(10),
            topArtists = artists.values.sortedByDescending { it.ms }.take(10),
            topAlbums = albums.values.sortedByDescending { it.ms }.take(8),
            topGenres = genres.values.sortedByDescending { it.ms }.take(8),
            byHour = byHour,
            heat = heat,
            daily = daily,
            completionRate = if (events.isEmpty()) 0f else completed.toFloat() / events.size,
            activeDays = activeDays,
            avgDailyMs = if (activeDays == 0) 0 else totalMs / activeDays,
            peakHour = byHour.indices.maxByOrNull { byHour[it] } ?: 0,
            favoriteWeekday = weekdayTotals.indices.maxByOrNull { weekdayTotals[it] } ?: 0,
            currentStreak = cur,
            bestStreak = best,
        )
    }

    fun personality(s: StatsSummary): Pair<String, String> = when {
        s.plays == 0 -> "🌱" to "Tu historia musical está por comenzar"
        s.peakHour in 0..4 -> "🦉" to "Búho nocturno: tu música brilla de madrugada"
        s.peakHour in 5..9 -> "🌅" to "Alma madrugadora: empiezas el día con ritmo"
        s.peakHour in 10..15 -> "☀️" to "Energía de mediodía: la música te acompaña en tu día"
        s.peakHour in 16..19 -> "🌇" to "Atardecer melódico: tu momento es la tarde"
        else -> "🌙" to "Noche de idols: tus mejores sesiones son nocturnas"
    }
}
