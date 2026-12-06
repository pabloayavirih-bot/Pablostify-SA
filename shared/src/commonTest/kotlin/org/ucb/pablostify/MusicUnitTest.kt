package org.ucb.pablostify
import kotlin.test.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.ucb.pablostify.music.data.datasource.DemoCatalog
import org.ucb.pablostify.music.domain.repository.MusicRepository
import org.ucb.pablostify.music.domain.usecase.*

class MusicUnitTest {
    private val filter=FilterTracksUseCase()
    @Test fun searchIgnoresCaseAndWhitespace() { assertEquals("Silence", filter(DemoCatalog.tracks,"  SILENCE ").single().title) }
    @Test fun searchMatchesArtist() { assertEquals(2,filter(DemoCatalog.tracks,"dean lewis").size) }
    @Test fun favoritesExcludeUnlikedTracks() { assertTrue(filter(DemoCatalog.tracks,"",true).all { it.favorite }); assertEquals(5,filter(DemoCatalog.tracks,"",true).size) }
    @Test fun noMatchReturnsEmptyList() { assertTrue(filter(DemoCatalog.tracks,"unfindable").isEmpty()) }
    @Test fun searchRejectsShortQuery() = runBlocking {
        val repo=FakeMusicRepository()
        assertFailsWith<IllegalArgumentException> { SearchMusicUseCase(repo)(" x ") }
        assertEquals("",repo.query)
    }
    @Test fun searchTrimsBeforeRepository() = runBlocking {
        val repo=FakeMusicRepository()
        assertEquals(1,SearchMusicUseCase(repo)("  Pablo  ")); assertEquals("Pablo",repo.query)
    }
    @Test fun favoriteUseCasePersistsToggle() = runBlocking {
        val repo=FakeMusicRepository(); val toggle=ToggleFavoriteUseCase(repo)
        toggle("demo-1"); assertFalse(ObserveTracksUseCase(repo)().first().single { it.id=="demo-1" }.favorite)
        toggle("demo-1"); assertTrue(ObserveTracksUseCase(repo)().first().single { it.id=="demo-1" }.favorite)
    }
}
private class FakeMusicRepository : MusicRepository {
    val tracks=MutableStateFlow(DemoCatalog.tracks); var query=""
    override fun observeTracks()=tracks
    override suspend fun initialize() {}
    override suspend fun syncCatalog() = false
    override suspend fun toggleFavorite(id:String) { tracks.value=tracks.value.map { if(it.id==id) it.copy(favorite=!it.favorite) else it } }
    override suspend fun searchRemote(query:String):Int { this.query=query; return 1 }
}
