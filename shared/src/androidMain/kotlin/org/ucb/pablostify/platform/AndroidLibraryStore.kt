package org.ucb.pablostify.platform
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import org.ucb.pablostify.music.domain.model.*
import org.ucb.pablostify.music.domain.repository.LibraryStore
import java.util.UUID

class AndroidLibraryStore(context: Context) : LibraryStore {
    private val preferences = context.getSharedPreferences("library", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val mutable = MutableStateFlow(runCatching { json.decodeFromString<LibraryData>(preferences.getString("data", "{}")!!) }.getOrDefault(LibraryData()))
    override val data = mutable.asStateFlow()
    private val mutex = Mutex()
    private suspend fun update(change: (LibraryData) -> LibraryData) = mutex.withLock {
        val next = change(mutable.value)
        withContext(Dispatchers.IO) { check(preferences.edit().putString("data", json.encodeToString(next)).commit()) }
        mutable.value = next
    }
    override suspend fun create(name: String) { require(name.trim().isNotEmpty()); update { it.copy(playlists = it.playlists + Playlist(UUID.randomUUID().toString(), name.trim().take(80))) } }
    override suspend fun rename(id: String, name: String) { require(name.trim().isNotEmpty()); update { it.copy(playlists = it.playlists.map { p -> if(p.id == id) p.copy(name = name.trim().take(80)) else p }) } }
    override suspend fun delete(id: String) = update { it.copy(playlists = it.playlists.filterNot { p -> p.id == id }) }
    override suspend fun add(id: String, trackId: String) = update { it.copy(playlists = it.playlists.map { p -> if(p.id == id) p.copy(trackIds = (p.trackIds + trackId).distinct()) else p }) }
    override suspend fun remove(id: String, trackId: String) = update { it.copy(playlists = it.playlists.map { p -> if(p.id == id) p.copy(trackIds = p.trackIds - trackId) else p }) }
    override suspend fun move(id: String, from: Int, to: Int) = update { it.copy(playlists = it.playlists.map { p ->
        if(p.id != id || from !in p.trackIds.indices || to !in p.trackIds.indices) p else {
            val ids = p.trackIds.toMutableList(); ids.add(to, ids.removeAt(from)); p.copy(trackIds = ids)
        }
    }) }
    override suspend fun record(trackId: String) = update { it.copy(recentIds = (listOf(trackId) + it.recentIds.filterNot { id -> id == trackId }).take(50)) }
    override suspend fun replace(data: LibraryData) = update { data }
}
