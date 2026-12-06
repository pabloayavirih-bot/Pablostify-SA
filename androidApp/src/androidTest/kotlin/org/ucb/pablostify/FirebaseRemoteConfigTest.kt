package org.ucb.pablostify

import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.ucb.pablostify.platform.FirebaseConfigRepository

/** Live integration: requires the project's google-services.json and network access. */
class FirebaseRemoteConfigTest {
    @Test fun fetchesPublishedRecommendationsFlag() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val expected = InstrumentationRegistry.getArguments().getString("expectedRecommendations")
        val config = withTimeout(60000) { FirebaseConfigRepository(instrumentation.targetContext).load() }
        assertEquals("Remote Config must fetch successfully", "firebase", config.source)
        if (expected != null) assertEquals(expected.toBooleanStrict(), config.recommendations)
    }
}
