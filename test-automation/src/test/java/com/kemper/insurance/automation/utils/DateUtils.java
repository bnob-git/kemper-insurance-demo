package com.kemper.insurance.automation.utils;

import org.apache.log4j.Logger;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * DateUtils - Date/time utility methods for the Kemper Insurance test automation framework.
 *
 * <p>Provides helpers for:
 * <ul>
 *   <li>Getting formatted dates relative to today (for policy effective dates, claim dates, etc.)</li>
 *   <li>Parsing date strings in portal format</li>
 *   <li>Comparing and validating date ranges</li>
 *   <li>Generating boundary-condition dates for test data</li>
 * </ul>
 */
public class DateUtils {

    private static final Logger logger = Logger.getLogger(DateUtils.class);

    // Date format used in the Kemper Insurance portal UI
    public static final String PORTAL_DATE_FORMAT     = "MM/dd/yyyy";
    public static final String PORTAL_DATETIME_FORMAT = "MM/dd/yyyy HH:mm";
    public static final String DB_DATE_FORMAT         = "yyyy-MM-dd";
    public static final String REPORT_DATE_FORMAT     = "yyyy-MM-dd HH:mm:ss";
    public static final String FILENAME_DATE_FORMAT   = "yyyyMMdd_HHmmss";

    private static final DateTimeFormatter PORTAL_FORMATTER     = DateTimeFormatter.ofPattern(PORTAL_DATE_FORMAT);
    private static final DateTimeFormatter DB_FORMATTER         = DateTimeFormatter.ofPattern(DB_DATE_FORMAT);
    private static final DateTimeFormatter REPORT_FORMATTER     = DateTimeFormatter.ofPattern(REPORT_DATE_FORMAT);
    private static final DateTimeFormatter FILENAME_FORMATTER   = DateTimeFormatter.ofPattern(FILENAME_DATE_FORMAT);

    private DateUtils() {}

    // ---------------------------------------------------------------
    // Today and relative dates
    // ---------------------------------------------------------------

    /**
     * Returns today's date formatted for the Kemper portal UI (MM/dd/yyyy).
     */
    public static String getTodayFormatted() {
        return LocalDate.now().format(PORTAL_FORMATTER);
    }

    /**
     * Returns a future date N days from today in portal format.
     */
    public static String getFutureDateFormatted(int daysFromToday) {
        return LocalDate.now().plusDays(daysFromToday).format(PORTAL_FORMATTER);
    }

    /**
     * Returns a past date N days ago in portal format.
     */
    public static String getPastDateFormatted(int daysAgo) {
        return LocalDate.now().minusDays(daysAgo).format(PORTAL_FORMATTER);
    }

    /**
     * Returns a future date N months from today in portal format.
     */
    public static String getFutureDateInMonths(int months) {
        return LocalDate.now().plusMonths(months).format(PORTAL_FORMATTER);
    }

    /**
     * Returns a past date N years ago in portal format.
     */
    public static String getPastDateInYears(int years) {
        return LocalDate.now().minusYears(years).format(PORTAL_FORMATTER);
    }

    /**
     * Returns tomorrow's date in portal format.
     * Used in claim submission tests to verify "date cannot be future" validation.
     */
    public static String getTomorrow() {
        return getFutureDateFormatted(1);
    }

    /**
     * Returns yesterday's date in portal format.
     */
    public static String getYesterday() {
        return getPastDateFormatted(1);
    }

    // ---------------------------------------------------------------
    // Policy-specific date helpers
    // ---------------------------------------------------------------

    /**
     * Returns the standard policy effective date (today).
     */
    public static String getPolicyEffectiveDate() {
        return getTodayFormatted();
    }

    /**
     * Returns a typical 12-month policy expiration date (1 year from today).
     */
    public static String getOneYearExpirationDate() {
        return getFutureDateInMonths(12);
    }

    /**
     * Returns a 6-month policy expiration date.
     */
    public static String getSixMonthExpirationDate() {
        return getFutureDateInMonths(6);
    }

    /**
     * Returns an already-expired date (used for testing expired policy flows).
     */
    public static String getExpiredPolicyDate() {
        return getPastDateFormatted(30);
    }

    // ---------------------------------------------------------------
    // Date parsing
    // ---------------------------------------------------------------

    /**
     * Parses a portal-format date string (MM/dd/yyyy) into a LocalDate.
     */
    public static LocalDate parsePortalDate(String dateString) {
        try {
            return LocalDate.parse(dateString.trim(), PORTAL_FORMATTER);
        } catch (DateTimeParseException e) {
            logger.error("Failed to parse portal date: '" + dateString + "'", e);
            throw new IllegalArgumentException("Invalid portal date format: " + dateString +
                ". Expected: " + PORTAL_DATE_FORMAT);
        }
    }

    /**
     * Parses a DB-format date string (yyyy-MM-dd) into a LocalDate.
     */
    public static LocalDate parseDbDate(String dateString) {
        try {
            return LocalDate.parse(dateString.trim(), DB_FORMATTER);
        } catch (DateTimeParseException e) {
            logger.error("Failed to parse DB date: '" + dateString + "'", e);
            throw new IllegalArgumentException("Invalid DB date format: " + dateString);
        }
    }

    // ---------------------------------------------------------------
    // Date comparison / validation
    // ---------------------------------------------------------------

    /**
     * Returns true if the given portal-format date is in the past (before today).
     */
    public static boolean isPastDate(String portalDateString) {
        return parsePortalDate(portalDateString).isBefore(LocalDate.now());
    }

    /**
     * Returns true if the given portal-format date is in the future (after today).
     */
    public static boolean isFutureDate(String portalDateString) {
        return parsePortalDate(portalDateString).isAfter(LocalDate.now());
    }

    /**
     * Returns true if the start date is before the end date.
     * Both dates must be in portal format (MM/dd/yyyy).
     */
    public static boolean isStartBeforeEnd(String startDate, String endDate) {
        return parsePortalDate(startDate).isBefore(parsePortalDate(endDate));
    }

    /**
     * Returns the number of days between two portal-format date strings.
     * Result is positive if endDate is after startDate.
     */
    public static long daysBetween(String startDate, String endDate) {
        LocalDate start = parsePortalDate(startDate);
        LocalDate end   = parsePortalDate(endDate);
        return ChronoUnit.DAYS.between(start, end);
    }

    // ---------------------------------------------------------------
    // Format conversion
    // ---------------------------------------------------------------

    /**
     * Converts a DB-format date (yyyy-MM-dd) to portal UI format (MM/dd/yyyy).
     */
    public static String dbToPortalFormat(String dbDate) {
        return parseDbDate(dbDate).format(PORTAL_FORMATTER);
    }

    /**
     * Converts a portal UI format (MM/dd/yyyy) to DB format (yyyy-MM-dd).
     */
    public static String portalToDbFormat(String portalDate) {
        return parsePortalDate(portalDate).format(DB_FORMATTER);
    }

    /**
     * Returns the current timestamp formatted for test report file names.
     */
    public static String getTimestampForFilename() {
        return LocalDateTime.now().format(FILENAME_FORMATTER);
    }

    /**
     * Returns the current timestamp in human-readable report format.
     */
    public static String getCurrentTimestampForReport() {
        return LocalDateTime.now().format(REPORT_FORMATTER);
    }

    /**
     * Converts a {@link Date} to a portal-format string.
     */
    public static String dateToPortalFormat(Date date) {
        return date.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(PORTAL_FORMATTER);
    }
}
