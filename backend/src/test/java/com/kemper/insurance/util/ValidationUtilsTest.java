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
    public void isValidEmail_ValidEmails_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
        assertTrue(ValidationUtils.isValidEmail("first.last@company.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("user+tag@test.com"));
    }

    @Test
    public void isValidEmail_InvalidEmails_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
        assertFalse(ValidationUtils.isValidEmail("notanemail"));
        assertFalse(ValidationUtils.isValidEmail("@nolocal.com"));
        assertFalse(ValidationUtils.isValidEmail("user@"));
    }

    // --------------------------------------------------------
    // isValidPolicyNumber
    // --------------------------------------------------------

    @Test
    public void isValidPolicyNumber_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-000001"));
        assertTrue(ValidationUtils.isValidPolicyNumber("KP-999999"));
    }

    @Test
    public void isValidPolicyNumber_InvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidPolicyNumber(null));
        assertFalse(ValidationUtils.isValidPolicyNumber(""));
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-12345"));  // too few digits
        assertFalse(ValidationUtils.isValidPolicyNumber("KP-1234567")); // too many digits
        assertFalse(ValidationUtils.isValidPolicyNumber("XX-000001")); // wrong prefix
        assertFalse(ValidationUtils.isValidPolicyNumber("000001"));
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
        assertFalse(ValidationUtils.isValidClaimNumber(null));
        assertFalse(ValidationUtils.isValidClaimNumber(""));
        assertFalse(ValidationUtils.isValidClaimNumber("CL-12345"));
        assertFalse(ValidationUtils.isValidClaimNumber("XX-000001"));
    }

    // --------------------------------------------------------
    // isValidAgentCode
    // --------------------------------------------------------

    @Test
    public void isValidAgentCode_ValidFormat_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidAgentCode("AG-0001"));
        assertTrue(ValidationUtils.isValidAgentCode("AG-9999"));
    }

    @Test
    public void isValidAgentCode_InvalidFormat_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidAgentCode(null));
        assertFalse(ValidationUtils.isValidAgentCode(""));
        assertFalse(ValidationUtils.isValidAgentCode("AG-001"));   // too few digits
        assertFalse(ValidationUtils.isValidAgentCode("AG-00001")); // too many digits
        assertFalse(ValidationUtils.isValidAgentCode("XX-0001"));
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
    public void validatePassword_Null_ReturnsRequired() {
        List<String> errors = ValidationUtils.validatePassword(null);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("required"));
    }

    @Test
    public void validatePassword_Empty_ReturnsRequired() {
        List<String> errors = ValidationUtils.validatePassword("");
        assertEquals(1, errors.size());
    }

    @Test
    public void validatePassword_TooShort_ReturnsLengthError() {
        List<String> errors = ValidationUtils.validatePassword("Aa1");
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
    public void isValidDateRange_ValidRange_ReturnsTrue() {
        assertTrue(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)));
    }

    @Test
    public void isValidDateRange_SameDates_ReturnsFalse() {
        LocalDate date = LocalDate.of(2024, 6, 15);
        assertFalse(ValidationUtils.isValidDateRange(date, date));
    }

    @Test
    public void isValidDateRange_ReversedDates_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(
            LocalDate.of(2024, 12, 31), LocalDate.of(2024, 1, 1)));
    }

    @Test
    public void isValidDateRange_NullEffective_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(null, LocalDate.of(2024, 12, 31)));
    }

    @Test
    public void isValidDateRange_NullExpiration_ReturnsFalse() {
        assertFalse(ValidationUtils.isValidDateRange(LocalDate.of(2024, 1, 1), null));
    }

    // --------------------------------------------------------
    // isPositiveAmount
    // --------------------------------------------------------

    @Test
    public void isPositiveAmount_Positive_ReturnsTrue() {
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
    public void isNonNegativeAmount_Positive_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(new BigDecimal("100.50")));
    }

    @Test
    public void isNonNegativeAmount_Zero_ReturnsTrue() {
        assertTrue(ValidationUtils.isNonNegativeAmount(BigDecimal.ZERO));
    }

    @Test
    public void isNonNegativeAmount_Negative_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(new BigDecimal("-10.00")));
    }

    @Test
    public void isNonNegativeAmount_Null_ReturnsFalse() {
        assertFalse(ValidationUtils.isNonNegativeAmount(null));
    }

    // --------------------------------------------------------
    // truncate
    // --------------------------------------------------------

    @Test
    public void truncate_ShortString_ReturnsOriginal() {
        assertEquals("hello", ValidationUtils.truncate("hello", 10));
    }

    @Test
    public void truncate_LongString_ReturnsTruncated() {
        assertEquals("hel", ValidationUtils.truncate("hello world", 3));
    }

    @Test
    public void truncate_ExactLength_ReturnsOriginal() {
        assertEquals("hello", ValidationUtils.truncate("hello", 5));
    }

    @Test
    public void truncate_Null_ReturnsNull() {
        assertNull(ValidationUtils.truncate(null, 10));
    }
}
