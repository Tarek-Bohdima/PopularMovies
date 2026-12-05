package io.github.tarekbohdima.cinescope.core.database.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.tarekbohdima.cinescope.core.database.AppDatabase
import io.github.tarekbohdima.cinescope.core.database.FavoritesLocalDataSource
import io.github.tarekbohdima.cinescope.core.database.MovieDao
import io.github.tarekbohdima.cinescope.core.database.RatingsDao
import io.github.tarekbohdima.cinescope.core.database.RatingsLocalDataSource
import io.github.tarekbohdima.cinescope.core.database.RoomFavoritesLocalDataSource
import io.github.tarekbohdima.cinescope.core.database.RoomRatingsLocalDataSource
import io.github.tarekbohdima.cinescope.core.database.RoomWatchlistLocalDataSource
import io.github.tarekbohdima.cinescope.core.database.WatchlistDao
import io.github.tarekbohdima.cinescope.core.database.WatchlistLocalDataSource
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DatabaseModule {

    @Binds
    @Singleton
    fun bindFavoritesLocalDataSource(impl: RoomFavoritesLocalDataSource): FavoritesLocalDataSource

    @Binds
    @Singleton
    fun bindRatingsLocalDataSource(impl: RoomRatingsLocalDataSource): RatingsLocalDataSource

    @Binds
    @Singleton
    fun bindWatchlistLocalDataSource(impl: RoomWatchlistLocalDataSource): WatchlistLocalDataSource

    companion object {
        @Provides
        @Singleton
        fun appDatabase(@ApplicationContext context: Context): AppDatabase =
            Room.databaseBuilder<AppDatabase>(context, AppDatabase.DATABASE_NAME)
                // Room 3 requires a SQLiteDriver. The framework driver uses the OS SQLite (same
                // as Room 2's SupportSQLite path) and adds no native library to the APK.
                .setDriver(AndroidSQLiteDriver())
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()

        @Provides
        fun movieDao(appDatabase: AppDatabase): MovieDao = appDatabase.movieDao()

        @Provides
        fun ratingsDao(appDatabase: AppDatabase): RatingsDao = appDatabase.ratingsDao()

        @Provides
        fun watchlistDao(appDatabase: AppDatabase): WatchlistDao = appDatabase.watchlistDao()
    }
}
