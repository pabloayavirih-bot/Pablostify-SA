package org.ucb.pablostify

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import org.ucb.pablostify.music.domain.model.LibraryBackup
import org.ucb.pablostify.music.domain.model.LibraryData
import org.ucb.pablostify.music.domain.model.Playlist
import org.ucb.pablostify.music.domain.model.Track
import org.ucb.pablostify.platform.FirebaseAccountGateway
import java.util.UUID

class FirebaseAccountIntegrationTest {
    @Test fun registerBackupSignOutAndRecoverWithoutAudio() = runBlocking {
        val auth = FirebaseAuth.getInstance()
        assertNull("Run with no personal session active", auth.currentUser)
        val email = "pablostify-test-${UUID.randomUUID()}@example.com"
        val password = "Test-${UUID.randomUUID()}"
        val gateway = FirebaseAccountGateway()
        var document: com.google.firebase.firestore.DocumentReference? = null
        withTimeout(90_000) {
            try {
                gateway.signIn(email, password, register = true)
                val uid = checkNotNull(auth.currentUser).uid
                document = FirebaseFirestore.getInstance().collection("users").document(uid)
                    .collection("library").document("backup")
                val track = Track("import-test", "Test song", "Test artist", "Test album",
                    "file:///private/cover.jpg", "Test", 12, "file:///private/song.mp3", true)
                gateway.upload(LibraryBackup(LibraryData(listOf(Playlist("test", "My list", listOf(track.id))), listOf(track.id)), listOf(track)))
                val saved = checkNotNull(gateway.download())
                assertEquals("My list", saved.library.playlists.single().name)
                assertEquals("", saved.tracks.single().previewUrl)
                assertEquals("", saved.tracks.single().cover)

                gateway.signOut()
                assertNull(auth.currentUser)
                val denied = runCatching { document!!.get(Source.SERVER).await() }.exceptionOrNull()
                assertNotNull("Signed-out reads must be denied by rules", denied)

                gateway.signIn(email, password, register = false)
                val restored = checkNotNull(gateway.download())
                assertEquals(saved, restored)
            } finally {
                if (auth.currentUser != null) {
                    document?.delete()?.await()
                    auth.currentUser?.delete()?.await()
                }
                gateway.signOut()
            }
        }
    }
}
