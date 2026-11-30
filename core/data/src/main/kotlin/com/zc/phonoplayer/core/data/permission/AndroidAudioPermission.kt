package com.zc.phonoplayer.core.data.permission

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidAudioPermission @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AudioPermission {

    override val name: String = audioPermissionFor(Build.VERSION.SDK_INT)

    private val granted = MutableStateFlow(check())
    override val isGranted: StateFlow<Boolean> = granted.asStateFlow()

    override fun refresh() {
        granted.value = check()
    }

    private fun check(): Boolean =
        context.checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED
}

// READ_MEDIA_AUDIO is a string constant, returned only from API 33, where it exists.
@SuppressLint("InlinedApi")
internal fun audioPermissionFor(sdkInt: Int): String =
    if (sdkInt >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
