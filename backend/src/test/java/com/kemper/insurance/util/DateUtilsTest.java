package com.kemper.insurance.util;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for DateUtils.
 *
 * LEGACY: JUnit 4 (org.junit.Test, org.junit.Assert.*).
 * Migration: JUnit 5 (org.junit.jupiter.api.Test / Assertions.*).
 */
public class DateUtilsTest {

    // --------------------------------------------------------
    // formatDate
    // --------------------------------------------------------

    @Test
    public void formatDate_WithDate_ReturnsIsoDate() {
        assertEquals("2024-03-09", DateUtils.formatDate(LocalDate.of(2024, 3, 9)));
    }

    @Test
    public void formatDate_WithNull_ReturnsNull() {
        assertNull(DateUtils.formatDate(null));
    }

    // --------------------------------------------------------
    // formatDateTime
    // --------------------------------------------------------

    @Test
    public void formatDateTime_WithDateTime_ReturnsIsoDateTime() {
        LocalDateTime dateTime = LocalDateTime.of(2024, 3, 9, 14, 5, 30);
        assertEquals("2024-03-09T14:05:30", DateUtils.formatDateTime(dateTime));
    }

    @Test
    public void formatDateTime_WithNull_ReturnsNull() {
        assertNull(DateUtils.formatDateTime(null));
    }

    // --------------------------------------------------------
    // parseDate
    // --------------------------------------------------------

    @Test
    public void parseDate_WithValidString_ReturnsDate() {
        assertEquals(LocalDate.of(2023, 12, 31), DateUtils.parseDate("2023-12-31"));
    }

    @Test
    public void parseDate_WithSurroundingWhitespace_TrimsAndParses() {
        assertEquals(LocalDate.of(2023, 12, 31), DateUtils.parseDate("  2023-12-31  "));
    }

    @Test
    public void parseDate_WithMalformedString_ReturnsNull() {
        assertNull(DateUtils.parseDate("31/12/2023"));
    }

    @Test
    public void parseDate_WithOutOfRangeDayOfMonth_ResolvesLeniently() {
        // LEGACY: the ISO_LOCAL_DATE formatter uses SMART resolution, so an out-of-range
        // day is clamped to the last valid day rather than rejected.
        assertEquals(LocalDate.of(2023, 2, 28), DateUtils.parseDate("2023-02-30"));
    }

    @Test
    public void parseDate_WithOutOfRangeMonth_ReturnsNull() {
        assertNull(DateUtils.parseDate("2023-13-01"));
    }

    @Test
    public void parseDate_WithNullOrBlank_ReturnsNull() {
        assertNull(DateUtils.parseDate(null));
        assertNull(DateUtils.parseDate(""));
        assertNull(DateUtils.parseDate("   "));
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_ReturnsPositiveDifference() {
        assertEquals(30, DateUtils.daysBetween(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)));
    }

    @Test
    public void daysBetween_WhenEndBeforeStart_ReturnsNegative() {
        assertEquals(-30, DateUtils.daysBetween(LocalDate.of(2024, 1, 31), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void daysBetween_WithSameDate_ReturnsZero() {
        LocalDate date = LocalDate.of(2024, 1, 1);
        assertEquals(0, DateUtils.daysBetween(date, date));
    }

    @Test
    public void daysBetween_WithNullArgument_ReturnsZero() {
        assertEquals(0, DateUtils.daysBetween(null, LocalDate.now()));
        assertEquals(0, DateUtils.daysBetween(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // isDateRangeActive
    // --------------------------------------------------------

    @Test
    public void isDateRangeActive_WhenTodayInsideRange_ReturnsTrue() {
        assertTrue(DateUtils.isDateRangeActive(
            LocalDate.now().minusDays(5), LocalDate.now().plusDays(5)));
    }

    @Test
    public void isDateRangeActive_OnBoundaryDates_ReturnsTrue() {
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(today, today.plusDays(1)));
        assertTrue(DateUtils.isDateRangeActive(today.minusDays(1), today));
    }

    @Test
    public void isDateRangeActive_WhenRangeInFutureOrPast_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(
            LocalDate.now().plusDays(1), LocalDate.now().plusDays(10)));
        assertFalse(DateUtils.isDateRangeActive(
            LocalDate.now().minusDays(10), LocalDate.now().minusDays(1)));
    }

    @Test
    public void isDateRangeActive_WithNullArgument_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // daysUntilExpiration
    // --------------------------------------------------------

    @Test
    public void daysUntilExpiration_WithFutureDate_ReturnsPositive() {
        assertEquals(15, DateUtils.daysUntilExpiration(LocalDate.now().plusDays(15)));
    }

    @Test
    public void daysUntilExpiration_WithPastDate_ReturnsNegative() {
        assertEquals(-3, DateUtils.daysUntilExpiration(LocalDate.now().minusDays(3)));
    }

    @Test
    public void daysUntilExpiration_WithNull_ReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(null));
    }

    // --------------------------------------------------------
    // isWithinLastDays
    // --------------------------------------------------------

    @Test
    public void isWithinLastDays_WithRecentDate_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(3), 7));
    }

    @Test
    public void isWithinLastDays_OnThresholdBoundary_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(7), 7));
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 7));
    }

    @Test
    public void isWithinLastDays_WithOlderDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(8), 7));
    }

    @Test
    public void isWithinLastDays_WithFutureDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().plusDays(1), 7));
    }

    @Test
    public void isWithinLastDays_WithNull_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(null, 7));
    }

    // --------------------------------------------------------
    // startOfYear / startOfMonth
    // --------------------------------------------------------

    @Test
    public void startOfYear_ReturnsJanuaryFirstOfCurrentYear() {
        LocalDate result = DateUtils.startOfYear();
        assertEquals(LocalDate.now().getYear(), result.getYear());
        assertEquals(1, result.getMonthValue());
        assertEquals(1, result.getDayOfMonth());
    }

    @Test
    public void startOfMonth_ReturnsFirstDayOfCurrentMonth() {
        LocalDate result = DateUtils.startOfMonth();
        assertEquals(LocalDate.now().getYear(), result.getYear());
        assertEquals(LocalDate.now().getMonthValue(), result.getMonthValue());
        assertEquals(1, result.getDayOfMonth());
    }
}
