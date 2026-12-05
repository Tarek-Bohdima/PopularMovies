pluginManagement {
    // Convention plugins: the shared module configuration lives in build-logic/convention.
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "PopularMovies"

// `projects.core.model` instead of `project(":core:model")`.
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// Layering (enforced by the root `checkModuleGraph` task):
//   app -> feature:* -> core:data -> core:network, core:database -> core:model
//   core:designsystem -> core:model; core:testing is test-only.
include(":app")
include(":feature:movies")
include(":feature:detail")
include(":core:data")
include(":core:network")
include(":core:database")
include(":core:model")
include(":core:designsystem")
include(":core:testing")
