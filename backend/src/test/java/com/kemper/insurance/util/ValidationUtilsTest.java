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
 * LEGACY: JUnit 4 patterns — see PolicyServiceTest for migration notes.
 */
public class ValidationUtilsTest {

    // --------------------------------------------------------
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_WithValidAddress_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("sarah.johnson@email.com"));
        assertTrue(ValidationUtils.isValidEmail("  agent+tag@kemper.co.uk  "));
    }

    @Test
    public void isValidEmail_WithInvalidAddress_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("not-an-email"));
        assertFalse(ValidationUtils.isValidEmail("missing@domain"));
        assertFalse(ValidationUtils.isValidEmail("@no-local.com"));
    }

    @Test
    public void isValidEmail_WithBlank_ReturnsFalse() {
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
        assertTrue(ValidationUtils.isValidPolicyNumber("  KP-123456 "));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));   // too short
        assertFalse(ValidationUtils.isValidPolicyNumber("CL-000001"));  // wrong prefix
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_MatchesClPattern() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
        assertFalse(ValidationUtils.isValidClaimNumber("CL-1"));
        assertFalse(ValidationUtils.isValidClaimNumber("KP-000001"));
        assertFalse(ValidationUtils.isValidClaimNumber(""));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_MatchesAgPattern() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-104"));    // too short
        assertFalse(ValidationUtils.isValidAgentCode("AG-10420"));  // too long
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
    public void validatePassword_WhenBlank_ReturnsSingleRequiredError() {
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
        // all-lowercase, long enough, no uppercase and no digit
        List<String> errors = ValidationUtils.validatePassword("abcdefgh");
        assertTrue(errors.stream().anyMatch(e -> e.contains("uppercase")));
        assertTrue(errors.stream().anyMatch(e -> e.contains("digit")));
        assertFalse(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_EffectiveBeforeExpiration_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2023, 1, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_EffectiveNotBeforeExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2023, 1, 1)));
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1)));
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
    }

    // --------------------------------------------------------
    // isPositiveAmount / isNonNegativeAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_OnlyTrueForGreaterThanZero() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1")));
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    @Test
    public void isNonNegativeAmount_TrueForZeroAndPositive() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("5")));
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-0.01")));
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // truncate
    // --------------------------------------------------------

    @Test
    public void truncate_ShortenerBehaviour() {
        assertNull(ValidationUtils.truncate(null, 5));
        assertEquals("abc", ValidationUtils.truncate("abc", 5));
        assertEquals("abcde", ValidationUtils.truncate("abcdefgh", 5));
    }
}
