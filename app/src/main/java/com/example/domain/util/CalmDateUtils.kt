package com.example.domain.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class GreetingPeriod {
    MORNING,
    AFTERNOON,
    EVENING
}

/**
 * Lightweight descriptor for a selectable day in the Upcoming horizontal date strip.
 */
data class DateStripItem(
    val isoDate: String,
    val dayOfWeekShort: String,
    val dayOfMonth: String,
    val isToday: Boolean,
    val isTomorrow: Boolean
)

/**
 * API 24+ safe date and time helpers backed by [Calendar] and ISO-8601 strings ("YYYY-MM-DD" / "HH:mm").
 * Avoids java.time (API 26+) requirements while keeping calendar dates timezone-agnostic and SQL-sortable.
 */
object CalmDateUtils {

    fun todayIso(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return formatIsoDate(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun addDays(isoDate: String, days: Int): String {
        val cal = parseIsoToLocalCalendar(isoDate) ?: Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return formatIsoDate(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun tomorrowIso(todayIso: String = todayIso()): String = addDays(todayIso, 1)

    fun isOverdue(dueDateIso: String?, todayIso: String = todayIso()): Boolean {
        if (dueDateIso.isNullOrBlank()) return false
        return dueDateIso < todayIso
    }

    fun isFutureDate(dueDateIso: String?, todayIso: String = todayIso()): Boolean {
        if (dueDateIso.isNullOrBlank()) return false
        return dueDateIso > todayIso
    }

    fun greetingPeriod(nowMillis: Long = System.currentTimeMillis()): GreetingPeriod {
        val hour = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> GreetingPeriod.MORNING
            in 12..16 -> GreetingPeriod.AFTERNOON
            else -> GreetingPeriod.EVENING
        }
    }

    /**
     * Generates a rolling strip of [daysCount] consecutive dates starting from [todayIso].
     */
    fun buildUpcomingDateStrip(
        todayIso: String = todayIso(),
        daysCount: Int = 14,
        locale: Locale = Locale.getDefault()
    ): List<DateStripItem> {
        val tomorrow = tomorrowIso(todayIso)
        val dowFormat = SimpleDateFormat("EEE", locale)
        return (0 until daysCount).map { offset ->
            val iso = addDays(todayIso, offset)
            val cal = parseIsoToLocalCalendar(iso) ?: Calendar.getInstance()
            DateStripItem(
                isoDate = iso,
                dayOfWeekShort = dowFormat.format(cal.time),
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH).toString(),
                isToday = iso == todayIso,
                isTomorrow = iso == tomorrow
            )
        }
    }

    /**
     * Formats an ISO date as a calm full header date, e.g. "Friday, Nov 27".
     */
    fun formatFullDateHeader(isoDate: String, locale: Locale = Locale.getDefault()): String {
        val cal = parseIsoToLocalCalendar(isoDate) ?: return isoDate
        val formatter = SimpleDateFormat("EEEE, MMM d", locale)
        return formatter.format(cal.time)
    }

    /**
     * Formats a section group title for Upcoming date groups, e.g. "Tomorrow · Sat, Nov 28"
     * or "Sun, Nov 29" (adding year when different from today's year).
     */
    fun formatUpcomingSectionHeader(
        isoDate: String,
        todayIso: String = todayIso(),
        locale: Locale = Locale.getDefault()
    ): String {
        val cal = parseIsoToLocalCalendar(isoDate) ?: return isoDate
        val todayCal = parseIsoToLocalCalendar(todayIso)
        val sameYear = todayCal != null && cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR)
        val shortCalText = SimpleDateFormat(
            if (sameYear) "EEE, MMM d" else "EEE, MMM d, yyyy",
            locale
        ).format(cal.time)

        val tomorrow = tomorrowIso(todayIso)
        val yesterday = addDays(todayIso, -1)
        return when (isoDate) {
            todayIso -> "Today · $shortCalText"
            tomorrow -> "Tomorrow · $shortCalText"
            yesterday -> "Yesterday · $shortCalText"
            else -> shortCalText
        }
    }

    /**
     * Formats a concise relative date label ("Today", "Tomorrow", "Yesterday", or "Nov 29").
     */
    fun formatRelativeDate(
        isoDate: String,
        todayIso: String = todayIso(),
        locale: Locale = Locale.getDefault()
    ): String {
        val tomorrow = addDays(todayIso, 1)
        val yesterday = addDays(todayIso, -1)
        return when (isoDate) {
            todayIso -> "Today"
            tomorrow -> "Tomorrow"
            yesterday -> "Yesterday"
            else -> {
                val cal = parseIsoToLocalCalendar(isoDate) ?: return isoDate
                val todayCal = parseIsoToLocalCalendar(todayIso)
                val sameYear = todayCal != null && cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR)
                val pattern = if (sameYear) "MMM d" else "MMM d, yyyy"
                SimpleDateFormat(pattern, locale).format(cal.time)
            }
        }
    }

