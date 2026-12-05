package io.github.tarekbohdima.cinescope.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.tarekbohdima.cinescope.core.datastore.DataStoreUserPreferencesDataSource
import io.github.tarekbohdima.cinescope.core.datastore.UserPreferencesDataSource
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataStoreModule {

    @Binds
    @Singleton
    fun bindUserPreferencesDataSource(
        impl: DataStoreUserPreferencesDataSource,
    ): UserPreferencesDataSource

    companion object {
        /** One DataStore per file for the whole process: a second one on it would throw. */
        @Provides
        @Singleton
        fun userPreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                produceFile = { context.preferencesDataStoreFile("user_preferences") },
            )
    }
}
