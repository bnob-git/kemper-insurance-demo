package com.kemper.insurance.util;

/**
 * Application-wide constants.
 *
 * LEGACY: Hardcoded constants in a utility class.
 * Migration: Move configurable values (timeouts, sizes, etc.) to
 * application.properties and bind via @ConfigurationProperties in Spring Boot 3.x.
 * Keep only truly immutable constants here.
 */
public final class Constants {

    private Constants() {
        // Utility class — prevent instantiation
    }

    // --------------------------------------------------------
    // API
    // --------------------------------------------------------
    public static final String API_BASE_PATH    = "/api";
    public static final String API_AUTH_PATH    = "/api/auth";
    public static final String API_POLICY_PATH  = "/api/policies";
    public static final String API_CLAIM_PATH   = "/api/claims";
    public static final String API_USER_PATH    = "/api/users";
    public static final String API_DASH_PATH    = "/api/dashboard";

    // --------------------------------------------------------
    // JWT
    // --------------------------------------------------------
    public static final String JWT_HEADER        = "Authorization";
    public static final String JWT_BEARER_PREFIX = "Bearer ";
    public static final String JWT_ISSUER        = "kemper-insurance";

    // LEGACY: Hardcoded token expiration.
    // Migration: Externalise to application.properties -> @ConfigurationProperties.
    public static final long DEFAULT_JWT_EXPIRY_MS = 86_400_000L; // 24 hours

    // --------------------------------------------------------
    // Policy
    // --------------------------------------------------------
    public static final String POLICY_NUMBER_PREFIX  = "KP-";
    public static final int    POLICY_NUMBER_PAD_LEN = 6;

    // --------------------------------------------------------
    // Claim
    // --------------------------------------------------------
    public static final String CLAIM_NUMBER_PREFIX  = "CL-";
    public static final int    CLAIM_NUMBER_PAD_LEN = 6;

    // --------------------------------------------------------
    // User / Security
    // --------------------------------------------------------
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_LOGIN_ATTEMPTS  = 5;  // LEGACY: not enforced via account lockout in this version

    // --------------------------------------------------------
    // Roles (mirrors User.Role enum — used in @PreAuthorize expressions)
    // --------------------------------------------------------
    public static final String ROLE_ADMIN    = "ROLE_ADMIN";
    public static final String ROLE_AGENT    = "ROLE_AGENT";
    public static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";

    // --------------------------------------------------------
    // Pagination
    // --------------------------------------------------------
    // LEGACY: Hardcoded defaults — Migration: spring.data.web.pageable.default-page-size
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE     = 100;

    // --------------------------------------------------------
    // Date formats
    // --------------------------------------------------------
    // LEGACY: Multiple date format strings scattered across utility classes.
    // Migration: Use a single Jackson ObjectMapper config with JavaTimeModule.
    public static final String DATE_FORMAT          = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT      = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String DATETIME_FORMAT_FULL = "yyyy-MM-dd'T'HH:mm:ss.SSS";

    // --------------------------------------------------------
    // Audit actions
    // --------------------------------------------------------
    public static final String AUDIT_ACTION_CREATE        = "CREATE";
    public static final String AUDIT_ACTION_UPDATE        = "UPDATE";
    public static final String AUDIT_ACTION_DELETE        = "DELETE";
    public static final String AUDIT_ACTION_STATUS_CHANGE = "STATUS_CHANGE";
    public static final String AUDIT_ACTION_LOGIN         = "LOGIN";
    public static final String AUDIT_ACTION_LOGOUT        = "LOGOUT";

    // --------------------------------------------------------
    // Entity types for audit log
    // --------------------------------------------------------
    public static final String ENTITY_POLICY = "Policy";
    public static final String ENTITY_CLAIM  = "Claim";
    public static final String ENTITY_USER   = "User";
}
