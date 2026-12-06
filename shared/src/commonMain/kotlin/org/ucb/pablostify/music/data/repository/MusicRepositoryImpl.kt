package org.ucb.pablostify.music.data.repository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.CancellationException
import org.ucb.pablostify.music.data.dao.TrackDao
import org.ucb.pablostify.music.data.datasource.DemoCatalog
import org.ucb.pablostify.music.data.entity.toEntity
import org.ucb.pablostify.music.data.service.MusicApiService
import org.ucb.pablostify.music.domain.repository.MusicRepository
import org.ucb.pablostify.music.domain.repository.CatalogMetadataSource

class MusicRepositoryImpl(private val dao: TrackDao, private val api: MusicApiService,
    private val catalog: CatalogMetadataSource = object : CatalogMetadataSource { override suspend fun getMoscowMule() = null }) : MusicRepository {
    override fun observeTracks() = dao.observeAll().map { rows -> rows.map { it.toDomain() } }
    override suspend fun initialize() { dao.insertAll(DemoCatalog.tracks.map { it.toEntity() }) }
    override suspend fun syncCatalog(): Boolean = try {
        val remote = catalog.getMoscowMule() ?: return false
        if (remote.title.isBlank() || remote.artist.isBlank() || remote.album.isBlank() || remote.durationSeconds !in 1..3600) return false
        dao.updateMoscowMuleMetadata(remote.title, remote.artist, remote.album, remote.genre, remote.durationSeconds)
        true
    } catch (e: CancellationException) { throw e } catch (_: Exception) { false }
    override suspend fun toggleFavorite(id: String) = dao.toggleFavorite(id)
    override suspend fun searchRemote(query: String): Int {
        val tracks = api.search(query)
        dao.insertAll(tracks.map { it.toEntity() })
        return tracks.size
    }
}
