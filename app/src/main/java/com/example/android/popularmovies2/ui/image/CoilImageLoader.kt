/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.ui.image

import android.widget.ImageView
import androidx.annotation.DrawableRes
import coil3.load
import coil3.request.crossfade
import coil3.request.placeholder

/**
 * Coil 3-backed [ImageLoader]. The only file in `src/main` that imports `coil3.*` —
 * everything else stays on the [ImageLoader] abstraction.
 */
class CoilImageLoader : ImageLoader {
    override fun load(view: ImageView, url: String?, @DrawableRes placeholderRes: Int?) {
        if (url.isNullOrEmpty()) return
        view.load(url) {
            crossfade(true)
            placeholderRes?.let(::placeholder)
        }
    }
}
