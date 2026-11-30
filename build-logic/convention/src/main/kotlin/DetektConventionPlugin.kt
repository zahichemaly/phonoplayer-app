import com.zc.phonoplayer.buildlogic.libs
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * `phonoplayer.detekt`: static analysis with detekt's default rules, the
 * Compose rules, and the project overrides in `config/detekt/detekt.yml`.
 * Applied by the Android convention plugins; JVM modules apply it directly.
 */
class DetektConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("dev.detekt")

            val rootDirectory = isolated.rootProject.projectDirectory
            extensions.configure<DetektExtension> {
                buildUponDefaultConfig.set(true)
                config.setFrom(rootDirectory.file("config/detekt/detekt.yml"))
                // Findings accepted in existing code. Regenerate with
                // `./gradlew :<module>:detektBaseline`; modules without one are fully checked.
                baseline.set(layout.projectDirectory.file("detekt-baseline.xml"))
                basePath.set(rootDirectory)
                parallel.set(true)
            }

            dependencies {
                add("detektPlugins", libs.findLibrary("compose-rules-detekt").get())
            }
        }
    }
}
