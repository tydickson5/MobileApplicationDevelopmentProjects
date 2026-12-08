package edu.virginia.cs4720.caravyn

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.Profile.ThemeMode
import edu.virginia.cs4720.caravyn.Profile.ThemeSettings
import edu.virginia.cs4720.caravyn.connections.supabase
import edu.virginia.cs4720.caravyn.ui.theme.CaravynTheme
import io.github.jan.supabase.auth.handleDeeplinks
import okhttp3.internal.platform.PlatformRegistry.applicationContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeSettings.init(applicationContext)
        supabase.handleDeeplinks(intent)
        enableEdgeToEdge()
        setContent {
            val mode by ThemeSettings.mode.collectAsStateWithLifecycle()
            val darkTheme = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            CaravynTheme(darkTheme = darkTheme) {
                CaravynApp()
            }
        }
    }
    //for return from google sign in
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        supabase.handleDeeplinks(intent)
    }
}

@PreviewScreenSizes
@Composable
fun CaravynApp() {
    Surface(Modifier.fillMaxSize().safeDrawingPadding()) {
        AppAuthCheck(SessionManager(applicationContext))
    }
}


