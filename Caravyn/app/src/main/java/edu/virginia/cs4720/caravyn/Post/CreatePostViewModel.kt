package edu.virginia.cs4720.caravyn.Post

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.virginia.cs4720.caravyn.Data.Local.entities.AppDb
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.Post.data.CreatePostRequest
import edu.virginia.cs4720.caravyn.Post.data.PostApi
import edu.virginia.cs4720.caravyn.Post.data.PostRepository
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

private const val BUCKET = "post-media"

class CreatePostViewModel(app: Application) : AndroidViewModel(app) {

    private val postRepository =
        PostRepository(PostApi.create(SessionManager(app)), AppDb.getInstance(app).postDao())

    private val _posting = MutableStateFlow(false)
    val posting: StateFlow<Boolean> = _posting

    fun createPost(
        photoUri: Uri,
        caption: String,
        latitude: Double?,
        longitude: Double?,
        groupId: String,
        state: String,
        onDone: (Boolean) -> Unit
    ) {
        if (_posting.value) return
        _posting.value = true

        viewModelScope.launch {
            val success = try {
                supabase.auth.awaitInitialization()
                val userId = supabase.auth.currentUserOrNull()?.id
                    ?: error("Not signed in")

                val postId = UUID.randomUUID().toString()
                val path = "$userId/$postId/${UUID.randomUUID()}.jpg"

                val bytes = getApplication<Application>().contentResolver
                    .openInputStream(photoUri)?.use { it.readBytes() }
                    ?: error("Couldn't read the photo")

                // 1. Upload the image to Storage
                supabase.storage.from(BUCKET).upload(path, bytes)

                // 2. Create the post on your server
                val request = CreatePostRequest(
                    postId = postId,
                    userId = userId,
                    groupId = groupId,
                    caption = caption,
                    mediaUrl = path,          // the storage path, like your existing posts
                    mediaType = "image",
                    videoUrl = null,
                    latitude = latitude,
                    longitude = longitude,
                    state = state,
                    isHead = true
                )
                postRepository.createPost(request)
                    .onFailure { Log.e("CreatePost", "Server rejected post", it) }
                    .onSuccess { postRepository.refresh(userId) }
                    .isSuccess
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("CreatePost", "Failed", e)
                false
            }

            _posting.value = false
            onDone(success)
        }
    }
}