// Domain types only: plain data classes, no Room / serialization annotations, no Android UI.
plugins {
    alias(libs.plugins.cinescope.android.library)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.core.model"
}
