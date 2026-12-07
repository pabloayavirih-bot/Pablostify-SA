package org.ucb.pablostify.music.domain.repository

import kotlinx.coroutines.flow.Flow
import org.ucb.pablostify.music.domain.model.*

interface MusicRepository {
    fun observeTracks(): Flow<List<Track>>
    suspend fun initialize()
    suspend fun syncCatalog(): Boolean
    suspend fun toggleFavorite(id: String)
    suspend fun searchRemote(query: String): Int
    suspend fun restore(tracks: List<Track>) { }
}
data class TrackMetadata(val title: String, val artist: String, val album: String, val genre: String, val durationSeconds: Int)
interface CatalogMetadataSource { suspend fun getMoscowMule(): TrackMetadata? }
interface ConfigRepository { suspend fun load(): MusicConfig }
interface AudioPlayer {
    fun play(track: Track, onFinished: () -> Unit, onError: () -> Unit)
    fun pause()
    fun resume()
    fun seek(fraction: Float)
    fun position(): Pair<Int, Int>
    fun release()
}
interface NotificationGateway { fun show(title: String, message: String): Boolean }
