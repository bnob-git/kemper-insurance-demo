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
    }

    @Test
    public void isValidEmail_WithSubdomain_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@mail.example.com"));
    }

    @Test
    public void isValidEmail_WithPlusSign_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user+tag@example.com"));
    }

    @Test
    public void isValidEmail_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Test
    public void isValidEmail_WithBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    @Test
    public void isValidEmail_WithoutAtSign_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("userexample.com"));
    }

    @Test
    public void isValidEmail_WithoutDomain_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("user@"));
    }

    @Test
    public void isValidEmail_WithLeadingTrailingSpaces_TrimsAndValidates() {
        assertTrue(ValidationUtils.isValidEmail("  user@example.com  "));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-123456"));
    }

    @Test
    public void isValidPolicyNumber_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
    }

    @Test
    public void isValidPolicyNumber_WithBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
    }

    @Test
    public void isValidPolicyNumber_WithWrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("XX-123456"));
    }

    @Test
    public void isValidPolicyNumber_WithTooFewDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));
    }

    @Test
    public void isValidPolicyNumber_WithTooManyDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567"));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-123456"));
    }

    @Test
    public void isValidClaimNumber_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber(null));
    }

    @Test
    public void isValidClaimNumber_WithWrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("KP-123456"));
    }

    @Test
    public void isValidClaimNumber_WithTooFewDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-12345"));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_WithValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1234"));
    }

    @Test
    public void isValidAgentCode_WithNull_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
    }

    @Test
    public void isValidAgentCode_WithWrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("XX-1234"));
    }

    @Test
    public void isValidAgentCode_WithTooFewDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-123"));
    }

    @Test
    public void isValidAgentCode_WithTooManyDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-12345"));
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
        List<String> errors = ValidationUtils.validatePassword("Ab1");

        assertTrue(errors.stream().anyMatch(e -> e.contains("at least")));
    }

    @Test
    public void validatePassword_NoUppercase_ReturnsUppercaseError() {
        List<String> errors = ValidationUtils.validatePassword("lowercase1");

        assertTrue(errors.stream().anyMatch(e -> e.contains("uppercase")));
    }

    @Test
    public void validatePassword_NoLowercase_ReturnsLowercaseError() {
        List<String> errors = ValidationUtils.validatePassword("UPPERCASE1");

        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    public void validatePassword_NoDigit_ReturnsDigitError() {
        List<String> errors = ValidationUtils.validatePassword("NoDigitsHere");

        assertTrue(errors.stream().anyMatch(e -> e.contains("digit")));
    }

    @Test
    public void validatePassword_MultipleErrors_ReturnsAll() {
        List<String> errors = ValidationUtils.validatePassword("ab");

        assertTrue(errors.size() >= 2); // too short + missing uppercase + missing digit
    }

    // --------------------------------------------------------
    // isValidDateRange
    // --------------------------------------------------------

    @Test
    public void isValidDateRange_EffectiveBeforeExpiration_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1),
            LocalDate.of(2024, 12, 31)));
    }

    @Test
    public void isValidDateRange_SameDate_ReturnsFalse() {
        LocalDate date = LocalDate.of(2024, 6, 15);

        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_EffectiveAfterExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 12, 31),
            LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_NullEffective_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
    }

    @Test
    public void isValidDateRange_NullExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
    }

    // --------------------------------------------------------
    // isPositiveAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_WithPositive_ReturnsTrue() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("100.00")));
    }

    @Test
    public void isPositiveAmount_WithZero_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
    }

    @Test
    public void isPositiveAmount_WithNegative_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-1.00")));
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
    public void truncate_WithinLimit_ReturnsOriginal() {
        assertEquals("hello", ValidationUtils.truncate("hello", 10));
    }

    @Test
    public void truncate_ExceedsLimit_ReturnsTruncated() {
        assertEquals("hel", ValidationUtils.truncate("hello", 3));
    }

    @Test
    public void truncate_ExactlyAtLimit_ReturnsOriginal() {
        assertEquals("hello", ValidationUtils.truncate("hello", 5));
    }

    @Test
    public void truncate_WithNull_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 10));
    }
}
