package edu.virginia.cs4720.caravyn.Profile.data

import android.R
import edu.virginia.cs4720.caravyn.Auth.data.AuthApi
import edu.virginia.cs4720.caravyn.Auth.data.ProfileDao
import edu.virginia.cs4720.caravyn.Data.Local.entities.Profile
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.cancellation.CancellationException
import io.github.jan.supabase.postgrest.from


class ProfileRepository(private val api: AuthApi, private val dao: ProfileDao) {

    val profile: Flow<Profile?> = dao.observeProfile()

    suspend fun onboard(): Result<Unit> = try {
        val dto = api.createOrGetUserProfile()
        dao.upsert(Profile(id = dto.id, username = dto.username, user_default_view = dto.user_default_view, created_at = dto.created_at))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateUsername(userId: String, newUsername: String): Result<Unit> = try {
        supabase.from("profiles").update(
            {
                set("username", newUsername)
            }
        ) {
            filter {
                eq("id", userId)
            }
        }
        dao.updateUsername(userId, newUsername)

        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateUserDefaultView(userId: String, userDefaultView: String): Result<Unit> = try {
        supabase.from("profiles").update(
            {
                set("user_default_view", userDefaultView)
            }
        ) {
            filter {
                eq("id", userId)
            }

        }
        dao.updateUserDefaultView(userId, userDefaultView)

        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }


    suspend fun clear() = dao.clear()


}