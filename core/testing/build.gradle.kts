// Shared test utilities (test-only: checkModuleGraph rejects non-test dependencies on it).
plugins {
    alias(libs.plugins.cinescope.android.library)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.core.testing"
}

dependencies {
    api(projects.core.model)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
