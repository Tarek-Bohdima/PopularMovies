// Favorites and the ratings cache in Room 3. Exposes only the FavoritesLocalDataSource and
// RatingsLocalDataSource interfaces; entities, DAOs, the database and Room implementations are
// internal to this module.
plugins {
    alias(libs.plugins.cinescope.android.library)
    alias(libs.plugins.cinescope.android.room)
    alias(libs.plugins.cinescope.hilt)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.core.database"
}

// Room 3 requires an exported schema; commit schemas/ so schema changes are reviewable and
// migrations can be tested against previous versions.
room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    api(projects.core.model)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(projects.core.testing)
}
