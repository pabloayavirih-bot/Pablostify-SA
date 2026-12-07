package org.ucb.pablostify.music.data.repository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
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
    override suspend fun initialize() {
        dao.deletePlaceholderTracks()
        dao.insertAll(DemoCatalog.tracks.map { it.toEntity() })
        DemoCatalog.tracks.firstOrNull { it.id == "local-moscow-mule" }?.let {
            dao.updateMoscowMuleAudio(it.previewUrl, it.durationSeconds)
        }
    }
    override suspend fun syncCatalog(): Boolean = try {
        val remote = catalog.getMoscowMule() ?: return false
        if (remote.title.isBlank() || remote.artist.isBlank() || remote.album.isBlank() || remote.durationSeconds !in 1..3600) return false
        dao.updateMoscowMuleMetadata(remote.title, remote.artist, remote.album, remote.genre)
        true
    } catch (e: CancellationException) { throw e } catch (_: Exception) { false }
    override suspend fun restore(tracks: List<org.ucb.pablostify.music.domain.model.Track>) {
        // Portable metadata only: local paths from another device must never be opened here.
        val safe = tracks.map { if(it.id.startsWith("import-")) it.copy(previewUrl = "", cover = "") else it }
            .filter { it.id.startsWith("import-") || it.previewUrl.startsWith("https://") || DemoCatalog.tracks.any { local -> local.id == it.id && local.previewUrl == it.previewUrl } }
        dao.insertAll(safe.map { it.toEntity() })
        val current = observeTracks().first()
        safe.forEach { restored -> if(current.find { it.id == restored.id }?.favorite != restored.favorite) dao.toggleFavorite(restored.id) }
    }
    override suspend fun toggleFavorite(id: String) = dao.toggleFavorite(id)
    override suspend fun searchRemote(query: String): Int {
        val tracks = api.search(query)
        dao.insertAll(tracks.map { it.toEntity() })
        return tracks.size
    }
}
