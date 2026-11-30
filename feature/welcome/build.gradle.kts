// The Welcome screen, which asks for access to audio files before the app opens.
plugins {
    alias(libs.plugins.phonoplayer.android.feature)
}

android {
    namespace = "com.zc.phonoplayer.feature.welcome"
    resourcePrefix = "welcome_"
}

dependencies {
    implementation(libs.androidx.activity.compose)
}
