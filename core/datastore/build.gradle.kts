// The user's preferences on disk, in Preferences DataStore. Only :core:data depends on it.
plugins {
    alias(libs.plugins.phonoplayer.android.library)
    alias(libs.plugins.phonoplayer.hilt)
}

android {
    namespace = "com.zc.phonoplayer.core.datastore"
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    implementation(projects.core.common)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
