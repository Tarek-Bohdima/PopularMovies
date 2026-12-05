// Feature UI that knows the shape of the data: the paged movie grid and its load, error and
// offline states, shared by "See all" and Search. Sits above :core:designsystem and below the
// features (checkModuleGraph layer UI); it never sees :core:data.
plugins {
    alias(libs.plugins.cinescope.android.library)
    alias(libs.plugins.cinescope.android.compose)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    api(libs.androidx.paging.compose)
}
