package com.example.data.repository

import com.example.data.local.preferences.UserPreferencesStore
import com.example.domain.model.StartOfWeek
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Abstraction for user settings persistence so Presentation and UI remain decoupled from DataStore.
 */
interface SettingsRepository {
    val preferencesFlow: Flow<UserPreferences>
    val themeModeFlow: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDefaultListId(listId: String?)
    suspend fun setStartOfWeek(startOfWeek: StartOfWeek)
    suspend fun setConfirmBeforeDelete(confirm: Boolean)
}

class DataStoreSettingsRepository(
    private val preferencesStore: UserPreferencesStore
) : SettingsRepository {
    override val preferencesFlow: Flow<UserPreferences> = preferencesStore.preferencesFlow
    override val themeModeFlow: Flow<ThemeMode> = preferencesStore.themeModeFlow

    override suspend fun setThemeMode(mode: ThemeMode) {
        preferencesStore.setThemeMode(mode)
    }

    override suspend fun setDefaultListId(listId: String?) {
        preferencesStore.setDefaultListId(listId)
    }

    override suspend fun setStartOfWeek(startOfWeek: StartOfWeek) {
        preferencesStore.setStartOfWeek(startOfWeek)
    }

    override suspend fun setConfirmBeforeDelete(confirm: Boolean) {
        preferencesStore.setConfirmBeforeDelete(confirm)
    }
}

/**
 * Lightweight in-memory implementation used for Compose previews and isolated UI tests.
 */
class InMemorySettingsRepository(
    initialPreferences: UserPreferences = UserPreferences()
) : SettingsRepository {
    private val state = MutableStateFlow(initialPreferences)

    override val preferencesFlow: Flow<UserPreferences> = state.asStateFlow()
    override val themeModeFlow: Flow<ThemeMode> = state
        .map { it.themeMode }
        .distinctUntilChanged()

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.update { it.copy(themeMode = mode) }
    }

    override suspend fun setDefaultListId(listId: String?) {
        state.update { it.copy(defaultListId = listId?.takeIf { id -> id.isNotBlank() }) }
    }

    override suspend fun setStartOfWeek(startOfWeek: StartOfWeek) {
        state.update { it.copy(startOfWeek = startOfWeek) }
    }

    override suspend fun setConfirmBeforeDelete(confirm: Boolean) {
        state.update { it.copy(confirmBeforeDelete = confirm) }
    }
}
