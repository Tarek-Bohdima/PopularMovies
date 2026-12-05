// The user's settings in Preferences DataStore. Exposes only the UserPreferencesDataSource
// interface; the DataStore and its implementation are internal to this module.
plugins {
    alias(libs.plugins.cinescope.android.library)
    alias(libs.plugins.cinescope.hilt)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.core.datastore"
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.timber)
    testImplementation(projects.core.testing)
}
