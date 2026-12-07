package org.ucb.pablostify
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.ucb.pablostify.platform.AndroidAppearanceStore
import org.ucb.pablostify.music.domain.repository.Appearance

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=Application::class)
class AppearanceTest {
    @Test fun preferencesSurviveStoreRecreation() {
        val app=ApplicationProvider.getApplicationContext<Application>()
        val store=AndroidAppearanceStore(app)
        try {
            store.save(Appearance("light",1.4f))
            assertEquals(Appearance("light",1.4f),AndroidAppearanceStore(app).read())
            store.save(Appearance("system",1.2f))
            assertEquals(Appearance("system",1.2f),AndroidAppearanceStore(app).read())
        } finally { store.save(Appearance()) }
    }
}
