package org.ucb.pablostify.platform
import android.content.Context
import android.net.Uri
import android.media.MediaMetadataRetriever
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.ucb.pablostify.music.data.dao.TrackDao
import org.ucb.pablostify.music.data.entity.toEntity
import org.ucb.pablostify.music.domain.model.Track
import java.io.File
import java.security.MessageDigest

class LocalMusicImporter(private val context: Context, private val dao: TrackDao) {
    suspend fun import(uri: Uri): Track = withContext(Dispatchers.IO) {
        val directory = File(context.filesDir, "music").apply { mkdirs() }
        val temporary = File.createTempFile("import-", ".audio", directory)
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input)
                temporary.outputStream().use { output ->
                    val buffer = ByteArray(65536); var total = 0L
                    while(true) { val count = input.read(buffer); if(count < 0) break; total += count
                        require(total <= 200L*1024*1024) { "Audio too large" }
                        digest.update(buffer,0,count); output.write(buffer,0,count)
                    }
                }
            }
            val hash = digest.digest().joinToString("") { "%02x".format(it) }
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(temporary.absolutePath)
                fun tag(key: Int) = retriever.extractMetadata(key)?.trim()?.takeIf { it.isNotBlank() }
                val duration = tag(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: error("Invalid audio")
                require(duration > 0)
                val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null,null,null)?.use { if(it.moveToFirst()) it.getString(0) else null } ?: "Audio"
                val target = File(directory,"$hash.audio")
                if(!target.exists()) check(temporary.renameTo(target))
                val cover = retriever.embeddedPicture?.takeIf { it.size <= 5*1024*1024 }?.let { bytes ->
                    val image = File(directory,"$hash.jpg"); image.writeBytes(bytes); Uri.fromFile(image).toString()
                } ?: ""
                val track = Track("import-$hash", tag(MediaMetadataRetriever.METADATA_KEY_TITLE) ?: name.substringBeforeLast('.'),
                    tag(MediaMetadataRetriever.METADATA_KEY_ARTIST) ?: "—", tag(MediaMetadataRetriever.METADATA_KEY_ALBUM) ?: "—", cover,
                    tag(MediaMetadataRetriever.METADATA_KEY_GENRE) ?: "", (duration/1000).toInt(), Uri.fromFile(target).toString())
                dao.insertAll(listOf(track.toEntity())); dao.updateImportedAudio(track.id, track.previewUrl, track.cover)
                track
            } finally { retriever.release() }
        } finally { temporary.delete() }
    }
}
