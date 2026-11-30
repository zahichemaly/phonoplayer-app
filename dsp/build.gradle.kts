import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pure-Kotlin gramophone DSP. No Android or Media3 dependencies, so it can be
// unit-tested on the JVM, used by the app's audio processor, and run on a laptop
// through the offline WAV renderer (`./gradlew :dsp:run --args="..."`).
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.phonoplayer.detekt)
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

application {
    mainClass.set("com.zc.phonoplayer.dsp.RenderKt")
}

// Resolve relative paths passed to the renderer from the repository root.
tasks.named<JavaExec>("run") {
    workingDir = rootDir
}

dependencies {
    testImplementation(libs.junit)
}
