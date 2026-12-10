package com.aoimelody.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.aoimelody.model.LibraryFile
import com.aoimelody.model.PlayEvent
import com.aoimelody.model.Playlist
import com.aoimelody.model.Profile
import com.aoimelody.model.RepeatMode
import com.aoimelody.model.Settings
import com.aoimelody.model.Track
import com.aoimelody.model.TrackUser
import com.aoimelody.ui.theme.Themes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

data class Toast(val id: Long, val emoji: String, val title: String, val message: String, val accent: Int = 0)

class AppController(val platform: PlatformServices, val scope: CoroutineScope) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
    val audio: AudioEngine get() = platform.audio
    val ui = UiState()

    // ── Biblioteca ──
    var tracks by mutableStateOf<List<Track>>(emptyList()); private set
    var trackById by mutableStateOf<Map<String, Track>>(emptyMap()); private set
    val user = mutableStateMapOf<String, TrackUser>()
    val playlists = mutableStateListOf<Playlist>()
    var events by mutableStateOf<List<PlayEvent>>(emptyList()); private set
    var settings by mutableStateOf(Settings()); private set
    var profile by mutableStateOf(Profile()); private set

    // ── Reproducción ──
    val queue = mutableStateListOf<String>()
    var queueIndex by mutableStateOf(-1); private set
    private var originalQueue: List<String>? = null
    var current by mutableStateOf<Track?>(null); private set
    var isPlaying by mutableStateOf(false); private set
    var positionMs by mutableStateOf(0L); private set
    val durationMs: Long get() = current?.durationMs ?: 0L
    var muted by mutableStateOf(false); private set
    var lyrics by mutableStateOf<LyricsState>(LyricsState.None); private set

    // ── Estado varios ──
    var scanning by mutableStateOf(false); private set
    var scanDone by mutableStateOf(0); private set
    var scanTotal by mutableStateOf(0); private set
    var scanCurrent by mutableStateOf(""); private set
    val toasts = mutableStateListOf<Toast>()

    // ── Descargas (yt-dlp) ──
    val downloads = mutableStateListOf<DownloadItem>()
    var ytdlpInstalled by mutableStateOf(false); private set
    var ytdlpVersion by mutableStateOf<String?>(null); private set
    var ytdlpBusy by mutableStateOf(false); private set
    var ytdlpProgress by mutableStateOf(0f); private set
    var hasCookies by mutableStateOf(false); private set
    /** Lo asigna la ventana: muestra una notificación del sistema (bandeja) cuando la app no está visible. */
    var systemNotifier: ((title: String, message: String) -> Unit)? = null
    private val downloadJobs = HashMap<String, Job>()
    private val cancelRequested = HashSet<String>()
    private val downloadGate = Mutex() // una descarga a la vez
    private var downloadSeq = 0L
    var sleepAt by mutableStateOf<Long?>(null); private set
    var sleepAfterTrack by mutableStateOf(false); private set
    var miniMode by mutableStateOf(false)
    var dragHover by mutableStateOf(false)
    var search by mutableStateOf("")
    var liveListenedMs by mutableStateOf(0L); private set

    private var lastTickAt = 0L
    private var xpCarryMs = 0L
    private var tickCount = 0
    private var toastSeq = 0L
    private val saveJobs = HashMap<String, Job>()
    private var lyricsJob: Job? = null
    private var lyricsCountedFor: String? = null

    init {
        loadAll()
        audio.listener = object : AudioListener {
            override fun onEnded() { scope.launch { handleEnded() } }
            override fun onError(message: String) {
                scope.launch {
                    isPlaying = false
                    syncMediaSession()
                    toast("⚠️", "No se pudo reproducir", message, 2)
                }
            }
        }
        applyAudioSettings()
        restoreSession()
        platform.startMediaBridge { cmd -> scope.launch { handleMediaCommand(cmd) } }
        syncMediaSession()
        startTicker()
        // Re-escaneo silencioso al iniciar: recoge archivos nuevos o formatos recién soportados.
        rescan()
    }

    // ───────────────────────── Persistencia ─────────────────────────

    private fun loadAll() {
        platform.readStore("settings.json")?.let { runCatching { settings = json.decodeFromString<Settings>(it) } }
        platform.readStore("library.json")?.let { runCatching { replaceLibrary(json.decodeFromString<LibraryFile>(it).tracks) } }
        platform.readStore("user.json")?.let { runCatching { user.putAll(json.decodeFromString<Map<String, TrackUser>>(it)) } }
        platform.readStore("playlists.json")?.let { runCatching { playlists.addAll(json.decodeFromString<List<Playlist>>(it)) } }
        platform.readStore("events.json")?.let { runCatching { events = json.decodeFromString<List<PlayEvent>>(it) } }
        platform.readStore("profile.json")?.let { runCatching { profile = json.decodeFromString<Profile>(it) } }
        platform.readStore("downloads.json")?.let {
            runCatching {
                downloads.addAll(json.decodeFromString<List<DownloadItem>>(it).map { d ->
                    if (d.active) d.copy(status = DownloadStatus.ERROR, error = "Interrumpida al cerrar la aplicación", speed = "", eta = "") else d
                })
            }
        }
        refreshDownloader()
        if (profile.createdAt == 0L) profile = profile.copy(createdAt = nowMs())
    }

    private fun save(what: String) {
        saveJobs[what]?.cancel()
        saveJobs[what] = scope.launch {
            delay(700)
            val content = when (what) {
                "settings" -> json.encodeToString(Settings.serializer(), settings)
                "library" -> json.encodeToString(LibraryFile.serializer(), LibraryFile(tracks))
                "user" -> json.encodeToString(MapSerializer(String.serializer(), TrackUser.serializer()), user.toMap())
                "playlists" -> json.encodeToString(ListSerializer(Playlist.serializer()), playlists.toList())
                "events" -> json.encodeToString(ListSerializer(PlayEvent.serializer()), events)
                "profile" -> json.encodeToString(Profile.serializer(), profile)
                "downloads" -> json.encodeToString(ListSerializer(DownloadItem.serializer()), downloads.toList())
                else -> return@launch
            }
            withContext(Dispatchers.Default) { platform.writeStore("$what.json", content) }
        }
    }

    fun shutdown() {
        platform.downloader.cancelAll()
        downloads.indices.forEach { i -> if (downloads[i].active) downloads[i] = downloads[i].copy(status = DownloadStatus.CANCELLED, speed = "", eta = "") }
        platform.writeStore("downloads.json", json.encodeToString(ListSerializer(DownloadItem.serializer()), downloads.toList()))
        finalizeListening(false)
        settings = settings.copy(lastTrackId = current?.id, lastPositionMs = positionMs, lastQueue = queue.take(3000))
        platform.writeStore("settings.json", json.encodeToString(Settings.serializer(), settings))
        platform.writeStore("events.json", json.encodeToString(ListSerializer(PlayEvent.serializer()), events))
        platform.writeStore("user.json", json.encodeToString(MapSerializer(String.serializer(), TrackUser.serializer()), user.toMap()))
        platform.writeStore("profile.json", json.encodeToString(Profile.serializer(), profile))
        platform.stopMediaBridge()
        audio.release()
    }

    private fun replaceLibrary(list: List<Track>) {
        tracks = list.sortedWith(compareBy({ it.artistName.lowercase() }, { it.albumName.lowercase() }, { it.discNo }, { it.trackNo }, { it.title.lowercase() }))
        trackById = tracks.associateBy { it.id }
    }

    // ───────────────────────── Ajustes ─────────────────────────

    fun updateSettings(transform: (Settings) -> Settings) {
        val old = settings
        settings = transform(settings)
        if (old.themeId != settings.themeId || old.accentHue != settings.accentHue) bumpCounter("theme")
        save("settings")
    }

    fun updateProfile(transform: (Profile) -> Profile) {
        profile = transform(profile)
        save("profile")
    }

    private fun applyAudioSettings() {
        audio.setPlaybackRate(settings.playbackRate)
        audio.setVolume(if (muted) 0f else settings.volume)
        audio.setEqualizer(settings.eqEnabled, settings.eqGains.toFloatArray(), settings.eqPreamp)
    }

    private fun restoreSession() {
        val ids = settings.lastQueue.filter { it in trackById }
        queue.addAll(ids)
        val last = settings.lastTrackId?.let { trackById[it] } ?: return
        val idx = queue.indexOf(last.id).takeIf { it >= 0 } ?: run { queue.add(0, last.id); 0 }
        queueIndex = idx
        current = last
        positionMs = settings.lastPositionMs
        audio.load(last.path, settings.lastPositionMs, autoPlay = false)
        loadLyrics(last)
    }

    // ───────────────────────── Ticker ─────────────────────────

    private fun startTicker() {
        scope.launch {
            lastTickAt = nowMs()
            while (isActive) {
                delay(100)
                val now = nowMs()
                val dt = (now - lastTickAt).coerceIn(0, 2000)
                lastTickAt = now
                if (current != null) positionMs = audio.positionMs()
                if (isPlaying) {
                    liveListenedMs += dt
                    xpCarryMs += dt
                    if (xpCarryMs >= 60_000) {
                        xpCarryMs -= 60_000
                        addXp(2)
                    }
                }
                sleepAt?.let {
                    if (now >= it) {
                        sleepAt = null
                        if (isPlaying) togglePlay()
                        toast("💤", "Temporizador", "おやすみなさい — buenas noches~", 1)
                    }
                }
                tickCount++
                if (tickCount % 100 == 0) {
                    checkMissions()
                    if (current != null) {
                        settings = settings.copy(lastTrackId = current?.id, lastPositionMs = positionMs)
                        save("settings")
                    }
                }
            }
        }
    }

    // ───────────────────────── Reproducción ─────────────────────────

    fun playQueueIndex(index: Int, startMs: Long = 0) {
        if (index !in queue.indices) return
        finalizeListening(false)
        val t = trackById[queue[index]]
        if (t == null) {
            queue.removeAt(index)
            if (index < queue.size) playQueueIndex(index)
            return
        }
        queueIndex = index
        current = t
        positionMs = startMs
        audio.load(t.path, startMs, true)
        isPlaying = true
        onTrackStarted(t)
    }

    private fun onTrackStarted(t: Track) {
        liveListenedMs = 0
        loadLyrics(t)
        syncMediaSession()
        settings = settings.copy(lastTrackId = t.id, lastPositionMs = 0, lastQueue = queue.take(3000))
        save("settings")
    }

    fun playTracks(ids: List<String>, startIndex: Int = 0, shuffle: Boolean? = null) {
        if (ids.isEmpty()) return
        val doShuffle = shuffle ?: settings.shuffle
        if (shuffle == true && !settings.shuffle) updateSettings { it.copy(shuffle = true) }
        queue.clear()
        if (doShuffle) {
            originalQueue = ids
            val first = if (shuffle == true) ids.random() else ids.getOrElse(startIndex) { ids.first() }
            val rest = ids.filter { it != first }.shuffled()
            queue.add(first)
            queue.addAll(rest)
            playQueueIndex(0)
        } else {
            originalQueue = null
            queue.addAll(ids)
            playQueueIndex(startIndex.coerceIn(0, ids.lastIndex))
        }
    }

    fun playTrack(id: String, context: List<String>) {
        val idx = context.indexOf(id)
        if (idx < 0) playTracks(listOf(id)) else playTracks(context, idx)
    }

    fun togglePlay() {
        val cur = current
        if (cur == null) {
            if (queue.isNotEmpty()) playQueueIndex(0)
            else if (tracks.isNotEmpty()) playTracks(tracks.map { it.id }, 0, shuffle = true)
            return
        }
        if (isPlaying) {
            audio.pause(); isPlaying = false
        } else {
            audio.play(); isPlaying = true
        }
        syncMediaSession()
    }

    fun play() {
        if (current == null) { togglePlay(); return }
        if (!isPlaying) {
            audio.play(); isPlaying = true
            syncMediaSession()
        }
    }

    fun pause() {
        if (isPlaying) {
            audio.pause(); isPlaying = false
            syncMediaSession()
        }
    }

    fun stop() {
        if (current == null) return
        if (isPlaying) {
            audio.pause()
            isPlaying = false
        }
        seek(0)
        syncMediaSession()
    }

    private fun syncMediaSession() {
        platform.updateMediaSession(isPlaying, current)
    }

    private var lastMediaCmdAt = 0L

    fun handleMediaCommand(cmd: MediaCommand) {
        val now = nowMs()
        if (now - lastMediaCmdAt < 250) return
        lastMediaCmdAt = now
        when (cmd) {
            MediaCommand.PLAY -> play()
            MediaCommand.PAUSE -> pause()
            MediaCommand.TOGGLE -> togglePlay()
            MediaCommand.STOP -> stop()
            MediaCommand.NEXT -> next()
            MediaCommand.PREVIOUS -> previous()
        }
    }

    fun next() {
        when {
            queueIndex < queue.lastIndex -> playQueueIndex(queueIndex + 1)
            queue.isNotEmpty() && settings.repeat == RepeatMode.ALL -> playQueueIndex(0)
            queue.isNotEmpty() -> toast("🏁", "Fin de la cola", "Activa la repetición o añade más canciones", 0)
        }
    }

    fun previous() {
        if (positionMs > 3000 || queueIndex <= 0) seek(0) else playQueueIndex(queueIndex - 1)
    }

    fun seek(ms: Long) {
        val target = ms.coerceIn(0, (durationMs - 500).coerceAtLeast(0))
        audio.seekTo(target)
        positionMs = target
    }

    fun seekBy(deltaMs: Long) { if (current != null) seek(positionMs + deltaMs) }

    fun setPlaybackRate(rate: Float) {
        val playbackRate = rate.coerceIn(0.5f, 2f)
        if (settings.playbackRate == playbackRate) return
        audio.setPlaybackRate(playbackRate)
        updateSettings { it.copy(playbackRate = playbackRate) }
    }

    fun setVolume(v: Float) {
        val vol = v.coerceIn(0f, 1f)
        settings = settings.copy(volume = vol)
        if (muted && vol > 0f) muted = false
        audio.setVolume(if (muted) 0f else vol)
        save("settings")
    }

    fun toggleMute() {
        muted = !muted
        audio.setVolume(if (muted) 0f else settings.volume)
    }

    fun toggleShuffle() {
        val on = !settings.shuffle
        updateSettings { it.copy(shuffle = on) }
        val cur = queue.getOrNull(queueIndex)
        if (on) {
            originalQueue = queue.toList()
            val rest = queue.filterIndexed { i, _ -> i != queueIndex }.shuffled()
            queue.clear()
            if (cur != null) queue.add(cur)
            queue.addAll(rest)
            queueIndex = if (cur != null) 0 else -1
        } else {
            val orig = originalQueue
            if (orig != null) {
                queue.clear(); queue.addAll(orig)
                queueIndex = cur?.let { orig.indexOf(it) } ?: -1
            }
            originalQueue = null
        }
    }

    fun cycleRepeat() {
        val next = when (settings.repeat) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        updateSettings { it.copy(repeat = next) }
    }

    private fun handleEnded() {
        finalizeListening(true)
        val cur = current ?: return
        if (sleepAfterTrack) {
            sleepAfterTrack = false
            isPlaying = false
            positionMs = 0
            audio.load(cur.path, 0, false)
            syncMediaSession()
            toast("💤", "Temporizador", "おやすみなさい — buenas noches~", 1)
            return
        }
        when {
            settings.repeat == RepeatMode.ONE -> playQueueIndex(queueIndex)
            queueIndex < queue.lastIndex -> playQueueIndex(queueIndex + 1)
            settings.repeat == RepeatMode.ALL && queue.isNotEmpty() -> playQueueIndex(0)
            else -> {
                isPlaying = false
                positionMs = 0
                audio.load(cur.path, 0, false)
                syncMediaSession()
            }
        }
    }

    /** Registra la escucha de la pista actual (estadísticas + XP). */
    private fun finalizeListening(completed: Boolean) {
        val t = current ?: return
        val listened = liveListenedMs
        liveListenedMs = 0
        if (listened < 10_000 && !completed) return
        val counted = completed || listened >= 30_000 || (t.durationMs > 0 && listened >= t.durationMs / 2)
        val u = user[t.id] ?: TrackUser()
        val firstEver = u.playCount == 0
        events = events + PlayEvent(t.id, nowMs() - listened, listened, completed, t.artistName, t.albumName, t.genre, t.title)
        user[t.id] = u.copy(
            playCount = u.playCount + if (counted) 1 else 0,
            skipCount = u.skipCount + if (counted) 0 else 1,
            lastPlayed = nowMs(),
            listenedMs = u.listenedMs + listened,
        )
        var xp = 0
        if (completed) xp += 5
        if (firstEver && counted) xp += 10
        if (xp > 0) addXp(xp)
        save("events"); save("user")
        checkAchievements()
        checkMissions()
    }

    // ───────────────────────── Cola ─────────────────────────

    fun playNext(ids: List<String>) {
        if (ids.isEmpty()) return
        if (current == null) { playTracks(ids); return }
        queue.addAll((queueIndex + 1).coerceAtMost(queue.size), ids)
        toast("⏭️", "Se reproducirá a continuación", if (ids.size == 1) trackById[ids[0]]?.title ?: "" else "${ids.size} canciones")
    }

    fun addToQueue(ids: List<String>) {
        if (ids.isEmpty()) return
        if (current == null) { playTracks(ids); return }
        queue.addAll(ids)
        toast("➕", "Añadido a la cola", if (ids.size == 1) trackById[ids[0]]?.title ?: "" else "${ids.size} canciones")
    }

    fun removeFromQueue(index: Int) {
        if (index !in queue.indices || index == queueIndex) return
        queue.removeAt(index)
        if (index < queueIndex) queueIndex--
    }

    fun moveInQueue(from: Int, to: Int) {
        if (from !in queue.indices || to !in queue.indices || from == to) return
        val item = queue.removeAt(from)
        queue.add(to, item)
        queueIndex = when (queueIndex) {
            from -> to
            in (minOf(from, to))..(maxOf(from, to)) -> if (from < to) queueIndex - 1 else queueIndex + 1
            else -> queueIndex
        }
    }

    /** Baraja la cola: la canción actual pasa al puesto 1 y el resto se reordena al azar. */
    fun shuffleQueue() {
        if (queue.size < 2) return
        val cur = queue.getOrNull(queueIndex)
        val rest = queue.filterIndexed { i, _ -> i != queueIndex }.shuffled()
        queue.clear()
        if (cur != null) queue.add(cur)
        queue.addAll(rest)
        queueIndex = if (cur != null) 0 else -1
        toast("🎲", "Cola barajada", "${queue.size} canciones", 0)
    }

    /** Vacía la cola por completo y detiene la reproducción. */
    fun clearQueue() {
        finalizeListening(false)
        audio.stop()
        queue.clear()
        originalQueue = null
        queueIndex = -1
        current = null
        isPlaying = false
        positionMs = 0
        liveListenedMs = 0
        lyrics = LyricsState.None
        syncMediaSession()
        settings = settings.copy(lastTrackId = null, lastPositionMs = 0, lastQueue = emptyList())
        save("settings")
    }

    // ───────────────────────── Temporizador ─────────────────────────

    fun setSleepTimer(minutes: Int?) {
        sleepAfterTrack = false
        sleepAt = minutes?.let { nowMs() + it * 60_000L }
        if (minutes != null) toast("🌙", "Temporizador activado", "La música se pausará en $minutes min", 0)
    }

    fun sleepAtEndOfTrack() {
        sleepAt = null
        sleepAfterTrack = true
        toast("🌙", "Temporizador activado", "Se pausará al terminar esta canción", 0)
    }

    // ───────────────────────── Ecualizador ─────────────────────────

    fun setEqEnabled(on: Boolean) {
        updateSettings { it.copy(eqEnabled = on) }
        if (on) bumpCounter("eq")
        applyAudioSettings()
    }

    fun setEqBand(band: Int, db: Float) {
        val gains = settings.eqGains.toMutableList().also { it[band] = db.coerceIn(-12f, 12f) }
        updateSettings { it.copy(eqGains = gains, eqPreset = "Personalizado", eqEnabled = true) }
        applyAudioSettings()
    }

    fun setPreamp(db: Float) {
        updateSettings { it.copy(eqPreamp = db.coerceIn(-12f, 12f)) }
        applyAudioSettings()
    }

    fun applyEqPreset(name: String) {
        val p = EqPresets.presets.firstOrNull { it.first == name } ?: return
        updateSettings { it.copy(eqGains = p.second, eqPreset = name, eqEnabled = true) }
        bumpCounter("eq")
        applyAudioSettings()
    }

    // ───────────────────────── Biblioteca ─────────────────────────

    fun addFolder() {
        val f = platform.pickFolder() ?: return
        addFolderPath(f)
    }

    fun addFolderPath(f: String) {
        if (settings.folders.none { it.equals(f, ignoreCase = true) }) updateSettings { it.copy(folders = it.folders + f) }
        rescan()
    }

    fun removeFolder(f: String) {
        updateSettings { it.copy(folders = it.folders - f) }
        replaceLibrary(tracks.filterNot { it.id.startsWith(f) })
        save("library")
    }

    fun rescan() {
        if (scanning) return
        if (settings.folders.isEmpty()) return
        scanning = true
        scanDone = 0; scanTotal = 0; scanCurrent = ""
        scope.launch {
            val known = trackById
            val result = runCatching {
                withContext(Dispatchers.Default) {
                    platform.scanLibrary(settings.folders, known) { d, t, c -> scanDone = d; scanTotal = t; scanCurrent = c }
                }
            }.getOrElse { emptyList() }
            val loose = tracks.filter { t -> settings.folders.none { t.id.startsWith(it) } }
            val before = tracks.size
            replaceLibrary((result + loose).distinctBy { it.id })
            scanning = false
            save("library")
            val diff = tracks.size - before
            toast("📚", "Biblioteca actualizada", "${tracks.size} canciones" + if (diff > 0) " · +$diff nuevas" else "", 0)
            checkAchievements()
        }
    }

    /** Abre archivos o carpetas (arrastrar y soltar / línea de comandos). */
    fun openPaths(paths: List<String>, play: Boolean = true) {
        if (paths.isEmpty()) return
        val dirs = paths.filter { platform.isDirectory(it) }
        val files = paths - dirs.toSet()
        if (dirs.isNotEmpty()) {
            updateSettings { s -> s.copy(folders = (s.folders + dirs).distinct()) }
            rescan()
        }
        if (files.isEmpty()) return
        scope.launch {
            val read = withContext(Dispatchers.Default) { platform.readPaths(files) }
            if (read.isEmpty()) return@launch
            replaceLibrary((tracks + read).distinctBy { it.id })
            save("library")
            if (play) playTracks(read.map { it.id }) else addToQueue(read.map { it.id })
        }
    }

    fun addFilesDialog() {
        val files = platform.pickAudioFiles()
        if (files.isNotEmpty()) openPaths(files)
    }

    // ───────────────────────── Favoritos y valoración ─────────────────────────

    fun isFavorite(id: String) = user[id]?.favorite == true

    fun toggleFavorite(id: String) {
        val u = user[id] ?: TrackUser()
        val fav = !u.favorite
        user[id] = u.copy(favorite = fav)
        if (fav) {
            bumpCounter("fav:${dateKey()}")
            addXp(2)
        }
        save("user")
        checkMissions()
        checkAchievements()
    }

    fun setRating(id: String, stars: Int) {
        val u = user[id] ?: TrackUser()
        user[id] = u.copy(rating = if (u.rating == stars) 0 else stars)
        save("user")
        checkAchievements()
    }

    // ───────────────────────── Playlists ─────────────────────────

    fun createPlaylist(name: String, emoji: String = "🎵", ids: List<String> = emptyList()): Playlist {
        val p = Playlist("pl" + nowMs().toString(36) + (0..999).random(), name.ifBlank { "Nueva playlist" }, ids, nowMs(), emoji)
        playlists.add(p)
        save("playlists")
        toast(emoji, "Playlist creada", p.name)
        checkAchievements()
        return p
    }

    fun renamePlaylist(id: String, name: String, emoji: String) {
        val i = playlists.indexOfFirst { it.id == id }
        if (i >= 0) { playlists[i] = playlists[i].copy(name = name, emoji = emoji); save("playlists") }
    }

    fun deletePlaylist(id: String) {
        playlists.removeAll { it.id == id }
        save("playlists")
    }

    fun addToPlaylist(id: String, ids: List<String>) {
        val i = playlists.indexOfFirst { it.id == id }
        if (i < 0) return
        val p = playlists[i]
        val newIds = ids.filter { it !in p.trackIds }
        playlists[i] = p.copy(trackIds = p.trackIds + newIds)
        save("playlists")
        toast(p.emoji, "Añadido a ${p.name}", if (newIds.size == 1) trackById[newIds[0]]?.title ?: "" else "${newIds.size} canciones")
    }

    fun removeFromPlaylist(id: String, index: Int) {
        val i = playlists.indexOfFirst { it.id == id }
        if (i < 0) return
        val p = playlists[i]
        if (index !in p.trackIds.indices) return
        playlists[i] = p.copy(trackIds = p.trackIds.toMutableList().also { it.removeAt(index) })
        save("playlists")
    }

    fun movePlaylistItem(id: String, from: Int, to: Int) {
        val i = playlists.indexOfFirst { it.id == id }
        if (i < 0) return
        val list = playlists[i].trackIds.toMutableList()
        if (from !in list.indices || to !in list.indices) return
        list.add(to, list.removeAt(from))
        playlists[i] = playlists[i].copy(trackIds = list)
        save("playlists")
    }

    fun exportPlaylist(name: String, ids: List<String>) {
        val sb = StringBuilder("#EXTM3U\n")
        for (id in ids) {
            val t = trackById[id] ?: continue
            sb.append("#EXTINF:").append(t.durationMs / 1000).append(',').append(t.artistName).append(" - ").append(t.title).append('\n')
            sb.append(t.path).append('\n')
        }
        if (platform.saveTextFile("$name.m3u8", sb.toString())) toast("💾", "Playlist exportada", name)
    }

    fun importPlaylist() {
        val (name, paths) = platform.importM3u() ?: return
        scope.launch {
            val missing = paths.filter { it !in trackById }
            if (missing.isNotEmpty()) {
                val read = withContext(Dispatchers.Default) { platform.readPaths(missing) }
                replaceLibrary((tracks + read).distinctBy { it.id })
                save("library")
            }
            val ids = paths.filter { it in trackById }
            createPlaylist(name, "📥", ids)
        }
    }

    fun smartTracks(s: SmartList): List<Track> = when (s) {
        SmartList.FAVORITES -> tracks.filter { user[it.id]?.favorite == true }
        SmartList.MOST_PLAYED -> tracks.filter { (user[it.id]?.playCount ?: 0) > 0 }.sortedByDescending { user[it.id]?.playCount ?: 0 }.take(100)
        SmartList.RECENT -> tracks.filter { (user[it.id]?.lastPlayed ?: 0) > 0 }.sortedByDescending { user[it.id]?.lastPlayed ?: 0 }.take(100)
        SmartList.ADDED -> tracks.sortedByDescending { it.addedAt }.take(100)
        SmartList.NEVER -> tracks.filter { (user[it.id]?.playCount ?: 0) == 0 }
        SmartList.TOP_RATED -> tracks.filter { (user[it.id]?.rating ?: 0) >= 4 }.sortedByDescending { user[it.id]?.rating ?: 0 }
    }

    // ───────────────────────── Letras ─────────────────────────

    private fun loadLyrics(t: Track) {
        lyricsJob?.cancel()
        lyrics = LyricsState.Loading
        lyricsJob = scope.launch {
            val txt = runCatching { withContext(Dispatchers.Default) { platform.readLyrics(t) } }.getOrNull()
            lyrics = when {
                txt.isNullOrBlank() -> LyricsState.None
                else -> Lrc.parse(txt)?.let { LyricsState.Synced(it) } ?: LyricsState.Plain(txt.trim())
            }
        }
    }

    /** Busca la letra de la canción actual en LRCLIB cuando no hay letra local. */
    fun fetchOnlineLyrics() {
        val t = current ?: return
        lyricsJob?.cancel()
        lyrics = LyricsState.Loading
        lyricsJob = scope.launch {
            val result = runCatching { withContext(Dispatchers.Default) { platform.fetchOnlineLyrics(t) } }
            if (current?.id != t.id) return@launch
            result.fold(
                onSuccess = { txt ->
                    lyrics = when {
                        txt.isNullOrBlank() -> LyricsState.NotFound("No se encontraron letras en LRCLIB para esta canción.")
                        else -> Lrc.parse(txt)?.let { LyricsState.Synced(it) } ?: LyricsState.Plain(txt.trim())
                    }
                    noteLyricsViewed()
                },
                onFailure = {
                    lyrics = LyricsState.NotFound("No se pudo conectar con LRCLIB. Comprueba tu conexión.")
                },
            )
        }
    }

    fun noteLyricsViewed() {
        val t = current ?: return
        if (lyrics is LyricsState.Synced && lyricsCountedFor != t.id) {
            lyricsCountedFor = t.id
            bumpCounter("lyrics")
            checkAchievements()
        }
    }

    fun noteMiniUsed() { bumpCounter("mini"); checkAchievements() }

    // ───────────────────────── Gamificación ─────────────────────────

    val levelInfo: LevelInfo get() = Levels.info(profile.xp)

    fun setTheme(id: String) {
        if (settings.themeId == id) return
        updateSettings { it.copy(themeId = id, accentHue = -1f) }
        bumpCounter("theme")
        checkAchievements()
    }

    private fun bumpCounter(key: String, by: Long = 1) {
        val c = profile.counters.toMutableMap()
        c[key] = (c[key] ?: 0L) + by
        profile = profile.copy(counters = c)
        save("profile")
    }

    fun addXp(amount: Int) {
        if (amount <= 0) return
        val before = Levels.info(profile.xp).level
        profile = profile.copy(xp = profile.xp + amount)
        val after = Levels.info(profile.xp).level
        if (after > before) {
            val t = Levels.title(after)
            toast("🎉", "¡Nivel $after alcanzado!", "${t.emoji} ${t.jp} · ${t.es}", 1)
            Themes.all.filter { it.unlockLevel in (before + 1)..after }.forEach {
                toast("青", "Tema desbloqueado", "${it.name} · ${it.jp}", 2)
            }
            checkAchievements()
        }
        save("profile")
    }

    private var checkingAchievements = false

    fun checkAchievements() {
        if (checkingAchievements) return
        checkingAchievements = true
        try {
            val ctx = Achievements.build(events, user, playlists.size, tracks.size, profile)
            for (a in Achievements.all) {
                if (a.id in profile.unlocked) continue
                if (a.progress(ctx) >= a.target) {
                    profile = profile.copy(unlocked = profile.unlocked + (a.id to nowMs()))
                    toast(a.emoji, "Logro desbloqueado · ${a.tier.label}", "${a.title} (+${a.xp} XP)", 1)
                    addXp(a.xp)
                }
            }
            save("profile")
        } finally {
            checkingAchievements = false
        }
    }

    fun missions(): List<MissionProgress> = Missions.progress(events, profile, liveListenedMs)

    fun checkMissions() {
        val key = dateKey()
        if (profile.missionsDate != key) profile = profile.copy(missionsDate = key, missionsDone = emptyList())
        for (mp in missions()) {
            if (mp.done && mp.mission.id !in profile.missionsDone) {
                profile = profile.copy(missionsDone = profile.missionsDone + mp.mission.id)
                toast(mp.mission.emoji, "¡Misión diaria completada!", "${mp.mission.text} (+${mp.mission.xp} XP)", 2)
                addXp(mp.mission.xp)
            }
        }
        save("profile")
    }

    fun todayListenedMs(): Long {
        val d = today()
        return events.filter { localDate(it.at) == d }.sumOf { it.listenedMs } + liveListenedMs
    }

    fun resetStats() {
        events = emptyList()
        user.keys.toList().forEach { k -> user[k] = user[k]!!.copy(playCount = 0, skipCount = 0, lastPlayed = 0, listenedMs = 0) }
        save("events"); save("user")
        toast("🧹", "Estadísticas reiniciadas", "Tu nivel y logros se conservan")
    }

    // ───────────────────────── Descargas (yt-dlp) ─────────────────────────

    private fun refreshDownloader() {
        ytdlpInstalled = platform.downloader.isToolInstalled()
        hasCookies = platform.downloader.hasCookies()
        if (ytdlpInstalled) scope.launch { ytdlpVersion = platform.downloader.toolVersion() } else ytdlpVersion = null
    }

    fun installYtdlp() {
        if (ytdlpBusy) return
        ytdlpBusy = true; ytdlpProgress = 0f
        scope.launch {
            val r = platform.downloader.installTool { ytdlpProgress = it }
            ytdlpBusy = false
            r.onSuccess { refreshDownloader(); toast("⬇️", "yt-dlp instalado", "Versión $it") }
                .onFailure { toast("⚠️", "No se pudo instalar yt-dlp", it.message ?: "", 2) }
        }
    }

    fun updateYtdlp() {
        if (ytdlpBusy) return
        ytdlpBusy = true; ytdlpProgress = 0f
        scope.launch {
            val r = platform.downloader.updateTool()
            ytdlpBusy = false
            r.onSuccess { ytdlpVersion = it; toast("🔄", "yt-dlp al día", "Versión $it") }
                .onFailure { toast("⚠️", "No se pudo actualizar yt-dlp", it.message ?: "", 2) }
        }
    }

    fun importCookies() {
        when (platform.downloader.importCookies()) {
            true -> { hasCookies = true; toast("🔐", "Cookies cargadas", "Ya puedes descargar") }
            false -> toast("⚠️", "Archivo no válido", "No parece un cookies.txt en formato Netscape", 2)
            null -> Unit
        }
    }

    fun removeCookies() {
        platform.downloader.removeCookies()
        hasCookies = false
    }

    /** Devuelve un mensaje de error para mostrar en la interfaz, o null si todo salió bien. */
    fun enqueueDownloads(raw: String, format: DownloadFormat, folder: String, playlist: Boolean): String? {
        if (!ytdlpInstalled) return "Primero descarga yt-dlp."
        if (!hasCookies) return "Carga tu archivo cookies.txt para poder descargar."
        if (folder.isBlank()) return "Elige una carpeta de destino."
        val urls = raw.split(Regex("\\s+")).map { it.trim() }.filter { it.startsWith("http://") || it.startsWith("https://") }.distinct()
        if (urls.isEmpty()) return "Pega al menos un enlace que empiece por http:// o https://."
        if (urls.size > 50) return "Máximo 50 enlaces por vez."
        urls.forEach { url ->
            val item = DownloadItem(
                id = "${nowMs()}-${++downloadSeq}", url = url, format = format.id, folder = folder,
                playlist = playlist, createdAt = nowMs(),
            )
            downloads.add(0, item)
            startDownloadJob(item.id)
        }
        save("downloads")
        return null
    }

    private fun patchDownload(id: String, persist: Boolean = false, transform: (DownloadItem) -> DownloadItem) {
        val i = downloads.indexOfFirst { it.id == id }
        if (i < 0) return
        downloads[i] = transform(downloads[i])
        if (persist) save("downloads")
    }

    private fun startDownloadJob(id: String) {
        val job = scope.launch {
            try {
                downloadGate.withLock {
                    val item = downloads.firstOrNull { it.id == id } ?: return@withLock
                    patchDownload(id, persist = true) { it.copy(status = DownloadStatus.DOWNLOADING, progress = 0f, error = null, speed = "", eta = "") }
                    toast("⬇️", "Descarga iniciada", item.url)
                    val req = DownloadRequest(item.url, DownloadFormat.byId(item.format), item.folder, item.playlist)
                    val result = platform.downloader.download(req) { ev -> scope.launch { onDownloadEvent(id, ev) } }
                    if (id in cancelRequested) throw CancellationException("cancelada por el usuario")
                    result.onSuccess { files -> finishDownload(id, files) }
                        .onFailure { e -> failDownload(id, e.message ?: "Error desconocido") }
                }
            } catch (e: CancellationException) {
                patchDownload(id, persist = true) { it.copy(status = DownloadStatus.CANCELLED, speed = "", eta = "", finishedAt = nowMs()) }
                throw e
            } finally {
                cancelRequested.remove(id)
                downloadJobs.remove(id)
            }
        }
        downloadJobs[id] = job
    }

    private fun onDownloadEvent(id: String, ev: DownloadEvent) {
        patchDownload(id) { d ->
            if (!d.active) d else when (ev) {
                is DownloadEvent.Title -> d.copy(title = ev.title, itemIndex = ev.index, itemCount = ev.count)
                is DownloadEvent.Progress -> d.copy(status = DownloadStatus.DOWNLOADING, progress = ev.fraction, speed = ev.speed, eta = ev.eta)
                DownloadEvent.Processing -> d.copy(status = DownloadStatus.PROCESSING, progress = 1f, speed = "", eta = "")
                is DownloadEvent.Output -> d.copy(filePath = ev.path)
            }
        }
    }

    private suspend fun finishDownload(id: String, files: List<String>) {
        patchDownload(id, persist = true) {
            it.copy(
                status = DownloadStatus.DONE, progress = 1f, speed = "", eta = "", finishedAt = nowMs(),
                filePath = files.lastOrNull() ?: it.filePath,
                title = it.title.ifBlank { files.lastOrNull()?.let { f -> java.io.File(f).nameWithoutExtension } ?: it.url },
            )
        }
        val d = downloads.firstOrNull { it.id == id }
        val label = d?.title?.ifBlank { d.url } ?: ""
        toast("✅", "Descarga completada", label)
        systemNotifier?.invoke("Descarga completada", label)
        // Añadir a la biblioteca solo lo que cayó en una carpeta ya registrada.
        val inLibrary = files.filter { f -> settings.folders.any { f.startsWith(it, ignoreCase = true) } }
        if (inLibrary.isNotEmpty()) {
            val read = withContext(Dispatchers.Default) { platform.readPaths(inLibrary) }
            if (read.isNotEmpty()) {
                replaceLibrary((tracks.filterNot { t -> read.any { it.id == t.id } } + read).distinctBy { it.id })
                save("library")
            }
        } else if (files.isEmpty()) rescan()
    }

    private fun failDownload(id: String, message: String) {
        patchDownload(id, persist = true) { it.copy(status = DownloadStatus.ERROR, error = message, speed = "", eta = "", finishedAt = nowMs()) }
        toast("⚠️", "Falló la descarga", message, 2)
        systemNotifier?.invoke("Falló la descarga", message)
    }

    fun cancelDownload(id: String) {
        val job = downloadJobs[id] ?: return
        cancelRequested.add(id)
        job.cancel()
    }

    fun retryDownload(id: String) {
        val d = downloads.firstOrNull { it.id == id } ?: return
        if (d.active) return
        patchDownload(id, persist = true) { it.copy(status = DownloadStatus.QUEUED, progress = 0f, error = null, speed = "", eta = "", finishedAt = 0) }
        startDownloadJob(id)
    }

    fun removeDownload(id: String) {
        cancelDownload(id)
        downloads.removeAll { it.id == id }
        save("downloads")
    }

    fun clearFinishedDownloads() {
        downloads.removeAll { !it.active }
        save("downloads")
    }

    // ───────────────────────── Toasts ─────────────────────────

    fun toast(emoji: String, title: String, message: String, accent: Int = 0) {
        if (!settings.notifications && accent == 0) return
        val t = Toast(++toastSeq, emoji, title, message, accent)
        toasts.add(t)
        while (toasts.size > 4) toasts.removeAt(0)
        scope.launch {
            delay(4800)
            toasts.remove(t)
        }
    }

    // ───────────────────────── Atajos de teclado ─────────────────────────

    fun handleKey(e: KeyEvent): Boolean {
        if (e.type != KeyEventType.KeyDown) return false
        val ctrl = e.isCtrlPressed
        if (!ctrl && ui.textFocused) {
            if (e.key == Key.Escape) { ui.back(); return true }
            return false
        }
        when {
            ctrl && e.key == Key.F -> { ui.go(Screen.Search); runCatching { ui.searchFocus.requestFocus() }; return true }
            ctrl && e.key == Key.DirectionRight -> { next(); return true }
            ctrl && e.key == Key.DirectionLeft -> { previous(); return true }
            ctrl && e.key == Key.DirectionUp -> { setVolume(settings.volume + 0.05f); return true }
            ctrl && e.key == Key.DirectionDown -> { setVolume(settings.volume - 0.05f); return true }
            ctrl && e.key == Key.S -> { toggleShuffle(); return true }
            ctrl && e.key == Key.R -> { cycleRepeat(); return true }
            ctrl && e.key == Key.L -> { ui.togglePanel(RightPanel.Lyrics); return true }
            ctrl && e.key == Key.Q -> { ui.togglePanel(RightPanel.Queue); return true }
            ctrl && e.key == Key.E -> { ui.eqOpen = !ui.eqOpen; return true }
            ctrl && e.key == Key.M -> { miniMode = !miniMode; if (miniMode) noteMiniUsed(); return true }
            ctrl && e.key == Key.D -> { current?.let { toggleFavorite(it.id) }; return true }
            ctrl && e.isShiftPressed && e.key == Key.N -> { ui.dialog = DialogState.NewPlaylist(); return true }
            ctrl && e.key == Key.O -> { addFilesDialog(); return true }
            e.key == Key.Spacebar -> { togglePlay(); return true }
            e.key == Key.MediaPlayPause -> { handleMediaCommand(MediaCommand.TOGGLE); return true }
            e.key == Key.MediaPlay -> { handleMediaCommand(MediaCommand.PLAY); return true }
            e.key == Key.MediaPause -> { handleMediaCommand(MediaCommand.PAUSE); return true }
            e.key == Key.MediaStop -> { handleMediaCommand(MediaCommand.STOP); return true }
            e.key == Key.MediaNext -> { handleMediaCommand(MediaCommand.NEXT); return true }
            e.key == Key.MediaPrevious -> { handleMediaCommand(MediaCommand.PREVIOUS); return true }
            e.key == Key.DirectionRight -> { seekBy(5000); return true }
            e.key == Key.DirectionLeft -> { seekBy(-5000); return true }
            e.key == Key.F11 -> { ui.nowPlayingOpen = !ui.nowPlayingOpen; return true }
            e.key == Key.Escape -> { if (ui.dialog != null) ui.dialog = null else if (ui.eqOpen) ui.eqOpen = false else ui.back(); return true }
        }
        return false
    }
}
