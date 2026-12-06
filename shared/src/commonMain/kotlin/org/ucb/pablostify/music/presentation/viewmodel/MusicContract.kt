package org.ucb.pablostify.music.presentation.viewmodel
import org.ucb.pablostify.music.domain.model.*

enum class Destination { HOME, SEARCH, LIBRARY, FAVORITES, SETTINGS }
data class MusicState(
    val tracks: List<Track> = emptyList(), val destination: Destination = Destination.HOME,
    val query: String = "", val current: Track? = null, val playing: Boolean = false,
    val playerExpanded: Boolean = false, val loading: Boolean = true, val message: String? = null,
    val config: MusicConfig = MusicConfig(), val catalogSynced: Boolean = false,
    val shuffle: Boolean = false, val repeat: Boolean = false,
    val progress: Float = 0f, val position: Int = 0, val duration: Int = 30,
    val grid: Boolean = false, val favoritesOnly: Boolean = false,
)
sealed interface MusicEvent {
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
