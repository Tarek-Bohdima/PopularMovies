// The data layer's public face: MovieRepository, FavoritesRepository and NetworkMonitor
// interfaces. Implementations are internal and bound by Hilt; :core:network and :core:database
// are implementation details that consumers can't see.
plugins {
    alias(libs.plugins.popularmovies.android.library)
    alias(libs.plugins.popularmovies.hilt)
}

android {
    namespace = "com.example.android.popularmovies2.core.data"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.network)
    implementation(projects.core.database)
    api(libs.kotlinx.coroutines.android)
    testImplementation(projects.core.testing)
}
