package edu.virginia.cs4720.caravyn.Auth.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import edu.virginia.cs4720.caravyn.Data.Local.entities.Profile
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles LIMIT 1")
    fun observeProfile(): Flow<Profile?>
    @Upsert
    suspend fun upsert(profile: Profile)

    @Query("DELETE FROM profiles")
    suspend fun clear()

    @Query("UPDATE profiles SET username = :newUsername WHERE id = :user_id")
    suspend fun updateUsername(user_id: String, newUsername: String)

    @Query("UPDATE profiles SET user_default_view = :newUserDefaultView WHERE id = :user_id")
    suspend fun updateUserDefaultView(user_id: String, newUserDefaultView: String)
}