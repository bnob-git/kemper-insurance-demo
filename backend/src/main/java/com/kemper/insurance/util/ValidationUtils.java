package com.kemper.insurance.util;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Manual validation utilities used in service layer.
 *
 * LEGACY: Hand-rolled validation utilities called directly in service methods.
 * This is in ADDITION to JSR-303 bean validation (@Valid annotations on DTOs).
 * In practice, older codebases often have both — leading to duplicated validation logic.
 *
 * Migration: Consolidate to Bean Validation (jakarta.validation in Spring Boot 3.x)
 * and use @Valid on controller @RequestBody parameters. Move complex business rules
 * to dedicated domain service validation with clear exception messages.
 */
public final class ValidationUtils {

    // LEGACY: Regex patterns as static fields
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");

    private static final Pattern POLICY_NUMBER_PATTERN =
        Pattern.compile("^KP-\\d{6}$");

    private static final Pattern CLAIM_NUMBER_PATTERN =
        Pattern.compile("^CL-\\d{6}$");

    private static final Pattern AGENT_CODE_PATTERN =
        Pattern.compile("^AG-\\d{4}$");

    private ValidationUtils() {}

    /**
     * Validate an email address format.
     */
    public static boolean isValidEmail(String email) {
        if (StringUtils.isBlank(email)) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate a policy number format (KP-XXXXXX).
     */
    public static boolean isValidPolicyNumber(String policyNumber) {
        if (StringUtils.isBlank(policyNumber)) return false;
        return POLICY_NUMBER_PATTERN.matcher(policyNumber.trim()).matches();
    }

    /**
     * Validate a claim number format (CL-XXXXXX).
     */
    public static boolean isValidClaimNumber(String claimNumber) {
        if (StringUtils.isBlank(claimNumber)) return false;
        return CLAIM_NUMBER_PATTERN.matcher(claimNumber.trim()).matches();
    }

    /**
     * Validate an agent code format (AG-XXXX).
     */
    public static boolean isValidAgentCode(String agentCode) {
        if (StringUtils.isBlank(agentCode)) return false;
        return AGENT_CODE_PATTERN.matcher(agentCode.trim()).matches();
    }

    /**
     * Validate that a password meets minimum requirements.
     *
     * LEGACY: Validation rules duplicated here and in UserDTO @Size constraint.
     * Migration: Centralise in a PasswordPolicy component with @ConfigurationProperties.
     */
    public static List<String> validatePassword(String password) {
        List<String> errors = new ArrayList<>();
        if (StringUtils.isBlank(password)) {
            errors.add("Password is required");
            return errors;
        }
        if (password.length() < Constants.MIN_PASSWORD_LENGTH) {
            errors.add("Password must be at least " + Constants.MIN_PASSWORD_LENGTH + " characters");
        }
        if (!password.matches(".*[A-Z].*")) {
            errors.add("Password must contain at least one uppercase letter");
        }
        if (!password.matches(".*[a-z].*")) {
            errors.add("Password must contain at least one lowercase letter");
        }
        if (!password.matches(".*\\d.*")) {
            errors.add("Password must contain at least one digit");
        }
        return errors;
    }

    /**
     * Validate that effective date is before expiration date.
     */
    public static boolean isValidDateRange(LocalDate effectiveDate, LocalDate expirationDate) {
        if (effectiveDate == null || expirationDate == null) return false;
        return effectiveDate.isBefore(expirationDate);
    }

    /**
     * Validate that a monetary amount is positive.
     */
    public static boolean isPositiveAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Validate that a monetary amount is non-negative.
     */
    public static boolean isNonNegativeAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) >= 0;
    }

    /**
     * LEGACY: Utility to truncate strings that might exceed database column lengths.
     * This is a sign of weak validation at the API boundary — the database should
     * never need this guard. Migration: enforce max-length via @Size on DTOs + @Valid.
     */
    public static String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
