package org.ucb.pablostify.music.domain.usecase

import org.ucb.pablostify.music.domain.model.Track
import org.ucb.pablostify.music.domain.repository.MusicRepository

class ObserveTracksUseCase(private val repository: MusicRepository) {
    operator fun invoke() = repository.observeTracks()
}
class ToggleFavoriteUseCase(private val repository: MusicRepository) {
    suspend operator fun invoke(id: String) = repository.toggleFavorite(id)
}
class SearchMusicUseCase(private val repository: MusicRepository) {
    suspend operator fun invoke(query: String): Int {
        require(query.trim().length >= 2) { "Query must contain at least two characters" }
        return repository.searchRemote(query.trim())
    }
}
class FilterTracksUseCase {
    operator fun invoke(tracks: List<Track>, query: String, favorites: Boolean = false): List<Track> =
        tracks.filter { (!favorites || it.favorite) &&
            (query.isBlank() || "${it.title} ${it.artist} ${it.album} ${it.genre}".contains(query.trim(), ignoreCase = true)) }
}
