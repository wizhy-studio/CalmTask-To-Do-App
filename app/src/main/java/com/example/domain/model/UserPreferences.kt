package com.example.domain.model

import java.util.Calendar

/**
 * User-selected first day of the week preference.
 */
enum class StartOfWeek(
    val storageKey: String,
    val calendarDayOfWeek: Int
) {
    MONDAY("MONDAY", Calendar.MONDAY),
    SUNDAY("SUNDAY", Calendar.SUNDAY);

    companion object {
        fun fromStorageKey(value: String?): StartOfWeek =
            entries.firstOrNull { it.storageKey.equals(value, ignoreCase = true) } ?: MONDAY
    }
}

/**
 * Snapshot of CalmTask locally persisted user preferences.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val defaultListId: String? = null,
    val startOfWeek: StartOfWeek = StartOfWeek.MONDAY,
    val confirmBeforeDelete: Boolean = true
)
