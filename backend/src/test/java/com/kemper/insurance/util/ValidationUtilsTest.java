package com.kemper.insurance.util;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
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
 * LEGACY: JUnit 4 patterns.
 */
public class ValidationUtilsTest {

    // --------------------------------------------------------
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_WithStandardEmail_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("john.doe@kemper.com"));
    }

    @Test
    public void isValidEmail_WithSubdomain_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@sub.example.co.uk"));
    }

    @Test
    public void isValidEmail_AllowsPlusAndDashAndUnderscore() {
        assertTrue(ValidationUtils.isValidEmail("a.b+tag-1_x@example.com"));
    }

    @Test
    public void isValidEmail_TrimsBeforeMatching() {
        assertTrue(ValidationUtils.isValidEmail("  john@kemper.com  "));
    }

    @Test
    public void isValidEmail_WithoutAtSign_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("notanemail"));
    }

    @Test
    public void isValidEmail_WithoutTopLevelDomain_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("user@example"));
    }

    @Test
    public void isValidEmail_WithSingleCharTld_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("user@example.c"));
    }

    @Test
    public void isValidEmail_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Test
    public void isValidEmail_WithEmptyOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-999999"));
    }

    @Test
    public void isValidPolicyNumber_TrimsBeforeMatching() {
        assertTrue(ValidationUtils.isValidPolicyNumber(" KP-000001 "));
    }

    @Test
    public void isValidPolicyNumber_WithWrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("CL-000001"));
    }

    @Test
    public void isValidPolicyNumber_WithWrongDigitCount_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567"));
    }

    @Test
    public void isValidPolicyNumber_WithNullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
        assertFalse(ValidationUtils.isValidPolicyNumber("   "));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
        assertTrue(ValidationUtils.isValidClaimNumber("CL-123456"));
    }

    @Test
    public void isValidClaimNumber_WithWrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("KP-000001"));
    }

    @Test
    public void isValidClaimNumber_WithWrongDigitCount_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-12345"));
    }

    @Test
    public void isValidClaimNumber_WithNullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber(null));
        assertFalse(ValidationUtils.isValidClaimNumber(""));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_WithCorrectFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
        assertTrue(ValidationUtils.isValidAgentCode("AG-0001"));
    }

    @Test
    public void isValidAgentCode_WithWrongFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AGENT-1042"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-12345"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-12"));
    }

    @Test
    public void isValidAgentCode_WithNullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
        assertFalse(ValidationUtils.isValidAgentCode(""));
        assertFalse(ValidationUtils.isValidAgentCode("   "));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_WithValidPassword_ReturnsEmptyList() {
        List<String> errors = ValidationUtils.validatePassword("Password1");
        assertTrue("Expected no errors, got: " + errors, errors.isEmpty());
    }

    @Test
    public void validatePassword_WithNull_ReturnsRequiredError() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_WithBlank_ReturnsRequiredError() {
        List<String> errors = ValidationUtils.validatePassword("   ");
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_WhenTooShort_IncludesLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Pw1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least")));
    }

    @Test
    public void validatePassword_WhenMissingUppercase_IncludesUppercaseError() {
        List<String> errors = ValidationUtils.validatePassword("password1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("uppercase")));
    }

    @Test
    public void validatePassword_WhenMissingLowercase_IncludesLowercaseError() {
        List<String> errors = ValidationUtils.validatePassword("PASSWORD1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    public void validatePassword_WhenMissingDigit_IncludesDigitError() {
        List<String> errors = ValidationUtils.validatePassword("Password");
        assertTrue(errors.stream().anyMatch(e -> e.contains("digit")));
    }

    @Test
    public void validatePassword_WithMultipleViolations_ReturnsAllErrors() {
        // Too short, no uppercase, no digit
        List<String> errors = ValidationUtils.validatePassword("abc");
        assertTrue(errors.size() >= 3);
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_EffectiveBeforeExpiration_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1),
            LocalDate.of(2025, 1, 1)));
    }

    @Test
    public void isValidDateRange_EffectiveEqualsExpiration_ReturnsFalse() {
        LocalDate same = LocalDate.of(2024, 1, 1);
        assertFalse(ValidationUtils.isValidDateRange(same, same));
    }

    @Test
    public void isValidDateRange_EffectiveAfterExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2025, 1, 1),
            LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_WithNullDates_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
        assertFalse(ValidationUtils.isValidDateRange(null, null));
    }

    // --------------------------------------------------------
    // isPositiveAmount / isNonNegativeAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_WithPositive_ReturnsTrue() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("123.45")));
    }

    @Test
    public void isPositiveAmount_WithZero_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
    }

    @Test
    public void isPositiveAmount_WithNegative_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1")));
    }

    @Test
    public void isPositiveAmount_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    @Test
    public void isNonNegativeAmount_WithPositive_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("123.45")));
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
    public void truncate_ShorterThanMax_ReturnsOriginal() {
        assertEquals("abc", ValidationUtils.truncate("abc", 5));
    }

    @Test
    public void truncate_EqualToMax_ReturnsOriginal() {
        assertEquals("abcde", ValidationUtils.truncate("abcde", 5));
    }

    @Test
    public void truncate_LongerThanMax_ReturnsTruncated() {
        assertEquals("abcde", ValidationUtils.truncate("abcdefghij", 5));
    }

    @Test
    public void truncate_WithNull_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 5));
    }

    // --------------------------------------------------------
    // Utility class invariants
    // --------------------------------------------------------

    @Test
    public void constructor_IsPrivate() throws NoSuchMethodException {
        Constructor<ValidationUtils> ctor = ValidationUtils.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(ctor.getModifiers()));
    }
}
