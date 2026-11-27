package com.example.domain.model

/**
 * Task priority levels with deterministic numeric sort weight for SQL and in-memory sorting.
 */
enum class Priority(val sortWeight: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3);

    companion object {
        fun fromSortWeight(weight: Int): Priority =
            entries.firstOrNull { it.sortWeight == weight } ?: MEDIUM
    }
}
