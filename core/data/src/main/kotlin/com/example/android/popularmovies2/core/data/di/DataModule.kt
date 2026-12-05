/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.data.di

import com.example.android.popularmovies2.core.data.DefaultFavoritesRepository
import com.example.android.popularmovies2.core.data.DefaultMovieRepository
import com.example.android.popularmovies2.core.data.FavoritesRepository
import com.example.android.popularmovies2.core.data.MovieRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds each public repository interface to its internal implementation. */
@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    @Singleton
    fun bindMovieRepository(impl: DefaultMovieRepository): MovieRepository

    @Binds
    @Singleton
    fun bindFavoritesRepository(impl: DefaultFavoritesRepository): FavoritesRepository
}
