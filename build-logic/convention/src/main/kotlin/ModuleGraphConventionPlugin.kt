import com.example.android.popularmovies2.buildlogic.CheckModuleGraphTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType

/** Root-project plugin: registers `checkModuleGraph` (see [CheckModuleGraphTask]). */
class ModuleGraphConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        require(target == target.rootProject) {
            "Apply ${javaClass.simpleName} to the root project"
        }
        target.tasks.register<CheckModuleGraphTask>("checkModuleGraph") {
            group = "verification"
            description = "Fails if a module depends on a module in the same or a higher layer."
            edges.set(
                target.provider {
                    target.subprojects.associate { module ->
                        // Declared buckets only (implementation, api, testImplementation, …):
                        // resolvable classpaths repeat them, and a module's own tests depend
                        // on the module itself.
                        val declared = module.configurations.filter { it.isCanBeDeclared }
                        module.path to declared.flatMap { configuration ->
                            configuration.dependencies.withType<ProjectDependency>()
                                .filter { it.path != module.path }
                                .map { "${configuration.name}|${it.path}" }
                        }.distinct()
                    }
                },
            )
        }
    }
}
