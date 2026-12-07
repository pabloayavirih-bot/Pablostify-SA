package org.ucb.pablostify
import androidx.test.platform.app.InstrumentationRegistry
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Test
import org.junit.Assert.*
import org.ucb.pablostify.config.MusicDatabase
import org.ucb.pablostify.music.data.datasource.DemoCatalog
import org.ucb.pablostify.music.data.entity.toEntity

class RoomIntegrationTest {
    @Test fun favoritesSurviveDatabaseReopeningAndReseeding()=runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val file=context.getDatabasePath("integration-${System.nanoTime()}.db")
        fun open()=Room.databaseBuilder<MusicDatabase>(context,file.absolutePath).setDriver(AndroidSQLiteDriver()).build()
        var db=open()
        try {
            db.tracks().insertAll(DemoCatalog.tracks.map { it.toEntity() })
            db.tracks().toggleFavorite("local-moscow-mule"); db.close(); db=open()
            db.tracks().insertAll(DemoCatalog.tracks.map { it.toEntity() })
            val tracks=db.tracks().observeAll().first()
            assertEquals(11,tracks.size)
            assertTrue(tracks.single { it.id=="local-moscow-mule" }.favorite)
        } finally { db.close(); context.deleteDatabase(file.name) }
    }
}
