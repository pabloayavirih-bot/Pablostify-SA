package org.ucb.pablostify.music.data.dao
import androidx.room3.*
import kotlinx.coroutines.flow.Flow
import org.ucb.pablostify.music.data.entity.TrackEntity

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks ORDER BY rowid") fun observeAll(): Flow<List<TrackEntity>>
    @Query("UPDATE tracks SET previewUrl = :url, cover = :cover WHERE id = :id") suspend fun updateImportedAudio(id: String, url: String, cover: String)
    @Query("SELECT COUNT(*) FROM tracks") suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertAll(tracks: List<TrackEntity>)
    @Query("DELETE FROM tracks WHERE id LIKE 'demo-%'") suspend fun deletePlaceholderTracks()
    @Query("UPDATE tracks SET previewUrl = :previewUrl, durationSeconds = :durationSeconds WHERE id = 'local-moscow-mule'")
    suspend fun updateMoscowMuleAudio(previewUrl: String, durationSeconds: Int)
    @Query("UPDATE tracks SET title = :title, artist = :artist, album = :album, genre = :genre WHERE id = 'local-moscow-mule'")
    suspend fun updateMoscowMuleMetadata(title: String, artist: String, album: String, genre: String)
    @Query("UPDATE tracks SET favorite = NOT favorite WHERE id = :id") suspend fun toggleFavorite(id: String)
}
