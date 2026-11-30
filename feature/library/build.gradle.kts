// Songs, Albums and Artists: the library tabs.
plugins {
    alias(libs.plugins.phonoplayer.android.feature)
}

android {
    namespace = "com.zc.phonoplayer.feature.library"
    resourcePrefix = "library_"
}

dependencies {
    implementation(projects.core.playback)
    implementation(libs.androidx.navigation3.ui)
}
