plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kover)
    alias(libs.plugins.hilt)
}

// Sourced from ~/.gradle/gradle.properties (local) or ORG_GRADLE_PROJECT_myTMDBApiKey (CI).
// Surrounding double-quotes are required: the value is interpolated verbatim into a Java
// string literal by `buildConfigField` below. Will be replaced with the typed BuildConfigField
// API in a follow-up issue.
val myTMDBApiKey: String by project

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

    buildTypes.all {
        buildConfigField("String", "TMDB_API_KEY", myTMDBApiKey)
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

    // Room
    implementation(libs.androidx.room.runtime)
    kapt(libs.androidx.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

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

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// Lint analysis of test sources reads kapt's generated stubs (build/tmp/kapt3/stubs/*) without
// declaring a task dependency on them, so when both run in one invocation lint can parse a stub
// mid-rewrite and crash ("Error while resolving FirRegularClassImpl"). Order them explicitly.
// Remove together with kapt in the KSP migration (#35).
tasks.matching { it.name.startsWith("lintAnalyze") }.configureEach {
    mustRunAfter(tasks.matching { it.name.startsWith("kaptGenerateStubs") || it.name.startsWith("kapt") })
}
