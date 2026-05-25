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
    public void isValidEmail_ValidEmail_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
    }

    @Test
    public void isValidEmail_ValidEmailWithSubdomain_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@sub.example.com"));
    }

    @Test
    public void isValidEmail_NullEmail_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Test
    public void isValidEmail_BlankEmail_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    @Test
    public void isValidEmail_MissingAt_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("userexample.com"));
    }

    @Test
    public void isValidEmail_MissingDomain_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("user@"));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-123456"));
    }

    @Test
    public void isValidPolicyNumber_WrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("XX-000001"));
    }

    @Test
    public void isValidPolicyNumber_TooFewDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));
    }

    @Test
    public void isValidPolicyNumber_TooManyDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567"));
    }

    @Test
    public void isValidPolicyNumber_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
    }

    @Test
    public void isValidPolicyNumber_Blank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
        assertTrue(ValidationUtils.isValidClaimNumber("CL-999999"));
    }

    @Test
    public void isValidClaimNumber_WrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("XX-000001"));
    }

    @Test
    public void isValidClaimNumber_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber(null));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
    }

    @Test
    public void isValidAgentCode_WrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("XX-1042"));
    }

    @Test
    public void isValidAgentCode_TooManyDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-10425"));
    }

    @Test
    public void isValidAgentCode_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_ValidPassword_ReturnsEmptyList() {
        List<String> errors = ValidationUtils.validatePassword("StrongPass1");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_Null_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("required"));
    }

    @Test
    public void validatePassword_Blank_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("   ");
        assertEquals(1, errors.size());
    }

    @Test
    public void validatePassword_TooShort_ReturnsLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Ab1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least")));
    }

    @Test
    public void validatePassword_NoUppercase_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("nouppercase1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("uppercase")));
    }

    @Test
    public void validatePassword_NoLowercase_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("NOLOWERCASE1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("lowercase")));
    }

    @Test
    public void validatePassword_NoDigit_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("NoDigitHere");
        assertTrue(errors.stream().anyMatch(e -> e.contains("digit")));
    }

    @Test
    public void validatePassword_MultipleViolations_ReturnsMultipleErrors() {
        List<String> errors = ValidationUtils.validatePassword("ab");
        assertTrue(errors.size() >= 2);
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
    public void isValidDateRange_SameDate_ReturnsFalse() {
        LocalDate date = LocalDate.of(2024, 6, 15);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_ExpirationBeforeEffective_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 12, 31), LocalDate.of(2024, 1, 1)));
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
    public void isPositiveAmount_PositiveValue_ReturnsTrue() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("100.50")));
    }

    @Test
    public void isPositiveAmount_Zero_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(BigDecimal.ZERO));
    }

    @Test
    public void isPositiveAmount_Negative_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-10")));
    }

    @Test
    public void isPositiveAmount_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    // --------------------------------------------------------
    // isNonNegativeAmount
    // --------------------------------------------------------

    @Test
    public void isNonNegativeAmount_Positive_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("50.00")));
    }

    @Test
    public void isNonNegativeAmount_Zero_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
    }

    @Test
    public void isNonNegativeAmount_Negative_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-1")));
    }

    @Test
    public void isNonNegativeAmount_Null_ReturnsFalse() {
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
    public void truncate_ExactLength_ReturnsUnchanged() {
        assertEquals("hello", ValidationUtils.truncate("hello", 5));
    }

    @Test
    public void truncate_LongString_Truncates() {
        assertEquals("hel", ValidationUtils.truncate("hello", 3));
    }

    @Test
    public void truncate_Null_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 10));
    }
}
