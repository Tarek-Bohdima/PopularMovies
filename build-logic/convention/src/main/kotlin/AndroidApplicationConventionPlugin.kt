import com.android.build.api.dsl.ApplicationExtension
import io.github.tarekbohdima.cinescope.buildlogic.TARGET_SDK
import io.github.tarekbohdima.cinescope.buildlogic.configureAndroidCommon
import io.github.tarekbohdima.cinescope.buildlogic.configureKover
import io.github.tarekbohdima.cinescope.buildlogic.libs
import io.github.tarekbohdima.cinescope.buildlogic.pluginId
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
