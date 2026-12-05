package com.example.android.popularmovies2.buildlogic

import com.android.build.api.dsl.CommonExtension
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal const val MIN_SDK = 26
internal const val TARGET_SDK = 36
private const val COMPILE_SDK = 37

// 37.1 (minor SDK): Compose 1.13's AAR metadata requires compiling against it.
private const val COMPILE_SDK_MINOR = 1

/**
 * Settings shared by every Android module (application and library). Java 17 is set only through
 * compileOptions: built-in Kotlin derives jvmTarget from targetCompatibility.
 */
internal fun Project.configureAndroidCommon(android: CommonExtension) {
    android.compileSdk {
        version = release(COMPILE_SDK) {
            minorApiLevel = COMPILE_SDK_MINOR
        }
    }
    android.defaultConfig.minSdk = MIN_SDK
    android.compileOptions.sourceCompatibility = JavaVersion.VERSION_17
    android.compileOptions.targetCompatibility = JavaVersion.VERSION_17
    android.testOptions.unitTests.isReturnDefaultValues = true
    // Robolectric (Compose UI tests on the JVM) needs merged resources and the manifest.
    android.testOptions.unitTests.isIncludeAndroidResources = true
}

/**
 * Kover for an application or library module. Its `aggregated` variant (debug unit tests only) is
 * what the root project merges into one report and one gate (`koverVerifyAggregated`).
 */
internal fun Project.configureKover() {
    pluginManager.apply(libs.pluginId("kover"))
    extensions.configure<KoverProjectExtension> {
        currentProject {
            createVariant("aggregated") {
                add("debug")
            }
        }
    }
}
