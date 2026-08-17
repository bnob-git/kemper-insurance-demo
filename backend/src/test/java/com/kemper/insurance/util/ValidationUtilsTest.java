package com.kemper.insurance.util;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for ValidationUtils.
 *
 * LEGACY: JUnit 4 — see PolicyServiceTest for JUnit 5 migration notes.
 */
public class ValidationUtilsTest {

    // --------------------------------------------------------
    // Email
    // --------------------------------------------------------

    @Test
    public void testIsValidEmailAcceptsCommonFormats() {
        assertTrue(ValidationUtils.isValidEmail("agent@kemper-insurance.com"));
        assertTrue(ValidationUtils.isValidEmail("first.last+tag@sub.example.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("  padded@example.com  "));
    }

    @Test
    public void testIsValidEmailRejectsMalformed() {
        assertFalse(ValidationUtils.isValidEmail("no-at-sign.com"));
        assertFalse(ValidationUtils.isValidEmail("missing@domain"));
        assertFalse(ValidationUtils.isValidEmail("@example.com"));
        assertFalse(ValidationUtils.isValidEmail("spaces in@example.com"));
    }

    @Test
    public void testIsValidEmailRejectsBlank() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    // --------------------------------------------------------
    // Policy / claim / agent identifiers
    // --------------------------------------------------------

    @Test
    public void testIsValidPolicyNumber() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000123"));
        assertTrue(ValidationUtils.isValidPolicyNumber(" KP-999999 "));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567"));
        assertFalse(ValidationUtils.isValidPolicyNumber("CL-000123"));
        assertFalse(ValidationUtils.isValidPolicyNumber("kp-000123"));
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
    }

    @Test
    public void testIsValidClaimNumber() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000045"));
        assertFalse(ValidationUtils.isValidClaimNumber("CL-45"));
        assertFalse(ValidationUtils.isValidClaimNumber("KP-000045"));
        assertFalse(ValidationUtils.isValidClaimNumber("  "));
    }

    @Test
    public void testIsValidAgentCode() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-104"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-10422"));
        assertFalse(ValidationUtils.isValidAgentCode("XX-1042"));
        assertFalse(ValidationUtils.isValidAgentCode(null));
    }

    // --------------------------------------------------------
    // Password
    // --------------------------------------------------------

    @Test
    public void testValidatePasswordAcceptsStrongPassword() {
        assertTrue(ValidationUtils.validatePassword("Str0ngPass").isEmpty());
    }

    @Test
    public void testValidatePasswordBlankReportsSingleError() {
        List<String> errors = ValidationUtils.validatePassword("   ");
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void testValidatePasswordNullReportsSingleError() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void testValidatePasswordTooShort() {
        List<String> errors = ValidationUtils.validatePassword("Ab1cdef");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("at least " + Constants.MIN_PASSWORD_LENGTH));
    }

    @Test
    public void testValidatePasswordMinimumLengthBoundaryIsAccepted() {
        assertTrue(ValidationUtils.validatePassword("Ab1cdefg").isEmpty());
    }

    @Test
    public void testValidatePasswordMissingUppercase() {
        List<String> errors = ValidationUtils.validatePassword("lowercase1");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("uppercase"));
    }

    @Test
    public void testValidatePasswordMissingLowercase() {
        List<String> errors = ValidationUtils.validatePassword("UPPERCASE1");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("lowercase"));
    }

    @Test
    public void testValidatePasswordMissingDigit() {
        List<String> errors = ValidationUtils.validatePassword("NoDigitsHere");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("digit"));
    }

    @Test
    public void testValidatePasswordAccumulatesMultipleErrors() {
        List<String> errors = ValidationUtils.validatePassword("abc");
        assertEquals(3, errors.size());
    }

    // --------------------------------------------------------
    // Date range
    // --------------------------------------------------------

    @Test
    public void testIsValidDateRange() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)));
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void testIsValidDateRangeSameDayIsInvalid() {
        LocalDate date = LocalDate.of(2024, 1, 1);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void testIsValidDateRangeWithNullsIsInvalid() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // Amounts
    // --------------------------------------------------------

    @Test
    public void testIsPositiveAmount() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1")));
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    @Test
    public void testIsNonNegativeAmount() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("10.50")));
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-0.01")));
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // Truncate
    // --------------------------------------------------------

    @Test
    public void testTruncateShorterThanMaxIsUnchanged() {
        assertEquals("abc", ValidationUtils.truncate("abc", 10));
    }

    @Test
    public void testTruncateAtExactMaxIsUnchanged() {
        assertEquals("abcde", ValidationUtils.truncate("abcde", 5));
    }

    @Test
    public void testTruncateLongerThanMax() {
        assertEquals("abc", ValidationUtils.truncate("abcdef", 3));
    }

    @Test
    public void testTruncateNullReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 5));
    }
}
