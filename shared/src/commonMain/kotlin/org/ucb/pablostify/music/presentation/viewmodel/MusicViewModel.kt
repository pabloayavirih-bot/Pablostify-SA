package org.ucb.pablostify.music.presentation.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.ucb.pablostify.music.domain.repository.*
import org.ucb.pablostify.music.domain.usecase.*
import org.ucb.pablostify.music.domain.model.*

class MusicViewModel(
    private val repository: MusicRepository, private val observe: ObserveTracksUseCase,
    private val favorite: ToggleFavoriteUseCase, private val search: SearchMusicUseCase,
    private val playback: PlaybackController, private val config: ConfigRepository,
    private val notifications: NotificationGateway, private val library: LibraryStore,
    private val account: AccountGateway,
) : ViewModel() {
    private val mutable = MutableStateFlow(MusicState())
    val state = mutable.asStateFlow()
    init {
        viewModelScope.launch {
            try { repository.initialize() } catch(e: CancellationException) { throw e } catch(_: Exception) { message("offline") }
            launch { mutable.update { it.copy(catalogSynced = repository.syncCatalog()) } }
            observe().collect { tracks -> mutable.update { s -> s.copy(tracks = tracks, loading = false,
                current = tracks.find { it.id == playback.state.value.current?.id } ?: s.current ?: tracks.firstOrNull()) } }
        }
        viewModelScope.launch { mutable.update { it.copy(config = config.load()) } }
        viewModelScope.launch { library.data.collect { data -> mutable.update { it.copy(library = data) } } }
        viewModelScope.launch { account.email.collect { email -> mutable.update { it.copy(email = email) } } }
        viewModelScope.launch {
            var lastId: String? = null
            playback.state.collect { p ->
                mutable.update { s -> s.copy(playback=p, current=s.tracks.find { it.id==p.current?.id } ?: p.current ?: s.current,
                    playing=p.playing, position=p.position, duration=p.duration.takeIf { it>0 } ?: p.current?.durationSeconds ?: 0,
                    progress=if(p.duration>0) (p.position.toFloat()/p.duration).coerceIn(0f,1f) else 0f,
                    shuffle=p.shuffle, repeat=p.repeat != RepeatMode.OFF, message=p.error ?: s.message) }
                if(p.playing && p.current?.id != lastId) { lastId=p.current?.id; lastId?.let { library.record(it) } }
            }
        }
    }
    private fun message(text: String) { mutable.update { it.copy(message=text) } }
    private fun operation(success: String? = null, block: suspend () -> Unit) {
        if(state.value.busy) return
        mutable.update { it.copy(busy=true) }
        viewModelScope.launch {
            try { block(); success?.let(::message) }
            catch(e: CancellationException) { throw e }
            catch(_: Exception) { message("operation_error") }
            finally { mutable.update { it.copy(busy=false) } }
        }
    }
    private fun play(tracks: List<Track>, index: Int = 0) {
        val target=tracks.getOrNull(index) ?: return
        if(target.previewUrl.isBlank()) { message("import_required"); return }
        val playable=tracks.filter { it.previewUrl.isNotBlank() }
        playback.play(playable, playable.indexOfFirst { it.id==target.id }.coerceAtLeast(0))
    }
    fun onEvent(event: MusicEvent) {
        when(event) {
            is MusicEvent.Navigate -> mutable.update { it.copy(destination=event.destination,query="",playerExpanded=false) }
            is MusicEvent.Query -> mutable.update { it.copy(query=event.text) }
            is MusicEvent.Expand -> mutable.update { it.copy(playerExpanded=event.expanded) }
            is MusicEvent.Play -> play(state.value.tracks, state.value.tracks.indexOfFirst { it.id==event.track.id })
            is MusicEvent.PlayCollection -> play(event.tracks,event.index)
            is MusicEvent.Favorite -> operation { favorite(event.id) }
            is MusicEvent.Seek -> playback.seek(event.fraction)
            MusicEvent.TogglePlay -> if(playback.state.value.queue.isEmpty()) state.value.current?.let { play(state.value.tracks,state.value.tracks.indexOf(it)) } else playback.toggle()
            MusicEvent.Next -> playback.next()
            MusicEvent.Previous -> playback.previous()
            MusicEvent.ToggleShuffle -> playback.shuffle()
            MusicEvent.ToggleRepeat -> playback.repeat()
            MusicEvent.ToggleGrid -> mutable.update { it.copy(grid=!it.grid) }
            MusicEvent.ToggleFilter -> mutable.update { it.copy(favoritesOnly=!it.favoritesOnly) }
            MusicEvent.DismissMessage -> mutable.update { it.copy(message=null) }
            is MusicEvent.Notify -> message(if(notifications.show(event.title,event.body)) event.body else event.denied)
            MusicEvent.SearchOnline -> viewModelScope.launch {
                if(state.value.query.trim().length<2 || state.value.loading) return@launch
                mutable.update { it.copy(loading=true) }
                try { search(state.value.query) } catch(e:CancellationException) { throw e } catch(_:Exception) { message("offline") }
                finally { mutable.update { it.copy(loading=false) } }
            }
            is MusicEvent.OpenAlbum -> mutable.update { it.copy(destination=Destination.COLLECTION,collectionTitle=event.name,collectionArtist=false,playerExpanded=false,optionsTrack=null) }
            is MusicEvent.OpenArtist -> mutable.update { it.copy(destination=Destination.COLLECTION,collectionTitle=event.name,collectionArtist=true,playerExpanded=false,optionsTrack=null) }
            is MusicEvent.OpenPlaylist -> mutable.update { it.copy(destination=Destination.PLAYLIST,selectedPlaylist=event.id,playerExpanded=false) }
            is MusicEvent.Options -> mutable.update { it.copy(optionsTrack=event.track) }
            is MusicEvent.CreatePlaylist -> operation { library.create(event.name) }
            is MusicEvent.RenamePlaylist -> operation { library.rename(event.id,event.name) }
            is MusicEvent.DeletePlaylist -> operation { library.delete(event.id); onEvent(MusicEvent.Navigate(Destination.PLAYLISTS)) }
            is MusicEvent.AddToPlaylist -> operation("saved") { library.add(event.id,event.trackId); onEvent(MusicEvent.Options(null)) }
            is MusicEvent.RemoveFromPlaylist -> operation { library.remove(event.id,event.trackId) }
            is MusicEvent.MovePlaylist -> operation { library.move(event.id,event.from,event.to) }
            is MusicEvent.Enqueue -> { if(event.track.previewUrl.isBlank()) message("import_required") else { playback.enqueue(event.track,event.next); message("saved") }; onEvent(MusicEvent.Options(null)) }
            is MusicEvent.QueueSelect -> playback.select(event.index)
            is MusicEvent.QueueRemove -> playback.remove(event.index)
            is MusicEvent.QueueMove -> playback.move(event.from,event.to)
            is MusicEvent.Sleep -> playback.sleep(event.minutes)
            is MusicEvent.Login -> operation { account.signIn(event.email,event.password,event.register) }
            is MusicEvent.ResetPassword -> operation("reset_sent") { account.resetPassword(event.email) }
            MusicEvent.Logout -> account.signOut()
            MusicEvent.Upload -> operation("backup_saved") { account.upload(LibraryBackup(library.data.value,state.value.tracks)) }
            MusicEvent.Download -> operation("backup_restored") { val backup=account.download() ?: error("No backup"); repository.restore(backup.tracks); library.replace(backup.library) }
            is MusicEvent.Message -> message(event.text)
        }
    }
    // The service owns playback; leaving a screen must not stop the music.
}
