package edu.virginia.cs4720.caravyn.connections

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.android.Android
import io.github.jan.supabase.storage.Storage


const val supabaseUrlDev = "https://coeythfyfwzrwzuqowfe.supabase.co"
const val supabaseKeyDev = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNvZXl0aGZ5Znd6cnd6dXFvd2ZlIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODU4MTE3ODgsImV4cCI6MjEwMTM4Nzc4OH0.P21ym8X6sCtk_moZM0cXnPPws4LUR3Go6TfMxmN2iNc"

const val supabaseUrl = "https://vdxqfhrsuhmqdbpeqtbt.supabase.co"
const val supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZkeHFmaHJzdWhtcWRicGVxdGJ0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzgwMzcwMzMsImV4cCI6MjA5MzYxMzAzM30.6My-s4mropLOelDfcl2KSQAX2gQI2QP0y4Db0pcLICg"

const val dev = false

val supabase = createSupabaseClient(
    supabaseUrl = if (dev) supabaseUrlDev else supabaseUrl,
    supabaseKey = if (dev) supabaseKeyDev else supabaseKey
) {
    install(Auth) {
        scheme = "caravyn"
        host = "login"
    }
    install(Postgrest)
    install(Storage)
    httpEngine = Android.create()
}