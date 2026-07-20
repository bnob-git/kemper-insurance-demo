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
 * LEGACY: JUnit 4 patterns.
 */
public class DateUtilsTest {

    // --------------------------------------------------------
    // formatDate / formatDateTime
    // --------------------------------------------------------

    @Test
    public void formatDate_FormatsIsoDate() {
        assertEquals("2023-09-14", DateUtils.formatDate(LocalDate.of(2023, 9, 14)));
        assertNull(DateUtils.formatDate(null));
    }

    @Test
    public void formatDateTime_FormatsIsoDateTime() {
        assertEquals("2023-09-14T08:30:00",
            DateUtils.formatDateTime(LocalDateTime.of(2023, 9, 14, 8, 30, 0)));
        assertNull(DateUtils.formatDateTime(null));
    }

    // --------------------------------------------------------
    // parseDate
    // --------------------------------------------------------

    @Test
    public void parseDate_ValidString_ReturnsDate() {
        assertEquals(LocalDate.of(2024, 1, 10), DateUtils.parseDate("2024-01-10"));
        assertEquals(LocalDate.of(2024, 1, 10), DateUtils.parseDate("  2024-01-10 "));
    }

    @Test
    public void parseDate_InvalidOrBlank_ReturnsNull() {
        assertNull(DateUtils.parseDate("not-a-date"));
        assertNull(DateUtils.parseDate("2024/01/10"));
        assertNull(DateUtils.parseDate(""));
        assertNull(DateUtils.parseDate(null));
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_ComputesDifference() {
        assertEquals(30, DateUtils.daysBetween(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)));
        assertEquals(-1, DateUtils.daysBetween(
            LocalDate.of(2024, 1, 2), LocalDate.of(2024, 1, 1)));
        assertEquals(0, DateUtils.daysBetween(null, LocalDate.now()));
    }

    // --------------------------------------------------------
    // isDateRangeActive
    // --------------------------------------------------------

    @Test
    public void isDateRangeActive_TodayWithinRange_ReturnsTrue() {
        LocalDate start = LocalDate.now().minusDays(5);
        LocalDate end   = LocalDate.now().plusDays(5);
        assertTrue(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_TodayOutsideRange_ReturnsFalse() {
        LocalDate pastStart = LocalDate.now().minusDays(20);
        LocalDate pastEnd   = LocalDate.now().minusDays(10);
        assertFalse(DateUtils.isDateRangeActive(pastStart, pastEnd));
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
    }

    // --------------------------------------------------------
    // daysUntilExpiration
    // --------------------------------------------------------

    @Test
    public void daysUntilExpiration_FutureAndPast() {
        assertEquals(10, DateUtils.daysUntilExpiration(LocalDate.now().plusDays(10)));
        assertTrue(DateUtils.daysUntilExpiration(LocalDate.now().minusDays(3)) < 0);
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
    public void isWithinLastDays_OldOrFutureDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(10), 7));
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().plusDays(1), 7));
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
