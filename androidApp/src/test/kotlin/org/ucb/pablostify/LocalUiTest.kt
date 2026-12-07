package org.ucb.pablostify
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*
import org.koin.core.context.stopKoin
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="es-rES-w412dp-h915dp-420dpi",application=MainApplication::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LocalUiTest {
    @get:Rule val compose=createAndroidComposeRule<MainActivity>()
    @After fun cleanup() { stopKoin() }
    private fun ready() { compose.waitUntil(20000) { compose.onAllNodesWithTag("mini_player").fetchSemanticsNodes().isNotEmpty() } }
    private fun capture(name:String) {
        val file=File("../demo/$name.png"); file.parentFile?.mkdirs()
        compose.runOnIdle {
            val view=compose.activity.window.decorView
            val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(bitmap))
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        }
    }
    @Test fun homeAndPlayerRender() {
        ready(); capture("inicio")
        compose.onNodeWithTag("mini_player").performClick()
        compose.onNodeWithTag("full_player").assertIsDisplayed()
        compose.onNodeWithText("Bad Bunny").assertExists(); capture("reproductor")
    }
    @Test fun searchFiltersLocalCatalog() {
        ready(); compose.onNodeWithTag("nav_SEARCH").performClick(); capture("buscar")
        compose.onNodeWithTag("search_input").performTextInput("Moscow Mule")
        compose.onNodeWithTag("track_local-moscow-mule").assertIsDisplayed()
        compose.onNodeWithTag("track_local-tarot").assertDoesNotExist(); capture("resultados")
    }
    @Test fun libraryAndFavoritesRender() {
        ready(); compose.onNodeWithTag("nav_LIBRARY").performClick(); capture("biblioteca")
        compose.onNodeWithTag("liked_playlist").performClick()
        compose.onNodeWithTag("liked_playlist").assertDoesNotExist(); capture("favoritos")
    }
}
