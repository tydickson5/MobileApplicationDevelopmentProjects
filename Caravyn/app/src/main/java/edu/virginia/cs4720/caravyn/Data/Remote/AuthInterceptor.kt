package edu.virginia.cs4720.caravyn.Data.Remote

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import okhttp3.Interceptor
import okhttp3.Response
import io.github.jan.supabase.auth.mfa.FactorType

/*
I used AI here to attach JWT token to all outgoing API calls
 */

class AuthInterceptor(private val supabase: SupabaseClient) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = supabase.auth.currentSessionOrNull()?.accessToken
        Log.d("Auth", "token present = ${token != null}")
        val request = if (token != null)
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        else chain.request()
        return chain.proceed(request)
    }
}