/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.model

/** A trailer/video for a movie (domain type; the wire shape is `TrailerDto` in `:core:network`). */
data class Trailer(
    val trailerId: String? = null,
    val key: String? = null,
    val site: String? = null,
    val type: String? = null,
    val name: String? = null,
)
