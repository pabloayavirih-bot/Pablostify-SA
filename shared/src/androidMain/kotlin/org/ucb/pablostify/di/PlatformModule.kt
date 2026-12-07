package org.ucb.pablostify.di
import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import org.koin.dsl.module
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.ucb.pablostify.config.MusicDatabase
import org.ucb.pablostify.music.domain.repository.*
import org.ucb.pablostify.platform.*

fun initKoinAndroid(context: Context) = startKoin {
    androidContext(context)
    modules(dataModule, domainModule, presentationModule, module {
        single { Room.databaseBuilder<MusicDatabase>(context, context.getDatabasePath("pablostify.db").absolutePath)
            .setDriver(AndroidSQLiteDriver()).build() }
        factory<AudioPlayer> { AndroidAudioPlayer(context) }
        single { LocalMusicImporter(context, get()) }
        single<AppearanceStore> { AndroidAppearanceStore(context) }
        single<LibraryStore> { AndroidLibraryStore(context) }
        single<PlaybackController> { AndroidPlaybackController(context) }
        single<AccountGateway> { FirebaseAccountGateway() }
        single<ConfigRepository> { FirebaseConfigRepository(context) }
        single<CatalogMetadataSource> { FirestoreCatalogSource(context) }
        single<NotificationGateway> { AndroidNotificationGateway(context) }
    })
}
