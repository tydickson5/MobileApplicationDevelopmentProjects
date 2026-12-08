package edu.virginia.cs4720.caravyn.Post.data

import android.util.Log
import androidx.room.FtsOptions
import edu.virginia.cs4720.caravyn.Auth.data.AuthApi
import edu.virginia.cs4720.caravyn.Data.Local.entities.Post
import edu.virginia.cs4720.caravyn.Data.Local.entities.PostDto
import edu.virginia.cs4720.caravyn.Data.Local.entities.ProfileDto
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import java.util.Locale.filter
import kotlin.coroutines.cancellation.CancellationException
import io.github.jan.supabase.postgrest.query.Order

class PostRepository(private val api: PostApi, private val dao: PostDao) {

    val posts: Flow<List<Post>> = dao.observePosts()

    suspend fun refresh(userId: String): Result<Unit> {
        return try {
            val remote = supabase.from("posts")
                .select {
                    filter { eq("user_id", userId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<PostDto>()
            Log.d("Posts", "Supabase returned ${remote.size} posts")
            val entities = remote.map { it.toEntity() }
            dao.upsertAll(entities)
            dao.deleteMissingForUser(userId, entities.map { it.id })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clear() = dao.clear()

    private fun PostDto.toEntity() = Post(
        id = id,
        user_id = user_id,
        caption = caption,
        media_url = media_url,
        media_type = media_type,
        longitude = longitude,
        latitude = latitude,
        created_at = created_at
    )

    suspend fun createPost(createPostRequest: CreatePostRequest): Result<Unit> {
        return try {
            val response = api.createPost(createPostRequest)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val error = response.errorBody()?.string()
                Result.failure(Exception("Create post failed: ${response.code()} $error"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePost(deletePostRequest: DeletePostRequest): Result<Unit> {
        return try {
            val response = api.deletePost(deletePostRequest)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val error = response.errorBody()?.string()
                Result.failure(Exception("Delete post failed: ${response.code()} $error"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePostAndCache(post: Post): Result<Unit> {
        val result = deletePost(
            DeletePostRequest(
                post_id = post.id,
                post_type = post.media_type,
                bucket_path = post.media_url
            )
        )
        if (result.isSuccess) dao.deleteById(post.id)
        return result
    }

    fun observePost(postId: String): Flow<Post?> = dao.observePost(postId)

    fun postsByUser(userId: String): Flow<List<Post>> = dao.observePostsByUser(userId)

    suspend fun refreshAll(): Result<Unit> {
        return try {
            val remote = supabase.from("posts")
                .select {
                    order("created_at", Order.DESCENDING)
                    limit(300)
                }
                .decodeList<PostDto>()
            Log.d("Posts", "refreshAll returned ${remote.size} posts")
            dao.upsertAll(remote.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun usernameFor(userId: String): String? = try {
        supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<ProfileDto>()
            ?.username
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}