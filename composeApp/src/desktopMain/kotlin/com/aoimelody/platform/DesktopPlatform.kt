package com.aoimelody.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import com.aoimelody.audio.JavaSoundEngine
import com.aoimelody.core.AoiFonts
import com.aoimelody.core.AudioEngine
import com.aoimelody.core.MediaCommand
import com.aoimelody.core.PlatformServices
import com.aoimelody.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.skia.Data
import org.jetbrains.skia.Image
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import org.jetbrains.skia.svg.SVGDOM
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.Charset
import java.security.MessageDigest
import java.time.Duration
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.atomic.AtomicInteger
import javax.swing.JFileChooser

class DesktopPlatform : PlatformServices {
    override val audio: AudioEngine = JavaSoundEngine()
    override val supportedExtensions = com.aoimelody.audio.Ffmpeg.javaSoundExtensions + com.aoimelody.audio.Ffmpeg.extraExtensions
    override val appIcon: ImageBitmap by lazy {
        val svgBytes = DesktopPlatform::class.java.getResourceAsStream("/app-icon-dark.svg")?.use { it.readBytes() }
        if (svgBytes != null) {
            val dom = SVGDOM(Data.makeFromBytes(svgBytes))
            val size = 256
            dom.setContainerSize(size.toFloat(), size.toFloat())
            val surface = Surface.makeRasterN32Premul(size, size)
            dom.render(surface.canvas)
            surface.makeImageSnapshot().toComposeImageBitmap()
        } else {
            val bytes = DesktopPlatform::class.java.getResourceAsStream("/aoi_icon.png")!!.use { it.readBytes() }
            Image.makeFromEncoded(bytes).toComposeImageBitmap()
        }
    }
    override val fonts: AoiFonts by lazy {
        AoiFonts(
            sans = FontFamily(
                Font(resource = "fonts/Oxygen-Light.ttf", weight = FontWeight.Light),
                Font(resource = "fonts/Oxygen-Regular.ttf", weight = FontWeight.Normal),
                Font(resource = "fonts/Oxygen-Bold.ttf", weight = FontWeight.SemiBold),
                Font(resource = "fonts/Oxygen-Bold.ttf", weight = FontWeight.Bold),
                Font(resource = "fonts/Oxygen-Bold.ttf", weight = FontWeight.ExtraBold),
                Font(resource = "fonts/Oxygen-Bold.ttf", weight = FontWeight.Black),
            ),
            jp = FontFamily(
                Font(resource = "fonts/KaiseiDecol-Regular.ttf", weight = FontWeight.Normal),
                Font(resource = "fonts/KaiseiDecol-Medium.ttf", weight = FontWeight.Medium),
                Font(resource = "fonts/KaiseiDecol-Bold.ttf", weight = FontWeight.Bold),
                Font(resource = "fonts/KaiseiDecol-Bold.ttf", weight = FontWeight.ExtraBold),
                Font(resource = "fonts/KaiseiDecol-Bold.ttf", weight = FontWeight.Black),
            ),
            script = FontFamily(
                Font(resource = "fonts/DancingScript-Bold.ttf", weight = FontWeight.Bold),
            ),
            glyph = FontFamily(
                Font(resource = "fonts/Stick-Regular.ttf", weight = FontWeight.Normal),
            ),
        )
    }

    val dataDir: File = File(System.getenv("APPDATA") ?: System.getProperty("user.home"), "AoiMelody").apply { mkdirs() }
    override val downloader: com.aoimelody.core.DownloaderService = YtDlpDownloader(dataDir)
    private val artDir = File(dataDir, "art").apply { mkdirs() }
    private val lyricsCacheDir = File(dataDir, "lyrics").apply { mkdirs() }
    private val metadata = MetadataReader(artDir)
    private val httpClient: HttpClient by lazy {
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build()
    }

