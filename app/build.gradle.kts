// The application shell: MainActivity, the Hilt application class and the Navigation 3 host that
// wires the feature modules together. It contains no screens or data code of its own.
plugins {
    alias(libs.plugins.popularmovies.android.application)
    alias(libs.plugins.popularmovies.android.compose)
    alias(libs.plugins.popularmovies.hilt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.example.android.popularmovies2"

    defaultConfig {
        applicationId = "com.example.android.popularmovies2"
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // R8 (AGP 9.3+ DSL): code shrinking + optimization, resource shrinking and the default
            // Android keep rules (proguard-android-optimize equivalent). Libraries ship their own
            // consumer rules; app-specific rules go in src/main/keepRules/*.keep (none needed yet).
            optimization {
                enable = true
            }
            // No release keystore is configured in the repo (secrets policy). Local release and
            // benchmark builds are signed with the debug key so they can be installed; a store
            // build must override this with a real signing config from CI secrets.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.feature.movies)
    implementation(projects.feature.detail)
    implementation(projects.core.designsystem)
    implementation(projects.core.model)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.bundles.navigation3)
    implementation(libs.timber)
    // Installs the bundled baseline profile on devices without Play's cloud profiles.
    implementation(libs.androidx.profileinstaller)
    baselineProfile(projects.baselineprofile)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}

// androidx.baselineprofile records the profile on `nonMinifiedRelease`, a copy of `release` it
// makes in finalizeDsl. It turns the legacy isMinifyEnabled off but not the optimization {} DSL,
// so turn that off here (this finalizeDsl runs after the plugin's): a profile recorded on an
// obfuscated build would name classes that change on every build.
androidComponents {
    finalizeDsl { android ->
        android.buildTypes.findByName("nonMinifiedRelease")?.optimization?.enable = false
    }
}
