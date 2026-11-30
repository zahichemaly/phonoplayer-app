plugins {
    alias(libs.plugins.phonoplayer.android.library)
    alias(libs.plugins.phonoplayer.hilt)
}

android {
    namespace = "com.zc.phonoplayer.core.data"
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    implementation(projects.core.common)
    implementation(projects.core.datastore)
    implementation(projects.core.media)

    testImplementation(projects.core.testing)
    testImplementation(libs.turbine)
}
