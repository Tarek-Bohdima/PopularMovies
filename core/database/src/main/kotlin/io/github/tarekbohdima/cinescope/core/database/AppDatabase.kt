package io.github.tarekbohdima.cinescope.core.database

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [MovieEntity::class], version = 2)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    companion object {
        const val DATABASE_NAME = "favorite_movies.db"
    }
}
