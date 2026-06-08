package com.kemper.insurance.util;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class DateUtilsTest {

    // --------------------------------------------------------
    // formatDate
    // --------------------------------------------------------

    @Test
    public void formatDate_ValidDate_ReturnsFormattedString() {
        assertEquals("2023-09-15", DateUtils.formatDate(LocalDate.of(2023, 9, 15)));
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
        String result = DateUtils.formatDateTime(LocalDateTime.of(2023, 9, 15, 14, 30, 45));
        assertEquals("2023-09-15T14:30:45", result);
    }

    @Test
    public void formatDateTime_Null_ReturnsNull() {
        assertNull(DateUtils.formatDateTime(null));
    }

    // --------------------------------------------------------
    // parseDate
    // --------------------------------------------------------

    @Test
    public void parseDate_ValidString_ReturnsDate() {
        LocalDate result = DateUtils.parseDate("2023-09-15");
        assertEquals(LocalDate.of(2023, 9, 15), result);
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
    public void parseDate_BlankString_ReturnsNull() {
        assertNull(DateUtils.parseDate("   "));
    }

    @Test
    public void parseDate_InvalidFormat_ReturnsNull() {
        assertNull(DateUtils.parseDate("15/09/2023"));
    }

    @Test
    public void parseDate_GarbageString_ReturnsNull() {
        assertNull(DateUtils.parseDate("not-a-date"));
    }

    @Test
    public void parseDate_WithWhitespace_TrimsAndParses() {
        LocalDate result = DateUtils.parseDate("  2023-09-15  ");
        assertEquals(LocalDate.of(2023, 9, 15), result);
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_ValidDates_ReturnsCorrectDays() {
        long result = DateUtils.daysBetween(
            LocalDate.of(2023, 1, 1),
            LocalDate.of(2023, 1, 31));
        assertEquals(30, result);
    }

    @Test
    public void daysBetween_SameDate_ReturnsZero() {
        LocalDate date = LocalDate.of(2023, 6, 15);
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
        long result = DateUtils.daysBetween(
            LocalDate.of(2023, 1, 31),
            LocalDate.of(2023, 1, 1));
        assertEquals(-30, result);
    }

    // --------------------------------------------------------
    // isDateRangeActive
    // --------------------------------------------------------

    @Test
    public void isDateRangeActive_TodayInRange_ReturnsTrue() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertTrue(DateUtils.isDateRangeActive(yesterday, tomorrow));
    }

    @Test
    public void isDateRangeActive_TodayIsEffective_ReturnsTrue() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertTrue(DateUtils.isDateRangeActive(today, tomorrow));
    }

    @Test
    public void isDateRangeActive_TodayIsExpiration_ReturnsTrue() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(yesterday, today));
    }

    @Test
    public void isDateRangeActive_RangeInPast_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(
            LocalDate.of(2020, 1, 1),
            LocalDate.of(2020, 12, 31)));
    }

    @Test
    public void isDateRangeActive_RangeInFuture_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(
            LocalDate.now().plusDays(10),
            LocalDate.now().plusDays(100)));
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
        long result = DateUtils.daysUntilExpiration(LocalDate.now().plusDays(30));
        assertEquals(30, result);
    }

    @Test
    public void daysUntilExpiration_PastDate_ReturnsNegative() {
        long result = DateUtils.daysUntilExpiration(LocalDate.now().minusDays(10));
        assertEquals(-10, result);
    }

    @Test
    public void daysUntilExpiration_Today_ReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(LocalDate.now()));
    }

    @Test
    public void daysUntilExpiration_Null_ReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(null));
    }

    // --------------------------------------------------------
    // isWithinLastDays
    // --------------------------------------------------------

    @Test
    public void isWithinLastDays_DateWithinRange_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(5), 10));
    }

    @Test
    public void isWithinLastDays_Today_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 1));
    }

    @Test
    public void isWithinLastDays_DateOutsideRange_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(20), 10));
    }

    @Test
    public void isWithinLastDays_FutureDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().plusDays(5), 10));
    }

    @Test
    public void isWithinLastDays_Null_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(null, 10));
    }

    // --------------------------------------------------------
    // startOfYear / startOfMonth
    // --------------------------------------------------------

    @Test
    public void startOfYear_ReturnsJanuary1() {
        LocalDate result = DateUtils.startOfYear();
        assertEquals(1, result.getDayOfYear());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }

    @Test
    public void startOfMonth_ReturnsDay1() {
        LocalDate result = DateUtils.startOfMonth();
        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getMonthValue(), result.getMonthValue());
    }
}
