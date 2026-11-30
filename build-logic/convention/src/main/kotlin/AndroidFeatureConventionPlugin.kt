import com.zc.phonoplayer.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * `phonoplayer.android.feature`: a `:feature:*` module. A Compose library with
 * Hilt, Kotlin serialization for its Navigation 3 keys, and what every screen
 * uses: the design system, the data layer, lifecycle-aware state collection
 * and Hilt ViewModels. Tests get the shared fakes and Turbine.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("phonoplayer.android.library.compose")
            pluginManager.apply("phonoplayer.hilt")
            pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

            dependencies {
                add("implementation", project(":core:designsystem"))
                add("implementation", project(":core:data"))
                add("implementation", libs.findLibrary("androidx-hilt-lifecycle-viewmodel-compose").get())
                add("implementation", libs.findLibrary("androidx-lifecycle-runtime-compose").get())
                add("implementation", libs.findLibrary("androidx-lifecycle-viewmodel-compose").get())
                add("implementation", libs.findLibrary("androidx-navigation3-runtime").get())
                add("implementation", libs.findLibrary("kotlinx-serialization-core").get())

                add("testImplementation", project(":core:testing"))
                add("testImplementation", libs.findLibrary("turbine").get())
            }
        }
    }
}
