// Settings: the library filter, the theme, the tab order, and the way to the Sound lab.
plugins {
    alias(libs.plugins.phonoplayer.android.feature)
}

android {
    namespace = "com.zc.phonoplayer.feature.settings"
    resourcePrefix = "settings_"
}

dependencies {
    implementation(libs.reorderable)
}
