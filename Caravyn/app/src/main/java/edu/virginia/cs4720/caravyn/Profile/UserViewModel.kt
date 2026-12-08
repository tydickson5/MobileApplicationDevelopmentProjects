package edu.virginia.cs4720.caravyn.Profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.virginia.cs4720.caravyn.Data.Local.entities.AppDb
import edu.virginia.cs4720.caravyn.Data.Local.entities.Post
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.Post.data.PostApi
import edu.virginia.cs4720.caravyn.Post.data.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = PostRepository(
        PostApi.create(SessionManager(app)),
        AppDb.getInstance(app).postDao()
    )

    private val _username = MutableStateFlow<String?>(null)
    val username: StateFlow<String?> = _username

    fun posts(userId: String): Flow<List<Post>> = repository.postsByUser(userId)

    fun load(userId: String) {
        viewModelScope.launch { _username.value = repository.usernameFor(userId) }
        viewModelScope.launch { repository.refresh(userId) }
    }
}