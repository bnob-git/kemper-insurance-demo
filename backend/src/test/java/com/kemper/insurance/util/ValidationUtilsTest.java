package com.kemper.insurance.util;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.*;

public class ValidationUtilsTest {

    @Test
    public void isValidEmail_validEmails() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
        assertTrue(ValidationUtils.isValidEmail("first.last@domain.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("user+tag@example.com"));
    }

    @Test
    public void isValidEmail_invalidEmails() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
        assertFalse(ValidationUtils.isValidEmail("notanemail"));
        assertFalse(ValidationUtils.isValidEmail("@domain.com"));
    }

    @Test
    public void isValidPolicyNumber_valid() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-123456"));
    }

    @Test
    public void isValidPolicyNumber_invalid() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1"));
        assertFalse(ValidationUtils.isValidPolicyNumber("XX-000001"));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567"));
    }

    @Test
    public void isValidClaimNumber_valid() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
        assertTrue(ValidationUtils.isValidClaimNumber("CL-999999"));
    }

    @Test
    public void isValidClaimNumber_invalid() {
        assertFalse(ValidationUtils.isValidClaimNumber(null));
        assertFalse(ValidationUtils.isValidClaimNumber(""));
        assertFalse(ValidationUtils.isValidClaimNumber("CL-1"));
        assertFalse(ValidationUtils.isValidClaimNumber("XX-000001"));
    }

    @Test
    public void isValidAgentCode_valid() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
        assertTrue(ValidationUtils.isValidAgentCode("AG-0001"));
    }

    @Test
    public void isValidAgentCode_invalid() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
        assertFalse(ValidationUtils.isValidAgentCode(""));
        assertFalse(ValidationUtils.isValidAgentCode("AG-1"));
        assertFalse(ValidationUtils.isValidAgentCode("XX-1234"));
    }

    @Test
    public void validatePassword_validPassword() {
        List<String> errors = ValidationUtils.validatePassword("StrongPass1");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_blankPassword() {
        List<String> errors = ValidationUtils.validatePassword("");
        assertFalse(errors.isEmpty());
        assertTrue(errors.get(0).contains("required"));
    }

    @Test
    public void validatePassword_nullPassword() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertFalse(errors.isEmpty());
    }

    @Test
    public void validatePassword_tooShort() {
        List<String> errors = ValidationUtils.validatePassword("Ab1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least")));
    }

    @Test
    public void validatePassword_noUppercase() {
        List<String> errors = ValidationUtils.validatePassword("lowercase1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("uppercase")));
    }

    @Test
    public void validatePassword_noLowercase() {
        List<String> errors = ValidationUtils.validatePassword("UPPERCASE1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    public void validatePassword_noDigit() {
        List<String> errors = ValidationUtils.validatePassword("NoDigitHere");
        assertTrue(errors.stream().anyMatch(e -> e.contains("digit")));
    }

    @Test
    public void isValidDateRange_validRange() {
        assertTrue(ValidationUtils.isValidDateRange(
                LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)));
    }

    @Test
    public void isValidDateRange_invalidRange() {
        assertFalse(ValidationUtils.isValidDateRange(
                LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_nullDates() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
    }

    @Test
    public void isPositiveAmount_valid() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("100.00")));
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
    }

    @Test
    public void isPositiveAmount_invalid() {
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1")));
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    @Test
    public void isNonNegativeAmount_valid() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("100.00")));
    }

    @Test
    public void isNonNegativeAmount_invalid() {
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-1")));
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    @Test
    public void truncate_shortString_unchanged() {
        assertEquals("hello", ValidationUtils.truncate("hello", 10));
    }

    @Test
    public void truncate_longString_truncated() {
        assertEquals("hel", ValidationUtils.truncate("hello", 3));
    }

    @Test
    public void truncate_null_returnsNull() {
        assertNull(ValidationUtils.truncate(null, 10));
    }

    @Test
    public void truncate_exactLength_unchanged() {
        assertEquals("hello", ValidationUtils.truncate("hello", 5));
    }
}
