package org.ucb.pablostify
import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
import org.ucb.pablostify.App
class MainActivity : ComponentActivity() {
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.rgb(16,16,18)),
        )
        setContent { App(requestNotifications = { if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS) }, changeLanguage = { tag ->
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
