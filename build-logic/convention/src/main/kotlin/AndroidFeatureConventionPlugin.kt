import com.example.android.popularmovies2.buildlogic.library
import com.example.android.popularmovies2.buildlogic.libs
import com.example.android.popularmovies2.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * A UI feature: an Android library with Compose and Hilt that sees the domain only through
 * `:core:data`'s interfaces. Features never depend on each other (see `checkModuleGraph`); the app
 * module wires them together through navigation callbacks.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("popularmovies-android-library"))
        pluginManager.apply(libs.pluginId("popularmovies-android-compose"))
        pluginManager.apply(libs.pluginId("popularmovies-hilt"))
        dependencies {
            "implementation"(project(":core:data"))
            "implementation"(project(":core:designsystem"))
            "implementation"(libs.library("androidx-compose-material3"))
            "implementation"(libs.library("androidx-hilt-lifecycle-viewmodel-compose"))
            "implementation"(libs.library("androidx-lifecycle-runtime-compose"))
            "implementation"(libs.library("androidx-lifecycle-viewmodel-ktx"))
            "implementation"(libs.library("timber"))
            "testImplementation"(project(":core:testing"))
            // Screens are tested through their stateless composables on Robolectric (JVM).
            "testImplementation"(platform(libs.library("androidx-compose-bom")))
            "testImplementation"(libs.library("androidx-compose-ui-test-junit4"))
            "testImplementation"(libs.library("robolectric"))
            // Hosts createComposeRule()'s empty ComponentActivity (debug manifest only).
            "debugImplementation"(libs.library("androidx-compose-ui-test-manifest"))
        }
    }
}
