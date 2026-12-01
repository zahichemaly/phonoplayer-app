package com.zc.phonoplayer.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * The user's preferences on disk, in Preferences DataStore.
 *
 * Choices are stored by name ("RecentlyAdded"), so reordering an enum doesn't
 * change what a saved choice means. A name the app no longer knows (an option
 * that was removed) reads as the default, and so does a file that can't be
 * read. The tab order and the hidden tabs are saved as names separated by
 * commas; names it doesn't know are dropped, missing tabs go at the end of the
 * order, and a hidden set that would leave too few tabs reads as none hidden.
 * Writes throw [IOException] when the file can't be written.
 */
public class UserPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) {
    /** The saved preferences, with defaults for anything not saved yet. Emits again on each change. */
    public val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences -> preferences.toUserPreferences() }
        .distinctUntilChanged()

    public suspend fun setSongsSortOrder(sortOrder: SortOrder) {
        dataStore.edit { it[SongsSortOrderKey] = sortOrder.name }
    }

    public suspend fun setAlbumsSortOrder(sortOrder: AlbumSortOrder) {
        dataStore.edit { it[AlbumsSortOrderKey] = sortOrder.name }
    }

    public suspend fun setArtistsSortOrder(sortOrder: ArtistSortOrder) {
        dataStore.edit { it[ArtistsSortOrderKey] = sortOrder.name }
    }

    public suspend fun setShuffleEnabled(enabled: Boolean) {
        dataStore.edit { it[ShuffleEnabledKey] = enabled }
    }

    public suspend fun setRepeatMode(mode: RepeatMode) {
        dataStore.edit { it[RepeatModeKey] = mode.name }
    }

    public suspend fun setShowRemainingTime(show: Boolean) {
        dataStore.edit { it[ShowRemainingTimeKey] = show }
    }

    public suspend fun setOnlyMusic(onlyMusic: Boolean) {
        dataStore.edit { it[OnlyMusicKey] = onlyMusic }
    }

    public suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[ThemeModeKey] = mode.name }
    }

    /** Saves the tabs' [order] and which are [hidden] together, as the Manage tabs dialog does. */
    public suspend fun setTabs(order: List<NavigationTab>, hidden: Set<NavigationTab>) {
        val orderNames = NavigationTab.orderOf(order).joinToString(TAB_SEPARATOR) { tab -> tab.name }
        val hiddenNames = NavigationTab.hiddenOf(hidden).joinToString(TAB_SEPARATOR) { tab -> tab.name }
        dataStore.edit {
            it[TabOrderKey] = orderNames
            it[HiddenTabsKey] = hiddenNames
        }
    }
}

// Keys are part of the file format: rename a key and the saved choice is lost.
internal val SongsSortOrderKey = stringPreferencesKey("songs_sort_order")
internal val AlbumsSortOrderKey = stringPreferencesKey("albums_sort_order")
internal val ArtistsSortOrderKey = stringPreferencesKey("artists_sort_order")
internal val ShuffleEnabledKey = booleanPreferencesKey("shuffle_enabled")
internal val RepeatModeKey = stringPreferencesKey("repeat_mode")
internal val ShowRemainingTimeKey = booleanPreferencesKey("show_remaining_time")
internal val OnlyMusicKey = booleanPreferencesKey("only_music")
internal val ThemeModeKey = stringPreferencesKey("theme_mode")
internal val TabOrderKey = stringPreferencesKey("tab_order")
internal val HiddenTabsKey = stringPreferencesKey("hidden_tabs")

private const val TAB_SEPARATOR = ","

private fun Preferences.toUserPreferences(): UserPreferences {
    val defaults = UserPreferences()
    return UserPreferences(
        songsSortOrder = enumOrDefault(this[SongsSortOrderKey], defaults.songsSortOrder),
        albumsSortOrder = enumOrDefault(this[AlbumsSortOrderKey], defaults.albumsSortOrder),
        artistsSortOrder = enumOrDefault(this[ArtistsSortOrderKey], defaults.artistsSortOrder),
        shuffleEnabled = this[ShuffleEnabledKey] ?: defaults.shuffleEnabled,
        repeatMode = enumOrDefault(this[RepeatModeKey], defaults.repeatMode),
        showRemainingTime = this[ShowRemainingTimeKey] ?: defaults.showRemainingTime,
        onlyMusic = this[OnlyMusicKey] ?: defaults.onlyMusic,
        themeMode = enumOrDefault(this[ThemeModeKey], defaults.themeMode),
        tabOrder = this[TabOrderKey]?.let(::tabOrderOf) ?: defaults.tabOrder,
        hiddenTabs = this[HiddenTabsKey]?.let { NavigationTab.hiddenOf(tabsOf(it).toSet()) } ?: defaults.hiddenTabs,
    )
}

private fun tabOrderOf(saved: String): List<NavigationTab> = NavigationTab.orderOf(tabsOf(saved))

/** The tabs named in [saved], skipping names the app doesn't know. */
private fun tabsOf(saved: String): List<NavigationTab> =
    saved.split(TAB_SEPARATOR).mapNotNull { name -> NavigationTab.entries.firstOrNull { it.name == name } }

private inline fun <reified E : Enum<E>> enumOrDefault(name: String?, default: E): E =
    enumValues<E>().firstOrNull { it.name == name } ?: default
