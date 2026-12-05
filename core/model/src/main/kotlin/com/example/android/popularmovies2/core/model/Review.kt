/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.model

/** A TMDb user review (domain type; the wire shape is `ReviewDto` in `:core:network`). */
data class Review(
    val commentId: String? = null,
    val author: String? = null,
    val content: String? = null,
    val reviewUrl: String? = null,
)
