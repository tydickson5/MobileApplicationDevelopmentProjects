package edu.virginia.cs4720.caravyn.Data.Remote

import android.content.Context

/*
I used AI here to help build this class which stores Supabase session token for
use with JWT auth when hitting the API
 */

class SessionManager(context: Context?) {
    private val prefs = context?.applicationContext
        ?.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun saveToken(token: String) = prefs?.edit()?.putString("token", token)?.apply()
    fun getToken(): String? = prefs?.getString("token", null)
    fun clear() = prefs?.edit()?.clear()?.apply()

    fun isLoggedIn(): Boolean = getToken() != null
}