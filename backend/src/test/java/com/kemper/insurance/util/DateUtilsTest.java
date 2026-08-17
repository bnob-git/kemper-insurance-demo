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
 * LEGACY: JUnit 4 — see PolicyServiceTest for JUnit 5 migration notes.
 */
public class DateUtilsTest {

    @Test
    public void testFormatDate() {
        assertEquals("2024-03-09", DateUtils.formatDate(LocalDate.of(2024, 3, 9)));
    }

    @Test
    public void testFormatDateNullReturnsNull() {
        assertNull(DateUtils.formatDate(null));
    }

    @Test
    public void testFormatDateTime() {
        assertEquals("2024-03-09T14:05:06",
            DateUtils.formatDateTime(LocalDateTime.of(2024, 3, 9, 14, 5, 6)));
    }

    @Test
    public void testFormatDateTimeNullReturnsNull() {
        assertNull(DateUtils.formatDateTime(null));
    }

    @Test
    public void testParseDateValid() {
        assertEquals(LocalDate.of(2024, 12, 31), DateUtils.parseDate("2024-12-31"));
    }

    @Test
    public void testParseDateTrimsWhitespace() {
        assertEquals(LocalDate.of(2024, 12, 31), DateUtils.parseDate("  2024-12-31  "));
    }

    @Test
    public void testParseDateInvalidFormatReturnsNull() {
        assertNull(DateUtils.parseDate("31/12/2024"));
    }

    @Test
    public void testParseDateNullOrBlankReturnsNull() {
        assertNull(DateUtils.parseDate(null));
        assertNull(DateUtils.parseDate(""));
        assertNull(DateUtils.parseDate("   "));
    }

    @Test
    public void testDaysBetween() {
        assertEquals(30, DateUtils.daysBetween(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)));
    }

    @Test
    public void testDaysBetweenNegativeWhenReversed() {
        assertEquals(-30, DateUtils.daysBetween(LocalDate.of(2024, 1, 31), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void testDaysBetweenSameDateIsZero() {
        LocalDate date = LocalDate.of(2024, 5, 5);
        assertEquals(0, DateUtils.daysBetween(date, date));
    }

    @Test
    public void testDaysBetweenNullArgumentsReturnZero() {
        assertEquals(0, DateUtils.daysBetween(null, LocalDate.now()));
        assertEquals(0, DateUtils.daysBetween(LocalDate.now(), null));
    }

    @Test
    public void testIsDateRangeActiveWhenTodayInsideRange() {
        assertTrue(DateUtils.isDateRangeActive(
            LocalDate.now().minusDays(10), LocalDate.now().plusDays(10)));
    }

    @Test
    public void testIsDateRangeActiveOnBoundaryDates() {
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(today, today.plusDays(1)));
        assertTrue(DateUtils.isDateRangeActive(today.minusDays(1), today));
    }

    @Test
    public void testIsDateRangeActiveWhenRangeInPastOrFuture() {
        assertFalse(DateUtils.isDateRangeActive(
            LocalDate.now().minusDays(20), LocalDate.now().minusDays(10)));
        assertFalse(DateUtils.isDateRangeActive(
            LocalDate.now().plusDays(10), LocalDate.now().plusDays(20)));
    }

    @Test
    public void testIsDateRangeActiveWithNullsReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now(), null));
    }

    @Test
    public void testDaysUntilExpiration() {
        assertEquals(15, DateUtils.daysUntilExpiration(LocalDate.now().plusDays(15)));
    }

    @Test
    public void testDaysUntilExpirationNegativeWhenExpired() {
        assertEquals(-5, DateUtils.daysUntilExpiration(LocalDate.now().minusDays(5)));
    }

    @Test
    public void testDaysUntilExpirationNullReturnsZero() {
        assertEquals(0, DateUtils.daysUntilExpiration(null));
    }

    @Test
    public void testIsWithinLastDays() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(3), 7));
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 7));
    }

    @Test
    public void testIsWithinLastDaysBoundary() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(7), 7));
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(8), 7));
    }

    @Test
    public void testIsWithinLastDaysFutureDateIsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().plusDays(1), 7));
    }

    @Test
    public void testIsWithinLastDaysNullIsFalse() {
        assertFalse(DateUtils.isWithinLastDays(null, 7));
    }

    @Test
    public void testStartOfYear() {
        LocalDate startOfYear = DateUtils.startOfYear();
        assertEquals(LocalDate.now().getYear(), startOfYear.getYear());
        assertEquals(1, startOfYear.getDayOfYear());
    }

    @Test
    public void testStartOfMonth() {
        LocalDate startOfMonth = DateUtils.startOfMonth();
        assertEquals(LocalDate.now().getMonth(), startOfMonth.getMonth());
        assertEquals(1, startOfMonth.getDayOfMonth());
    }
}
