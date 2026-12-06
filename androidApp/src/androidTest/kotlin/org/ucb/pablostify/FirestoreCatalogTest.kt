package org.ucb.pablostify

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.ucb.pablostify.platform.FirestoreCatalogSource

@RunWith(AndroidJUnit4::class)
class FirestoreCatalogTest {
    @Test fun readsPublishedMoscowMuleMetadataFromServer() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val metadata = withTimeout(30_000) { FirestoreCatalogSource(context).getMoscowMule() }
        assertNotNull("Firestore must return the published catalog document", metadata)
        assertEquals("Moscow Mule", metadata!!.title)
        assertEquals("Bad Bunny", metadata.artist)
        assertEquals("Un Verano Sin Ti", metadata.album)
        assertEquals(252, metadata.durationSeconds)
    }
}
