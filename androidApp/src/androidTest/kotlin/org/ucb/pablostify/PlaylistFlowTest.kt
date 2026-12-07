package org.ucb.pablostify

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.GlobalContext
import org.ucb.pablostify.music.domain.repository.LibraryStore

class PlaylistFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun createAddReorderAndRemoveThroughTheScreen() {
        val library = GlobalContext.get().get<LibraryStore>()
        val name = "Prueba playlist ${System.nanoTime()}"
        var id: String? = null
        fun ids() = library.data.value.playlists.find { it.id == id }?.trackIds.orEmpty()
        try {
            compose.onNodeWithTag("nav_LIBRARY").performClick()
            compose.onNodeWithText("Playlists").performClick()
            compose.waitUntil(15000) { compose.onAllNodesWithTag("open_playlists").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("open_playlists").performClick()
            compose.onNodeWithTag("create_playlist").performClick()
            compose.onNodeWithTag("playlist_name").performTextInput(name)
            compose.onNodeWithTag("save_playlist_name").performClick()
            compose.waitUntil(15000) { library.data.value.playlists.any { it.name == name } }
            id = library.data.value.playlists.first { it.name == name }.id
            compose.onNodeWithTag("playlist_$id").performClick()
            compose.onNodeWithTag("add_to_playlist").performClick()
            compose.onNodeWithTag("add_track_local-moscow-mule").performClick()
            compose.waitUntil(15000) { ids() == listOf("local-moscow-mule") }
            compose.onNodeWithTag("add_to_playlist").performClick()
            compose.onNodeWithTag("add_track_local-despues-de-la-playa").performClick()
            compose.waitUntil(15000) { ids().size == 2 }
            compose.onNodeWithTag("playlist_down_0").performClick()
            compose.waitUntil(15000) { ids() == listOf("local-despues-de-la-playa", "local-moscow-mule") }
            compose.onNodeWithTag("playlist_remove_0").performClick()
            compose.waitUntil(15000) { ids() == listOf("local-moscow-mule") }
            assertEquals(1, ids().size)
        } finally {
            id?.let { playlistId -> runBlocking { library.delete(playlistId) } }
        }
    }
}
