// Theme, typography and shared composables (MovieImage is the only Coil call site).
// Depends only on :core:model.
plugins {
    alias(libs.plugins.cinescope.android.library)
    alias(libs.plugins.cinescope.android.compose)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.core.designsystem"
}

dependencies {
    // Shared components (MovieCard, HeroCarousel) render domain movies.
    api(projects.core.model)
    api(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
