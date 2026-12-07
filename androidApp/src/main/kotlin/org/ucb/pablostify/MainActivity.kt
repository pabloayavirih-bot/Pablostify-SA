package org.ucb.pablostify
import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.koin.core.context.GlobalContext
import org.ucb.pablostify.platform.LocalMusicImporter
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
import org.ucb.pablostify.App
class MainActivity : ComponentActivity() {
    private var importing by mutableStateOf(false)
    private val picker = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if(uris.isNotEmpty()) lifecycleScope.launch {
            importing = true
            var failed = false
            try {
                val importer = GlobalContext.get().get<LocalMusicImporter>()
                for(uri in uris) try { importer.import(uri) } catch(e: CancellationException) { throw e } catch(_: Exception) { failed = true }
                android.widget.Toast.makeText(this@MainActivity, if (failed) "No se pudo importar algún archivo" else "Importación finalizada", android.widget.Toast.LENGTH_LONG).show()
            } finally { importing = false }
        }
    }
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.rgb(16,16,18)),
        )
        setContent { App(importMusic = { picker.launch(arrayOf("audio/*")) }, importing = importing, requestNotifications = { if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS) }, changeLanguage = { tag ->
            if (Build.VERSION.SDK_INT >= 33) getSystemService(android.app.LocaleManager::class.java).applicationLocales = android.os.LocaleList.forLanguageTags(tag)
            else {
                val config = android.content.res.Configuration(resources.configuration)
                config.setLocale(java.util.Locale.forLanguageTag(tag))
                @Suppress("DEPRECATION")
                resources.updateConfiguration(config, resources.displayMetrics)
                recreate()
            }
        }) }
    }
}
