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
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_WithStandardAddress_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("j.martinez@kemper.com"));
    }

    @Test
    public void isValidEmail_WithPlusAndDashes_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("first-last+tag@sub.example-domain.co.uk"));
    }

    @Test
    public void isValidEmail_WithSurroundingWhitespace_TrimsBeforeMatching() {
        assertTrue(ValidationUtils.isValidEmail("  agent@kemper.com  "));
    }

    @Test
    public void isValidEmail_WithoutAtSign_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("agent.kemper.com"));
    }

    @Test
    public void isValidEmail_WithoutTld_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("agent@kemper"));
    }

    @Test
    public void isValidEmail_WithSingleCharTld_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("agent@kemper.c"));
    }

    @Test
    public void isValidEmail_WithNullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
    }

    @Test
    public void isValidPolicyNumber_WithWrongDigitCount_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-00001"));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-0000001"));
    }

    @Test
    public void isValidPolicyNumber_WithWrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("CL-000001"));
    }

    @Test
    public void isValidPolicyNumber_WithNullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-123456"));
    }

    @Test
    public void isValidClaimNumber_WithNonNumericSuffix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-12345A"));
    }

    @Test
    public void isValidClaimNumber_WithNullOrBlank_ReturnsFalse() {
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
    public void isValidAgentCode_WithWrongDigitCount_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-104"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-10425"));
    }

    @Test
    public void isValidAgentCode_WithNullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
        assertFalse(ValidationUtils.isValidAgentCode(""));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_WithCompliantPassword_ReturnsNoErrors() {
        assertTrue(ValidationUtils.validatePassword("Str0ngPass").isEmpty());
    }

    @Test
    public void validatePassword_WithBlank_ReturnsRequiredErrorOnly() {
        List<String> errors = ValidationUtils.validatePassword("  ");
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_WithNull_ReturnsRequiredErrorOnly() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_TooShort_ReturnsLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Ab1cdef");
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("at least " + Constants.MIN_PASSWORD_LENGTH));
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
        assertEquals(3, errors.size()); // length, uppercase, digit
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_EffectiveBeforeExpiration_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)));
    }

    @Test
    public void isValidDateRange_SameDay_ReturnsFalse() {
        LocalDate date = LocalDate.of(2024, 1, 1);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_EffectiveAfterExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1)));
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
    public void isPositiveAmount_WithPositive_ReturnsTrue() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
    }

    @Test
    public void isPositiveAmount_WithZeroOrNegative_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1.00")));
    }

    @Test
    public void isPositiveAmount_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    @Test
    public void isNonNegativeAmount_WithZero_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
    }

    @Test
    public void isNonNegativeAmount_WithNegative_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-0.01")));
    }

    @Test
    public void isNonNegativeAmount_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // truncate
    // --------------------------------------------------------

    @Test
    public void truncate_WhenLongerThanMax_CutsToMaxLength() {
        assertEquals("Kemp", ValidationUtils.truncate("Kemper", 4));
    }

    @Test
    public void truncate_WhenShorterThanMax_ReturnsOriginal() {
        assertEquals("Kemper", ValidationUtils.truncate("Kemper", 20));
    }

    @Test
    public void truncate_WhenExactlyMax_ReturnsOriginal() {
        assertEquals("Kemper", ValidationUtils.truncate("Kemper", 6));
    }

    @Test
    public void truncate_WithNull_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 5));
    }
}
