// Reads the music library from MediaStore. Only :core:data depends on it.
plugins {
    alias(libs.plugins.phonoplayer.android.library)
    alias(libs.plugins.phonoplayer.hilt)
}

android {
    namespace = "com.zc.phonoplayer.core.media"
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    implementation(projects.core.common)

    testImplementation(libs.junit)
}
