package com.kemper.insurance.util;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class DateUtilsTest {

    @Test
    public void formatDate_validDate() {
        assertEquals("2024-06-15", DateUtils.formatDate(LocalDate.of(2024, 6, 15)));
    }

    @Test
    public void formatDate_nullDate() {
        assertNull(DateUtils.formatDate(null));
    }

    @Test
    public void formatDateTime_validDateTime() {
        LocalDateTime dt = LocalDateTime.of(2024, 6, 15, 10, 30, 0);
        assertEquals("2024-06-15T10:30:00", DateUtils.formatDateTime(dt));
    }

    @Test
    public void formatDateTime_nullDateTime() {
        assertNull(DateUtils.formatDateTime(null));
    }

    @Test
    public void parseDate_validString() {
        LocalDate result = DateUtils.parseDate("2024-06-15");
        assertNotNull(result);
        assertEquals(LocalDate.of(2024, 6, 15), result);
    }

    @Test
    public void parseDate_nullString() {
        assertNull(DateUtils.parseDate(null));
    }

    @Test
    public void parseDate_emptyString() {
        assertNull(DateUtils.parseDate(""));
    }

    @Test
    public void parseDate_invalidFormat() {
        assertNull(DateUtils.parseDate("not-a-date"));
    }

    @Test
    public void parseDate_whitespace() {
        assertNull(DateUtils.parseDate("   "));
    }

    @Test
    public void daysBetween_validDates() {
        assertEquals(10, DateUtils.daysBetween(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 11)));
    }

    @Test
    public void daysBetween_nullStart() {
        assertEquals(0, DateUtils.daysBetween(null, LocalDate.now()));
    }

    @Test
    public void daysBetween_nullEnd() {
        assertEquals(0, DateUtils.daysBetween(LocalDate.now(), null));
    }

    @Test
    public void isDateRangeActive_activeRange() {
        LocalDate past = LocalDate.now().minusDays(30);
        LocalDate future = LocalDate.now().plusDays(30);
        assertTrue(DateUtils.isDateRangeActive(past, future));
    }

    @Test
    public void isDateRangeActive_expiredRange() {
        LocalDate past1 = LocalDate.now().minusDays(60);
        LocalDate past2 = LocalDate.now().minusDays(30);
        assertFalse(DateUtils.isDateRangeActive(past1, past2));
    }

    @Test
    public void isDateRangeActive_futureRange() {
        LocalDate future1 = LocalDate.now().plusDays(30);
        LocalDate future2 = LocalDate.now().plusDays(60);
        assertFalse(DateUtils.isDateRangeActive(future1, future2));
    }

    @Test
    public void isDateRangeActive_nullDates() {
        assertFalse(DateUtils.isDateRangeActive(null, LocalDate.now()));
        assertFalse(DateUtils.isDateRangeActive(LocalDate.now(), null));
    }

    @Test
    public void daysUntilExpiration_futureDate() {
        long days = DateUtils.daysUntilExpiration(LocalDate.now().plusDays(30));
        assertEquals(30, days);
    }

    @Test
    public void daysUntilExpiration_pastDate() {
        long days = DateUtils.daysUntilExpiration(LocalDate.now().minusDays(10));
        assertEquals(-10, days);
    }

    @Test
    public void daysUntilExpiration_nullDate() {
        assertEquals(0, DateUtils.daysUntilExpiration(null));
    }

    @Test
    public void isWithinLastDays_recentDate() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now().minusDays(5), 10));
    }

    @Test
    public void isWithinLastDays_oldDate() {
        assertFalse(DateUtils.isWithinLastDays(LocalDate.now().minusDays(20), 10));
    }

    @Test
    public void isWithinLastDays_today() {
        assertTrue(DateUtils.isWithinLastDays(LocalDate.now(), 1));
    }

    @Test
    public void isWithinLastDays_nullDate() {
        assertFalse(DateUtils.isWithinLastDays(null, 10));
    }

    @Test
    public void startOfYear_returnsJanFirst() {
        LocalDate soy = DateUtils.startOfYear();
        assertEquals(1, soy.getDayOfYear());
    }

    @Test
    public void startOfMonth_returnsFirstOfMonth() {
        LocalDate som = DateUtils.startOfMonth();
        assertEquals(1, som.getDayOfMonth());
    }
}
