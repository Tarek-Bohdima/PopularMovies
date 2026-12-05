import com.example.android.popularmovies2.buildlogic.library
import com.example.android.popularmovies2.buildlogic.libs
import com.example.android.popularmovies2.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Hilt on KSP (no kapt). */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("ksp"))
        pluginManager.apply(libs.pluginId("hilt"))
        dependencies {
            "implementation"(libs.library("hilt-android"))
            "ksp"(libs.library("hilt-android-compiler"))
        }
    }
}
