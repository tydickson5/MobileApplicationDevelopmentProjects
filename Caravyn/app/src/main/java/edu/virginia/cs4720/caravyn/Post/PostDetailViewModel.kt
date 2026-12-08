package edu.virginia.cs4720.caravyn.Post

import android.app.Application
import android.util.Log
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

class PostDetailViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = PostRepository(
        PostApi.create(SessionManager(app)),
        AppDb.getInstance(app).postDao()
    )

    private val _deleting = MutableStateFlow(false)
    val deleting: StateFlow<Boolean> = _deleting

    fun observePost(postId: String): Flow<Post?> = repository.observePost(postId)

    suspend fun usernameFor(userId: String): String? = repository.usernameFor(userId)

    fun delete(post: Post, onDone: (Boolean) -> Unit) {
        if (_deleting.value) return
        _deleting.value = true
        viewModelScope.launch {
            val ok = repository.deletePostAndCache(post)
                .onFailure { Log.e("PostDetail", "Delete failed", it) }
                .isSuccess
            _deleting.value = false
            onDone(ok)
        }
    }
}