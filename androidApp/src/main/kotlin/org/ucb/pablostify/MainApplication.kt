package org.ucb.pablostify
import android.app.Application
import org.ucb.pablostify.di.initKoinAndroid
class MainApplication : Application() {
    override fun onCreate() { super.onCreate(); initKoinAndroid(this) }
}
