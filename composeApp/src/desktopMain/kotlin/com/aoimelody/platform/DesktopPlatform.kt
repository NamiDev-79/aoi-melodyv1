package com.aoimelody.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.aoimelody.audio.JavaSoundEngine
import com.aoimelody.core.AudioEngine
import com.aoimelody.core.PlatformServices
import com.aoimelody.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.nio.charset.Charset
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.atomic.AtomicInteger
import javax.swing.JFileChooser

class DesktopPlatform : PlatformServices {
    override val audio: AudioEngine = JavaSoundEngine()
    override val supportedExtensions = com.aoimelody.audio.Ffmpeg.javaSoundExtensions + com.aoimelody.audio.Ffmpeg.extraExtensions
    override val appIcon: ImageBitmap by lazy {
        val bytes = DesktopPlatform::class.java.getResourceAsStream("/aoi_icon.png")!!.use { it.readBytes() }
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }

    val dataDir: File = File(System.getenv("APPDATA") ?: System.getProperty("user.home"), "AoiMelody").apply { mkdirs() }
    private val artDir = File(dataDir, "art").apply { mkdirs() }
    private val metadata = MetadataReader(artDir)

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
        metadata.readEmbeddedLyrics(f)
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
}
