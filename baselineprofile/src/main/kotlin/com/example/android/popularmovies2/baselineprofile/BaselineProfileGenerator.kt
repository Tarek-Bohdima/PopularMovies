package com.example.android.popularmovies2.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Records the classes and methods used on the critical user journey so ART compiles them ahead of
 * time. Writes app/src/release/generated/baselineProfiles/ via
 * `./gradlew :app:generateReleaseBaselineProfile` (commit the result).
 *
 * Two collections, merged by the plugin: [startup] (cold start until the grid shows) is the only
 * one in the startup profile, which R8 uses to lay out the primary dex; [criticalUserJourney]
 * (grid scroll, detail and back) goes into the baseline profile only, so its classes don't
 * crowd the startup dex.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun startup() = rule.collect(packageName = PACKAGE_NAME, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
        waitForMovieGrid()
    }

    @Test
    fun criticalUserJourney() =
        rule.collect(packageName = PACKAGE_NAME, includeInStartupProfile = false) {
            pressHome()
            startActivityAndWait()
            waitForMovieGrid()
            scrollMovieGrid()
            openMovieDetailAndReturn()
        }
}
