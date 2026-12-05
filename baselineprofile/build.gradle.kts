// Generates :app's baseline profile (BaselineProfileGenerator) and measures cold startup with and
// without it (StartupBenchmark). Run on a connected device or emulator (API 33+):
//   ./gradlew :app:generateReleaseBaselineProfile
//   ./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest
plugins {
    alias(libs.plugins.popularmovies.android.test)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.example.android.popularmovies2.baselineprofile"
    targetProjectPath = ":app"
    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Emulator numbers are only indicative; real measurements need a physical device.
        testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "EMULATOR"
    }
}

baselineProfile {
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.uiautomator)
    implementation(libs.androidx.benchmark.macro.junit4)
}
