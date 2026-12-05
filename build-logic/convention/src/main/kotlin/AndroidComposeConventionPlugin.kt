import com.android.build.api.dsl.CommonExtension
import com.example.android.popularmovies2.buildlogic.library
import com.example.android.popularmovies2.buildlogic.libs
import com.example.android.popularmovies2.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/**
 * Compose for an application or library module: the Compose compiler plugin, the BOM and tooling
 * for previews. Apply after an Android convention plugin. (Compose UI tests: feature convention.)
 */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("kotlin-compose"))
        extensions.getByType<CommonExtension>().buildFeatures.compose = true
        dependencies {
            val bom = platform(libs.library("androidx-compose-bom"))
            "implementation"(bom)
            "implementation"(libs.library("androidx-compose-ui-tooling-preview"))
            "debugImplementation"(libs.library("androidx-compose-ui-tooling"))
        }
    }
}
