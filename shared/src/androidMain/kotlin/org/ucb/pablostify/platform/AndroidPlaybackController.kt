package org.ucb.pablostify.platform
import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.ucb.pablostify.music.domain.model.*
import org.ucb.pablostify.music.domain.repository.PlaybackController

class AndroidPlaybackController(context: Context) : PlaybackController {
    private val mutable = MutableStateFlow(PlaybackState())
    override val state = mutable.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private val pending = mutableListOf<(MediaController) -> Unit>()
    private var timer: Job? = null
    private var remaining = 0
    private var error: String? = null
    private val future = if (!android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true))
        MediaController.Builder(context, SessionToken(context, ComponentName(context, PlaybackService::class.java))).buildAsync()
    else null
    init {
        future?.addListener({ runCatching {
            val c = future?.get() ?: return@runCatching; controller = c
            c.addListener(object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) { publish() }
                override fun onPlayerError(e: PlaybackException) { error = "audio_error"; publish() }
            })
            pending.toList().forEach { it(c) }; pending.clear(); publish()
        }.onFailure { error = "audio_error"; mutable.value = mutable.value.copy(error = error) } }, ContextCompat.getMainExecutor(context))
        scope.launch { while(isActive) { delay(300); publish() } }
    }
    private fun publish() {
        val c = controller ?: return
        mutable.value = PlaybackState((0 until c.mediaItemCount).mapNotNull { c.getMediaItemAt(it).track() }, c.currentMediaItemIndex.coerceAtLeast(0),
            c.isPlaying, c.playbackState == Player.STATE_BUFFERING, (c.currentPosition.coerceAtLeast(0)/1000).toInt(),
            (c.duration.coerceAtLeast(0)/1000).toInt(), c.shuffleModeEnabled,
            when(c.repeatMode) { Player.REPEAT_MODE_ONE -> RepeatMode.ONE; Player.REPEAT_MODE_ALL -> RepeatMode.ALL; else -> RepeatMode.OFF }, remaining, error)
    }
    private fun act(block: (MediaController) -> Unit) { error = null; val c = controller; if(c == null) pending.add(block) else { block(c); publish() } }
    override fun play(tracks: List<Track>, index: Int) { if(tracks.isNotEmpty()) act { it.setMediaItems(tracks.map { t -> t.mediaItem() }, index.coerceIn(tracks.indices), 0); it.prepare(); it.play() } }
    override fun toggle() = act { if(it.playWhenReady) it.pause() else { if(it.playbackState == Player.STATE_ENDED) it.seekToDefaultPosition(); it.prepare(); it.play() } }
    override fun next() = act { it.seekToNextMediaItem() }
    override fun previous() = act { if(it.currentPosition > 3000) it.seekTo(0) else it.seekToPreviousMediaItem() }
    override fun seek(fraction: Float) = act { if(it.duration > 0) it.seekTo((it.duration * fraction.coerceIn(0f,1f)).toLong()) }
    override fun shuffle() = act { it.shuffleModeEnabled = !it.shuffleModeEnabled }
    override fun repeat() = act { it.repeatMode = when(it.repeatMode) { Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL; Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE; else -> Player.REPEAT_MODE_OFF } }
    override fun enqueue(track: Track, next: Boolean) = act { it.addMediaItem(if(next) (it.currentMediaItemIndex + 1).coerceIn(0,it.mediaItemCount) else it.mediaItemCount, track.mediaItem()) }
    override fun remove(index: Int) = act { if(index in 0 until it.mediaItemCount) it.removeMediaItem(index) }
    override fun move(from: Int, to: Int) = act { if(from in 0 until it.mediaItemCount && to in 0 until it.mediaItemCount) it.moveMediaItem(from,to) }
    override fun select(index: Int) = act { if(index in 0 until it.mediaItemCount) { it.seekToDefaultPosition(index); it.prepare(); it.play() } }
    override fun sleep(minutes: Int) {
        timer?.cancel(); remaining = minutes.coerceAtLeast(0)*60; publish()
        if(remaining > 0) timer = scope.launch { while(remaining > 0) { delay(1000); remaining--; publish() }; act { it.pause() } }
    }
    override fun close() { timer?.cancel(); scope.cancel(); future?.let(MediaController::releaseFuture) }
}
