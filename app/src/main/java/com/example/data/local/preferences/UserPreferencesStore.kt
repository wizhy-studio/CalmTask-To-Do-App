package com.example.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.StartOfWeek
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.calmTaskDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calmtask_preferences"
)

/**
 * Local DataStore wrapper persisting CalmTask user preferences across app restarts.
 */
class UserPreferencesStore(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.calmTaskDataStore)

    val preferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserPreferences(
                themeMode = ThemeMode.fromStorageKey(preferences[KEY_THEME_MODE]),
                defaultListId = preferences[KEY_DEFAULT_LIST_ID]?.takeIf { it.isNotBlank() },
                startOfWeek = StartOfWeek.fromStorageKey(preferences[KEY_START_OF_WEEK]),
                confirmBeforeDelete = preferences[KEY_CONFIRM_BEFORE_DELETE] ?: true
            )
        }
        .distinctUntilChanged()

    val themeModeFlow: Flow<ThemeMode> = preferencesFlow
        .map { it.themeMode }
        .distinctUntilChanged()

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = mode.storageKey
        }
    }

    suspend fun setDefaultListId(listId: String?) {
        dataStore.edit { preferences ->
            if (listId.isNullOrBlank()) {
                preferences.remove(KEY_DEFAULT_LIST_ID)
            } else {
                preferences[KEY_DEFAULT_LIST_ID] = listId
            }
        }
    }

    suspend fun setStartOfWeek(startOfWeek: StartOfWeek) {
        dataStore.edit { preferences ->
            preferences[KEY_START_OF_WEEK] = startOfWeek.storageKey
        }
    }

    suspend fun setConfirmBeforeDelete(confirm: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_CONFIRM_BEFORE_DELETE] = confirm
        }
    }

    companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_DEFAULT_LIST_ID = stringPreferencesKey("default_list_id")
        val KEY_START_OF_WEEK = stringPreferencesKey("start_of_week")
        val KEY_CONFIRM_BEFORE_DELETE = booleanPreferencesKey("confirm_before_delete")
    }
}
