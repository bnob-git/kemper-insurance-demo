package com.kemper.insurance.util;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for DateUtils.
 */
public class DateUtilsTest {

    // --------------------------------------------------------
    // formatDate
    // --------------------------------------------------------

    @Test
    public void formatDate_WithValidDate_ReturnsFormattedString() {
        LocalDate date = LocalDate.of(2023, 9, 14);
        assertEquals("2023-09-14", DateUtils.formatDate(date));
    }

    @Test
    public void formatDate_WithNull_ReturnsNull() {
        assertNull(DateUtils.formatDate(null));
    }

    // --------------------------------------------------------
    // formatDateTime
    // --------------------------------------------------------

    @Test
    public void formatDateTime_WithValidDateTime_ReturnsFormattedString() {
        LocalDateTime dt = LocalDateTime.of(2023, 9, 14, 10, 30, 45);
        assertEquals("2023-09-14T10:30:45", DateUtils.formatDateTime(dt));
    }

    @Test
    public void formatDateTime_WithNull_ReturnsNull() {
        assertNull(DateUtils.formatDateTime(null));
    }

    // --------------------------------------------------------
    // parseDate
    // --------------------------------------------------------

    @Test
    public void parseDate_WithValidString_ReturnsParsedDate() {
        LocalDate result = DateUtils.parseDate("2023-09-14");
        assertNotNull(result);
        assertEquals(LocalDate.of(2023, 9, 14), result);
    }

    @Test
    public void parseDate_WithNull_ReturnsNull() {
        assertNull(DateUtils.parseDate(null));
    }

    @Test
    public void parseDate_WithEmpty_ReturnsNull() {
        assertNull(DateUtils.parseDate(""));
        assertNull(DateUtils.parseDate("   "));
    }

    @Test
    public void parseDate_WithInvalidFormat_ReturnsNull() {
        assertNull(DateUtils.parseDate("14-09-2023"));
        assertNull(DateUtils.parseDate("not-a-date"));
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_WithValidDates_ReturnsCorrectDays() {
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 1, 11);
        assertEquals(10, DateUtils.daysBetween(start, end));
    }

    @Test
    public void daysBetween_WithSameDate_ReturnsZero() {
        LocalDate date = LocalDate.of(2023, 6, 15);
        assertEquals(0, DateUtils.daysBetween(date, date));
    }

    @Test
    public void daysBetween_WithReversedDates_ReturnsNegative() {
        LocalDate start = LocalDate.of(2023, 1, 11);
        LocalDate end = LocalDate.of(2023, 1, 1);
        assertEquals(-10, DateUtils.daysBetween(start, end));
    }

    @Test
    public void daysBetween_WithNullStart_ReturnsZero() {
        assertEquals(0, DateUtils.daysBetween(null, LocalDate.now()));
    }

    @Test
    public void daysBetween_WithNullEnd_ReturnsZero() {
        assertEquals(0, DateUtils.daysBetween(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // isDateRangeActive
    // --------------------------------------------------------

    @Test
    public void isDateRangeActive_WithCurrentDateInRange_ReturnsTrue() {
        LocalDate effective = LocalDate.now().minusDays(30);
        LocalDate expiration = LocalDate.now().plusDays(30);
        assertTrue(DateUtils.isDateRangeActive(effective, expiration));
    }

    @Test
    public void isDateRangeActive_WithFutureRange_ReturnsFalse() {
        LocalDate effective = LocalDate.now().plusDays(10);
        LocalDate expiration = LocalDate.now().plusDays(40);
        assertFalse(DateUtils.isDateRangeActive(effective, expiration));
    }

    @Test
    public void isDateRangeActive_WithPastRange_ReturnsFalse() {
        LocalDate effective = LocalDate.now().minusDays(60);
        LocalDate expiration = LocalDate.now().minusDays(30);
        assertFalse(DateUtils.isDateRangeActive(effective, expiration));
    }

    @Test
    public void isDateRangeActive_WithNullDates_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // daysUntilExpiration
    // --------------------------------------------------------

    @Test
    public void daysUntilExpiration_WithFutureDate_ReturnsPositive() {
        LocalDate future = LocalDate.now().plusDays(15);
        assertEquals(15, DateUtils.daysUntilExpiration(future));
    }

    @Test
    public void daysUntilExpiration_WithPastDate_ReturnsNegative() {
        LocalDate past = LocalDate.now().minusDays(5);
        assertEquals(-5, DateUtils.daysUntilExpiration(past));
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
        LocalDate recent = LocalDate.now().minusDays(3);
        assertTrue(DateUtils.isWithinLastDays(recent, 7));
    }

    @Test
    public void isWithinLastDays_WithToday_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 7));
    }

    @Test
    public void isWithinLastDays_WithOldDate_ReturnsFalse() {
        LocalDate old = LocalDate.now().minusDays(30);
        assertFalse(DateUtils.isWithinLastDays(old, 7));
    }

    @Test
    public void isWithinLastDays_WithNull_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(null, 7));
    }

    @Test
    public void isWithinLastDays_WithFutureDate_ReturnsFalse() {
        LocalDate future = LocalDate.now().plusDays(5);
        assertFalse(DateUtils.isWithinLastDays(future, 7));
    }

    // --------------------------------------------------------
    // startOfYear / startOfMonth
    // --------------------------------------------------------

    @Test
    public void startOfYear_ReturnsJanFirst() {
        LocalDate soy = DateUtils.startOfYear();
        assertEquals(1, soy.getMonthValue());
        assertEquals(1, soy.getDayOfMonth());
        assertEquals(LocalDate.now().getYear(), soy.getYear());
    }

    @Test
    public void startOfMonth_ReturnsFirstDayOfCurrentMonth() {
        LocalDate som = DateUtils.startOfMonth();
        assertEquals(1, som.getDayOfMonth());
        assertEquals(LocalDate.now().getMonthValue(), som.getMonthValue());
        assertEquals(LocalDate.now().getYear(), som.getYear());
    }
}
