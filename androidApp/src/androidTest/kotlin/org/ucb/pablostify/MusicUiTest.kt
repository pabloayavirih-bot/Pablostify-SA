package org.ucb.pablostify
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class MusicUiTest {
    @get:Rule val compose=createAndroidComposeRule<MainActivity>()
    @Test fun navigateSearchAndFilterSongs() {
        compose.onNodeWithTag("nav_SEARCH").performClick()
        compose.onNodeWithTag("search_input").performTextInput("Moscow Mule")
        compose.waitUntil(15000) { compose.onAllNodesWithTag("track_local-moscow-mule").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("track_local-moscow-mule").assertIsDisplayed()
        compose.onNodeWithTag("track_local-tarot").assertDoesNotExist()
    }
    @Test fun libraryOpensFavorites() {
        compose.onNodeWithTag("nav_LIBRARY").performClick()
        compose.onNodeWithTag("liked_playlist").performClick()
        compose.onNodeWithTag("liked_playlist").assertDoesNotExist()
    }
    @Test fun miniPlayerOpensFullPlayer() {
        compose.waitUntil(15000) { compose.onAllNodesWithTag("mini_player").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("mini_player").performClick()
        compose.onNodeWithTag("full_player").assertIsDisplayed()
        compose.onNodeWithText("Bad Bunny").assertExists()
    }
}
