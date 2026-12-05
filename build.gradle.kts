// Top-level build file. Plugin versions are pulled from gradle/libs.versions.toml.
// Plugins are declared `apply false` here (one classpath for every module) and applied by the
// convention plugins in build-logic/convention, or by alias in a module.

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.baselineprofile) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.room3) apply false
    alias(libs.plugins.kover)
    alias(libs.plugins.spotless)
    alias(libs.plugins.detekt)
    // Layering guard: `checkModuleGraph` (run in CI next to Detekt).
    alias(libs.plugins.cinescope.module.graph)
}

// Formatting for every Kotlin source and build script in the repo. Spotless does not pick up
// .editorconfig for ktlint on its own, so the style is passed explicitly (and mirrored in
// .editorconfig for the IDE).
val ktlintEditorConfig = mapOf(
    "ktlint_code_style" to "android_studio",
    "max_line_length" to "100",
    // Keep trailing commas (existing house style, as in Now in Android).
    "ij_kotlin_allow_trailing_comma" to "true",
    "ij_kotlin_allow_trailing_comma_on_call_site" to "true",
    // Composables are PascalCase functions.
    "ktlint_function_naming_ignore_when_annotated_with" to "Composable",
    // The grid-density setting, provided once at the root like the theme (#64). Add no others.
    "compose_allowed_composition_locals" to "LocalGridDensity",
)

spotless {
    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get())
            .editorConfigOverride(ktlintEditorConfig)
            .customRuleSets(listOf(libs.compose.rules.ktlint.get().toString()))
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get()).editorConfigOverride(ktlintEditorConfig)
    }
}

// Static analysis over every module's sources (and build-logic). The baseline is empty: new code
// must be clean.
detekt {
    buildUponDefaultConfig = true
    config.setFrom("$rootDir/config/detekt/detekt.yml")
    baseline = file("$rootDir/config/detekt/baseline.xml")
    source.setFrom(
        fileTree(rootDir) {
            include("**/src/*/kotlin/**/*.kt", "**/src/*/java/**/*.kt")
            exclude("**/build/**")
        },
    )
}

// Kover: every Android module applies the plugin (convention plugins); the root merges their
// debug unit-test coverage into one report and one gate (`koverVerify`, `koverHtmlReport`).
dependencies {
    // Every module with a build file, except the instrumentation-only :baselineprofile.
    subprojects
        .filter { it.buildFile.exists() && it.path != ":baselineprofile" }
        .forEach { kover(it) }
}

kover {
    currentProject {
        // Merge only the modules' `debug` variants, so the gate runs debug unit tests once.
        createVariant("aggregated") {}
    }
    reports {
        filters {
            excludes {
                // Generated code (Hilt, Room, R, BuildConfig)
                classes(
                    "*_Factory",
                    "*_Factory\$*",
                    "*_Factory_Impl",
                    "*_MembersInjector",
                    "*_MembersInjector\$*",
                    "*_Provide*Factory",
                    "*_Provide*Factory\$*",
                    "*_Impl",
                    "*_Impl\$*",
                    "*.R",
                    "*.R\$*",
                    "*.BuildConfig",
                    "*.Hilt_*",
                    "*Hilt_*",
                    "*HiltModules*",
                    "*HiltComponents*",
                    "*_GeneratedInjector",
                    "*_GeneratedHilt*",
                    "*_AggregatedAnnotations",
                    "*_ComponentTreeDeps",
                )
                packages(
                    "dagger.hilt.internal.aggregatedroot.codegen",
                    "dagger.hilt.android.internal.modules",
                    "hilt_aggregated_deps",
                )
                // @Preview functions only run in the IDE.
                annotatedBy("androidx.compose.ui.tooling.preview.Preview")
                // Framework / DI glue that isn't realistically JVM-unit-testable. Screens are
                // covered through their stateless composables (Robolectric tests).
                packages(
                    "io.github.tarekbohdima.cinescope.ui.navigation",
                    "io.github.tarekbohdima.cinescope.core.network.di",
                    "io.github.tarekbohdima.cinescope.core.database.di",
                    "io.github.tarekbohdima.cinescope.core.datastore.di",
                    "io.github.tarekbohdima.cinescope.core.data.di",
                    "io.github.tarekbohdima.cinescope.core.model",
                    "io.github.tarekbohdima.cinescope.core.testing",
                )
                classes(
                    "io.github.tarekbohdima.cinescope.CineScopeApplication",
                    "io.github.tarekbohdima.cinescope.MainActivity",
                    "io.github.tarekbohdima.cinescope.ui.CineScopeAppKt",
                    "io.github.tarekbohdima.cinescope.core.network.MovieApi",
                    // Wire DTOs (generated serializers); MovieMappers.kt in the same package stays
                    // measured.
                    "io.github.tarekbohdima.cinescope.core.network.model.*Dto",
                    "io.github.tarekbohdima.cinescope.core.network.model.*Dto\$*",
                    "io.github.tarekbohdima.cinescope.core.network.model.*List",
                    "io.github.tarekbohdima.cinescope.core.network.model.*List\$*",
                    "io.github.tarekbohdima.cinescope.core.network.MovieApi\$*",
                    "io.github.tarekbohdima.cinescope.core.network.OmdbApi",
                    "io.github.tarekbohdima.cinescope.core.network.OmdbApi\$*",
                    "io.github.tarekbohdima.cinescope.core.database.MovieDao",
                    "io.github.tarekbohdima.cinescope.core.database.MovieEntity",
                    "io.github.tarekbohdima.cinescope.core.database.RatingsDao",
                    "io.github.tarekbohdima.cinescope.core.database.RatingsDao\$*",
                    "io.github.tarekbohdima.cinescope.core.database.RatingsLookupEntity",
                    "io.github.tarekbohdima.cinescope.core.database.RatingEntity",
                    "io.github.tarekbohdima.cinescope.core.database.AppDatabase",
                    "io.github.tarekbohdima.cinescope.core.database.AppDatabase\$*",
                    "io.github.tarekbohdima.cinescope.feature.detail.IntentTrailerLauncher",
                    "io.github.tarekbohdima.cinescope.feature.detail.IntentMovieSharer",
                    "io.github.tarekbohdima.cinescope.feature.detail.YouTubeTrailerPlayerKt",
                    "io.github.tarekbohdima.cinescope.feature.detail.YouTubeTrailerPlayerKt\$*",
                )
            }
        }
        verify {
            rule {
                bound {
                    minValue = 60
                    coverageUnits = kotlinx.kover.gradle.plugin.dsl.CoverageUnit.LINE
                }
            }
        }
    }
}