    /**
     * Converts "HH:mm" (24h) into a friendly 12-hour display string like "2:30 PM".
     */
    fun formatTimeDisplay(hhMm: String?, locale: Locale = Locale.getDefault()): String? {
        val (hour, minute) = parseTime(hhMm) ?: return null
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }
        return SimpleDateFormat("h:mm a", locale).format(cal.time)
    }

    /**
     * Formats combined due label for task rows (e.g. "Today, 2:30 PM", "Nov 25", or "2:30 PM").
     */
    fun formatDueLabel(
        dueDate: String?,
        dueTime: String?,
        todayIso: String = todayIso(),
        includeTodayDateWord: Boolean = true,
        locale: Locale = Locale.getDefault()
    ): String? {
        val timeText = formatTimeDisplay(dueTime, locale)
        if (dueDate.isNullOrBlank()) return timeText

        val dateText = formatRelativeDate(dueDate, todayIso, locale)
        return when {
            dueDate == todayIso && !includeTodayDateWord && timeText != null -> timeText
            timeText != null -> "$dateText, $timeText"
            else -> dateText
        }
    }

    /**
     * Formats an ISO date for the Task Detail metadata section, e.g. "Today · Fri, Nov 27, 2026"
     * or "Mon, Dec 1, 2026".
     */
    fun formatDetailDate(
        isoDate: String,
        todayIso: String = todayIso(),
        locale: Locale = Locale.getDefault()
    ): String {
        val cal = parseIsoToLocalCalendar(isoDate) ?: return isoDate
        val fullFormatted = SimpleDateFormat("EEE, MMM d, yyyy", locale).format(cal.time)
        val tomorrow = tomorrowIso(todayIso)
        val yesterday = addDays(todayIso, -1)
        return when (isoDate) {
            todayIso -> "Today · $fullFormatted"
            tomorrow -> "Tomorrow · $fullFormatted"
            yesterday -> "Yesterday · $fullFormatted"
            else -> fullFormatted
        }
    }

    /**
     * Formats an epoch timestamp (createdAt / updatedAt / completedAt) as "Nov 27, 2026 · 2:30 PM".
     */
    fun formatTimestamp(
        epochMillis: Long,
        locale: Locale = Locale.getDefault()
    ): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return SimpleDateFormat("MMM d, yyyy · h:mm a", locale).format(cal.time)
    }

    /**
     * Converts ISO "YYYY-MM-DD" to UTC midnight epoch millis for Material 3 DatePicker.
     */
    fun isoDateToUtcMidnightMillis(isoDate: String): Long? {
        val parts = isoDate.split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
        }
        return utc.timeInMillis
    }

    /**
     * Converts Material 3 DatePicker UTC midnight epoch millis back to ISO "YYYY-MM-DD".
     */
    fun utcMidnightMillisToIsoDate(utcMillis: Long): String {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return formatIsoDate(
            year = utc.get(Calendar.YEAR),
            monthZeroBased = utc.get(Calendar.MONTH),
            dayOfMonth = utc.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatTime24h(hour: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun parseTime(hhMm: String?): Pair<Int, Int>? {
        if (hhMm.isNullOrBlank()) return null
        val parts = hhMm.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour to minute
    }

    private fun parseIsoToLocalCalendar(isoDate: String): Calendar? {
        val parts = isoDate.split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }
    }

    private fun formatIsoDate(year: Int, monthZeroBased: Int, dayOfMonth: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, dayOfMonth)
}
