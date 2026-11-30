package com.zc.phonoplayer.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion

/**
 * Settings shared by application and library modules. AGP 9 compiles Kotlin
 * itself (built-in Kotlin), and the Kotlin JVM target follows
 * `compileOptions.targetCompatibility`, so there is no Kotlin plugin to apply.
 */
internal fun configureKotlinAndroid(extension: CommonExtension) {
    extension.apply {
        compileSdk {
            version = release(PhonoplayerSdk.COMPILE) {
                minorApiLevel = PhonoplayerSdk.COMPILE_MINOR
            }
        }
        defaultConfig.minSdk = PhonoplayerSdk.MIN
        compileOptions.sourceCompatibility = JavaVersion.VERSION_11
        compileOptions.targetCompatibility = JavaVersion.VERSION_11
    }
}
