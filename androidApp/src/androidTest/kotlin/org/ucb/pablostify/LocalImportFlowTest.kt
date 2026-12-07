package org.ucb.pablostify

import android.net.Uri
import android.content.ContextWrapper
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.ucb.pablostify.config.MusicDatabase
import org.ucb.pablostify.platform.LocalMusicImporter
import org.ucb.pablostify.platform.AndroidLibraryStore
import java.io.File

class LocalImportFlowTest {
    @Test fun historySurvivesStoreRecreation() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedName = "library-test-${System.nanoTime()}"
        val isolated = object : ContextWrapper(context) {
            override fun getSharedPreferences(name: String, mode: Int) =
                baseContext.getSharedPreferences(isolatedName, mode)
        }
        try {
            val first = AndroidLibraryStore(isolated)
            first.record("local-moscow-mule")
            first.record("local-tarot")
            first.record("local-moscow-mule")
            val reopened = AndroidLibraryStore(isolated)
            assertEquals(listOf("local-moscow-mule", "local-tarot"), reopened.data.value.recentIds)
        } finally {
            context.deleteSharedPreferences(isolatedName)
        }
    }

    @Test fun importReadsTagsPersistsAudioAndSurvivesDatabaseReopen() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseFile = context.getDatabasePath("import-${System.nanoTime()}.db")
        val source = File(context.cacheDir, "import-${System.nanoTime()}.mp3")
        context.assets.open("moscow_mule.mp3").use { input -> source.outputStream().use(input::copyTo) }
        fun open() = Room.databaseBuilder<MusicDatabase>(context, databaseFile.absolutePath)
            .setDriver(AndroidSQLiteDriver()).build()
        var db = open()
        var importedAudio: File? = null
        var importedCover: File? = null
        try {
            val imported = LocalMusicImporter(context, db.tracks()).import(Uri.fromFile(source))
            importedAudio = File(imported.previewUrl.removePrefix("file://"))
            importedCover = File(context.filesDir, "music/${imported.id.removePrefix("import-")}.jpg")
            assertEquals("Moscow Mule", imported.title)
            assertEquals("Un Verano Sin Ti", imported.album)
            assertTrue(imported.durationSeconds > 200)
            assertTrue(importedAudio.exists())
            assertTrue(importedCover.exists())

            db.close()
            db = open()
            val persisted = db.tracks().observeAll().first().single { it.id == imported.id }
            assertEquals(imported.title, persisted.title)
            assertEquals(imported.previewUrl, persisted.previewUrl)
            assertEquals(imported.cover, persisted.cover)
        } finally {
            db.close()
            context.deleteDatabase(databaseFile.name)
            importedAudio?.delete()
            importedCover?.delete()
            source.delete()
        }
    }
}
