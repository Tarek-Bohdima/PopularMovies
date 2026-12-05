package io.github.tarekbohdima.cinescope.core.database

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase

/**
 * Version 3 (#58) adds the ratings cache (`ratings_lookup`, `ratings`); adding tables needs no
 * migration code, so it's an auto-migration checked against the committed version-2 schema.
 */
@Database(
    entities = [MovieEntity::class, RatingsLookupEntity::class, RatingEntity::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 2, to = 3)],
)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    abstract fun ratingsDao(): RatingsDao

    companion object {
        const val DATABASE_NAME = "favorite_movies.db"
    }
}
