import com.android.build.api.dsl.LibraryExtension
import com.zc.phonoplayer.buildlogic.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * `phonoplayer.android.library`: Android `:core:*` modules. Turns on Kotlin
 * explicit API mode so every public symbol is a deliberate choice.
 */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")
            pluginManager.apply("phonoplayer.detekt")

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
            }
            extensions.configure<KotlinAndroidProjectExtension> {
                explicitApi()
            }
        }
    }
}
