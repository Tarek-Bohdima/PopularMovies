package com.example.android.popularmovies2.core.data

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/** [NetworkMonitor] adapting `ConnectivityManager.NetworkCallback` to a `Flow` (adapter). */
internal class ConnectivityManagerNetworkMonitor(
    private val connectivityManager: ConnectivityManager?,
    private val networkRequest: NetworkRequest,
) : NetworkMonitor {

    // Production assembly happens in `NetworkMonitorModule.networkMonitor(@ApplicationContext)`.
    // This primary constructor is kept open so unit tests can bypass the Android-framework
    // `NetworkRequest.Builder` stubs by passing a mock `NetworkRequest` directly.

    override val isOnline: Flow<Boolean> = callbackFlow {
        val cm = connectivityManager
        if (cm == null) {
            trySend(false)
            close()
            return@callbackFlow
        }

        // Multiple networks (e.g. WiFi + cellular) can be active concurrently; we're
        // online if *any* of them is validated. Track the set and emit set-non-empty.
        val validatedNetworks = mutableSetOf<Network>()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                if (validatedInternet(caps)) {
                    validatedNetworks += network
                } else {
                    validatedNetworks -= network
                }
                trySend(validatedNetworks.isNotEmpty())
            }

            override fun onLost(network: Network) {
                validatedNetworks -= network
                trySend(validatedNetworks.isNotEmpty())
            }
        }

        cm.registerNetworkCallback(networkRequest, callback)

        // Seed: emit the current snapshot so collectors see the right value immediately,
        // not after the first callback fires.
        trySend(validatedInternet(cm.getNetworkCapabilities(cm.activeNetwork)))

        awaitClose { cm.unregisterNetworkCallback(callback) }
    }
        .conflate()
        .distinctUntilChanged()

    private fun validatedInternet(caps: NetworkCapabilities?): Boolean = caps != null &&
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
