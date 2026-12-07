package org.ucb.pablostify.platform

import android.app.PendingIntent
import android.content.Context
import android.net.Uri
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.ucb.pablostify.music.domain.model.Track

@Serializable data class SavedPlayback(val tracks: List<Track> = emptyList(), val index: Int = 0, val positionMs: Long = 0, val repeat: Int = 0, val shuffle: Boolean = false)

fun Track.mediaItem(): MediaItem {
    val uri = if(previewUrl.startsWith("asset://")) "asset:///" + previewUrl.removePrefix("asset://") else previewUrl
    val extras = android.os.Bundle().apply { putString("track", Json.encodeToString(this@mediaItem)) }
    return MediaItem.Builder().setMediaId(id).setUri(uri).setMediaMetadata(MediaMetadata.Builder()
        .setTitle(title).setArtist(artist).setAlbumTitle(album).setExtras(extras)
        .apply { if(cover.startsWith("https://") || cover.startsWith("file://")) setArtworkUri(Uri.parse(cover)) }.build()).build()
}
fun MediaItem.track(): Track? = runCatching { Json.decodeFromString<Track>(mediaMetadata.extras?.getString("track") ?: return null) }.getOrNull()

class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
            setHandleAudioBecomingNoisy(true)
        }
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        session = MediaSession.Builder(this, player).apply {
            if(launch != null) setSessionActivity(PendingIntent.getActivity(this@PlaybackService, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        }.build()
        val preferences = getSharedPreferences("playback", Context.MODE_PRIVATE)
        runCatching {
            val saved = Json.decodeFromString<SavedPlayback>(preferences.getString("session", "{}")!!)
            if(saved.tracks.isNotEmpty()) {
                player.setMediaItems(saved.tracks.map { it.mediaItem() }, saved.index.coerceIn(saved.tracks.indices), saved.positionMs)
                player.repeatMode = saved.repeat; player.shuffleModeEnabled = saved.shuffle
                // Restore paused. Starting sound requires an explicit user action.
            }
        }
        fun save() {
            val tracks = (0 until player.mediaItemCount).mapNotNull { player.getMediaItemAt(it).track() }
            val saved = SavedPlayback(tracks, player.currentMediaItemIndex.coerceAtLeast(0), player.currentPosition.coerceAtLeast(0), player.repeatMode, player.shuffleModeEnabled)
            preferences.edit().putString("session", Json.encodeToString(saved)).apply()
        }
        player.addListener(object : Player.Listener { override fun onEvents(p: Player, events: Player.Events) { save() } })
        scope.launch { while(isActive) { delay(2000); if(player.isPlaying) save() } }
    }
    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session
    override fun onDestroy() { scope.cancel(); session?.run { player.release(); release() }; session = null; super.onDestroy() }
}
