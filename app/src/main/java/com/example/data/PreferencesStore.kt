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
import com.example.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.namiPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "nami_handbook_prefs")

data class HandbookPreferences(
    val bookmarkedTopicIds: Set<String> = emptySet(),
    val completedChecklistIds: Set<String> = emptySet(),
    val darkMode: Boolean = false,
    val readerFontScale: Float = 1.0f,
    val selectedUserRoleId: String = UserRole.PRINCIPAL.id
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val BOOKMARKS = stringSetPreferencesKey("bookmarked_topic_ids")
        val CHECKLIST = stringSetPreferencesKey("completed_checklist_ids")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FONT_SCALE = floatPreferencesKey("reader_font_scale")
        val USER_ROLE = stringPreferencesKey("selected_user_role_id")
    }

    val preferencesFlow: Flow<HandbookPreferences> = context.namiPrefsDataStore.data.map { prefs ->
        HandbookPreferences(
            bookmarkedTopicIds = prefs[Keys.BOOKMARKS] ?: emptySet(),
            completedChecklistIds = prefs[Keys.CHECKLIST] ?: emptySet(),
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            readerFontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            selectedUserRoleId = prefs[Keys.USER_ROLE] ?: UserRole.PRINCIPAL.id
        )
    }

    suspend fun toggleBookmark(topicId: String) {
        context.namiPrefsDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKS] ?: emptySet()
            prefs[Keys.BOOKMARKS] = if (current.contains(topicId)) current - topicId else current + topicId
        }
    }

    suspend fun toggleChecklistItem(itemId: String) {
        context.namiPrefsDataStore.edit { prefs ->
            val current = prefs[Keys.CHECKLIST] ?: emptySet()
            prefs[Keys.CHECKLIST] = if (current.contains(itemId)) current - itemId else current + itemId
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.namiPrefsDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setReaderFontScale(scale: Float) {
        context.namiPrefsDataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f)
        }
    }

    suspend fun setSelectedUserRole(roleId: String) {
        context.namiPrefsDataStore.edit { prefs ->
            prefs[Keys.USER_ROLE] = roleId
        }
    }

    suspend fun applyCloudPreferences(
        roleId: String,
        darkMode: Boolean,
        readerFontScale: Float,
        bookmarks: Set<String>,
        checklist: Set<String>
    ) {
        context.namiPrefsDataStore.edit { prefs ->
            prefs[Keys.USER_ROLE] = roleId
            prefs[Keys.DARK_MODE] = darkMode
            prefs[Keys.FONT_SCALE] = readerFontScale.coerceIn(0.85f, 1.35f)
            prefs[Keys.BOOKMARKS] = bookmarks
            prefs[Keys.CHECKLIST] = checklist
        }
    }
}
