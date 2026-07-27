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
 * LEGACY: JUnit 4 assertions — Migration: JUnit 5 Assertions.
 */
public class ValidationUtilsTest {

    // --------------------------------------------------------
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_WithValidAddresses_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("agent@kemper-insurance.com"));
        assertTrue(ValidationUtils.isValidEmail("first.last+tag@sub.domain.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("  padded@kemper.com  "));
    }

    @Test
    public void isValidEmail_WithInvalidAddresses_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("no-at-sign.com"));
        assertFalse(ValidationUtils.isValidEmail("missing@tld"));
        assertFalse(ValidationUtils.isValidEmail("@nolocalpart.com"));
        assertFalse(ValidationUtils.isValidEmail("spaces in@kemper.com"));
    }

    @Test
    public void isValidEmail_WithNullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000123"));
        assertTrue(ValidationUtils.isValidPolicyNumber(" KP-999999 "));
    }

    @Test
    public void isValidPolicyNumber_WithWrongFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));    // 5 digits
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567"));  // 7 digits
        assertFalse(ValidationUtils.isValidPolicyNumber("CL-000123"));   // claim prefix
        assertFalse(ValidationUtils.isValidPolicyNumber("kp-000123"));   // lowercase
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
    }

    @Test
    public void isValidClaimNumber_WithWrongFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-1"));
        assertFalse(ValidationUtils.isValidClaimNumber("KP-000001"));
        assertFalse(ValidationUtils.isValidClaimNumber(null));
        assertFalse(ValidationUtils.isValidClaimNumber("  "));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
    }

    @Test
    public void isValidAgentCode_WithWrongFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-104"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-10425"));
        assertFalse(ValidationUtils.isValidAgentCode("AGENT-1042"));
        assertFalse(ValidationUtils.isValidAgentCode(null));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_WithCompliantPassword_ReturnsNoErrors() {
        List<String> errors = ValidationUtils.validatePassword("Str0ngPass");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_WithNullOrBlank_ReturnsSingleRequiredError() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));

        assertEquals(1, ValidationUtils.validatePassword("   ").size());
    }

    @Test
    public void validatePassword_TooShort_ReturnsLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Ab1cdef");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains(String.valueOf(Constants.MIN_PASSWORD_LENGTH)));
    }

    @Test
    public void validatePassword_AtMinimumLength_ReturnsNoErrors() {
        assertTrue(ValidationUtils.validatePassword("Ab1cdefg").isEmpty());
    }

    @Test
    public void validatePassword_MissingCharacterClasses_ReturnsAllErrors() {
        // no uppercase, no digit
        List<String> errors = ValidationUtils.validatePassword("lowercaseonly");
        assertEquals(2, errors.size());

        // no lowercase, no digit
        assertEquals(2, ValidationUtils.validatePassword("UPPERCASEONLY").size());

        // only digits: missing uppercase and lowercase
        assertEquals(2, ValidationUtils.validatePassword("12345678").size());
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_WhenEffectiveBeforeExpiration_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)));
    }

    @Test
    public void isValidDateRange_WhenDatesEqual_ReturnsFalse() {
        LocalDate date = LocalDate.of(2024, 1, 1);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_WhenEffectiveAfterExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 12, 31), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_WithNullArgument_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // isPositiveAmount / isNonNegativeAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_WithPositiveValue_ReturnsTrue() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
    }

    @Test
    public void isPositiveAmount_WithZeroOrNegativeOrNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1.00")));
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    @Test
    public void isNonNegativeAmount_WithZeroOrPositive_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("1000.00")));
    }

    @Test
    public void isNonNegativeAmount_WithNegativeOrNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-0.01")));
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // truncate
    // --------------------------------------------------------

    @Test
    public void truncate_WhenLongerThanMax_TruncatesToMaxLength() {
        assertEquals("abcde", ValidationUtils.truncate("abcdefghij", 5));
    }

    @Test
    public void truncate_WhenShorterOrEqualToMax_ReturnsOriginal() {
        assertEquals("abc", ValidationUtils.truncate("abc", 5));
        assertEquals("abcde", ValidationUtils.truncate("abcde", 5));
    }

    @Test
    public void truncate_WithNull_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 5));
    }

    @Test
    public void truncate_WithZeroMaxLength_ReturnsEmptyString() {
        assertEquals("", ValidationUtils.truncate("abc", 0));
    }
}
