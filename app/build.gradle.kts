plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kover)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room3)
}

// Sourced from ~/.gradle/gradle.properties (local) or ORG_GRADLE_PROJECT_myTMDBApiKey (CI).
// Surrounding double-quotes are required: a String BuildConfigField's value must carry its own
// quotes (see the variant API block below).
val myTMDBApiKey: String = providers.gradleProperty("myTMDBApiKey").orNull
    ?: throw InvalidUserDataException(
        "Missing Gradle property 'myTMDBApiKey'. Add myTMDBApiKey=\"<YOUR_TMDB_V3_KEY>\" to " +
            "~/.gradle/gradle.properties (see README).",
    )

android {
    namespace = "com.example.android.popularmovies2"
    // 37.1 (minor SDK): Compose 1.13's AAR metadata requires compiling against it. Compile-time
    // API surface only; targetSdk stays 36.
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.android.popularmovies2"
        minSdk = 26
        targetSdk = 36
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

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        // Robolectric (Compose UI tests on the JVM) needs merged resources and the manifest.
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)

    // Compose (BOM-aligned) + Navigation 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.compose)
    implementation(libs.bundles.navigation3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Lifecycle (runtime + viewmodel KTX; LiveData artifact retired with #20)
    implementation(libs.bundles.lifecycle)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Retrofit / OkHttp (OkHttp version pinned by its BOM; Retrofit 3 is built against OkHttp 4.12)
    implementation(platform(libs.square.okhttp.bom))
    implementation(libs.bundles.retrofit)

    // Room 3
    implementation(libs.androidx.room3.runtime)
    implementation(libs.androidx.sqlite.framework)
    ksp(libs.androidx.room3.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    // Image loading
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    implementation(libs.timber)

    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    // Hosts createComposeRule()'s empty ComponentActivity (debug manifest only).
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}

kover {
    reports {
        filters {
            excludes {
                // Generated code (Hilt, Room, R, BuildConfig, Parcelize)
                classes(
                    "*_Factory",
                    "*_Factory\$*",
                    "*_MembersInjector",
                    "*_MembersInjector\$*",
                    "*_Provide*Factory",
                    "*_Provide*Factory\$*",
                    "*_Impl",
                    "*_Impl\$*",
                    "*.R",
                    "*.R\$*",
                    "*.BuildConfig",
                    // Hilt code-gen (incl. assisted-injection factories)
                    "*.Hilt_*",
                    "*Hilt_*",
                    "*HiltModules*",
                    "*HiltComponents*",
                    "*_GeneratedInjector",
                    "*_GeneratedHilt*",
                    "*_AggregatedAnnotations",
                    "*_ComponentTreeDeps",
                    "*_Factory_Impl",
                )
                packages(
                    "dagger.hilt.internal.aggregatedroot.codegen",
                    "dagger.hilt.android.internal.modules",
                    "hilt_aggregated_deps",
                )
                // @Preview functions only run in the IDE.
                annotatedBy("androidx.compose.ui.tooling.preview.Preview")
                // Hand-written code tied to the Android framework / DI graph and not realistically
                // JVM-unit-testable. Screens are covered through their stateless composables
                // (Robolectric tests); the Hilt-wired entry points and NavDisplay host are not.
                packages(
                    "com.example.android.popularmovies2.di",
                    "com.example.android.popularmovies2.di.module",
                    "com.example.android.popularmovies2.data.model",
                    "com.example.android.popularmovies2.ui.navigation",
                )
                classes(
                    "com.example.android.popularmovies2.MoviesApp",
                    "com.example.android.popularmovies2.MainActivity",
                    "com.example.android.popularmovies2.Constants",
                    "com.example.android.popularmovies2.data.network.MovieApi",
                    "com.example.android.popularmovies2.data.network.MovieApi\$*",
                    "com.example.android.popularmovies2.data.local.MovieDao",
                    "com.example.android.popularmovies2.data.local.AppDatabase",
                    "com.example.android.popularmovies2.data.local.AppDatabase\$*",
                    "com.example.android.popularmovies2.ui.PopularMoviesAppKt",
                    "com.example.android.popularmovies2.ui.detail.YouTubeKt",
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

// Room 3 requires an exported schema; commit app/schemas/ so schema changes are reviewable and
// migrations can be tested against previous versions.
room3 {
    schemaDirectory("$projectDir/schemas")
}

// AGP 9 variant API (new DSL) — replaces `buildTypes.all { buildConfigField(...) }`.
androidComponents {
    onVariants { variant ->
        variant.buildConfigFields?.put(
            "TMDB_API_KEY",
            com.android.build.api.variant.BuildConfigField(
                "String",
                myTMDBApiKey,
                "TMDb v3 API key",
            ),
        )
    }
}
