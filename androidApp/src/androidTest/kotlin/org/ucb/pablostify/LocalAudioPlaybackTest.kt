package org.ucb.pablostify

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.ucb.pablostify.music.data.datasource.DemoCatalog
import org.ucb.pablostify.platform.AndroidAudioPlayer

@RunWith(AndroidJUnit4::class)
class LocalAudioPlaybackTest {
    @Test fun suppliedMp3PlaysFromBundledAsset() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val track = DemoCatalog.tracks.single { it.id == "local-moscow-mule" }
        val player = AndroidAudioPlayer(context)
        var failed = false
        try {
            player.play(track, onFinished = {}, onError = { failed = true })
            val deadline = System.currentTimeMillis() + 10_000
            var position = 0
            var duration = 0
            while (System.currentTimeMillis() < deadline && position == 0 && !failed) {
                Thread.sleep(200)
                val progress = player.position()
                position = progress.first
                duration = progress.second
            }
            assertFalse("The local MP3 must decode without an error", failed)
            assertTrue("Playback position must advance", position > 0)
            assertTrue("The full track must be loaded, not the 30 s demo", duration in 244..248)
        } finally { player.release() }
    }
}
