plugins {
    `kotlin-dsl`
}

group = "com.example.android.popularmovies2.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    // Types only: the plugins themselves are put on the build classpath by the root
    // build.gradle.kts (`apply false`), so they're resolved once for every module.
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kover.gradle.plugin)
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = libs.plugins.popularmovies.android.application.get().pluginId
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.popularmovies.android.library.get().pluginId
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidTest") {
            id = libs.plugins.popularmovies.android.test.get().pluginId
            implementationClass = "AndroidTestConventionPlugin"
        }
        register("androidCompose") {
            id = libs.plugins.popularmovies.android.compose.get().pluginId
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("androidFeature") {
            id = libs.plugins.popularmovies.android.feature.get().pluginId
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("hilt") {
            id = libs.plugins.popularmovies.hilt.get().pluginId
            implementationClass = "HiltConventionPlugin"
        }
        register("moduleGraph") {
            id = libs.plugins.popularmovies.module.graph.get().pluginId
            implementationClass = "ModuleGraphConventionPlugin"
        }
        register("androidRoom") {
            id = libs.plugins.popularmovies.android.room.get().pluginId
            implementationClass = "AndroidRoomConventionPlugin"
        }
    }
}
