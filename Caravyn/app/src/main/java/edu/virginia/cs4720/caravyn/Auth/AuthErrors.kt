package edu.virginia.cs4720.caravyn.Auth

import java.io.IOException

fun friendlyAuthError(e: Throwable): String {
    val msg = e.message?.lowercase().orEmpty()
    return when {
        "invalid login credentials" in msg -> "Incorrect email or password."
        "already registered" in msg || "already exists" in msg ->
            "An account with this email already exists."
        "email not confirmed" in msg -> "Please confirm your email, then log in."
        "password" in msg && ("least" in msg || "weak" in msg || "short" in msg) ->
            "Password is too weak. Try a longer one."
        "valid email" in msg || "invalid email" in msg || "unable to validate email" in msg ->
            "Enter a valid email address."
        "rate limit" in msg || "too many" in msg ->
            "Too many attempts. Wait a minute and try again."
        e is IOException || "timeout" in msg || "unable to resolve" in msg ->
            "Can't reach the server. Check your connection."
        else -> "Something went wrong. Please try again."
    }
}

fun validateEmailAndPassword(email: String, password: String, checkLength: Boolean): String? = when {
    email.isBlank() -> "Enter your email."
    !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
        "Enter a valid email address."
    password.isEmpty() -> "Enter your password."
    checkLength && password.length < 8 -> "Password must be at least 8 characters."
    else -> null
}