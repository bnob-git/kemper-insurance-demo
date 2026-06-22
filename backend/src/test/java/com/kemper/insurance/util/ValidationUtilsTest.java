package com.kemper.insurance.util;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for ValidationUtils.
 */
public class ValidationUtilsTest {

    // --------------------------------------------------------
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_WithValidEmail_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
        assertTrue(ValidationUtils.isValidEmail("first.last@domain.org"));
        assertTrue(ValidationUtils.isValidEmail("user+tag@sub.domain.co.uk"));
    }

    @Test
    public void isValidEmail_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Test
    public void isValidEmail_WithBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    @Test
    public void isValidEmail_WithInvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("notanemail"));
        assertFalse(ValidationUtils.isValidEmail("@domain.com"));
        assertFalse(ValidationUtils.isValidEmail("user@"));
        assertFalse(ValidationUtils.isValidEmail("user@.com"));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-123456"));
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-999999"));
    }

    @Test
    public void isValidPolicyNumber_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
    }

    @Test
    public void isValidPolicyNumber_WithInvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));   // too few digits
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567")); // too many digits
        assertFalse(ValidationUtils.isValidPolicyNumber("XX-123456"));  // wrong prefix
        assertFalse(ValidationUtils.isValidPolicyNumber("KP123456"));   // no dash
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
        assertTrue(ValidationUtils.isValidClaimNumber("CL-123456"));
    }

    @Test
    public void isValidClaimNumber_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber(null));
    }

    @Test
    public void isValidClaimNumber_WithInvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-12345"));
        assertFalse(ValidationUtils.isValidClaimNumber("XX-123456"));
        assertFalse(ValidationUtils.isValidClaimNumber(""));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
        assertTrue(ValidationUtils.isValidAgentCode("AG-0001"));
    }

    @Test
    public void isValidAgentCode_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
    }

    @Test
    public void isValidAgentCode_WithInvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-12345")); // too many digits
        assertFalse(ValidationUtils.isValidAgentCode("AG-123"));   // too few digits
        assertFalse(ValidationUtils.isValidAgentCode("XX-1234"));  // wrong prefix
        assertFalse(ValidationUtils.isValidAgentCode(""));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_WithValidPassword_ReturnsNoErrors() {
        List<String> errors = ValidationUtils.validatePassword("Password1");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_WithNull_ReturnsRequiredError() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("required"));
    }

    @Test
    public void validatePassword_WithBlank_ReturnsRequiredError() {
        List<String> errors = ValidationUtils.validatePassword("   ");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("required"));
    }

    @Test
    public void validatePassword_TooShort_ReturnsLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Pa1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least")));
    }

    @Test
    public void validatePassword_NoUppercase_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("password1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("uppercase")));
    }

    @Test
    public void validatePassword_NoLowercase_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("PASSWORD1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    public void validatePassword_NoDigit_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("Passwords");
        assertTrue(errors.stream().anyMatch(e -> e.contains("digit")));
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_WithValidRange_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2023, 1, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_WithSameDate_ReturnsFalse() {
        LocalDate date = LocalDate.of(2023, 6, 15);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_WithReversedDates_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2023, 1, 1)));
    }

    @Test
    public void isValidDateRange_WithNullDates_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
        assertFalse(ValidationUtils.isValidDateRange(null, null));
    }

    // --------------------------------------------------------
    // isPositiveAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_WithPositive_ReturnsTrue() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("100.50")));
        assertTrue(ValidationUtils.isPositiveAmount(BigDecimal.ONE));
    }

    @Test
    public void isPositiveAmount_WithZero_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
    }

    @Test
    public void isPositiveAmount_WithNegative_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-10.00")));
    }

    @Test
    public void isPositiveAmount_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    // --------------------------------------------------------
    // isNonNegativeAmount
    // --------------------------------------------------------

    @Test
    public void isNonNegativeAmount_WithPositive_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("100.00")));
    }

    @Test
    public void isNonNegativeAmount_WithZero_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
    }

    @Test
    public void isNonNegativeAmount_WithNegative_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-1.00")));
    }

    @Test
    public void isNonNegativeAmount_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // truncate
    // --------------------------------------------------------

    @Test
    public void truncate_WithNull_ReturnsNull() {
        assertEquals(null, ValidationUtils.truncate(null, 10));
    }

    @Test
    public void truncate_WithinLimit_ReturnsSameString() {
        assertEquals("hello", ValidationUtils.truncate("hello", 10));
    }

    @Test
    public void truncate_ExceedsLimit_ReturnsTruncatedString() {
        assertEquals("hel", ValidationUtils.truncate("hello", 3));
    }

    @Test
    public void truncate_ExactLimit_ReturnsSameString() {
        assertEquals("hello", ValidationUtils.truncate("hello", 5));
    }
}
