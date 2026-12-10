package com.aoimelody.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontFamily
import com.aoimelody.model.Track

@Immutable
data class AoiFonts(
    val sans: FontFamily = FontFamily.Default,
    val jp: FontFamily = FontFamily.Default,
    val script: FontFamily = FontFamily.Default,
    val glyph: FontFamily = FontFamily.Default,
)

/** Motor de audio independiente de la plataforma. */
interface AudioEngine {
    var listener: AudioListener?
    fun load(path: String, startMs: Long = 0, autoPlay: Boolean = true)
    fun play()
    fun pause()
    fun stop()
    fun seekTo(ms: Long)
    fun positionMs(): Long
    fun setPlaybackRate(rate: Float)
    fun setVolume(volume: Float)
    fun setEqualizer(enabled: Boolean, gainsDb: FloatArray, preampDb: Float)
    /** Rellena [out] con magnitudes 0..1 en bandas logarítmicas. */
    fun spectrum(out: FloatArray)
    fun release()
}

interface AudioListener {
    fun onEnded()
    fun onError(message: String)
}

enum class MediaCommand { PLAY, PAUSE, TOGGLE, STOP, NEXT, PREVIOUS }

/** Servicios que dependen del sistema operativo (archivos, diálogos, audio, imágenes). */
interface PlatformServices {
    val audio: AudioEngine
    /** Descargas de música con yt-dlp. */
    val downloader: DownloaderService
    val supportedExtensions: Set<String>
    /** Icono de la aplicación. */
    val appIcon: ImageBitmap
    /** Tipografías del sistema de diseño AoiMelody. */
    val fonts: AoiFonts get() = AoiFonts()

    suspend fun scanLibrary(
        folders: List<String>,
        known: Map<String, Track>,
        onProgress: (done: Int, total: Int, current: String) -> Unit,
    ): List<Track>

    /** Lee archivos sueltos o carpetas (arrastrar y soltar). */
    suspend fun readPaths(paths: List<String>): List<Track>

    fun isDirectory(path: String): Boolean
    fun readStore(name: String): String?
    fun writeStore(name: String, content: String)

    fun cachedArtwork(path: String, maxSize: Int): ImageBitmap?
    suspend fun loadArtwork(path: String, maxSize: Int): ImageBitmap?
    suspend fun readLyrics(track: Track): String?
    suspend fun fetchOnlineLyrics(track: Track): String? = null

    fun pickFolder(): String?
    fun pickAudioFiles(): List<String>
    fun pickImageFile(): String? = null
    fun saveTextFile(suggestedName: String, content: String): Boolean
    /** Devuelve (nombre, rutas absolutas) de una playlist M3U elegida por el usuario. */
    fun importM3u(): Pair<String, List<String>>?
    fun revealInExplorer(path: String)

    fun startMediaBridge(onCommand: (MediaCommand) -> Unit) {}
    fun updateMediaSession(playing: Boolean, track: Track?) {}
    fun stopMediaBridge() {}
}

/** Controles de ventana personalizados (barra de título propia). */
class WindowChrome(
    val dragArea: @Composable (modifier: Modifier, content: @Composable () -> Unit) -> Unit,
    val minimize: () -> Unit,
    val toggleMaximize: () -> Unit,
    val close: () -> Unit,
    val isMaximized: () -> Boolean,
)

val LocalPlatform = staticCompositionLocalOf<PlatformServices> { error("Sin plataforma") }
