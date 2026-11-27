package com.example.domain.model

/**
 * Supported appearance modes for CalmTask.
 * [LIGHT] is the default mode per product specification.
 */
enum class ThemeMode(val storageKey: String) {
    LIGHT("LIGHT"),
    DARK("DARK"),
    SYSTEM("SYSTEM");

    companion object {
        fun fromStorageKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: LIGHT
    }
}
