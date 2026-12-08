package edu.virginia.cs4720.caravyn.Profile

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.virginia.cs4720.caravyn.Auth.data.AuthApi
import edu.virginia.cs4720.caravyn.Data.Local.entities.AppDb
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.Post.data.PostApi
import edu.virginia.cs4720.caravyn.Post.data.PostRepository
import edu.virginia.cs4720.caravyn.Profile.data.ProfileRepository
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(app: Application): AndroidViewModel(app) {

    private val session = SessionManager(app)
    private val db = AppDb.getInstance(app)
    private val repository = ProfileRepository(AuthApi.create(session), db.profileDao())

    private val postRepository = PostRepository(PostApi.create(session), db.postDao())

    val profile = repository.profile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val posts = profile
        .filterNotNull()
        .flatMapLatest { postRepository.postsByUser(it.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            Log.d("Posts", "Starting onboard")
            repository.onboard()
            Log.d("Posts", "Onboard done, waiting for profile")
            val userId = repository.profile.filterNotNull().first().id
            Log.d("Posts", "Refreshing for user $userId")
            postRepository.refresh(userId)
                .onSuccess { Log.d("Posts", "Refresh succeeded") }
                .onFailure { Log.e("Posts", "Refresh failed", it) }
        }
    }

    fun refreshPosts() {
        viewModelScope.launch {
            val userId = supabase.auth.currentUserOrNull()?.id ?: return@launch
            postRepository.refresh(userId)
                .onSuccess { Log.d("Posts", "Account refresh succeeded") }
                .onFailure { Log.e("Posts", "Account refresh failed", it) }
        }
    }

    fun updateUsername(newUsername: String){
        if (newUsername.isBlank()) return
        val userId = profile.value?.id ?: return
        viewModelScope.launch { repository.updateUsername(userId, newUsername) }
    }

    fun updateUserDefaultView(newUserDefaultView: String){
        val userId = profile.value?.id ?: return
        viewModelScope.launch { repository.updateUserDefaultView(userId, newUserDefaultView) }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            supabase.auth.signOut()      // clears the saved login session
            repository.clear()           // clears the cached profile
            onDone()
        }
    }

}
