package org.ucb.pablostify.config
import androidx.room3.*
import org.ucb.pablostify.music.data.dao.TrackDao
import org.ucb.pablostify.music.data.entity.TrackEntity

@Database(entities = [TrackEntity::class], version = 1)
@ConstructedBy(MusicDatabaseConstructor::class)
abstract class MusicDatabase : RoomDatabase() { abstract fun tracks(): TrackDao }
@Suppress("KotlinNoActualForExpect")
expect object MusicDatabaseConstructor : RoomDatabaseConstructor<MusicDatabase> {
    override fun initialize(): MusicDatabase
}
