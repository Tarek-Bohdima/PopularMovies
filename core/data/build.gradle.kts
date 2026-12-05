// The data layer's public face: MovieRepository, FavoritesRepository and NetworkMonitor
// interfaces. Implementations are internal and bound by Hilt; :core:network and :core:database
// are implementation details that consumers can't see.
plugins {
    alias(libs.plugins.cinescope.android.library)
    alias(libs.plugins.cinescope.hilt)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.core.data"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.network)
    implementation(projects.core.database)
    api(libs.kotlinx.coroutines.android)
    testImplementation(projects.core.testing)
}
