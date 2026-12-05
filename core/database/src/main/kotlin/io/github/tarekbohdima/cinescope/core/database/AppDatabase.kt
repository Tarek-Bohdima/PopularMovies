package io.github.tarekbohdima.cinescope.core.database

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase

/**
 * Version 3 (#58) adds the ratings cache (`ratings_lookup`, `ratings`) and version 4 (#63) the
 * watchlist. Adding tables needs no migration code, so each is an auto-migration checked against
 * the committed schema of the version before.
 */
@Database(
    entities = [
        MovieEntity::class,
        RatingsLookupEntity::class,
        RatingEntity::class,
        WatchlistEntity::class,
    ],
    version = 4,
    autoMigrations = [AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4)],
)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    abstract fun ratingsDao(): RatingsDao

    abstract fun watchlistDao(): WatchlistDao

    companion object {
        const val DATABASE_NAME = "favorite_movies.db"
    }
}
