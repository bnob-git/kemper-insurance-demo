package com.kemper.insurance.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Date utility methods.
 *
 * LEGACY: Static utility class — used throughout the codebase directly.
 * Migration: Spring Boot 3.x projects typically delegate formatting to Jackson
 * (JavaTimeModule) and rarely need hand-rolled date utils. If needed, a
 * Spring-managed @Component is more testable than a static utility.
 */
public final class DateUtils {

    private static final DateTimeFormatter DATE_FMT     = DateTimeFormatter.ofPattern(Constants.DATE_FORMAT);
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern(Constants.DATETIME_FORMAT);

    private DateUtils() {}

    /**
     * Format a LocalDate as "yyyy-MM-dd".
     */
    public static String formatDate(LocalDate date) {
        if (date == null) return null;
        return date.format(DATE_FMT);
    }

    /**
     * Format a LocalDateTime as "yyyy-MM-dd'T'HH:mm:ss".
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(DATETIME_FMT);
    }

    /**
     * Parse a date string in "yyyy-MM-dd" format.
     * Returns null on parse failure.
     *
     * LEGACY: Silent null return on failure — Migration: throw a checked/unchecked exception
     * or use Optional<LocalDate>.
     */
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateStr.trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Calculate the number of days between two dates.
     */
    public static long daysBetween(LocalDate start, LocalDate end) {
        if (start == null || end == null) return 0;
        return ChronoUnit.DAYS.between(start, end);
    }

    /**
     * Determine whether a policy is currently active based on its date range.
     */
    public static boolean isDateRangeActive(LocalDate effectiveDate, LocalDate expirationDate) {
        if (effectiveDate == null || expirationDate == null) return false;
        LocalDate today = LocalDate.now();
        return !today.isBefore(effectiveDate) && !today.isAfter(expirationDate);
    }

    /**
     * Calculate the number of days until expiration.
     * Returns negative if already expired.
     */
    public static long daysUntilExpiration(LocalDate expirationDate) {
        if (expirationDate == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
    }

    /**
     * Check if a date is within the past N days.
     */
    public static boolean isWithinLastDays(LocalDate date, int days) {
        if (date == null) return false;
        LocalDate threshold = LocalDate.now().minusDays(days);
        return !date.isBefore(threshold) && !date.isAfter(LocalDate.now());
    }

    /**
     * Get the start of the current year for reporting queries.
     */
    public static LocalDate startOfYear() {
        return LocalDate.now().withDayOfYear(1);
    }

    /**
     * Get the start of the current month for reporting queries.
     */
    public static LocalDate startOfMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }
}
