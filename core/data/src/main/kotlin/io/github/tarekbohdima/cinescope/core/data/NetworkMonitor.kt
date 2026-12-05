package io.github.tarekbohdima.cinescope.core.data

import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.Flow

/**
 * Push-based connectivity signal.
 *
 * `isOnline` emits `true` whenever there's at least one network with both
 * [NetworkCapabilities.NET_CAPABILITY_INTERNET] and
 * [NetworkCapabilities.NET_CAPABILITY_VALIDATED], `false` otherwise. See the rationale
 * for the capability-pair check in the (now-removed) `ConnectionUtils` history — short
 * version: transport checks misfire on captive portals and VPNs.
 *
 * Collect from a `ViewModel` and surface as `StateFlow<Boolean>`; render reactively
 * instead of polling at user-action time.
 */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}
