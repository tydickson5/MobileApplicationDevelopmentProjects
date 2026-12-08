package edu.virginia.cs4720.caravyn.Post.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import edu.virginia.cs4720.caravyn.Data.Local.entities.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    @Query("SELECT * FROM posts ORDER BY created_at DESC")
    fun observePosts(): Flow<List<Post>>

    @Upsert
    suspend fun upsertAll(posts: List<Post>)

    @Query("DELETE FROM posts")
    suspend fun clear()

    @Query("SELECT * FROM posts WHERE id = :postId")
    fun observePost(postId: String): Flow<Post?>

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deleteById(postId: String)

    //get other users posts
    @Query("SELECT * FROM posts WHERE user_id = :userId ORDER BY created_at DESC")
    fun observePostsByUser(userId: String): Flow<List<Post>>

    //update users posts when deleting a post
    @Query("DELETE FROM posts WHERE user_id = :userId AND id NOT IN (:keepIds)")
    suspend fun deleteMissingForUser(userId: String, keepIds: List<String>)

    @Transaction
    suspend fun replaceAll(posts: List<Post>) {
        if (posts.isEmpty()) return   // never wipe the cache on an empty result
        upsertAll(posts)
    }


}
