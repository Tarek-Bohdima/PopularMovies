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

rootProject.name = "CineScope"

// `projects.core.model` instead of `project(":core:model")`.
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// Layering (enforced by the root `checkModuleGraph` task):
//   app -> feature:* -> core:data -> core:network, core:database, core:datastore -> core:model
//   feature:* -> core:ui -> core:designsystem -> core:model; core:testing is test-only;
//   baselineprofile instruments app (it is never a dependency of production code).
include(":app")
include(":feature:home")
include(":feature:detail")
include(":feature:search")
include(":feature:library")
include(":feature:settings")
include(":core:data")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:model")
include(":core:designsystem")
include(":core:ui")
include(":core:testing")
// Generates the app's baseline profile and benchmarks startup (com.android.test, targets :app).
include(":baselineprofile")
