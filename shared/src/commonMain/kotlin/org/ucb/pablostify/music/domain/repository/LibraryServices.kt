package org.ucb.pablostify.music.domain.repository
import kotlinx.coroutines.flow.StateFlow
import org.ucb.pablostify.music.domain.model.*
interface LibraryStore {
    val data: StateFlow<LibraryData>
    suspend fun create(name: String)
    suspend fun rename(id: String, name: String)
    suspend fun delete(id: String)
    suspend fun add(id: String, trackId: String)
    suspend fun remove(id: String, trackId: String)
    suspend fun move(id: String, from: Int, to: Int)
    suspend fun record(trackId: String)
    suspend fun replace(data: LibraryData)
}
interface PlaybackController {
    val state: StateFlow<PlaybackState>
    fun play(tracks: List<Track>, index: Int = 0)
    fun toggle(); fun next(); fun previous(); fun seek(fraction: Float)
    fun shuffle(); fun repeat(); fun enqueue(track: Track, next: Boolean)
    fun remove(index: Int); fun move(from: Int, to: Int); fun select(index: Int)
    fun sleep(minutes: Int)
    fun close()
}
interface AccountGateway {
    val email: StateFlow<String?>
    suspend fun signIn(email: String, password: String, register: Boolean)
    suspend fun resetPassword(email: String)
    fun signOut()
    suspend fun upload(backup: LibraryBackup)
    suspend fun download(): LibraryBackup?
}
