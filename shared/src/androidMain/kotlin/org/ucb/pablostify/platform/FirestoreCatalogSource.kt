package org.ucb.pablostify.platform

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.ucb.pablostify.music.domain.repository.CatalogMetadataSource
import org.ucb.pablostify.music.domain.repository.TrackMetadata

class FirestoreCatalogSource(private val context: Context) : CatalogMetadataSource {
    override suspend fun getMoscowMule(): TrackMetadata? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        val document = withTimeout(10_000) {
            FirebaseFirestore.getInstance().collection("catalog").document("local-moscow-mule")
                .get(Source.SERVER).await()
        }
        if (!document.exists()) return null
        return TrackMetadata(
            title = document.getString("title") ?: return null,
            artist = document.getString("artist") ?: return null,
            album = document.getString("album") ?: return null,
            genre = document.getString("genre") ?: "",
            durationSeconds = document.getLong("durationSeconds")?.toInt() ?: return null,
        )
    }
}
