// The data layer's public face: the MovieRepository (incl. paged lists), FavoritesRepository,
// WatchlistRepository, RatingsRepository, UserPreferencesRepository and NetworkMonitor interfaces.
// Implementations are internal and bound by Hilt; :core:network, :core:database and
// :core:datastore are implementation details that consumers can't see.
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
    implementation(projects.core.datastore)
    api(libs.kotlinx.coroutines.android)
    // Paged lists (MovieRepository exposes Flow<PagingData<Movie>>).
    api(libs.androidx.paging.common)
    implementation(libs.timber)
    testImplementation(projects.core.testing)
    testImplementation(libs.androidx.paging.testing)
}
