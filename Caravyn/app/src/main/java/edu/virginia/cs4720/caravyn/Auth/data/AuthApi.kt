package edu.virginia.cs4720.caravyn.Auth.data

import edu.virginia.cs4720.caravyn.Data.Local.entities.ProfileDto
import edu.virginia.cs4720.caravyn.Data.Remote.AuthInterceptor
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.connections.supabase
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlin.jvm.java
import retrofit2.http.GET


interface AuthApi {

    @GET("users/onboard")
    suspend fun createOrGetUserProfile(): ProfileDto

    companion object {
        fun create(session: SessionManager): AuthApi {
            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(supabase))
                .build()
            val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
            return Retrofit.Builder()
                .baseUrl("https://activityapp-backend.fly.dev/")     // your server
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(AuthApi::class.java)
        }
    }
}