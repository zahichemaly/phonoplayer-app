plugins {
    alias(libs.plugins.phonoplayer.android.library)
    alias(libs.plugins.phonoplayer.hilt)
}

android {
    namespace = "com.zc.phonoplayer.core.common"
}

dependencies {
    api(libs.kotlinx.coroutines.android)
}
