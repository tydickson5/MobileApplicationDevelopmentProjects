package edu.virginia.cs4720.caravyn.Post.data

import edu.virginia.cs4720.caravyn.Data.Remote.AuthInterceptor
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.connections.supabase
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory


@Serializable
data class CreatePostRequest(
    val postId: String,
    val userId: String,
    val groupId: String,
    val caption: String,
    val mediaUrl: String,
    val mediaType: String,
    val videoUrl: String?,          // use String? if photo posts have no video
    val latitude: Double?,
    val longitude: Double?,
    val state: String,
    val isHead: Boolean,
)

@Serializable
data class DeletePostRequest(
    val post_id: String,
    val post_type: String,
    val bucket_path: String
)

interface PostApi{

    @POST("posts/create")
    suspend fun createPost(@Body request: CreatePostRequest): Response<Unit>

    @POST("posts/delete")
    suspend fun deletePost(@Body request: DeletePostRequest): Response<Unit>

    companion object {
        fun create(session: SessionManager): PostApi {
            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(supabase))
                .build()
            val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
            return Retrofit.Builder()
                .baseUrl("https://activityapp-backend.fly.dev/")
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(PostApi::class.java)
        }
    }

}