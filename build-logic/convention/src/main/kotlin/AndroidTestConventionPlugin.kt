import com.android.build.api.dsl.TestExtension
import com.example.android.popularmovies2.buildlogic.TARGET_SDK
import com.example.android.popularmovies2.buildlogic.configureAndroidCommon
import com.example.android.popularmovies2.buildlogic.libs
import com.example.android.popularmovies2.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** `com.android.test` (instrumentation-only module, e.g. benchmarks) with the shared SDK config. */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-test"))
        extensions.configure<TestExtension> {
            configureAndroidCommon(this)
            defaultConfig.targetSdk = TARGET_SDK
        }
    }
}
