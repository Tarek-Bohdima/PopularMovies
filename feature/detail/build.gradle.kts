plugins {
    alias(libs.plugins.cinescope.android.feature)
}

android {
    namespace = "io.github.tarekbohdima.cinescope.feature.detail"
}

dependencies {
    // YouTube's IFrame player in a WebView: the only way to play YouTube videos in-app that
    // YouTube's terms allow (no stream extraction, so no Media3).
    implementation(libs.androidyoutubeplayer.core)
}
