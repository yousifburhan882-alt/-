package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.namiDataStore: DataStore<Preferences> by preferencesDataStore(name = "nami_handbook_prefs")

class PreferencesStore(private val context: Context) {

    private val keyBookmarks = stringSetPreferencesKey("bookmarked_topics")
    private val keyCheckedItems = stringSetPreferencesKey("checked_roadmap_items")
    private val keyDarkMode = booleanPreferencesKey("dark_mode_enabled")
    private val keyFontScale = floatPreferencesKey("reader_font_scale")
    private val keyUserRole = stringPreferencesKey("selected_user_role")

    val bookmarkedTopics: Flow<Set<String>> = context.namiDataStore.data
        .map { prefs -> prefs[keyBookmarks] ?: emptySet() }

    val checkedChecklistIds: Flow<Set<String>> = context.namiDataStore.data
        .map { prefs -> prefs[keyCheckedItems] ?: emptySet() }

    val darkModeEnabled: Flow<Boolean?> = context.namiDataStore.data
        .map { prefs -> prefs[keyDarkMode] }

    val readerFontScale: Flow<Float> = context.namiDataStore.data
        .map { prefs -> prefs[keyFontScale] ?: 1.0f }

    val selectedUserRoleId: Flow<String?> = context.namiDataStore.data
        .map { prefs -> prefs[keyUserRole] }

    suspend fun toggleBookmark(topicId: String) {
        context.namiDataStore.edit { prefs ->
            val current = prefs[keyBookmarks] ?: emptySet()
            prefs[keyBookmarks] = if (topicId in current) current - topicId else current + topicId
        }
    }

    suspend fun toggleChecklistItem(itemId: String) {
        context.namiDataStore.edit { prefs ->
            val current = prefs[keyCheckedItems] ?: emptySet()
            prefs[keyCheckedItems] = if (itemId in current) current - itemId else current + itemId
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.namiDataStore.edit { prefs ->
            prefs[keyDarkMode] = enabled
        }
    }

    suspend fun setReaderFontScale(scale: Float) {
        context.namiDataStore.edit { prefs ->
            prefs[keyFontScale] = scale.coerceIn(0.85f, 1.35f)
        }
    }

    suspend fun setUserRoleId(roleId: String) {
        context.namiDataStore.edit { prefs ->
            prefs[keyUserRole] = roleId
        }
    }
}
