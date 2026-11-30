package com.zc.phonoplayer.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.zc.phonoplayer.core.common.coroutines.ApplicationScope
import com.zc.phonoplayer.core.common.coroutines.Dispatcher
import com.zc.phonoplayer.core.common.coroutines.PhonoDispatchers
import com.zc.phonoplayer.core.datastore.PlaybackStateDataSource
import com.zc.phonoplayer.core.datastore.UserPreferencesDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

/**
 * One DataStore file per data source, each open for the app's lifetime. A
 * corrupt file is replaced with an empty one (the defaults, no saved queue)
 * rather than failing every read.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object DataStoreModule {
    @Provides
    @Singleton
    fun providesUserPreferencesDataSource(
        @ApplicationContext context: Context,
        @ApplicationScope appScope: CoroutineScope,
        @Dispatcher(PhonoDispatchers.IO) ioDispatcher: CoroutineDispatcher,
    ): UserPreferencesDataSource =
        UserPreferencesDataSource(preferencesDataStore(context, appScope, ioDispatcher, USER_PREFERENCES_FILE))

    @Provides
    @Singleton
    fun providesPlaybackStateDataSource(
        @ApplicationContext context: Context,
        @ApplicationScope appScope: CoroutineScope,
        @Dispatcher(PhonoDispatchers.IO) ioDispatcher: CoroutineDispatcher,
    ): PlaybackStateDataSource =
        PlaybackStateDataSource(preferencesDataStore(context, appScope, ioDispatcher, PLAYBACK_STATE_FILE))

    private fun preferencesDataStore(
        context: Context,
        appScope: CoroutineScope,
        ioDispatcher: CoroutineDispatcher,
        name: String,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        scope = CoroutineScope(appScope.coroutineContext + ioDispatcher),
        produceFile = { context.preferencesDataStoreFile(name) },
    )

    private const val USER_PREFERENCES_FILE = "user_preferences"
    private const val PLAYBACK_STATE_FILE = "playback_state"
}
