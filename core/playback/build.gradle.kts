// Playback: the Media3 service that owns the player, the PlaybackController the
// UI talks to, and the audio effects in the player's sink.
plugins {
    alias(libs.plugins.phonoplayer.android.library)
    alias(libs.plugins.phonoplayer.hilt)
}

android {
    namespace = "com.zc.phonoplayer.core.playback"
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(projects.dsp)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.kotlinx.coroutines.guava)

    testImplementation(projects.core.testing)
    testImplementation(libs.turbine)
}
