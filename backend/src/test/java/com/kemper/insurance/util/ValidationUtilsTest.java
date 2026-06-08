package com.kemper.insurance.util;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.*;

public class ValidationUtilsTest {

    // --------------------------------------------------------
    // isValidEmail
    // --------------------------------------------------------

    @Test
    public void isValidEmail_ValidEmail_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
    }

    @Test
    public void isValidEmail_ValidEmailWithPlus_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user+tag@example.com"));
    }

    @Test
    public void isValidEmail_ValidEmailWithDots_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("first.last@sub.domain.com"));
    }

    @Test
    public void isValidEmail_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Test
    public void isValidEmail_Empty_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(""));
    }

    @Test
    public void isValidEmail_Blank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("   "));
    }

    @Test
    public void isValidEmail_NoAtSign_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("userexample.com"));
    }

    @Test
    public void isValidEmail_NoTLD_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("user@example"));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
    }

    @Test
    public void isValidPolicyNumber_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
    }

    @Test
    public void isValidPolicyNumber_Empty_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
    }

    @Test
    public void isValidPolicyNumber_WrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("CL-000001"));
    }

    @Test
    public void isValidPolicyNumber_TooFewDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-001"));
    }

    @Test
    public void isValidPolicyNumber_TooManyDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-0000001"));
    }

    // --------------------------------------------------------
    // isValidClaimNumber
    // --------------------------------------------------------

    @Test
    public void isValidClaimNumber_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidClaimNumber("CL-000001"));
    }

    @Test
    public void isValidClaimNumber_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber(null));
    }

    @Test
    public void isValidClaimNumber_WrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("KP-000001"));
    }

    @Test
    public void isValidClaimNumber_TooFewDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-001"));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
    }

    @Test
    public void isValidAgentCode_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
    }

    @Test
    public void isValidAgentCode_WrongPrefix_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("KP-1042"));
    }

    @Test
    public void isValidAgentCode_TooFewDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-10"));
    }

    @Test
    public void isValidAgentCode_TooManyDigits_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-10425"));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_StrongPassword_ReturnsEmptyList() {
        List<String> errors = ValidationUtils.validatePassword("StrongPass1");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_Null_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_Blank_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("   ");
        assertEquals(1, errors.size());
        assertEquals("Password is required", errors.get(0));
    }

    @Test
    public void validatePassword_TooShort_ReturnsError() {
        List<String> errors = ValidationUtils.validatePassword("Abc1");
        assertTrue(errors.stream().anyMatch(e -> e.contains("at least")));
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

    @Test
    public void validatePassword_MultipleViolations_ReturnsMultipleErrors() {
        List<String> errors = ValidationUtils.validatePassword("short");
        assertTrue(errors.size() >= 2);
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
    public void isValidDateRange_SameDate_ReturnsFalse() {
        LocalDate date = LocalDate.of(2023, 6, 15);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_EffectiveAfterExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2023, 1, 1)));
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
        assertFalse(ValidationUtils.isPositiveAmount(new BigDecimal("-10.00")));
    }

    @Test
    public void isPositiveAmount_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isPositiveAmount(null));
    }

    // --------------------------------------------------------
    // isNonNegativeAmount
    // --------------------------------------------------------

    @Test
    public void isNonNegativeAmount_PositiveValue_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("100.00")));
    }

    @Test
    public void isNonNegativeAmount_Zero_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
    }

    @Test
    public void isNonNegativeAmount_Negative_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-1.00")));
    }

    @Test
    public void isNonNegativeAmount_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // truncate
    // --------------------------------------------------------

    @Test
    public void truncate_ShortString_ReturnsAsIs() {
        assertEquals("hello", ValidationUtils.truncate("hello", 10));
    }

    @Test
    public void truncate_ExactLength_ReturnsAsIs() {
        assertEquals("hello", ValidationUtils.truncate("hello", 5));
    }

    @Test
    public void truncate_LongString_TruncatesToMaxLength() {
        assertEquals("hel", ValidationUtils.truncate("hello", 3));
    }

    @Test
    public void truncate_Null_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 10));
    }
}
