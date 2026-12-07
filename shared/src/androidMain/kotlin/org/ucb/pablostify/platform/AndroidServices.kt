package org.ucb.pablostify.platform

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Build
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.ucb.pablostify.music.domain.model.*
import org.ucb.pablostify.music.domain.repository.*

class AndroidAudioPlayer(private val context: Context) : AudioPlayer {
    private var player: MediaPlayer? = null
    private var ready = false
    private var pendingPause = false
    override fun play(track: Track, onFinished: () -> Unit, onError: () -> Unit) {
        release(); pendingPause = false
        try {
            player = MediaPlayer().apply {
                if (track.previewUrl.startsWith("asset://")) {
                    val assetName = track.previewUrl.removePrefix("asset://")
                    require(assetName.matches(Regex("[a-z0-9_]+\\.(mp3|m4a)"))) { "Invalid local audio asset" }
                    context.assets.openFd(assetName).use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                } else if (track.previewUrl.isBlank()) {
                    context.assets.openFd("demo_loop.wav").use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                } else setDataSource(track.previewUrl)
                setOnPreparedListener { ready = true; if (!pendingPause) it.start() }
                setOnCompletionListener { onFinished() }
                setOnErrorListener { _, _, _ -> ready = false; onError(); true }
                prepareAsync()
            }
        } catch (_: Exception) { onError() }
    }
    override fun pause() { pendingPause = true; if (ready) player?.pause() }
    override fun resume() { pendingPause = false; if (ready) player?.start() }
    override fun seek(fraction: Float) { if (ready) player?.let { it.seekTo((it.duration * fraction.coerceIn(0f, 1f)).toInt()) } }
    override fun position(): Pair<Int, Int> = if (ready) ((player?.currentPosition ?: 0) / 1000) to ((player?.duration ?: 30000) / 1000) else 0 to 30
    override fun release() { ready = false; player?.release(); player = null }
}
class FirebaseConfigRepository(private val context: Context) : ConfigRepository {
    override suspend fun load(): MusicConfig {
        if (FirebaseApp.getApps(context).isEmpty()) return MusicConfig(source = "local")
        return try {
            val remote = FirebaseRemoteConfig.getInstance()
            remote.setDefaultsAsync(mapOf("show_recommendations" to true)).await()
            val isDebug = context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
            remote.setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(if (isDebug) 0 else 3600).build()).await()
            remote.fetchAndActivate().await()
            MusicConfig(remote.getBoolean("show_recommendations"), "firebase")
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { MusicConfig(source = "cache") }
    }
}
class AndroidNotificationGateway(private val context: Context) : NotificationGateway {
    override fun show(title: String, message: String): Boolean {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        val manager = context.getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel("pablostify_music", "PabloStify", NotificationManager.IMPORTANCE_DEFAULT))
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return false
        val intent = PendingIntent.getActivity(context, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, "pablostify_music") else Notification.Builder(context)
        manager.notify(101, builder.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle(title)
            .setContentText(message).setContentIntent(intent).setAutoCancel(true).build())
        return true
    }
}
