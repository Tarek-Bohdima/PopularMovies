// The application shell: MainActivity, the Hilt application class and the Navigation 3 host that
// wires the feature modules together. It contains no screens or data code of its own.
plugins {
    alias(libs.plugins.cinescope.android.application)
    alias(libs.plugins.cinescope.android.compose)
    alias(libs.plugins.cinescope.hilt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.baselineprofile)
}

// The Play upload key (#75). Play App Signing holds the key that signs what users install; this
// one only proves an upload came from us. Its keystore and passwords never enter the repo: they
// come from ~/.gradle/gradle.properties locally and from GitHub secrets in the release workflow
// (ORG_GRADLE_PROJECT_*). Without them a release build is signed with the debug key, which Play
// rejects, so local release and benchmark builds still install.
val uploadKeyProperties = listOf(
    "cinescopeUploadStoreFile",
    "cinescopeUploadStorePassword",
    "cinescopeUploadKeyAlias",
    "cinescopeUploadKeyPassword",
).associateWith { providers.gradleProperty(it).orNull }
val missingUploadKeyProperties = uploadKeyProperties.filterValues { it.isNullOrBlank() }.keys
if (missingUploadKeyProperties.size in 1 until uploadKeyProperties.size) {
    // Names only: never print a value.
    throw InvalidUserDataException(
        "Release signing is half configured; missing: $missingUploadKeyProperties",
    )
}
val hasUploadKey = missingUploadKeyProperties.isEmpty()

android {
    namespace = "io.github.tarekbohdima.cinescope"

    signingConfigs {
        if (hasUploadKey) {
            create("upload") {
                storeFile = file(uploadKeyProperties.getValue("cinescopeUploadStoreFile")!!)
                storePassword = uploadKeyProperties.getValue("cinescopeUploadStorePassword")
                keyAlias = uploadKeyProperties.getValue("cinescopeUploadKeyAlias")
                keyPassword = uploadKeyProperties.getValue("cinescopeUploadKeyPassword")
            }
        }
    }

    defaultConfig {
        applicationId = "io.github.tarekbohdima.cinescope"
        // versionName is the release tag without its "v" (the release workflow checks it);
        // versionCode goes up by one for every build uploaded to Play.
        versionCode = 2
        versionName = "1.0.1"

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
            signingConfig = if (hasUploadKey) {
                signingConfigs.getByName("upload")
            } else {
                signingConfigs.getByName("debug")
            }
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
