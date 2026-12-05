// Theme, typography and shared composables (MovieImage is the only Coil call site).
plugins {
    alias(libs.plugins.popularmovies.android.library)
    alias(libs.plugins.popularmovies.android.compose)
}

android {
    namespace = "com.example.android.popularmovies2.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
