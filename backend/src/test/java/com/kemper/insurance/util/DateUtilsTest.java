package com.kemper.insurance.util;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class DateUtilsTest {

    // --------------------------------------------------------
    // formatDate
    // --------------------------------------------------------

    @Test
    public void formatDate_WithValidDate_ReturnsFormattedString() {
        LocalDate date = LocalDate.of(2024, 3, 15);

        assertEquals("2024-03-15", DateUtils.formatDate(date));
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
        LocalDateTime dt = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

        assertEquals("2024-03-15T10:30:45", DateUtils.formatDateTime(dt));
    }

    @Test
    public void formatDateTime_WithNull_ReturnsNull() {
        assertNull(DateUtils.formatDateTime(null));
    }

    // --------------------------------------------------------
    // parseDate
    // --------------------------------------------------------

    @Test
    public void parseDate_WithValidString_ReturnsLocalDate() {
        LocalDate result = DateUtils.parseDate("2024-03-15");

        assertNotNull(result);
        assertEquals(LocalDate.of(2024, 3, 15), result);
    }

    @Test
    public void parseDate_WithNull_ReturnsNull() {
        assertNull(DateUtils.parseDate(null));
    }

    @Test
    public void parseDate_WithEmptyString_ReturnsNull() {
        assertNull(DateUtils.parseDate(""));
    }

    @Test
    public void parseDate_WithBlankString_ReturnsNull() {
        assertNull(DateUtils.parseDate("   "));
    }

    @Test
    public void parseDate_WithInvalidFormat_ReturnsNull() {
        assertNull(DateUtils.parseDate("15/03/2024"));
    }

    @Test
    public void parseDate_WithNonsense_ReturnsNull() {
        assertNull(DateUtils.parseDate("not-a-date"));
    }

    @Test
    public void parseDate_WithLeadingTrailingSpaces_ParsesCorrectly() {
        LocalDate result = DateUtils.parseDate("  2024-03-15  ");

        assertNotNull(result);
        assertEquals(LocalDate.of(2024, 3, 15), result);
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_WithValidDates_ReturnsCorrectCount() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 31);

        assertEquals(30, DateUtils.daysBetween(start, end));
    }

    @Test
    public void daysBetween_SameDate_ReturnsZero() {
        LocalDate date = LocalDate.of(2024, 1, 1);

        assertEquals(0, DateUtils.daysBetween(date, date));
    }

    @Test
    public void daysBetween_EndBeforeStart_ReturnsNegative() {
        LocalDate start = LocalDate.of(2024, 1, 31);
        LocalDate end = LocalDate.of(2024, 1, 1);

        assertEquals(-30, DateUtils.daysBetween(start, end));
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
    public void isDateRangeActive_WhenTodayInRange_ReturnsTrue() {
        LocalDate start = LocalDate.now().minusDays(10);
        LocalDate end = LocalDate.now().plusDays(10);

        assertTrue(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_WhenTodayIsStartDate_ReturnsTrue() {
        LocalDate today = LocalDate.now();

        assertTrue(DateUtils.isDateRangeActive(today, today.plusDays(30)));
    }

    @Test
    public void isDateRangeActive_WhenTodayIsEndDate_ReturnsTrue() {
        LocalDate today = LocalDate.now();

        assertTrue(DateUtils.isDateRangeActive(today.minusDays(30), today));
    }

    @Test
    public void isDateRangeActive_WhenRangeInPast_ReturnsFalse() {
        LocalDate start = LocalDate.now().minusDays(60);
        LocalDate end = LocalDate.now().minusDays(30);

        assertFalse(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_WhenRangeInFuture_ReturnsFalse() {
        LocalDate start = LocalDate.now().plusDays(30);
        LocalDate end = LocalDate.now().plusDays(60);

        assertFalse(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_WithNullEffective_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now().plusDays(10)));
    }

    @Test
    public void isDateRangeActive_WithNullExpiration_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now().minusDays(10), null));
    }

    // --------------------------------------------------------
    // daysUntilExpiration
    // --------------------------------------------------------

    @Test
    public void daysUntilExpiration_FutureDate_ReturnsPositive() {
        LocalDate future = LocalDate.now().plusDays(15);

        assertEquals(15, DateUtils.daysUntilExpiration(future));
    }

    @Test
    public void daysUntilExpiration_PastDate_ReturnsNegative() {
        LocalDate past = LocalDate.now().minusDays(5);

        assertEquals(-5, DateUtils.daysUntilExpiration(past));
    }

    @Test
    public void daysUntilExpiration_Today_ReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(LocalDate.now()));
    }

    @Test
    public void daysUntilExpiration_WithNull_ReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(null));
    }

    // --------------------------------------------------------
    // isWithinLastDays
    // --------------------------------------------------------

    @Test
    public void isWithinLastDays_DateWithinRange_ReturnsTrue() {
        LocalDate recent = LocalDate.now().minusDays(3);

        assertTrue(DateUtils.isWithinLastDays(recent, 7));
    }

    @Test
    public void isWithinLastDays_Today_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 7));
    }

    @Test
    public void isWithinLastDays_DateExactlyAtBoundary_ReturnsTrue() {
        LocalDate boundary = LocalDate.now().minusDays(7);

        assertTrue(DateUtils.isWithinLastDays(boundary, 7));
    }

    @Test
    public void isWithinLastDays_DateOutsideRange_ReturnsFalse() {
        LocalDate old = LocalDate.now().minusDays(10);

        assertFalse(DateUtils.isWithinLastDays(old, 7));
    }

    @Test
    public void isWithinLastDays_FutureDate_ReturnsFalse() {
        LocalDate future = LocalDate.now().plusDays(1);

        assertFalse(DateUtils.isWithinLastDays(future, 7));
    }

    @Test
    public void isWithinLastDays_WithNull_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(null, 7));
    }

    // --------------------------------------------------------
    // startOfYear
    // --------------------------------------------------------

    @Test
    public void startOfYear_ReturnsJanuary1() {
        LocalDate result = DateUtils.startOfYear();

        assertEquals(1, result.getDayOfYear());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }

    // --------------------------------------------------------
    // startOfMonth
    // --------------------------------------------------------

    @Test
    public void startOfMonth_ReturnsFirstDayOfCurrentMonth() {
        LocalDate result = DateUtils.startOfMonth();

        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getMonth(), result.getMonth());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }
}
