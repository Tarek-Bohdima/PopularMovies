// Shared test utilities (test-only: checkModuleGraph rejects non-test dependencies on it).
plugins {
    alias(libs.plugins.popularmovies.android.library)
}

android {
    namespace = "com.example.android.popularmovies2.core.testing"
}

dependencies {
    api(projects.core.model)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
