package com.kemper.insurance.util;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link DateUtils}.
 *
 * LEGACY: JUnit 4. Migration: JUnit 5 (Jupiter).
 */
public class DateUtilsTest {

    // --------------------------------------------------------
    // formatDate / formatDateTime
    // --------------------------------------------------------

    @Test
    public void formatDate_FormatsAsIsoDate() {
        assertEquals("2024-03-15", DateUtils.formatDate(LocalDate.of(2024, 3, 15)));
    }

    @Test
    public void formatDate_Null_ReturnsNull() {
        assertNull(DateUtils.formatDate(null));
    }

    @Test
    public void formatDateTime_FormatsAsIsoDateTime() {
        assertEquals("2024-03-15T10:30:00",
            DateUtils.formatDateTime(LocalDateTime.of(2024, 3, 15, 10, 30, 0)));
    }

    @Test
    public void formatDateTime_Null_ReturnsNull() {
        assertNull(DateUtils.formatDateTime(null));
    }

    // --------------------------------------------------------
    // parseDate
    // --------------------------------------------------------

    @Test
    public void parseDate_ValidString_ReturnsLocalDate() {
        assertEquals(LocalDate.of(2024, 3, 15), DateUtils.parseDate("2024-03-15"));
        // Surrounding whitespace is trimmed
        assertEquals(LocalDate.of(2024, 3, 15), DateUtils.parseDate("  2024-03-15 "));
    }

    @Test
    public void parseDate_InvalidString_ReturnsNull() {
        assertNull(DateUtils.parseDate("15/03/2024"));
        assertNull(DateUtils.parseDate("not-a-date"));
    }

    @Test
    public void parseDate_NullOrBlank_ReturnsNull() {
        assertNull(DateUtils.parseDate(null));
        assertNull(DateUtils.parseDate(""));
        assertNull(DateUtils.parseDate("   "));
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_ComputesInclusiveDifference() {
        assertEquals(30, DateUtils.daysBetween(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)));
    }

    @Test
    public void daysBetween_NegativeWhenReversed() {
        assertEquals(-1, DateUtils.daysBetween(
            LocalDate.of(2024, 1, 2), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void daysBetween_WithNull_ReturnsZero() {
        assertEquals(0, DateUtils.daysBetween(null, LocalDate.now()));
        assertEquals(0, DateUtils.daysBetween(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // isDateRangeActive
    // --------------------------------------------------------

    @Test
    public void isDateRangeActive_TodayWithinRange_ReturnsTrue() {
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(today.minusDays(1), today.plusDays(1)));
    }

    @Test
    public void isDateRangeActive_TodayOutsideRange_ReturnsFalse() {
        LocalDate today = LocalDate.now();
        assertFalse(DateUtils.isDateRangeActive(today.plusDays(1), today.plusDays(10)));
        assertFalse(DateUtils.isDateRangeActive(today.minusDays(10), today.minusDays(1)));
    }

    @Test
    public void isDateRangeActive_WithNull_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // daysUntilExpiration
    // --------------------------------------------------------

    @Test
    public void daysUntilExpiration_FutureDate_ReturnsPositive() {
        assertEquals(10, DateUtils.daysUntilExpiration(LocalDate.now().plusDays(10)));
    }

    @Test
    public void daysUntilExpiration_PastDate_ReturnsNegative() {
        assertEquals(-5, DateUtils.daysUntilExpiration(LocalDate.now().minusDays(5)));
    }

    @Test
    public void daysUntilExpiration_Null_ReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(null));
    }

    // --------------------------------------------------------
    // isWithinLastDays
    // --------------------------------------------------------

    @Test
    public void isWithinLastDays_RecentDate_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(3), 7));
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 7));
    }

    @Test
    public void isWithinLastDays_TooOldOrFuture_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(10), 7));
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().plusDays(1), 7));
    }

    @Test
    public void isWithinLastDays_Null_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(null, 7));
    }

    // --------------------------------------------------------
    // startOfYear / startOfMonth
    // --------------------------------------------------------

    @Test
    public void startOfYear_ReturnsFirstDayOfCurrentYear() {
        LocalDate result = DateUtils.startOfYear();
        assertEquals(LocalDate.now().getYear(), result.getYear());
        assertEquals(1, result.getDayOfYear());
    }

    @Test
    public void startOfMonth_ReturnsFirstDayOfCurrentMonth() {
        LocalDate result = DateUtils.startOfMonth();
        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getMonth(), result.getMonth());
    }
}
