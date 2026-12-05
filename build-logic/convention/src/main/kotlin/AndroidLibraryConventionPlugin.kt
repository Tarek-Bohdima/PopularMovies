import com.android.build.api.dsl.LibraryExtension
import com.example.android.popularmovies2.buildlogic.TARGET_SDK
import com.example.android.popularmovies2.buildlogic.configureAndroidCommon
import com.example.android.popularmovies2.buildlogic.configureKover
import com.example.android.popularmovies2.buildlogic.library
import com.example.android.popularmovies2.buildlogic.libs
import com.example.android.popularmovies2.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** `com.android.library` with the shared configuration and the JVM unit-test stack. */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-library"))
        configureKover()
        extensions.configure<LibraryExtension> {
            configureAndroidCommon(this)
            testOptions.targetSdk = TARGET_SDK
            lint.targetSdk = TARGET_SDK
        }
        dependencies {
            "testImplementation"(libs.library("junit"))
            "testImplementation"(libs.library("mockito-core"))
            "testImplementation"(libs.library("mockito-kotlin"))
            "testImplementation"(libs.library("kotlinx-coroutines-test"))
        }
    }
}
