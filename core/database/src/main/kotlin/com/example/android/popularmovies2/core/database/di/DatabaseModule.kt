/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.database.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.android.popularmovies2.core.database.AppDatabase
import com.example.android.popularmovies2.core.database.FavoritesLocalDataSource
import com.example.android.popularmovies2.core.database.MovieDao
import com.example.android.popularmovies2.core.database.RoomFavoritesLocalDataSource
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DatabaseModule {

    @Binds
    @Singleton
    fun bindFavoritesLocalDataSource(impl: RoomFavoritesLocalDataSource): FavoritesLocalDataSource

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
    }
}
