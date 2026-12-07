package org.ucb.pablostify
import kotlin.test.*
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.Json
import org.ucb.pablostify.music.data.dao.TrackDao
import org.ucb.pablostify.music.data.entity.TrackEntity
import org.ucb.pablostify.music.data.repository.MusicRepositoryImpl
import org.ucb.pablostify.music.data.service.MusicApiService
import org.ucb.pablostify.music.domain.usecase.*
import org.ucb.pablostify.music.domain.repository.CatalogMetadataSource
import org.ucb.pablostify.music.domain.repository.TrackMetadata

class RestIntegrationTest {
    @Test fun useCaseToHttpToMappingToStoreToObserver() = runBlocking {
        val engine=MockEngine { request ->
            assertEquals("https",request.url.protocol.name)
            assertEquals("/search",request.url.encodedPath)
            assertEquals("Dean Lewis",request.url.parameters["term"])
            assertEquals("song",request.url.parameters["entity"])
            respond("""{"results":[{"trackId":123,"trackName":"Waves","artistName":"Dean Lewis","previewUrl":"https://example.com/preview.m4a","unknown":"ignored"}]}""", HttpStatusCode.OK,headersOf(HttpHeaders.ContentType,"application/json"))
        }
        val client=HttpClient(engine) { expectSuccess=true; install(ContentNegotiation) { json(Json { ignoreUnknownKeys=true }) } }
        try {
            val dao=MemoryDao(); val repository=MusicRepositoryImpl(dao,MusicApiService(client))
            repository.initialize(); val before=repository.observeTracks().first().size
            assertEquals(1,SearchMusicUseCase(repository)("Dean Lewis"))
            val result=repository.observeTracks().first()
            assertEquals(before+1,result.size)
            val track=result.single { it.id=="itunes-123" }; assertEquals("Waves",track.title)
            ToggleFavoriteUseCase(repository)(track.id)
            assertTrue(repository.observeTracks().first().single { it.id==track.id }.favorite)
            SearchMusicUseCase(repository)("Dean Lewis")
            assertTrue(repository.observeTracks().first().single { it.id==track.id }.favorite)
        } finally { client.close() }
    }
    @Test fun httpFailureDoesNotEraseCachedFavorites()=runBlocking {
        val client=HttpClient(MockEngine { respond("Unavailable",HttpStatusCode.ServiceUnavailable) }) { expectSuccess=true }
        try {
            val repo=MusicRepositoryImpl(MemoryDao(),MusicApiService(client)); repo.initialize()
            val before=repo.observeTracks().first()
            assertFails { repo.searchRemote("Dean") }
            assertEquals(before,repo.observeTracks().first())
        } finally { client.close() }
    }
    @Test fun firestoreMetadataUpdatesRoomWithoutReplacingLocalAudioOrFavorite()=runBlocking {
        val client=HttpClient(MockEngine { respond("{}") })
        try {
            val dao=MemoryDao()
            val catalog=object : CatalogMetadataSource {
                override suspend fun getMoscowMule() = TrackMetadata("Moscow Mule (Firebase)","Bad Bunny","Un Verano Sin Ti","Reggaetón",252)
            }
            val repo=MusicRepositoryImpl(dao,MusicApiService(client),catalog)
            repo.initialize(); repo.toggleFavorite("local-moscow-mule")
            assertTrue(repo.syncCatalog())
            val track=repo.observeTracks().first().single { it.id=="local-moscow-mule" }
            assertEquals("Moscow Mule (Firebase)",track.title)
            assertEquals("asset://moscow_mule.mp3",track.previewUrl)
            assertEquals("un_verano_sin_ti",track.cover)
            assertTrue(track.favorite)
        } finally { client.close() }
    }
    @Test fun unavailableFirestoreKeepsLocalCatalog()=runBlocking {
        val client=HttpClient(MockEngine { respond("{}") })
        try {
            val dao=MemoryDao()
            val repo=MusicRepositoryImpl(dao,MusicApiService(client),object : CatalogMetadataSource {
                override suspend fun getMoscowMule(): TrackMetadata? = null
            })
            repo.initialize(); val before=repo.observeTracks().first()
            assertFalse(repo.syncCatalog())
            assertEquals(before,repo.observeTracks().first())
        } finally { client.close() }
    }
}
private class MemoryDao : TrackDao {
    val rows=MutableStateFlow<List<TrackEntity>>(emptyList())
    override suspend fun updateImportedAudio(id: String, url: String, cover: String) { rows.value = rows.value.map { if(it.id == id) it.copy(previewUrl=url,cover=cover) else it } }
    override fun observeAll()=rows
    override suspend fun count()=rows.value.size
    override suspend fun insertAll(tracks:List<TrackEntity>) { rows.value=rows.value+tracks.filter { t -> rows.value.none { it.id==t.id } } }
    override suspend fun deletePlaceholderTracks() { rows.value=rows.value.filterNot { it.id.startsWith("demo-") } }
    override suspend fun updateMoscowMuleAudio(previewUrl:String,durationSeconds:Int) { rows.value=rows.value.map { if(it.id=="local-moscow-mule") it.copy(previewUrl=previewUrl,durationSeconds=durationSeconds) else it } }
    override suspend fun updateMoscowMuleMetadata(title:String,artist:String,album:String,genre:String) {
        rows.value=rows.value.map { if(it.id=="local-moscow-mule") it.copy(title=title,artist=artist,album=album,genre=genre) else it }
    }
    override suspend fun toggleFavorite(id:String) { rows.value=rows.value.map { if(it.id==id) it.copy(favorite=!it.favorite) else it } }
}
