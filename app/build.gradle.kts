plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.legacy.kapt)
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
    compileSdk = 37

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
        dataBinding = true
        viewBinding = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.google.material)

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
    implementation(libs.coil)
    implementation(libs.coil.network.okhttp)

    implementation(libs.timber)
    implementation(libs.expandable.textview)

    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}

kover {
    reports {
        filters {
            excludes {
                // Generated code (Hilt, Room, DataBinding, R, BuildConfig, Parcelize)
                classes(
                    "*_Factory",
                    "*_Factory\$*",
                    "*_MembersInjector",
                    "*_MembersInjector\$*",
                    "*_Provide*Factory",
                    "*_Provide*Factory\$*",
                    "*_Impl",
                    "*_Impl\$*",
                    "*Binding",
                    "*Binding\$*",
                    "*BindingImpl",
                    "*BindingImpl\$*",
                    "*.BR",
                    "*.R",
                    "*.R\$*",
                    "*.BuildConfig",
                    "*.databinding.*",
                    "*.DataBinderMapperImpl",
                    "*.DataBindingTriggerClass",
                    "com.example.android.popularmovies2.DataBinderMapperImpl",
                    "com.example.android.popularmovies2.DataBindingTriggerClass",
                    // Hilt code-gen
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
                packages(
                    "com.example.android.popularmovies2.generated.callback",
                )
                // Hand-written code that's tied to Android framework / DI graph and not
                // realistically JVM-unit-testable. Compose migration deletes most of these.
                packages(
                    "com.example.android.popularmovies2.di",
                    "com.example.android.popularmovies2.di.module",
                    "com.example.android.popularmovies2.data.model",
                    // CoilImageLoader is a thin coil.* delegation; ImageLoader interface has no body
                    "com.example.android.popularmovies2.ui.image",
                )
                classes(
                    "com.example.android.popularmovies2.MoviesApp",
                    "com.example.android.popularmovies2.Constants",
                    "com.example.android.popularmovies2.data.network.MovieApi",
                    "com.example.android.popularmovies2.data.network.MovieApi\$*",
                    "com.example.android.popularmovies2.data.local.MovieDao",
                    "com.example.android.popularmovies2.data.local.AppDatabase",
                    "com.example.android.popularmovies2.data.local.AppDatabase\$*",
                    "com.example.android.popularmovies2.ui.BindingAdapters*",
                    "com.example.android.popularmovies2.ui.EdgeToEdgeKt",
                    "com.example.android.popularmovies2.ui.list.MainActivity",
                    "com.example.android.popularmovies2.ui.list.MainActivity\$*",
                    "com.example.android.popularmovies2.ui.list.MovieAdapter",
                    "com.example.android.popularmovies2.ui.list.MovieAdapter\$*",
                    "com.example.android.popularmovies2.ui.detail.DetailActivity",
                    "com.example.android.popularmovies2.ui.detail.DetailActivity\$*",
                    "com.example.android.popularmovies2.ui.detail.ReviewsAdapter",
                    "com.example.android.popularmovies2.ui.detail.ReviewsAdapter\$*",
                    "com.example.android.popularmovies2.ui.detail.TrailersAdapter",
                    "com.example.android.popularmovies2.ui.detail.TrailersAdapter\$*",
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

// Lint analysis of test sources reads kapt's generated stubs (build/tmp/kapt3/stubs/*) without
// declaring a task dependency on them, so when both run in one invocation lint can parse a stub
// mid-rewrite and crash ("Error while resolving FirRegularClassImpl"). Order them explicitly.
// kapt now only runs DataBinding (legacy-kapt); remove this with DataBinding in the Compose
// migration.
tasks.named { it.startsWith("lintAnalyze") }.configureEach {
    mustRunAfter(tasks.named { it.startsWith("kapt") })
}
