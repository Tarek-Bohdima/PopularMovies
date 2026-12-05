import com.example.android.popularmovies2.buildlogic.library
import com.example.android.popularmovies2.buildlogic.libs
import com.example.android.popularmovies2.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Room 3 on KSP with the framework SQLite driver. The module still declares
 * `room3 { schemaDirectory(...) }`: every schema JSON is committed and reviewed.
 */
class AndroidRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("ksp"))
        pluginManager.apply(libs.pluginId("room3"))
        dependencies {
            "implementation"(libs.library("androidx-room3-runtime"))
            "implementation"(libs.library("androidx-sqlite-framework"))
            "ksp"(libs.library("androidx-room3-compiler"))
        }
    }
}
