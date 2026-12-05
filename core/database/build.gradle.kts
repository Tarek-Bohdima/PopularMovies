// Favorites in Room 3. Exposes only the FavoritesLocalDataSource interface; the entity, DAO,
// database and Room implementation are internal to this module.
plugins {
    alias(libs.plugins.popularmovies.android.library)
    alias(libs.plugins.popularmovies.android.room)
    alias(libs.plugins.popularmovies.hilt)
}

android {
    namespace = "com.example.android.popularmovies2.core.database"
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
