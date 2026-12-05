// Domain types only: plain data classes, no Room / serialization annotations, no Android UI.
plugins {
    alias(libs.plugins.popularmovies.android.library)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.example.android.popularmovies2.core.model"
}
