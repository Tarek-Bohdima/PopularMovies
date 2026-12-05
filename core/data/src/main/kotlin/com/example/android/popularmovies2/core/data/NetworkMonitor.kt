/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.data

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
