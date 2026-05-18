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
    public void formatDate_ValidDate_ReturnsFormattedString() {
        assertEquals("2024-03-15", DateUtils.formatDate(LocalDate.of(2024, 3, 15)));
    }

    @Test
    public void formatDate_Null_ReturnsNull() {
        assertNull(DateUtils.formatDate(null));
    }

    // --------------------------------------------------------
    // formatDateTime
    // --------------------------------------------------------

    @Test
    public void formatDateTime_ValidDateTime_ReturnsFormattedString() {
        LocalDateTime dt = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
        assertEquals("2024-03-15T10:30:45", DateUtils.formatDateTime(dt));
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
        LocalDate result = DateUtils.parseDate("2024-03-15");
        assertNotNull(result);
        assertEquals(LocalDate.of(2024, 3, 15), result);
    }

    @Test
    public void parseDate_InvalidString_ReturnsNull() {
        assertNull(DateUtils.parseDate("not-a-date"));
        assertNull(DateUtils.parseDate("15/03/2024"));
    }

    @Test
    public void parseDate_NullOrBlank_ReturnsNull() {
        assertNull(DateUtils.parseDate(null));
        assertNull(DateUtils.parseDate(""));
        assertNull(DateUtils.parseDate("   "));
    }

    @Test
    public void parseDate_WithWhitespace_TrimsAndParses() {
        LocalDate result = DateUtils.parseDate("  2024-03-15  ");
        assertNotNull(result);
        assertEquals(LocalDate.of(2024, 3, 15), result);
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_ValidDates_ReturnsCorrectDays() {
        assertEquals(10, DateUtils.daysBetween(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 11)));
    }

    @Test
    public void daysBetween_SameDate_ReturnsZero() {
        LocalDate date = LocalDate.of(2024, 6, 1);
        assertEquals(0, DateUtils.daysBetween(date, date));
    }

    @Test
    public void daysBetween_NullDates_ReturnsZero() {
        assertEquals(0, DateUtils.daysBetween(null, LocalDate.now()));
        assertEquals(0, DateUtils.daysBetween(LocalDate.now(), null));
        assertEquals(0, DateUtils.daysBetween(null, null));
    }

    // --------------------------------------------------------
    // isDateRangeActive
    // --------------------------------------------------------

    @Test
    public void isDateRangeActive_TodayWithinRange_ReturnsTrue() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertTrue(DateUtils.isDateRangeActive(yesterday, tomorrow));
    }

    @Test
    public void isDateRangeActive_TodayEqualsEffective_ReturnsTrue() {
        LocalDate today = LocalDate.now();
        LocalDate future = today.plusDays(30);
        assertTrue(DateUtils.isDateRangeActive(today, future));
    }

    @Test
    public void isDateRangeActive_TodayEqualsExpiration_ReturnsTrue() {
        LocalDate past = LocalDate.now().minusDays(30);
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(past, today));
    }

    @Test
    public void isDateRangeActive_ExpiredRange_ReturnsFalse() {
        LocalDate past1 = LocalDate.now().minusDays(60);
        LocalDate past2 = LocalDate.now().minusDays(30);
        assertFalse(DateUtils.isDateRangeActive(past1, past2));
    }

    @Test
    public void isDateRangeActive_FutureRange_ReturnsFalse() {
        LocalDate future1 = LocalDate.now().plusDays(30);
        LocalDate future2 = LocalDate.now().plusDays(60);
        assertFalse(DateUtils.isDateRangeActive(future1, future2));
    }

    @Test
    public void isDateRangeActive_NullDates_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now(), null));
        assertFalse(DateUtils.isDateRangeActive(null, null));
    }

    // --------------------------------------------------------
    // daysUntilExpiration
    // --------------------------------------------------------

    @Test
    public void daysUntilExpiration_FutureDate_ReturnsPositive() {
        long days = DateUtils.daysUntilExpiration(LocalDate.now().plusDays(10));
        assertEquals(10, days);
    }

    @Test
    public void daysUntilExpiration_PastDate_ReturnsNegative() {
        long days = DateUtils.daysUntilExpiration(LocalDate.now().minusDays(5));
        assertEquals(-5, days);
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
    public void isWithinLastDays_OldDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(10), 7));
    }

    @Test
    public void isWithinLastDays_FutureDate_ReturnsFalse() {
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
    public void startOfYear_ReturnsJanFirst() {
        LocalDate result = DateUtils.startOfYear();
        assertEquals(1, result.getMonthValue());
        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }

    @Test
    public void startOfMonth_ReturnsFirstOfCurrentMonth() {
        LocalDate result = DateUtils.startOfMonth();
        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getMonthValue(), result.getMonthValue());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }
}
