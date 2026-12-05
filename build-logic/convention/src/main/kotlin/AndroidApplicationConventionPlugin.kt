import com.android.build.api.dsl.ApplicationExtension
import com.example.android.popularmovies2.buildlogic.TARGET_SDK
import com.example.android.popularmovies2.buildlogic.configureAndroidCommon
import com.example.android.popularmovies2.buildlogic.configureKover
import com.example.android.popularmovies2.buildlogic.libs
import com.example.android.popularmovies2.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** `com.android.application` with the shared SDK / Java / test configuration. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-application"))
        configureKover()
        extensions.configure<ApplicationExtension> {
            configureAndroidCommon(this)
            defaultConfig.targetSdk = TARGET_SDK
        }
    }
}
