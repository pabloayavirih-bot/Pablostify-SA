package org.ucb.pablostify.music.domain.model
import kotlinx.serialization.Serializable

@Serializable data class Playlist(val id: String, val name: String, val trackIds: List<String> = emptyList())
@Serializable data class LibraryData(val playlists: List<Playlist> = emptyList(), val recentIds: List<String> = emptyList())
@Serializable data class LibraryBackup(val library: LibraryData = LibraryData(), val tracks: List<Track> = emptyList(), val version: Int = 1)
enum class RepeatMode { OFF, ALL, ONE }
data class PlaybackState(val queue: List<Track> = emptyList(), val index: Int = 0,
    val playing: Boolean = false, val preparing: Boolean = false, val position: Int = 0,
    val duration: Int = 0, val shuffle: Boolean = false, val repeat: RepeatMode = RepeatMode.OFF,
    val sleepRemaining: Int = 0, val error: String? = null) {
    val current: Track? get() = queue.getOrNull(index)
}
