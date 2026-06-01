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
        assertEquals("2024-01-15", DateUtils.formatDate(LocalDate.of(2024, 1, 15)));
    }

    @Test
    public void formatDate_NullDate_ReturnsNull() {
        assertNull(DateUtils.formatDate(null));
    }

    // --------------------------------------------------------
    // formatDateTime
    // --------------------------------------------------------

    @Test
    public void formatDateTime_ValidDateTime_ReturnsFormattedString() {
        LocalDateTime dt = LocalDateTime.of(2024, 3, 20, 14, 30, 45);
        assertEquals("2024-03-20T14:30:45", DateUtils.formatDateTime(dt));
    }

    @Test
    public void formatDateTime_NullDateTime_ReturnsNull() {
        assertNull(DateUtils.formatDateTime(null));
    }

    // --------------------------------------------------------
    // parseDate
    // --------------------------------------------------------

    @Test
    public void parseDate_ValidString_ReturnsDate() {
        LocalDate result = DateUtils.parseDate("2024-06-15");
        assertNotNull(result);
        assertEquals(LocalDate.of(2024, 6, 15), result);
    }

    @Test
    public void parseDate_NullString_ReturnsNull() {
        assertNull(DateUtils.parseDate(null));
    }

    @Test
    public void parseDate_EmptyString_ReturnsNull() {
        assertNull(DateUtils.parseDate(""));
    }

    @Test
    public void parseDate_WhitespaceString_ReturnsNull() {
        assertNull(DateUtils.parseDate("   "));
    }

    @Test
    public void parseDate_InvalidFormat_ReturnsNull() {
        assertNull(DateUtils.parseDate("not-a-date"));
    }

    @Test
    public void parseDate_StringWithWhitespace_ParsesAfterTrim() {
        LocalDate result = DateUtils.parseDate("  2024-06-15  ");
        assertNotNull(result);
        assertEquals(LocalDate.of(2024, 6, 15), result);
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_ValidDates_ReturnsCorrectCount() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 31);
        assertEquals(30, DateUtils.daysBetween(start, end));
    }

    @Test
    public void daysBetween_SameDate_ReturnsZero() {
        LocalDate date = LocalDate.of(2024, 6, 1);
        assertEquals(0, DateUtils.daysBetween(date, date));
    }

    @Test
    public void daysBetween_NullStart_ReturnsZero() {
        assertEquals(0, DateUtils.daysBetween(null, LocalDate.now()));
    }

    @Test
    public void daysBetween_NullEnd_ReturnsZero() {
        assertEquals(0, DateUtils.daysBetween(LocalDate.now(), null));
    }

    @Test
    public void daysBetween_EndBeforeStart_ReturnsNegative() {
        LocalDate start = LocalDate.of(2024, 1, 31);
        LocalDate end = LocalDate.of(2024, 1, 1);
        assertEquals(-30, DateUtils.daysBetween(start, end));
    }

    // --------------------------------------------------------
    // isDateRangeActive
    // --------------------------------------------------------

    @Test
    public void isDateRangeActive_TodayInRange_ReturnsTrue() {
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(today.minusDays(30), today.plusDays(30)));
    }

    @Test
    public void isDateRangeActive_TodayIsEffective_ReturnsTrue() {
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(today, today.plusDays(30)));
    }

    @Test
    public void isDateRangeActive_TodayIsExpiration_ReturnsTrue() {
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(today.minusDays(30), today));
    }

    @Test
    public void isDateRangeActive_PastRange_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(
            LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31)));
    }

    @Test
    public void isDateRangeActive_FutureRange_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(
            LocalDate.now().plusDays(10), LocalDate.now().plusDays(40)));
    }

    @Test
    public void isDateRangeActive_NullEffective_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
    }

    @Test
    public void isDateRangeActive_NullExpiration_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now(), null));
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
    public void daysUntilExpiration_NullDate_ReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(null));
    }

    // --------------------------------------------------------
    // isWithinLastDays
    // --------------------------------------------------------

    @Test
    public void isWithinLastDays_RecentDate_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(3), 7));
    }

    @Test
    public void isWithinLastDays_Today_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 7));
    }

    @Test
    public void isWithinLastDays_OldDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(30), 7));
    }

    @Test
    public void isWithinLastDays_FutureDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().plusDays(1), 7));
    }

    @Test
    public void isWithinLastDays_NullDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(null, 7));
    }

    // --------------------------------------------------------
    // startOfYear / startOfMonth
    // --------------------------------------------------------

    @Test
    public void startOfYear_ReturnsJanFirst() {
        LocalDate result = DateUtils.startOfYear();
        assertEquals(1, result.getDayOfYear());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }

    @Test
    public void startOfMonth_ReturnsFirstOfMonth() {
        LocalDate result = DateUtils.startOfMonth();
        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getMonth(), result.getMonth());
    }
}
