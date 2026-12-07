package org.ucb.pablostify.music.presentation.viewmodel
import org.ucb.pablostify.music.domain.model.*

enum class Destination { HOME, SEARCH, LIBRARY, FAVORITES, SETTINGS, COLLECTION, PLAYLISTS, PLAYLIST, QUEUE, ACCOUNT }
data class MusicState(
    val library: LibraryData = LibraryData(), val playback: PlaybackState = PlaybackState(),
    val collectionTitle: String = "", val collectionArtist: Boolean = false, val selectedPlaylist: String? = null,
    val optionsTrack: Track? = null, val email: String? = null, val busy: Boolean = false,
    val tracks: List<Track> = emptyList(), val destination: Destination = Destination.HOME,
    val query: String = "", val current: Track? = null, val playing: Boolean = false,
    val playerExpanded: Boolean = false, val loading: Boolean = true, val message: String? = null,
    val config: MusicConfig = MusicConfig(), val catalogSynced: Boolean = false,
    val shuffle: Boolean = false, val repeat: Boolean = false,
    val progress: Float = 0f, val position: Int = 0, val duration: Int = 30,
    val grid: Boolean = false, val favoritesOnly: Boolean = false,
)
sealed interface MusicEvent {
    data class OpenAlbum(val name: String) : MusicEvent
    data class OpenArtist(val name: String) : MusicEvent
    data class OpenPlaylist(val id: String) : MusicEvent
    data class Options(val track: Track?) : MusicEvent
    data class PlayCollection(val tracks: List<Track>, val index: Int = 0) : MusicEvent
    data class CreatePlaylist(val name: String) : MusicEvent
    data class RenamePlaylist(val id: String, val name: String) : MusicEvent
    data class DeletePlaylist(val id: String) : MusicEvent
    data class AddToPlaylist(val id: String, val trackId: String) : MusicEvent
    data class RemoveFromPlaylist(val id: String, val trackId: String) : MusicEvent
    data class MovePlaylist(val id: String, val from: Int, val to: Int) : MusicEvent
    data class Enqueue(val track: Track, val next: Boolean) : MusicEvent
    data class QueueSelect(val index: Int) : MusicEvent
    data class QueueRemove(val index: Int) : MusicEvent
    data class QueueMove(val from: Int, val to: Int) : MusicEvent
    data class Sleep(val minutes: Int) : MusicEvent
    data class Login(val email: String, val password: String, val register: Boolean) : MusicEvent
    data class ResetPassword(val email: String) : MusicEvent
    data object Logout : MusicEvent
    data object Upload : MusicEvent
    data object Download : MusicEvent
    data class Message(val text: String) : MusicEvent

    data class Navigate(val destination: Destination) : MusicEvent
    data class Query(val text: String) : MusicEvent
    data class Play(val track: Track) : MusicEvent
    data class Favorite(val id: String) : MusicEvent
    data class Expand(val expanded: Boolean) : MusicEvent
    data class Seek(val fraction: Float) : MusicEvent
    data object TogglePlay : MusicEvent
    data object Next : MusicEvent
    data object Previous : MusicEvent
    data object SearchOnline : MusicEvent
    data object ToggleShuffle : MusicEvent
    data object ToggleRepeat : MusicEvent
    data object ToggleGrid : MusicEvent
    data object ToggleFilter : MusicEvent
    data class Notify(val title: String, val body: String, val denied: String) : MusicEvent
    data object DismissMessage : MusicEvent
}
