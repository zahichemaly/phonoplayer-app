package com.zc.phonoplayer.core.playback.di

import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.controller.MediaControllerPlaybackController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface PlaybackModule {
    @Binds
    fun bindsPlaybackController(impl: MediaControllerPlaybackController): PlaybackController
}
