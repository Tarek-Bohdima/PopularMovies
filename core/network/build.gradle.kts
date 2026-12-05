// TMDb and OMDb over Retrofit. Exposes only the MovieNetworkDataSource and
// RatingsNetworkDataSource interfaces; the APIs, DTOs, mappers and Retrofit implementations are
// internal to this module.
plugins {
    alias(libs.plugins.cinescope.android.library)
    alias(libs.plugins.cinescope.hilt)
    alias(libs.plugins.kotlin.serialization)
}

// API keys come from ~/.gradle/gradle.properties (local) or ORG_GRADLE_PROJECT_<name> (CI). The
// surrounding double-quotes are required: a String BuildConfigField's value must carry its own
// quotes (see the variant API block below).
fun requiredKey(property: String, what: String): String = providers.gradleProperty(property).orNull
    ?: throw InvalidUserDataException(
        "Missing Gradle property '$property'. Add $property=\"<YOUR_$what>\" to " +
            "~/.gradle/gradle.properties (see README).",
    )

val myTMDBApiKey: String = requiredKey("myTMDBApiKey", "TMDB_V3_KEY")
val myOmdbApiKey: String = requiredKey("myOmdbApiKey", "OMDB_KEY")

android {
    namespace = "io.github.tarekbohdima.cinescope.core.network"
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
        variant.buildConfigFields?.put(
            "OMDB_API_KEY",
            com.android.build.api.variant.BuildConfigField("String", myOmdbApiKey, "OMDb API key"),
        )
    }
}

dependencies {
    api(projects.core.model)
    implementation(platform(libs.square.okhttp.bom))
    implementation(libs.bundles.retrofit)
    implementation(libs.kotlinx.coroutines.android)
}
