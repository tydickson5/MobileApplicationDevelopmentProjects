package edu.virginia.cs4720.caravyn

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

@Composable
fun AppAuthCheck(session: SessionManager) {

    val status by supabase.auth.sessionStatus.collectAsStateWithLifecycle()

    when (status) {
        is SessionStatus.Initializing -> {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        }
        else -> {
            // pick the start destination once, when loading finishes
            val start = remember {
                if (status is SessionStatus.Authenticated) "main" else "auth"
            }
            Nav(session = session, startDestination = start)
        }
    }
}