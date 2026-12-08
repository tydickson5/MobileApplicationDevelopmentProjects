package edu.virginia.cs4720.caravyn.Auth.data

import edu.virginia.cs4720.caravyn.Data.Local.entities.Profile
import edu.virginia.cs4720.caravyn.Profile.data.ProfileRepository
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.cancellation.CancellationException

class AuthRepository(private val api: AuthApi, private val profileRepository: ProfileRepository) {

    fun updateUsername() {}

    suspend fun loginWithEmail(email: String, password: String): Result<Unit> = try {
        val response = supabase.auth.signInWith(Email){
            this.email = email
            this.password = password
        }
        profileRepository.onboard()          // calls onboard and saves to Room

    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun loginWithGoogle() {}

    suspend fun signupWithEmail(email: String, password: String): Result<Unit> = try {
        val response = supabase.auth.signUpWith(Email){
            this.email = email
            this.password = password
        }
        profileRepository.onboard()          // calls onboard and saves to Room
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun signInWithGoogle(): Result<Unit> = try {
        val response = supabase.auth.signInWith(Google)
        profileRepository.onboard()          // calls onboard and saves to Room
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}