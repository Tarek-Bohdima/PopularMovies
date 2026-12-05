package io.github.tarekbohdima.cinescope.core.data.di

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.tarekbohdima.cinescope.core.data.ConnectivityManagerNetworkMonitor
import io.github.tarekbohdima.cinescope.core.data.NetworkMonitor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkMonitorModule {
    @Provides
    @Singleton
    fun networkMonitor(@ApplicationContext context: Context): NetworkMonitor {
        val cm = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        return ConnectivityManagerNetworkMonitor(cm, request)
    }
}
