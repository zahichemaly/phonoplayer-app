package com.zc.phonoplayer.core.data.di

import com.zc.phonoplayer.core.data.permission.AndroidAudioPermission
import com.zc.phonoplayer.core.data.permission.AudioPermission
import com.zc.phonoplayer.core.data.repository.DataStorePlaybackStateRepository
import com.zc.phonoplayer.core.data.repository.DataStoreUserPreferencesRepository
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.data.repository.MediaStoreLibraryRepository
import com.zc.phonoplayer.core.data.repository.PlaybackStateRepository
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    fun bindsLibraryRepository(impl: MediaStoreLibraryRepository): LibraryRepository

    @Binds
    fun bindsAudioPermission(impl: AndroidAudioPermission): AudioPermission

    @Binds
    fun bindsUserPreferencesRepository(impl: DataStoreUserPreferencesRepository): UserPreferencesRepository

    @Binds
    fun bindsPlaybackStateRepository(impl: DataStorePlaybackStateRepository): PlaybackStateRepository
}
