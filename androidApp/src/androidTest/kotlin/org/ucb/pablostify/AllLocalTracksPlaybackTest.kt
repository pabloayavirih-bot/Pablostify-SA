package org.ucb.pablostify

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.Test
import org.junit.runner.RunWith
import org.ucb.pablostify.music.data.datasource.DemoCatalog
import org.ucb.pablostify.platform.AndroidAudioPlayer

@RunWith(AndroidJUnit4::class)
class AllLocalTracksPlaybackTest {
    @Test fun eachLocalTrackStartsAndReportsExpectedDuration() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val failures = mutableListOf<String>()
        for (track in DemoCatalog.tracks) {
            val player = AndroidAudioPlayer(context)
            val failed = AtomicBoolean(false)
            try {
                player.play(track, onFinished = {}, onError = { failed.set(true) })
                val deadline = System.currentTimeMillis() + 10000
                var position = 0
                var duration = 0
                while (System.currentTimeMillis() < deadline && position < 3 && !failed.get()) {
                    Thread.sleep(200)
                    val progress = player.position()
                    position = progress.first
                    duration = progress.second
                }
                if (failed.get() || position < 3 || kotlin.math.abs(duration - track.durationSeconds) > 3) {
                    failures.add("${track.title}: error=$failed position=$position duration=$duration expected=${track.durationSeconds}")
                }
                player.seek(0.5f)
                Thread.sleep(1500)
                val middle = player.position().first
                Thread.sleep(3000)
                val after = player.position().first
                if (failed.get() || middle < duration / 2 - 3 || after <= middle) {
                    failures.add("${track.title}: playback stalled after seek ($middle -> $after)")
                }
            } finally { player.release() }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
