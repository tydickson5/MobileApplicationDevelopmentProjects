package edu.virginia.cs4720.caravyn.Map.Views

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.virginia.cs4720.caravyn.Data.Local.entities.AppDb
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.Post.data.PostApi
import edu.virginia.cs4720.caravyn.Post.data.PostRepository
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MapViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = PostRepository(
        PostApi.create(SessionManager(app)),
        AppDb.getInstance(app).postDao()
    )

    val posts = repository.posts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    init {
        viewModelScope.launch {
            supabase.auth.awaitInitialization()
            repository.refreshAll()
                .onFailure { Log.e("Posts", "Map refresh failed", it) }
        }
    }
}