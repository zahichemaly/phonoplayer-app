package com.zc.phonoplayer.core.media.di

import com.zc.phonoplayer.core.media.source.LocalMusicSource
import com.zc.phonoplayer.core.media.source.MediaStoreMusicSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface MediaModule {
    @Binds
    fun bindsLocalMusicSource(impl: MediaStoreMusicSource): LocalMusicSource
}
