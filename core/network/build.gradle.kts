// TMDb over Retrofit. Exposes only the MovieNetworkDataSource interface and MovieCategory; the
// API, DTOs, mappers and the Retrofit implementation are internal to this module.
plugins {
    alias(libs.plugins.popularmovies.android.library)
    alias(libs.plugins.popularmovies.hilt)
    alias(libs.plugins.kotlin.serialization)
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
    namespace = "com.example.android.popularmovies2.core.network"
    buildFeatures {
        buildConfig = true
    }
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

dependencies {
    api(projects.core.model)
    implementation(platform(libs.square.okhttp.bom))
    implementation(libs.bundles.retrofit)
    implementation(libs.kotlinx.coroutines.android)
}
