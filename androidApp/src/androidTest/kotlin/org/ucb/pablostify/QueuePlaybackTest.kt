package org.ucb.pablostify

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import android.app.NotificationManager
import android.content.Context
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.GlobalContext
import org.ucb.pablostify.music.data.datasource.DemoCatalog
import org.ucb.pablostify.music.domain.repository.PlaybackController

class QueuePlaybackTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun queueEditsReachTheRealPlayer() {
        val audio = GlobalContext.get().get<PlaybackController>()
        val tracks = DemoCatalog.tracks
        val original = audio.state.value
        fun waitFor(condition: () -> Boolean) = compose.waitUntil(15000, condition)
        try {
            compose.runOnIdle { audio.play(tracks.take(2)) }
            waitFor { audio.state.value.playing && audio.state.value.current?.id == tracks[0].id }
            val notificationManager=InstrumentationRegistry.getInstrumentation().targetContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            waitFor { notificationManager.activeNotifications.any { it.notification.extras.getCharSequence("android.title")?.toString()==tracks[0].title } }
            val beforeBackground=audio.state.value.position
            compose.runOnUiThread { compose.activity.moveTaskToBack(true) }
            waitFor { audio.state.value.position>=beforeBackground+2 }
            compose.runOnUiThread { compose.activity.startActivity(compose.activity.intent) }
            compose.waitUntil(10000) { compose.onAllNodesWithTag("mini_player").fetchSemanticsNodes().isNotEmpty() }
            compose.runOnIdle { if(audio.state.value.shuffle) audio.shuffle() }
            compose.runOnIdle { audio.enqueue(tracks[2], true) }
            waitFor { audio.state.value.queue.map { it.id } == listOf(tracks[0].id, tracks[2].id, tracks[1].id) }
            compose.runOnIdle { audio.next() }
            waitFor { audio.state.value.current?.id == tracks[2].id && audio.state.value.playing }
            compose.runOnIdle { audio.enqueue(tracks[3], false) }
            waitFor { audio.state.value.queue.lastOrNull()?.id == tracks[3].id }
            compose.runOnIdle { audio.move(3, 2) }
            waitFor { audio.state.value.queue.getOrNull(2)?.id == tracks[3].id }
            assertEquals(tracks[2].id, audio.state.value.current?.id)
            compose.runOnIdle { audio.remove(3) }
            waitFor { audio.state.value.queue.size == 3 }
            compose.onNodeWithTag("mini_player").performClick()
            compose.onNodeWithTag("open_queue").performClick()
            compose.onNodeWithTag("queue_screen").assertIsDisplayed()
            compose.onNodeWithTag("track_${tracks[3].id}").performClick()
            waitFor { audio.state.value.current?.id == tracks[3].id && audio.state.value.playing }
            assertNull(audio.state.value.error)
        } finally {
            compose.runOnIdle {
                if(original.queue.isNotEmpty()) audio.play(original.queue,original.index)
                if(audio.state.value.playing) audio.toggle()
            }
        }
    }
}
