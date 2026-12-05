package com.aoimelody.core

data class LyricLine(val timeMs: Long, val text: String)

sealed interface LyricsState {
    data object None : LyricsState
    data object Loading : LyricsState
    data class NotFound(val message: String) : LyricsState
    data class Plain(val text: String) : LyricsState
    data class Synced(val lines: List<LyricLine>) : LyricsState
}

/** Parser de archivos LRC ([mm:ss.xx] texto). */
object Lrc {
    private val stamp = Regex("""\[(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?]""")
    private val offsetTag = Regex("""\[offset:\s*([+-]?\d+)]""", RegexOption.IGNORE_CASE)

    fun parse(text: String): List<LyricLine>? {
        val offset = offsetTag.find(text)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val out = ArrayList<LyricLine>()
        for (raw in text.lineSequence()) {
            val matches = stamp.findAll(raw).toList()
            if (matches.isEmpty()) continue
            val lyric = raw.substring(matches.last().range.last + 1).trim()
            for (m in matches) {
                val min = m.groupValues[1].toLong()
                val sec = m.groupValues[2].toLong()
                val fracRaw = m.groupValues[3]
                val frac = when (fracRaw.length) {
                    0 -> 0L
                    1 -> fracRaw.toLong() * 100
                    2 -> fracRaw.toLong() * 10
                    else -> fracRaw.take(3).toLong()
                }
                out += LyricLine((min * 60_000 + sec * 1000 + frac - offset).coerceAtLeast(0), lyric)
            }
        }
        if (out.size < 2) return null
        return out.sortedBy { it.timeMs }
    }

    fun currentIndex(lines: List<LyricLine>, positionMs: Long): Int {
        var lo = 0
        var hi = lines.lastIndex
        var ans = -1
        while (lo <= hi) {
            val mid = (lo + hi) / 2
            if (lines[mid].timeMs <= positionMs) { ans = mid; lo = mid + 1 } else hi = mid - 1
        }
        return ans
    }
}
