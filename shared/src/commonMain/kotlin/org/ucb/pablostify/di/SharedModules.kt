package org.ucb.pablostify.di
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModelOf
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.HttpTimeout
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.ucb.pablostify.config.MusicDatabase
import org.ucb.pablostify.music.data.service.MusicApiService
import org.ucb.pablostify.music.data.repository.MusicRepositoryImpl
import org.ucb.pablostify.music.domain.repository.MusicRepository
import org.ucb.pablostify.music.domain.usecase.*
import org.ucb.pablostify.music.presentation.viewmodel.MusicViewModel

val dataModule = module {
    single { HttpClient {
        expectSuccess = true
        install(HttpTimeout) { requestTimeoutMillis = 15000; connectTimeoutMillis = 10000 }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    } }
    single { get<MusicDatabase>().tracks() }
    single { MusicApiService(get()) }
    single<MusicRepository> { MusicRepositoryImpl(get(), get(), get()) }
}
val domainModule = module {
    factory { ObserveTracksUseCase(get()) }; factory { ToggleFavoriteUseCase(get()) }
    factory { SearchMusicUseCase(get()) }; factory { FilterTracksUseCase() }
}
val presentationModule = module { viewModelOf(::MusicViewModel) }
