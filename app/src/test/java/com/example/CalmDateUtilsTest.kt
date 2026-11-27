package com.example

import com.example.domain.util.CalmDateUtils
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalmDateUtilsTest {

    @Test
    fun `utc midnight millis round-trip preserves exact ISO date`() {
        val iso = "2026-11-27"
        val millis = CalmDateUtils.isoDateToUtcMidnightMillis(iso)
        assertNotNull(millis)
        assertEquals(iso, CalmDateUtils.utcMidnightMillisToIsoDate(millis!!))
    }

    @Test
    fun `addDays handles month, year, and leap-year boundaries accurately`() {
        assertEquals("2026-12-01", CalmDateUtils.addDays("2026-11-30", 1))
        assertEquals("2027-01-01", CalmDateUtils.addDays("2026-12-31", 1))
        assertEquals("2028-02-29", CalmDateUtils.addDays("2028-02-28", 1))
        assertEquals("2028-03-01", CalmDateUtils.addDays("2028-02-29", 1))
        assertEquals("2026-12-31", CalmDateUtils.addDays("2027-01-01", -1))
    }

    @Test
    fun `relative date labels, future check, and overdue detection work accurately`() {
        val today = "2026-11-27"
        assertEquals("Today", CalmDateUtils.formatRelativeDate("2026-11-27", today, Locale.US))
        assertEquals("Tomorrow", CalmDateUtils.formatRelativeDate("2026-11-28", today, Locale.US))
        assertEquals("Yesterday", CalmDateUtils.formatRelativeDate("2026-11-26", today, Locale.US))
        assertEquals("Dec 2", CalmDateUtils.formatRelativeDate("2026-12-02", today, Locale.US))
        assertEquals("Jan 5, 2027", CalmDateUtils.formatRelativeDate("2027-01-05", today, Locale.US))

        assertTrue(CalmDateUtils.isOverdue("2026-11-26", today))
        assertFalse(CalmDateUtils.isOverdue("2026-11-27", today))
        assertFalse(CalmDateUtils.isOverdue("2026-11-28", today))
        assertFalse(CalmDateUtils.isOverdue(null, today))

        assertTrue(CalmDateUtils.isFutureDate("2026-11-28", today))
        assertFalse(CalmDateUtils.isFutureDate("2026-11-27", today))
        assertFalse(CalmDateUtils.isFutureDate("2026-11-26", today))
        assertFalse(CalmDateUtils.isFutureDate(null, today))
    }

    @Test
    fun `upcoming date strip generates 14 consecutive days starting at today`() {
        val strip = CalmDateUtils.buildUpcomingDateStrip("2026-11-27", daysCount = 14, locale = Locale.US)
        assertEquals(14, strip.size)
        assertTrue(strip[0].isToday)
        assertFalse(strip[0].isTomorrow)
        assertEquals("2026-11-27", strip[0].isoDate)

        assertTrue(strip[1].isTomorrow)
        assertFalse(strip[1].isToday)
        assertEquals("2026-11-28", strip[1].isoDate)
        assertEquals("2026-12-10", strip.last().isoDate)
    }

    @Test
    fun `upcoming section headers label today, tomorrow, and cross-year future dates`() {
        val today = "2026-11-27"
        assertTrue(CalmDateUtils.formatUpcomingSectionHeader("2026-11-27", today, Locale.US).startsWith("Today"))
        assertTrue(CalmDateUtils.formatUpcomingSectionHeader("2026-11-28", today, Locale.US).startsWith("Tomorrow"))
        assertTrue(CalmDateUtils.formatUpcomingSectionHeader("2027-01-05", today, Locale.US).contains("2027"))
    }

    @Test
    fun `24-hour time formatting and display conversion work cleanly`() {
        assertEquals("09:05", CalmDateUtils.formatTime24h(9, 5))
        assertEquals(14 to 30, CalmDateUtils.parseTime("14:30"))
        assertNull(CalmDateUtils.parseTime("invalid"))
        assertEquals("2:30 PM", CalmDateUtils.formatTimeDisplay("14:30", Locale.US))
        assertEquals("2:30 PM", CalmDateUtils.formatDueLabel("2026-11-27", "14:30", "2026-11-27", includeTodayDateWord = false, locale = Locale.US))
        assertEquals("Tomorrow, 2:30 PM", CalmDateUtils.formatDueLabel("2026-11-28", "14:30", "2026-11-27", locale = Locale.US))
    }
}
