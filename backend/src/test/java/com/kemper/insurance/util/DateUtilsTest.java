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
        LocalDate date = LocalDate.of(2024, 3, 15);
        assertEquals("2024-03-15", DateUtils.formatDate(date));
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
        LocalDateTime dt = LocalDateTime.of(2024, 3, 15, 14, 30, 0);
        assertEquals("2024-03-15T14:30:00", DateUtils.formatDateTime(dt));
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
    }

    @Test
    public void parseDate_Null_ReturnsNull() {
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
    public void parseDate_StringWithWhitespace_TrimsParsesCorrectly() {
        LocalDate result = DateUtils.parseDate("  2024-03-15  ");
        assertNotNull(result);
        assertEquals(LocalDate.of(2024, 3, 15), result);
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_ValidDates_ReturnsCorrectDays() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 31);
        assertEquals(30, DateUtils.daysBetween(start, end));
    }

    @Test
    public void daysBetween_SameDate_ReturnsZero() {
        LocalDate date = LocalDate.of(2024, 6, 15);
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
    public void isDateRangeActive_CurrentlyActive_ReturnsTrue() {
        LocalDate start = LocalDate.now().minusDays(10);
        LocalDate end = LocalDate.now().plusDays(10);
        assertTrue(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_Expired_ReturnsFalse() {
        LocalDate start = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now().minusDays(1);
        assertFalse(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_FutureRange_ReturnsFalse() {
        LocalDate start = LocalDate.now().plusDays(1);
        LocalDate end = LocalDate.now().plusDays(30);
        assertFalse(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_TodayIsEffectiveDate_ReturnsTrue() {
        LocalDate start = LocalDate.now();
        LocalDate end = LocalDate.now().plusDays(30);
        assertTrue(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_TodayIsExpirationDate_ReturnsTrue() {
        LocalDate start = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(start, end));
    }

    @Test
    public void isDateRangeActive_NullEffective_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now().plusDays(10)));
    }

    @Test
    public void isDateRangeActive_NullExpiration_ReturnsFalse() {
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
    public void daysUntilExpiration_Null_ReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(null));
    }

    // --------------------------------------------------------
    // isWithinLastDays
    // --------------------------------------------------------

    @Test
    public void isWithinLastDays_RecentDate_ReturnsTrue() {
        LocalDate recent = LocalDate.now().minusDays(3);
        assertTrue(DateUtils.isWithinLastDays(recent, 7));
    }

    @Test
    public void isWithinLastDays_OldDate_ReturnsFalse() {
        LocalDate old = LocalDate.now().minusDays(30);
        assertFalse(DateUtils.isWithinLastDays(old, 7));
    }

    @Test
    public void isWithinLastDays_Today_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 7));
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
    // startOfYear
    // --------------------------------------------------------

    @Test
    public void startOfYear_ReturnsJanFirst() {
        LocalDate result = DateUtils.startOfYear();
        assertEquals(1, result.getMonthValue());
        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }

    // --------------------------------------------------------
    // startOfMonth
    // --------------------------------------------------------

    @Test
    public void startOfMonth_ReturnsFirstDayOfCurrentMonth() {
        LocalDate result = DateUtils.startOfMonth();
        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getMonthValue(), result.getMonthValue());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }
}
