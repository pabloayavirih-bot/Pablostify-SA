package org.ucb.pablostify
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.ucb.pablostify.config.MusicDatabase
import org.ucb.pablostify.music.data.datasource.DemoCatalog
import org.ucb.pablostify.music.data.entity.toEntity

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=android.app.Application::class)
class LocalRoomTest {
    @Test fun favoritesSurviveReopen()=runBlocking {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val file=context.getDatabasePath("room-test.db")
        fun open()=Room.databaseBuilder<MusicDatabase>(context,file.absolutePath).setDriver(AndroidSQLiteDriver()).build()
        var db=open()
        try {
            db.tracks().insertAll(DemoCatalog.tracks.map { it.toEntity() }); db.tracks().toggleFavorite("local-moscow-mule")
            db.close(); db=open(); db.tracks().insertAll(DemoCatalog.tracks.map { it.toEntity() })
            assertEquals(11,db.tracks().count()); assertTrue(db.tracks().observeAll().first().first { it.id=="local-moscow-mule" }.favorite)
        } finally { db.close(); context.deleteDatabase(file.name) }
    }
}