    private val artCache = object : LinkedHashMap<String, ImageBitmap>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?) = size > 400
    }

    // ─────────── Biblioteca ───────────

    override suspend fun scanLibrary(
        folders: List<String>,
        known: Map<String, Track>,
        onProgress: (Int, Int, String) -> Unit,
    ): List<Track> = withContext(Dispatchers.IO) {
        val files = folders.flatMap { root -> listAudio(File(root)) }.distinctBy { it.absolutePath.lowercase() }
        val total = files.size
        onProgress(0, total, "")
        val done = AtomicInteger(0)
        val now = System.currentTimeMillis()
        val sem = Semaphore(6)
        coroutineScope {
            files.map { f ->
                async {
                    sem.withPermit {
                        val k = known[f.absolutePath]
                        val t = if (k != null && k.lastModified == f.lastModified() && k.fileSize == f.length()) k
                        else runCatching { metadata.read(f, now).copy(addedAt = k?.addedAt ?: now) }.getOrNull()
                        val d = done.incrementAndGet()
                        if (d % 8 == 0 || d == total) onProgress(d, total, f.name)
                        t
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    private fun listAudio(root: File): List<File> {
        if (!root.exists()) return emptyList()
        if (root.isFile) return if (root.extension.lowercase() in supportedExtensions) listOf(root) else emptyList()
        return root.walkTopDown()
            .onEnter { d -> !d.name.startsWith("$") && !d.name.startsWith(".") }
            .filter { it.isFile && it.extension.lowercase() in supportedExtensions }
            .toList()
    }

    override suspend fun readPaths(paths: List<String>): List<Track> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        paths.flatMap { listAudio(File(it)) }.mapNotNull { runCatching { metadata.read(it, now) }.getOrNull() }
    }

    override fun isDirectory(path: String) = File(path).isDirectory

    // ─────────── Almacenamiento ───────────

    override fun readStore(name: String): String? = File(dataDir, name).takeIf { it.exists() }?.readText(Charsets.UTF_8)

    override fun writeStore(name: String, content: String) {
        runCatching {
            val target = File(dataDir, name)
            val tmp = File(dataDir, "$name.tmp")
            tmp.writeText(content, Charsets.UTF_8)
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        }
    }

    // ─────────── Imágenes ───────────

    override fun cachedArtwork(path: String, maxSize: Int): ImageBitmap? = synchronized(artCache) { artCache["$maxSize|$path"] }

    override suspend fun loadArtwork(path: String, maxSize: Int): ImageBitmap? {
        cachedArtwork(path, maxSize)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val bytes = File(path).readBytes()
                val img = Image.makeFromEncoded(bytes)
                val scaled = if (img.width > maxSize || img.height > maxSize) {
                    val ratio = maxSize.toFloat() / maxOf(img.width, img.height)
                    val w = (img.width * ratio).toInt().coerceAtLeast(1)
                    val h = (img.height * ratio).toInt().coerceAtLeast(1)
                    val surface = Surface.makeRasterN32Premul(w, h)
                    surface.canvas.drawImageRect(img, Rect.makeWH(w.toFloat(), h.toFloat()))
                    surface.makeImageSnapshot().also { img.close() }
                } else img
                val bmp = scaled.toComposeImageBitmap()
                synchronized(artCache) { artCache["$maxSize|$path"] = bmp }
                bmp
            }.getOrNull()
        }
    }

    // ─────────── Letras ───────────

    override suspend fun readLyrics(track: Track): String? = withContext(Dispatchers.IO) {
        val f = File(track.path)
        val dir = f.parentFile
        val base = f.nameWithoutExtension
        val candidates = listOf(File(dir, "$base.lrc"), File(dir, "$base.LRC"), File(File(dir, "lyrics"), "$base.lrc"), File(dir, "$base.txt"))
        candidates.firstOrNull { it.exists() }?.let { return@withContext readTextSmart(it) }
        metadata.readEmbeddedLyrics(f)?.let { return@withContext it }
        cachedLyricsFile(track).takeIf { it.exists() }?.let { readTextSmart(it) }
    }

    override suspend fun fetchOnlineLyrics(track: Track): String? = withContext(Dispatchers.IO) {
        val title = track.title.trim()
        if (title.isBlank()) return@withContext null
        val artist = track.artist.trim()
        val album = track.album.trim()
        val durSec = (track.durationMs / 1000L).takeIf { it > 0 }

        fun enc(v: String) = URLEncoder.encode(v, Charsets.UTF_8)
        fun get(url: String): Pair<Int, String> {
            val req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", "AoiMelody/1.0 (https://github.com/aoimelody)")
                .GET()
                .build()
            val resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(Charsets.UTF_8))
            return resp.statusCode() to resp.body()
        }

        fun extractLyrics(obj: JsonObject): String? {
            val synced = obj["syncedLyrics"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
            if (synced != null) return synced
            return obj["plainLyrics"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
        }

        // 1) Coincidencia exacta/directa con /api/get cuando hay artista
        if (artist.isNotBlank()) {
            val params = buildString {
                append("track_name=").append(enc(title))
                append("&artist_name=").append(enc(artist))
                if (album.isNotBlank()) append("&album_name=").append(enc(album))
                if (durSec != null) append("&duration=").append(durSec)
            }
            val (code, body) = get("https://lrclib.net/api/get?$params")
            if (code == 200) {
                val obj = Json.parseToJsonElement(body).jsonObject
                extractLyrics(obj)?.let { lrc ->
                    cachedLyricsFile(track).writeText(lrc, Charsets.UTF_8)
                    return@withContext lrc
                }
            }
        }

        // 2) Búsqueda flexible con /api/search
        val searchParams = if (artist.isNotBlank()) {
            "track_name=${enc(title)}&artist_name=${enc(artist)}"
        } else {
            "q=${enc(title)}"
        }
        val (searchCode, searchBody) = get("https://lrclib.net/api/search?$searchParams")
        if (searchCode == 200) {
            val items = Json.parseToJsonElement(searchBody).jsonArray.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
            val best = items.sortedWith(
                compareByDescending<JsonObject> { !it["syncedLyrics"]?.jsonPrimitive?.contentOrNull.isNullOrBlank() }
                    .thenBy { obj ->
                        val d = obj["duration"]?.jsonPrimitive?.doubleOrNull
                        if (durSec != null && d != null) kotlin.math.abs(d - durSec) else 9999.0
                    },
            ).firstNotNullOfOrNull { extractLyrics(it) }
            if (best != null) {
                cachedLyricsFile(track).writeText(best, Charsets.UTF_8)
                return@withContext best
            }
        }
        null
    }

    private fun cachedLyricsFile(track: Track): File {
        val digest = MessageDigest.getInstance("SHA-1").digest(track.id.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        return File(lyricsCacheDir, "$hex.lrc")
    }

    private fun readTextSmart(f: File): String {
        val bytes = f.readBytes()
        val utf8 = String(bytes, Charsets.UTF_8)
        if (!utf8.contains('�')) return utf8.removePrefix("﻿")
        return runCatching { String(bytes, Charset.forName("Shift_JIS")) }.getOrDefault(utf8)
    }

    // ─────────── Diálogos ───────────

    override fun pickFolder(): String? {
        val chooser = JFileChooser().apply {
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
            dialogTitle = "Elige una carpeta de música"
            isAcceptAllFileFilterUsed = false
            currentDirectory = File(System.getProperty("user.home"), "Music").takeIf { it.exists() } ?: File(System.getProperty("user.home"))
        }
        return if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) chooser.selectedFile?.absolutePath else null
    }

    override fun pickAudioFiles(): List<String> {
        val d = FileDialog(null as Frame?, "Abrir archivos de audio", FileDialog.LOAD)
        d.isMultipleMode = true
        d.file = supportedExtensions.joinToString(";") { "*.$it" }
        d.isVisible = true
        return d.files?.map { it.absolutePath } ?: emptyList()
    }

    override fun pickImageFile(): String? {
        val d = FileDialog(null as Frame?, "Elegir imagen de fondo", FileDialog.LOAD)
        d.file = "*.png;*.jpg;*.jpeg;*.webp;*.bmp"
        d.isVisible = true
        val dir = d.directory ?: return null
        val name = d.file ?: return null
        return File(dir, name).absolutePath
    }

    override fun saveTextFile(suggestedName: String, content: String): Boolean {
        val d = FileDialog(null as Frame?, "Guardar", FileDialog.SAVE)
        d.file = suggestedName.replace(Regex("""[\\/:*?"<>|]"""), "_")
        d.isVisible = true
        val dir = d.directory ?: return false
        val name = d.file ?: return false
        return runCatching { File(dir, name).writeText(content, Charsets.UTF_8); true }.getOrDefault(false)
    }

    override fun importM3u(): Pair<String, List<String>>? {
        val d = FileDialog(null as Frame?, "Importar playlist M3U", FileDialog.LOAD)
        d.file = "*.m3u;*.m3u8"
        d.isVisible = true
        val dir = d.directory ?: return null
        val name = d.file ?: return null
        val f = File(dir, name)
        val text = if (f.extension.lowercase() == "m3u8") f.readText(Charsets.UTF_8) else readTextSmart(f)
        val paths = text.lineSequence().map { it.trim().removePrefix("﻿") }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .map { p -> File(p).let { if (it.isAbsolute) it else File(f.parentFile, p) }.absoluteFile.normalize() }
            .filter { it.exists() }
            .map { it.absolutePath }
            .toList()
        return f.nameWithoutExtension to paths
    }

    override fun revealInExplorer(path: String) {
        runCatching { ProcessBuilder("explorer.exe", "/select,", path).start() }
    }

    // ─────────── Controles multimedia del sistema (SMTC + teclas globales) ───────────

    private var mediaProcess: Process? = null
    private var mediaWriter: java.io.BufferedWriter? = null
    private var lastMediaTrackId: String? = null

    override fun startMediaBridge(onCommand: (MediaCommand) -> Unit) {
        if (mediaProcess != null) return
        val scriptBytes = DesktopPlatform::class.java.getResourceAsStream("/native/aoi_smtc.ps1")?.use { it.readBytes() } ?: return
        val binDir = File(dataDir, "bin").apply { mkdirs() }
        val scriptFile = File(binDir, "aoi_smtc.ps1")
        runCatching { scriptFile.writeBytes(scriptBytes) }.onFailure { return }

        runCatching {
            val proc = ProcessBuilder(
                "powershell.exe",
                "-NoProfile",
                "-ExecutionPolicy", "Bypass",
                "-WindowStyle", "Hidden",
                "-File", scriptFile.absolutePath,
            )
                .redirectErrorStream(false)
                .start()
            mediaProcess = proc
            mediaWriter = proc.outputStream.bufferedWriter(Charsets.UTF_8)
            Thread({
                runCatching {
                    proc.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                        while (true) {
                            val line = reader.readLine() ?: break
                            val cmd = when (line.trim()) {
                                "play" -> MediaCommand.PLAY
                                "pause" -> MediaCommand.PAUSE
                                "toggle" -> MediaCommand.TOGGLE
                                "stop" -> MediaCommand.STOP
                                "next" -> MediaCommand.NEXT
                                "previous" -> MediaCommand.PREVIOUS
                                else -> null
                            }
                            if (cmd != null) onCommand(cmd)
                        }
                    }
                }
            }, "AoiMediaBridge-Reader").apply {
                isDaemon = true
                start()
            }
        }
    }

    @Synchronized
    override fun updateMediaSession(playing: Boolean, track: Track?) {
        val w = mediaWriter ?: return
        runCatching {
            if (track != null && track.id != lastMediaTrackId) {
                lastMediaTrackId = track.id
                fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ')
                w.write("META:${clean(track.title)}\t${clean(track.artistName)}\t${clean(track.albumName)}\t${clean(track.artPath ?: "")}")
                w.newLine()
            }
            val status = when {
                track == null -> "Stopped"
                playing -> "Playing"
                else -> "Paused"
            }
            w.write("STATUS:$status")
            w.newLine()
            w.flush()
        }
    }

    @Synchronized
    override fun stopMediaBridge() {
        runCatching {
            mediaWriter?.apply {
                write("QUIT")
                newLine()
                flush()
                close()
            }
        }
        mediaWriter = null
        mediaProcess?.destroy()
        mediaProcess = null
    }
}
