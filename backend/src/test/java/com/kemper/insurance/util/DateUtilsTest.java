package com.kemper.insurance.util;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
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
    // formatDate
    // --------------------------------------------------------

    @Test
    public void formatDate_WithValidDate_FormatsAsIso() {
        assertEquals("2024-03-15", DateUtils.formatDate(LocalDate.of(2024, 3, 15)));
    }

    @Test
    public void formatDate_WithNull_ReturnsNull() {
        assertNull(DateUtils.formatDate(null));
    }

    // --------------------------------------------------------
    // formatDateTime
    // --------------------------------------------------------

    @Test
    public void formatDateTime_WithValidDateTime_FormatsAsIso() {
        LocalDateTime dt = LocalDateTime.of(2024, 3, 15, 12, 34, 56);
        assertEquals("2024-03-15T12:34:56", DateUtils.formatDateTime(dt));
    }

    @Test
    public void formatDateTime_WithNull_ReturnsNull() {
        assertNull(DateUtils.formatDateTime(null));
    }

    // --------------------------------------------------------
    // parseDate
    // --------------------------------------------------------

    @Test
    public void parseDate_WithValidString_ParsesCorrectly() {
        assertEquals(LocalDate.of(2024, 3, 15), DateUtils.parseDate("2024-03-15"));
    }

    @Test
    public void parseDate_TrimsLeadingAndTrailingWhitespace() {
        assertEquals(LocalDate.of(2024, 3, 15), DateUtils.parseDate("  2024-03-15  "));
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
        assertNull(DateUtils.parseDate("not-a-date"));
        assertNull(DateUtils.parseDate("15/03/2024"));
    }

    // --------------------------------------------------------
    // daysBetween
    // --------------------------------------------------------

    @Test
    public void daysBetween_WithValidRange_ReturnsDayCount() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end   = LocalDate.of(2024, 1, 11);
        assertEquals(10L, DateUtils.daysBetween(start, end));
    }

    @Test
    public void daysBetween_WhenEndBeforeStart_ReturnsNegative() {
        LocalDate start = LocalDate.of(2024, 1, 11);
        LocalDate end   = LocalDate.of(2024, 1, 1);
        assertEquals(-10L, DateUtils.daysBetween(start, end));
    }

    @Test
    public void daysBetween_WithSameDate_ReturnsZero() {
        LocalDate date = LocalDate.of(2024, 1, 1);
        assertEquals(0L, DateUtils.daysBetween(date, date));
    }

    @Test
    public void daysBetween_WithNullStart_ReturnsZero() {
        assertEquals(0L, DateUtils.daysBetween(null, LocalDate.now()));
    }

    @Test
    public void daysBetween_WithNullEnd_ReturnsZero() {
        assertEquals(0L, DateUtils.daysBetween(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // isDateRangeActive
    // --------------------------------------------------------

    @Test
    public void isDateRangeActive_WhenTodayWithinRange_ReturnsTrue() {
        LocalDate effective  = LocalDate.now().minusDays(1);
        LocalDate expiration = LocalDate.now().plusDays(1);
        assertTrue(DateUtils.isDateRangeActive(effective, expiration));
    }

    @Test
    public void isDateRangeActive_WhenTodayBeforeRange_ReturnsFalse() {
        LocalDate effective  = LocalDate.now().plusDays(1);
        LocalDate expiration = LocalDate.now().plusDays(10);
        assertFalse(DateUtils.isDateRangeActive(effective, expiration));
    }

    @Test
    public void isDateRangeActive_WhenTodayAfterRange_ReturnsFalse() {
        LocalDate effective  = LocalDate.now().minusDays(10);
        LocalDate expiration = LocalDate.now().minusDays(1);
        assertFalse(DateUtils.isDateRangeActive(effective, expiration));
    }

    @Test
    public void isDateRangeActive_OnBoundaries_ReturnsTrue() {
        LocalDate today = LocalDate.now();
        assertTrue(DateUtils.isDateRangeActive(today, today));
    }

    @Test
    public void isDateRangeActive_WithNullDates_ReturnsFalse() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now(), null));
        assertFalse(DateUtils.isDateRangeActive(null, null));
    }

    // --------------------------------------------------------
    // daysUntilExpiration
    // --------------------------------------------------------

    @Test
    public void daysUntilExpiration_FutureDate_ReturnsPositive() {
        LocalDate future = LocalDate.now().plusDays(30);
        assertEquals(30L, DateUtils.daysUntilExpiration(future));
    }

    @Test
    public void daysUntilExpiration_PastDate_ReturnsNegative() {
        LocalDate past = LocalDate.now().minusDays(5);
        assertEquals(-5L, DateUtils.daysUntilExpiration(past));
    }

    @Test
    public void daysUntilExpiration_WithNull_ReturnsZero() {
        assertEquals(0L, DateUtils.daysUntilExpiration(null));
    }

    // --------------------------------------------------------
    // isWithinLastDays
    // --------------------------------------------------------

    @Test
    public void isWithinLastDays_WithRecentDate_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(3), 7));
    }

    @Test
    public void isWithinLastDays_WithToday_ReturnsTrue() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 7));
    }

    @Test
    public void isWithinLastDays_WithOlderDate_ReturnsFalse() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(10), 7));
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
    public void startOfYear_ReturnsFirstDayOfCurrentYear() {
        LocalDate result = DateUtils.startOfYear();
        assertEquals(1, result.getDayOfYear());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }

    @Test
    public void startOfMonth_ReturnsFirstDayOfCurrentMonth() {
        LocalDate result = DateUtils.startOfMonth();
        assertEquals(1, result.getDayOfMonth());
        assertEquals(LocalDate.now().getMonth(), result.getMonth());
        assertEquals(LocalDate.now().getYear(), result.getYear());
    }

    // --------------------------------------------------------
    // Utility class invariants
    // --------------------------------------------------------

    @Test
    public void constructor_IsPrivate() throws NoSuchMethodException {
        Constructor<DateUtils> ctor = DateUtils.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(ctor.getModifiers()));
    }
}
