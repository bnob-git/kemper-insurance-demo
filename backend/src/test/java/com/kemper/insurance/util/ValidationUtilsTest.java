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
        assertTrue(ValidationUtils.isValidEmail("first.last+tag@domain.co.uk"));
    }

    @Test
    public void isValidEmail_InvalidEmail_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("not-an-email"));
        assertFalse(ValidationUtils.isValidEmail("@domain.com"));
        assertFalse(ValidationUtils.isValidEmail("user@"));
    }

    @Test
    public void isValidEmail_NullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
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
    public void isValidPolicyNumber_InvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567"));
        assertFalse(ValidationUtils.isValidPolicyNumber("XX-000001"));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP000001"));
    }

    @Test
    public void isValidPolicyNumber_NullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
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
    public void isValidClaimNumber_InvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber("CL-12345"));
        assertFalse(ValidationUtils.isValidClaimNumber("XX-000001"));
        assertFalse(ValidationUtils.isValidClaimNumber("CL000001"));
    }

    @Test
    public void isValidClaimNumber_NullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidClaimNumber(null));
        assertFalse(ValidationUtils.isValidClaimNumber(""));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-1042"));
        assertTrue(ValidationUtils.isValidAgentCode("AG-0001"));
    }

    @Test
    public void isValidAgentCode_InvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode("AG-12345"));
        assertFalse(ValidationUtils.isValidAgentCode("AG-123"));
        assertFalse(ValidationUtils.isValidAgentCode("XX-1042"));
    }

    @Test
    public void isValidAgentCode_NullOrBlank_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
        assertFalse(ValidationUtils.isValidAgentCode(""));
    }

    // --------------------------------------------------------
    // validatePassword
    // --------------------------------------------------------

    @Test
    public void validatePassword_StrongPassword_ReturnsNoErrors() {
        List<String> errors = ValidationUtils.validatePassword("StrongPass1");
        assertTrue(errors.isEmpty());
    }

    @Test
    public void validatePassword_NullPassword_ReturnsRequired() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("required"));
    }

    @Test
    public void validatePassword_BlankPassword_ReturnsRequired() {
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
    public void validatePassword_MultipleFailures_ReturnsAllErrors() {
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
        LocalDate date = LocalDate.of(2024, 6, 1);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_ExpirationBeforeEffective_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 12, 31), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_NullDates_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.now()));
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.now(), null));
        assertFalse(ValidationUtils.isValidDateRange(null, null));
    }

    // --------------------------------------------------------
    // isPositiveAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_PositiveValue_ReturnsTrue() {
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("100.00")));
        assertTrue(ValidationUtils.isPositiveAmount(new BigDecimal("0.01")));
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
    public void isNonNegativeAmount_Positive_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("50.00")));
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
    public void truncate_ShortString_ReturnsUnchanged() {
        assertEquals("hello", ValidationUtils.truncate("hello", 10));
    }

    @Test
    public void truncate_ExactLength_ReturnsUnchanged() {
        assertEquals("hello", ValidationUtils.truncate("hello", 5));
    }

    @Test
    public void truncate_LongString_ReturnsTruncated() {
        assertEquals("hel", ValidationUtils.truncate("hello world", 3));
    }

    @Test
    public void truncate_NullString_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 10));
    }
}
