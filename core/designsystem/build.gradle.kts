plugins {
    alias(libs.plugins.phonoplayer.android.library.compose)
}

android {
    namespace = "com.zc.phonoplayer.core.designsystem"
    resourcePrefix = "phono_"
}

dependencies {
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
