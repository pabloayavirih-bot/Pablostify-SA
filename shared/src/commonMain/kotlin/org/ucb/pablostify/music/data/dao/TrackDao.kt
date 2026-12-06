package org.ucb.pablostify.music.data.dao
import androidx.room3.*
import kotlinx.coroutines.flow.Flow
import org.ucb.pablostify.music.data.entity.TrackEntity

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks ORDER BY rowid") fun observeAll(): Flow<List<TrackEntity>>
    @Query("SELECT COUNT(*) FROM tracks") suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertAll(tracks: List<TrackEntity>)
    @Query("UPDATE tracks SET title = :title, artist = :artist, album = :album, genre = :genre, durationSeconds = :durationSeconds WHERE id = 'local-moscow-mule'")
    suspend fun updateMoscowMuleMetadata(title: String, artist: String, album: String, genre: String, durationSeconds: Int)
    @Query("UPDATE tracks SET favorite = NOT favorite WHERE id = :id") suspend fun toggleFavorite(id: String)
}
