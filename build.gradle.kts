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
    alias(libs.plugins.popularmovies.module.graph)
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
                    "com.example.android.popularmovies2.ui.navigation",
                    "com.example.android.popularmovies2.core.network.di",
                    "com.example.android.popularmovies2.core.database.di",
                    "com.example.android.popularmovies2.core.data.di",
                    "com.example.android.popularmovies2.core.model",
                    "com.example.android.popularmovies2.core.testing",
                )
                classes(
                    "com.example.android.popularmovies2.MoviesApp",
                    "com.example.android.popularmovies2.MainActivity",
                    "com.example.android.popularmovies2.ui.PopularMoviesAppKt",
                    "com.example.android.popularmovies2.core.network.MovieApi",
                    // Wire DTOs (generated serializers); MovieMappers.kt in the same package stays
                    // measured.
                    "com.example.android.popularmovies2.core.network.model.*Dto",
                    "com.example.android.popularmovies2.core.network.model.*Dto\$*",
                    "com.example.android.popularmovies2.core.network.model.*List",
                    "com.example.android.popularmovies2.core.network.model.*List\$*",
                    "com.example.android.popularmovies2.core.network.MovieApi\$*",
                    "com.example.android.popularmovies2.core.database.MovieDao",
                    "com.example.android.popularmovies2.core.database.MovieEntity",
                    "com.example.android.popularmovies2.core.database.AppDatabase",
                    "com.example.android.popularmovies2.core.database.AppDatabase\$*",
                    "com.example.android.popularmovies2.feature.detail.IntentTrailerLauncher",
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
