package io.github.tarekbohdima.cinescope.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.provider.MapProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build if a module depends on a module in the same or a higher [Layer]. Gradle already
 * rejects project cycles; this also keeps the *direction* of every edge right, so a cycle can't
 * even start to form (feature → feature, core → feature, network ↔ database, …).
 *
 * Input: module path → its declared "configuration|dependencyPath" edges.
 */
abstract class CheckModuleGraphTask : DefaultTask() {
    @get:Input
    abstract val edges: MapProperty<String, List<String>>

    @TaskAction
    fun check() {
        val violations = edges.get().flatMap { (from, deps) ->
            deps.mapNotNull { edge ->
                val (configuration, to) = edge.split('|')
                violation(from, configuration, to)
            }
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Module graph violations:\n" + violations.joinToString("\n") { "  - $it" },
            )
        }
    }

    private fun violation(from: String, configuration: String, to: String): String? {
        val fromLayer = Layer.of(from)
        val toLayer = Layer.of(to)
        val isTestConfiguration =
            configuration.startsWith("test") || configuration.startsWith("androidTest")
        return when {
            // :app consumes the generated profile file (data, not code) from :baselineprofile,
            // which in turn instruments :app's APK.
            configuration == BASELINE_PROFILE_CONFIGURATION && to == BASELINE_PROFILE_MODULE -> null

            fromLayer == null -> "$from is not assigned to a layer"

            toLayer == null -> "$to is not assigned to a layer"

            toLayer == Layer.TESTING && !isTestConfiguration ->
                "$from → $to via '$configuration': :core:testing is for tests only"

            toLayer >= fromLayer ->
                "$from ($fromLayer) → $to ($toLayer) via '$configuration': " +
                    "a module may only depend on lower layers"

            else -> null
        }
    }

    private companion object {
        const val BASELINE_PROFILE_MODULE = ":baselineprofile"
        const val BASELINE_PROFILE_CONFIGURATION = "baselineProfile"
    }

    /** Declaration order is the layer order: a module may depend only on earlier layers. */
    private enum class Layer {
        MODEL,
        TESTING,
        INFRASTRUCTURE,
        DATA,

        /** Shared feature UI (:core:ui): the paged grid. Uses only the design system and Paging. */
        UI,
        FEATURE,
        APP,

        /** Instrumentation-only modules that drive the app (they ship nothing). */
        BENCHMARK,
        ;

        companion object {
            fun of(path: String): Layer? = when {
                path == ":core:model" -> MODEL

                path == ":core:testing" -> TESTING

                path in setOf(
                    ":core:network",
                    ":core:database",
                    ":core:datastore",
                    ":core:designsystem",
                ) ->
                    INFRASTRUCTURE

                path == ":core:data" -> DATA

                path == ":core:ui" -> UI

                path.startsWith(":feature:") -> FEATURE

                path == ":app" -> APP

                path == BASELINE_PROFILE_MODULE -> BENCHMARK

                else -> null
            }
        }
    }
}
