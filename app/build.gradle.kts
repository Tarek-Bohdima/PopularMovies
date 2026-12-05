// The application shell: MainActivity, the Hilt application class and the Navigation 3 host that
// wires the feature modules together. It contains no screens or data code of its own.
plugins {
    alias(libs.plugins.popularmovies.android.application)
    alias(libs.plugins.popularmovies.android.compose)
    alias(libs.plugins.popularmovies.hilt)
    alias(libs.plugins.kotlin.parcelize)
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
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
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

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}
