package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.data.local.preferences.UserPreferencesStore
import com.example.data.repository.DataStoreSettingsRepository
import com.example.domain.model.StartOfWeek
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class ThemePreferencesTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `default preferences match CalmTask V1 defaults`() = runTest {
        val file = File(tempFolder.newFolder(), "prefs_default.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = TestScope(UnconfinedTestDispatcher(testScheduler)),
            produceFile = { file }
        )
        val repository = DataStoreSettingsRepository(UserPreferencesStore(dataStore))

        assertEquals(ThemeMode.LIGHT, repository.themeModeFlow.first())
        assertEquals(
            UserPreferences(
                themeMode = ThemeMode.LIGHT,
                defaultListId = null,
                startOfWeek = StartOfWeek.MONDAY,
                confirmBeforeDelete = true
            ),
            repository.preferencesFlow.first()
        )
    }

    @Test
    fun `all settings update and clear cleanly in DataStore`() = runTest {
        val file = File(tempFolder.newFolder(), "prefs_update.preferences_pb")
        val dispatcher = UnconfinedTestDispatcher(testScheduler)

        val store = PreferenceDataStoreFactory.create(
            scope = TestScope(dispatcher),
            produceFile = { file }
        )
        val repo = DataStoreSettingsRepository(UserPreferencesStore(store))

        repo.setThemeMode(ThemeMode.DARK)
        repo.setDefaultListId("work")
        repo.setStartOfWeek(StartOfWeek.SUNDAY)
        repo.setConfirmBeforeDelete(false)

        val updated = repo.preferencesFlow.first()
        assertEquals(ThemeMode.DARK, updated.themeMode)
        assertEquals("work", updated.defaultListId)
        assertEquals(StartOfWeek.SUNDAY, updated.startOfWeek)
        assertFalse(updated.confirmBeforeDelete)

        // Clearing default list removes key cleanly
        repo.setDefaultListId(null)
        repo.setThemeMode(ThemeMode.SYSTEM)
        repo.setConfirmBeforeDelete(true)

        val cleared = repo.preferencesFlow.first()
        assertEquals(ThemeMode.SYSTEM, cleared.themeMode)
        assertNull(cleared.defaultListId)
        assertTrue(cleared.confirmBeforeDelete)

        // Verify storage key mapping round-trip
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey(ThemeMode.DARK.storageKey))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageKey(ThemeMode.SYSTEM.storageKey))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorageKey("UNKNOWN"))
        assertEquals(StartOfWeek.SUNDAY, StartOfWeek.fromStorageKey(StartOfWeek.SUNDAY.storageKey))
        assertEquals(StartOfWeek.MONDAY, StartOfWeek.fromStorageKey("UNKNOWN"))
    }

    @Test
    fun `theme and general preferences persist across simulated app restart`() = runBlocking {
        val file = File(tempFolder.newFolder(), "prefs_restart.preferences_pb")

        // First app session writes settings then cancels its DataStore scope
        val scope1 = CoroutineScope(Dispatchers.IO + Job())
        val store1 = PreferenceDataStoreFactory.create(
            scope = scope1,
            produceFile = { file }
        )
        val repo1 = DataStoreSettingsRepository(UserPreferencesStore(store1))
        repo1.setThemeMode(ThemeMode.DARK)
        repo1.setDefaultListId("personal")
        repo1.setStartOfWeek(StartOfWeek.SUNDAY)
        repo1.setConfirmBeforeDelete(false)
        assertEquals(ThemeMode.DARK, repo1.themeModeFlow.first())
        scope1.cancel()

        // Second app session re-opens the same persisted DataStore file
        val scope2 = CoroutineScope(Dispatchers.IO + Job())
        try {
            val store2 = PreferenceDataStoreFactory.create(
                scope = scope2,
                produceFile = { file }
            )
            val repo2 = DataStoreSettingsRepository(UserPreferencesStore(store2))
            val restored = repo2.preferencesFlow.first()
            assertEquals(ThemeMode.DARK, restored.themeMode)
            assertEquals("personal", restored.defaultListId)
            assertEquals(StartOfWeek.SUNDAY, restored.startOfWeek)
            assertFalse(restored.confirmBeforeDelete)
        } finally {
            scope2.cancel()
        }
    }
}
