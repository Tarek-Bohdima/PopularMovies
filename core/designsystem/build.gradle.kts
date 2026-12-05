// Theme, typography and shared composables (MovieImage is the only Coil call site).
plugins {
    alias(libs.plugins.cinescope.android.library)
    alias(libs.plugins.cinescope.android.compose)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
