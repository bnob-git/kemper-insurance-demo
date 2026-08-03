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
 * LEGACY: JUnit 4 (org.junit.Test, org.junit.Assert.*).
 * Migration: JUnit 5 + parameterised tests (@ParameterizedTest / @ValueSource)
 * would remove much of the repetition below.
 */
public class ValidationUtilsTest {

    // --------------------------------------------------------
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_WithValidAddresses_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("j.martinez@kemper.com"));
        assertTrue(ValidationUtils.isValidEmail("first+tag@sub.domain.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("  padded@kemper.com  "));
    }

    @Test
    public void isValidEmail_WithInvalidAddresses_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("no-at-sign.com"));
        assertFalse(ValidationUtils.isValidEmail("missing@tld"));
        assertFalse(ValidationUtils.isValidEmail("@kemper.com"));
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
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
        assertTrue(ValidationUtils.isValidPolicyNumber(" KP-123456 "));
    }

    @Test
    public void isValidPolicyNumber_WithWrongFormat_ReturnsFalse() {
        assertFalse("too few digits", ValidationUtils.isValidPolicyNumber("KP-1234"));
        assertFalse("too many digits", ValidationUtils.isValidPolicyNumber("KP-1234567"));
        assertFalse("wrong prefix", ValidationUtils.isValidPolicyNumber("CL-000001"));
        assertFalse("lowercase prefix", ValidationUtils.isValidPolicyNumber("kp-000001"));
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000042"));
    }

    @Test
    public void isValidClaimNumber_WithWrongFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-42"));
        assertFalse(ValidationUtils.isValidClaimNumber("KP-000042"));
        assertFalse(ValidationUtils.isValidClaimNumber("   "));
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
        assertTrue(ValidationUtils.validatePassword("Password1").isEmpty());
    }

    @Test
    public void validatePassword_WhenBlank_ReturnsSingleRequiredError() {
        List<String> errors = ValidationUtils.validatePassword("  ");
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_WhenNull_ReturnsSingleRequiredError() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_WhenTooShort_ReturnsLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Pass1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least " + Constants.MIN_PASSWORD_LENGTH)));
    }

    @Test
    public void validatePassword_AtMinimumLength_HasNoLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Passwo1d");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_MissingUppercase_ReturnsUppercaseError() {
        List<String> errors = ValidationUtils.validatePassword("password1");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("uppercase"));
    }

    @Test
    public void validatePassword_MissingLowercase_ReturnsLowercaseError() {
        List<String> errors = ValidationUtils.validatePassword("PASSWORD1");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("lowercase"));
    }

    @Test
    public void validatePassword_MissingDigit_ReturnsDigitError() {
        List<String> errors = ValidationUtils.validatePassword("PasswordOnly");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("digit"));
    }

    @Test
    public void validatePassword_ViolatingEveryRule_ReturnsAllErrors() {
        List<String> errors = ValidationUtils.validatePassword("abc");
        assertEquals(3, errors.size());
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_WhenEffectiveBeforeExpiration_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)));
    }

    @Test
    public void isValidDateRange_WhenDatesEqual_ReturnsFalse() {
        LocalDate date = LocalDate.of(2024, 1, 1);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_WhenEffectiveAfterExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_WithNullArgument_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.of(2024, 1, 1)));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.of(2024, 1, 1), null));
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
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("1500.00")));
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
    public void truncate_WhenShorterThanOrEqualToMax_ReturnsOriginal() {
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
