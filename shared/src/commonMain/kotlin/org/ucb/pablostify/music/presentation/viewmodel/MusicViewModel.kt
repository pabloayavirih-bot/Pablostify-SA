package org.ucb.pablostify.music.presentation.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.ucb.pablostify.music.domain.repository.*
import org.ucb.pablostify.music.domain.usecase.*
import org.ucb.pablostify.music.domain.model.Track

class MusicViewModel(
    private val repository: MusicRepository, private val observe: ObserveTracksUseCase,
    private val favorite: ToggleFavoriteUseCase, private val search: SearchMusicUseCase,
    private val audio: AudioPlayer, private val config: ConfigRepository,
    private val notifications: NotificationGateway,
) : ViewModel() {
    private val mutable = MutableStateFlow(MusicState())
    val state = mutable.asStateFlow()
    init {
        viewModelScope.launch {
            repository.initialize()
            launch { val synced = repository.syncCatalog(); mutable.update { it.copy(catalogSynced = synced) } }
            observe().collect { tracks -> mutable.update { s -> s.copy(tracks = tracks, loading = false,
                current = tracks.find { it.id == s.current?.id } ?: tracks.firstOrNull()) } }
        }
        viewModelScope.launch {
            val loaded = config.load()
            mutable.update { it.copy(config = loaded) }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(300)
                if (mutable.value.playing) {
                    val (position, duration) = audio.position()
                    mutable.update { it.copy(position = position, duration = duration.coerceAtLeast(1),
                        progress = (position.toFloat() / duration.coerceAtLeast(1)).coerceIn(0f, 1f)) }
                }
            }
        }
    }
    fun onEvent(event: MusicEvent) {
        when (event) {
            is MusicEvent.Navigate -> mutable.update { it.copy(destination = event.destination, query = "") }
            is MusicEvent.Query -> mutable.update { it.copy(query = event.text) }
            is MusicEvent.Expand -> mutable.update { it.copy(playerExpanded = event.expanded) }
            is MusicEvent.Play -> play(event.track)
            is MusicEvent.Favorite -> viewModelScope.launch { favorite(event.id) }
            is MusicEvent.Seek -> { audio.seek(event.fraction); mutable.update { it.copy(progress = event.fraction) } }
            MusicEvent.TogglePlay -> {
                val s = state.value
                if (s.playing) { audio.pause(); mutable.update { it.copy(playing = false) } }
                else if (s.position > 0) { audio.resume(); mutable.update { it.copy(playing = true) } }
                else s.current?.let(::play)
            }
            MusicEvent.Next -> skip(1)
            MusicEvent.Previous -> skip(-1)
            MusicEvent.ToggleShuffle -> mutable.update { it.copy(shuffle = !it.shuffle) }
            MusicEvent.ToggleRepeat -> mutable.update { it.copy(repeat = !it.repeat) }
            MusicEvent.ToggleGrid -> mutable.update { it.copy(grid = !it.grid) }
            MusicEvent.ToggleFilter -> mutable.update { it.copy(favoritesOnly = !it.favoritesOnly) }
            MusicEvent.DismissMessage -> mutable.update { it.copy(message = null) }
            is MusicEvent.Notify -> {
                val sent = notifications.show(event.title, event.body)
                mutable.update { it.copy(message = if (sent) event.body else event.denied) }
            }
            MusicEvent.SearchOnline -> viewModelScope.launch {
                if (state.value.query.trim().length < 2) return@launch
                mutable.update { it.copy(loading = true) }
                try { search(state.value.query) }
                catch (e: CancellationException) { throw e }
                catch (_: Exception) { mutable.update { it.copy(message = "offline") } }
                finally { mutable.update { it.copy(loading = false) } }
            }
        }
    }
    private fun play(track: Track) {
        mutable.update { it.copy(current = track, playing = true, progress = 0f, position = 0) }
        audio.play(track, onFinished = {
            if (state.value.repeat) play(track) else skip(1)
        }, onError = { mutable.update { it.copy(playing = false, message = "audio_error") } })
    }
    private fun skip(delta: Int) {
        val s = state.value
        val list = s.tracks
        if (list.isEmpty()) return
        val index = if (s.shuffle) list.indices.random() else
            (list.indexOfFirst { it.id == s.current?.id } + delta + list.size) % list.size
        play(list[index])
    }
    override fun onCleared() { audio.release(); super.onCleared() }
}
