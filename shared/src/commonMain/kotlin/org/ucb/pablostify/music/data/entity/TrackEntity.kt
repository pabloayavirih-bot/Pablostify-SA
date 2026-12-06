package org.ucb.pablostify.music.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import org.ucb.pablostify.music.domain.model.Track

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String, val title: String, val artist: String,
    val album: String, val cover: String, val genre: String,
    val durationSeconds: Int, val previewUrl: String, val favorite: Boolean = false,
) {
    fun toDomain() = Track(id, title, artist, album, cover, genre, durationSeconds, previewUrl, favorite)
}
fun Track.toEntity() = TrackEntity(id, title, artist, album, cover, genre, durationSeconds, previewUrl, favorite)
