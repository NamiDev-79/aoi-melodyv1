package com.aoimelody.model

import kotlinx.serialization.Serializable

/** Pista de audio local. El id es la ruta absoluta del archivo. */
@Serializable
data class Track(
    val id: String,
    val title: String,
    val artist: String = "",
    val album: String = "",
    val albumArtist: String = "",
    val genre: String = "",
    val year: Int = 0,
    val trackNo: Int = 0,
    val discNo: Int = 0,
    val durationMs: Long = 0,
    val bitrate: Int = 0,
    val sampleRate: Int = 0,
    val format: String = "",
    val artPath: String? = null,
    val folder: String = "",
    val fileSize: Long = 0,
    val lastModified: Long = 0,
    val addedAt: Long = 0,
) {
    val path: String get() = id
    val artistName: String get() = artist.ifBlank { "Artista desconocido" }
    val albumName: String get() = album.ifBlank { "Sin álbum" }
    val albumArtistName: String get() = albumArtist.ifBlank { artistName }
    val albumKey: String get() = (albumArtistName + "|" + albumName).lowercase()
    val genreName: String get() = genre.ifBlank { "Sin género" }
}

/** Datos del usuario por pista (sobreviven a los re-escaneos). */
@Serializable
data class TrackUser(
    val favorite: Boolean = false,
    val rating: Int = 0,
    val playCount: Int = 0,
    val skipCount: Int = 0,
    val lastPlayed: Long = 0,
    val listenedMs: Long = 0,
)

@Serializable
data class Playlist(
    val id: String,
    val name: String,
    val trackIds: List<String> = emptyList(),
    val createdAt: Long = 0,
    val emoji: String = "🎵",
)

/** Un evento de escucha, usado para estadísticas y gamificación. */
@Serializable
data class PlayEvent(
    val trackId: String,
    val at: Long,
    val listenedMs: Long,
    val completed: Boolean,
    val artist: String = "",
    val album: String = "",
    val genre: String = "",
    val title: String = "",
)

@Serializable
enum class RepeatMode { OFF, ALL, ONE }

@Serializable
data class Settings(
    val themeId: String = "aoi",
    val accentHue: Float = -1f,
    val sakura: Boolean = false,
    val petalCount: Int = 22,
    val animatedBackground: Boolean = false,
    val artBackdrop: Boolean = true,
    val visualizerStyle: Int = 0,
    val nowPlayingStyle: Int = 0,
    val uiScale: Float = 1f,
    val folders: List<String> = emptyList(),
    val volume: Float = 0.8f,
    val playbackRate: Float = 1f,
    val shuffle: Boolean = false,
    val repeat: RepeatMode = RepeatMode.OFF,
    val eqEnabled: Boolean = false,
    val eqGains: List<Float> = List(10) { 0f },
    val eqPreamp: Float = 0f,
    val eqPreset: String = "Plano",
    val lastTrackId: String? = null,
    val lastPositionMs: Long = 0,
    val lastQueue: List<String> = emptyList(),
    val closeToTray: Boolean = false,
    val notifications: Boolean = true,
    val onboarded: Boolean = false,
    val showVisualizerInBar: Boolean = true,
    val downloadFormat: String = "m4a",
    val downloadFolder: String = "",
    val customBgPath: String = "",
    val customBgOpacity: Float = 0.35f,
    val customBgBlur: Float = 18f,
    val customBgDim: Float = 0.40f,
    val customBgTint: Float = 0.15f,
    val customBgScale: Int = 0,
)

@Serializable
data class Profile(
    val name: String = "",
    val petId: String = "neko",
    val xp: Long = 0,
    val unlocked: Map<String, Long> = emptyMap(),
    val missionsDate: String = "",
    val missionsDone: List<String> = emptyList(),
    val counters: Map<String, Long> = emptyMap(),
    val createdAt: Long = 0,
)

@Serializable
data class LibraryFile(val tracks: List<Track> = emptyList())
