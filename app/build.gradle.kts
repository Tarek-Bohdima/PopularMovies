// The application shell: MainActivity, the Hilt application class and the Navigation 3 host that
// wires the feature modules together. It contains no screens or data code of its own.
plugins {
    alias(libs.plugins.cinescope.android.application)
    alias(libs.plugins.cinescope.android.compose)
    alias(libs.plugins.cinescope.hilt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "io.github.tarekbohdima.cinescope"

    defaultConfig {
        applicationId = "io.github.tarekbohdima.cinescope"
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
    implementation(projects.feature.home)
    implementation(projects.feature.detail)
    implementation(projects.feature.search)
    implementation(projects.feature.library)
    implementation(projects.feature.settings)
    implementation(projects.core.data)
    implementation(projects.core.ui)
    implementation(projects.core.designsystem)
    implementation(projects.core.model)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.bundles.navigation3)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation3)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.timber)
    // Installs the bundled baseline profile on devices without Play's cloud profiles.
    implementation(libs.androidx.profileinstaller)
    baselineProfile(projects.baselineprofile)

    testImplementation(libs.junit)
    testImplementation(projects.core.testing)
    // The list-detail layout is tested with stand-in screens on Robolectric (AppScaffoldTest).
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}

// androidx.baselineprofile records the profile on `nonMinifiedRelease`, a copy of `release` it
// makes in finalizeDsl. It turns the legacy isMinifyEnabled off but not the optimization {} DSL,
// so turn that off here (this finalizeDsl runs after the plugin's): a profile recorded on an
// obfuscated build would name classes that change on every build. Fail the build if the plugin
// hasn't created the build type yet, rather than silently recording an obfuscated profile.
androidComponents {
    finalizeDsl { android ->
        val nonMinifiedRelease = checkNotNull(android.buildTypes.findByName("nonMinifiedRelease")) {
            "androidx.baselineprofile did not create nonMinifiedRelease before this finalizeDsl; " +
                "the profile would be recorded on an obfuscated build"
        }
        nonMinifiedRelease.optimization.enable = false
    }
}

// Second line of defence: R8-renamed classes in the committed profile (e.g. `HSPLa00;->b()V`)
// mean it was recorded on an obfuscated build and matches nothing in the next one.
val checkBaselineProfile by tasks.registering {
    group = "verification"
    description = "Fails if the committed baseline profile names obfuscated classes."
    val profiles = fileTree("src/release/generated/baselineProfiles") { include("*.txt") }
    inputs.files(profiles)
    doLast {
        val obfuscated = Regex("^[HSP]*L[a-z0-9]{1,3};")
        profiles.forEach { profile ->
            val hits = profile.readLines().filter(obfuscated::containsMatchIn)
            check(hits.isEmpty()) {
                "${profile.name} names ${hits.size} obfuscated classes (e.g. ${hits.first()}): " +
                    "it was recorded on a minified build. Regenerate it."
            }
        }
    }
}
tasks.named("check") { dependsOn(checkBaselineProfile) }
tasks.matching { it.name == "generateReleaseBaselineProfile" }.configureEach {
    finalizedBy(checkBaselineProfile)
}
