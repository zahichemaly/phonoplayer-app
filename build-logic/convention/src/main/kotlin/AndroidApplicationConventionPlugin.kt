import com.android.build.api.dsl.ApplicationExtension
import com.zc.phonoplayer.buildlogic.PhonoplayerSdk
import com.zc.phonoplayer.buildlogic.configureAndroidCompose
import com.zc.phonoplayer.buildlogic.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** `phonoplayer.android.application`: the `:app` module, a Compose app. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            pluginManager.apply("phonoplayer.detekt")

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                configureAndroidCompose(this)
                defaultConfig.targetSdk = PhonoplayerSdk.TARGET
            }
        }
    }
}
