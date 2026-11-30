// Fakes, test data and rules for unit tests in other modules (testImplementation only).
plugins {
    alias(libs.plugins.phonoplayer.android.library)
}

android {
    namespace = "com.zc.phonoplayer.core.testing"
}

dependencies {
    api(projects.core.data)
    api(projects.core.model)
    api(projects.core.playback)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
