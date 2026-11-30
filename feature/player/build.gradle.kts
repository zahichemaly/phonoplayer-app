// Now Playing and Queue.
plugins {
    alias(libs.plugins.phonoplayer.android.feature)
}

android {
    namespace = "com.zc.phonoplayer.feature.player"
    resourcePrefix = "player_"
}

dependencies {
    implementation(projects.core.playback)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.reorderable)
}
