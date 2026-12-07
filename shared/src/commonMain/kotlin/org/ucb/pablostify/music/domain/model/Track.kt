package org.ucb.pablostify.music.domain.model

@kotlinx.serialization.Serializable
data class Track(
    val id: String, val title: String, val artist: String,
    val album: String, val cover: String, val genre: String,
    val durationSeconds: Int = 30, val previewUrl: String = "",
    val favorite: Boolean = false,
)
data class MusicConfig(val recommendations: Boolean = true, val source: String = "local")
