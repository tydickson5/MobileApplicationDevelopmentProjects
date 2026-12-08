package edu.virginia.cs4720.caravyn.Data.Local.entities



import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


import edu.virginia.cs4720.caravyn.Auth.data.ProfileDao
import edu.virginia.cs4720.caravyn.Post.data.PostDao

@Database(entities = [Profile::class, Post::class], version = 5, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun postDao(): PostDao

    companion object {
        @Volatile private var INSTANCE: AppDb? = null

        fun getInstance(context: Context): AppDb =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDb::class.java, "caravyn.db")
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
    }
}