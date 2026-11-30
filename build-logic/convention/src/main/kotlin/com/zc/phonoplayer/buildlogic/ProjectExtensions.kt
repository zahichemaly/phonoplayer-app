package com.zc.phonoplayer.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/** SDK levels and bytecode version shared by every Android module. */
internal object PhonoplayerSdk {
    const val COMPILE = 37

    /** Android 17 QPR1 (API 37.1): Compose 1.13 needs it to compile against. */
    const val COMPILE_MINOR = 1
    const val TARGET = 37
    const val MIN = 27
}
