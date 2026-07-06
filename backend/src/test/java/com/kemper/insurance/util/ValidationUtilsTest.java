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
 * Unit tests for {@link ValidationUtils}.
 *
 * LEGACY: JUnit 4 (@Test, org.junit.Assert.*).
 * Migration to JUnit 5: @Test (org.junit.jupiter.api.Test) + Assertions.*.
 */
public class ValidationUtilsTest {

    // --------------------------------------------------------
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_WithValidAddress_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("sarah.johnson@email.com"));
        assertTrue(ValidationUtils.isValidEmail("a.b+c@sub.domain.co"));
        // Surrounding whitespace is trimmed before matching
        assertTrue(ValidationUtils.isValidEmail("  user@example.com  "));
    }

    @Test
    public void isValidEmail_WithInvalidAddress_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("not-an-email"));
        assertFalse(ValidationUtils.isValidEmail("missing@domain"));
        assertFalse(ValidationUtils.isValidEmail("@nolocalpart.com"));
        assertFalse(ValidationUtils.isValidEmail("spaces in@email.com"));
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
    public void isValidPolicyNumber_MatchesKpPattern() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
        assertTrue(ValidationUtils.isValidPolicyNumber("  KP-123456  "));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234"));   // too few digits
        assertFalse(ValidationUtils.isValidPolicyNumber("CL-000001")); // wrong prefix
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_MatchesClPattern() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
        assertFalse(ValidationUtils.isValidClaimNumber("CL-12"));
        assertFalse(ValidationUtils.isValidClaimNumber("KP-000001"));
        assertFalse(ValidationUtils.isValidClaimNumber("  "));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_MatchesAgPattern() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-104"));   // too few digits
        assertFalse(ValidationUtils.isValidAgentCode("AG-10422")); // too many digits
        assertFalse(ValidationUtils.isValidAgentCode(null));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_WithStrongPassword_ReturnsNoErrors() {
        List<String> errors = ValidationUtils.validatePassword("Str0ngPass");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_WithBlank_ReturnsSingleRequiredError() {
        List<String> errors = ValidationUtils.validatePassword("   ");
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_TooShort_ReportsLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Ab1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least")));
    }

    @Test
    public void validatePassword_MissingCharacterClasses_ReportsEachRule() {
        // All lowercase, no uppercase / no digit, but long enough
        List<String> errors = ValidationUtils.validatePassword("abcdefghij");
        assertTrue(errors.stream().anyMatch(e -> e.contains("uppercase")));
        assertTrue(errors.stream().anyMatch(e -> e.contains("digit")));
        assertFalse(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    public void validatePassword_MissingLowercase_ReportsLowercaseRule() {
        List<String> errors = ValidationUtils.validatePassword("ABCDEFG1H");
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_EffectiveBeforeExpiration_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)));
    }

    @Test
    public void isValidDateRange_EffectiveAfterOrEqualExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1)));
        // Equal dates are not "before"
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // isPositiveAmount / isNonNegativeAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_OnlyStrictlyPositive() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1")));
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    @Test
    public void isNonNegativeAmount_AllowsZero() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("10.00")));
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-0.01")));
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // truncate
    // --------------------------------------------------------

    @Test
    public void truncate_LongerThanMax_TruncatesToMaxLength() {
        assertEquals("abcde", ValidationUtils.truncate("abcdefghij", 5));
    }

    @Test
    public void truncate_ShorterThanMax_ReturnsUnchanged() {
        assertEquals("abc", ValidationUtils.truncate("abc", 10));
    }

    @Test
    public void truncate_Null_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 5));
    }
}
