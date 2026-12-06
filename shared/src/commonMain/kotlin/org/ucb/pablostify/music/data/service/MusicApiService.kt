package org.ucb.pablostify.music.data.service
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import kotlinx.serialization.Serializable
import org.ucb.pablostify.music.domain.model.Track

@Serializable data class SearchResponse(val results: List<TrackDto> = emptyList())
@Serializable data class TrackDto(
    val trackId: Long = 0, val trackName: String = "", val artistName: String = "",
    val collectionName: String = "", val artworkUrl100: String = "",
    val primaryGenreName: String = "", val previewUrl: String = "",
) {
    fun toDomain() = Track("itunes-$trackId", trackName, artistName, collectionName,
        artworkUrl100, primaryGenreName, 30, previewUrl)
}
class MusicApiService(private val client: HttpClient) {
    suspend fun search(query: String): List<Track> = client.get("https://itunes.apple.com/search") {
        parameter("term", query); parameter("entity", "song"); parameter("limit", 20)
    }.body<SearchResponse>().results.filter { it.trackId != 0L && it.previewUrl.isNotBlank() }.map { it.toDomain() }
}
