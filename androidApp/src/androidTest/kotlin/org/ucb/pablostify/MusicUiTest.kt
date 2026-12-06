package org.ucb.pablostify
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class MusicUiTest {
    @get:Rule val compose=createAndroidComposeRule<MainActivity>()
    @Test fun navigateSearchAndFilterSongs() {
        compose.onNodeWithTag("nav_SEARCH").performClick()
        compose.onNodeWithTag("search_input").performTextInput("Silence")
        compose.waitUntil(15000) { compose.onAllNodesWithTag("track_demo-2").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("track_demo-2").assertIsDisplayed()
        compose.onNodeWithTag("track_demo-1").assertDoesNotExist()
    }
    @Test fun libraryOpensFavorites() {
        compose.onNodeWithTag("nav_LIBRARY").performClick()
        compose.onNodeWithTag("liked_playlist").performClick()
        compose.waitUntil(15000) { compose.onAllNodesWithTag("track_demo-1").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("track_demo-1").assertIsDisplayed()
    }
    @Test fun miniPlayerOpensFullPlayer() {
        compose.waitUntil(15000) { compose.onAllNodesWithTag("mini_player").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("mini_player").performClick()
        compose.onNodeWithTag("full_player").assertIsDisplayed()
        compose.onNodeWithText("Bad Bunny").assertExists()
    }
}
