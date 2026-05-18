package com.kemper.insurance.util;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ValidationUtilsTest {

    // --------------------------------------------------------
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_WithValidEmail_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
        assertTrue(ValidationUtils.isValidEmail("first.last@domain.co"));
        assertTrue(ValidationUtils.isValidEmail("user+tag@sub.domain.com"));
    }

    @Test
    public void isValidEmail_WithInvalidEmail_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("notanemail"));
        assertFalse(ValidationUtils.isValidEmail("missing@.com"));
        assertFalse(ValidationUtils.isValidEmail("@domain.com"));
        assertFalse(ValidationUtils.isValidEmail("user@domain"));
    }

    @Test
    public void isValidEmail_WithBlankOrNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-123456"));
    }

    @Test
    public void isValidPolicyNumber_WithInvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567"));
        assertFalse(ValidationUtils.isValidPolicyNumber("XX-000001"));
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
        assertTrue(ValidationUtils.isValidClaimNumber("CL-999999"));
    }

    @Test
    public void isValidClaimNumber_WithInvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-12345"));
        assertFalse(ValidationUtils.isValidClaimNumber("XX-000001"));
        assertFalse(ValidationUtils.isValidClaimNumber(null));
        assertFalse(ValidationUtils.isValidClaimNumber(""));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-0001"));
        assertTrue(ValidationUtils.isValidAgentCode("AG-9999"));
    }

    @Test
    public void isValidAgentCode_WithInvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-123"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-12345"));
        assertFalse(ValidationUtils.isValidAgentCode(null));
        assertFalse(ValidationUtils.isValidAgentCode(""));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_WithValidPassword_ReturnsNoErrors() {
        List<String> errors = ValidationUtils.validatePassword("StrongPass1");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_WithBlankPassword_ReturnsRequired() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));

        errors = ValidationUtils.validatePassword("");
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_TooShort_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("Ab1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least " + Constants.MIN_PASSWORD_LENGTH)));
    }

    @Test
    public void validatePassword_NoUppercase_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("lowercase1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("uppercase")));
    }

    @Test
    public void validatePassword_NoLowercase_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("UPPERCASE1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    public void validatePassword_NoDigit_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("NoDigitHere");
        assertTrue(errors.stream().anyMatch(e -> e.contains("digit")));
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_StartBeforeEnd_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)));
    }

    @Test
    public void isValidDateRange_StartAfterEnd_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_SameDate_ReturnsFalse() {
        LocalDate same = LocalDate.of(2024, 6, 1);
        assertFalse(ValidationUtils.isValidDateRange(same, same));
    }

    @Test
    public void isValidDateRange_NullDates_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
        assertFalse(ValidationUtils.isValidDateRange(null, null));
    }

    // --------------------------------------------------------
    // isPositiveAmount / isNonNegativeAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_PositiveValue_ReturnsTrue() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("100.00")));
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
    }

    @Test
    public void isPositiveAmount_ZeroOrNegative_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1.00")));
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    @Test
    public void isNonNegativeAmount_ZeroOrPositive_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("50.00")));
    }

    @Test
    public void isNonNegativeAmount_Negative_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-0.01")));
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // truncate
    // --------------------------------------------------------

    @Test
    public void truncate_ShortString_ReturnsUnchanged() {
        assertEquals("hello", ValidationUtils.truncate("hello", 10));
    }

    @Test
    public void truncate_LongString_TruncatesToMax() {
        assertEquals("hel", ValidationUtils.truncate("hello", 3));
    }

    @Test
    public void truncate_ExactLength_ReturnsUnchanged() {
        assertEquals("hello", ValidationUtils.truncate("hello", 5));
    }

    @Test
    public void truncate_Null_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 10));
    }
}
