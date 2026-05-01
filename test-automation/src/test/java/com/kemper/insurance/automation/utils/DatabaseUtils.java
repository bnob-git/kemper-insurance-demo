package com.kemper.insurance.automation.utils;

import com.kemper.insurance.automation.config.ConfigManager;
import org.apache.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DatabaseUtils - JDBC utility class for direct database validation in the
 * Kemper Insurance test automation framework.
 *
 * <p>Connects to PostgreSQL for integration-level assertions such as:
 * <ul>
 *   <li>Verifying a policy was persisted with correct data after UI creation</li>
 *   <li>Asserting claim status changes are reflected in the database</li>
 *   <li>Test data setup and teardown (seeding/cleaning test records)</li>
 * </ul>
 *
 * <p>Falls back to H2 in-memory database when running in local/CI mode
 * (detected via the 'env' system property).
 */
public class DatabaseUtils {

    private static final Logger logger = Logger.getLogger(DatabaseUtils.class);
    private final ConfigManager config;
    private Connection connection;

    // ---------------------------------------------------------------
    // Standard query constants for Kemper Insurance DB schema
    // ---------------------------------------------------------------
    private static final String GET_POLICY_BY_NUMBER =
        "SELECT * FROM policies WHERE policy_number = ?";

    private static final String GET_CLAIM_BY_NUMBER =
        "SELECT * FROM claims WHERE claim_number = ?";

    private static final String GET_USER_BY_EMAIL =
        "SELECT * FROM users WHERE email = ?";

    private static final String GET_CLAIMS_FOR_POLICY =
        "SELECT * FROM claims WHERE policy_id = (SELECT id FROM policies WHERE policy_number = ?)";

    private static final String COUNT_ACTIVE_POLICIES =
        "SELECT COUNT(*) FROM policies WHERE status = 'ACTIVE' AND customer_id = ?";

    private static final String GET_CLAIM_STATUS =
        "SELECT status FROM claims WHERE claim_number = ?";

    private static final String UPDATE_CLAIM_STATUS =
        "UPDATE claims SET status = ?, updated_at = NOW() WHERE claim_number = ?";

    private static final String DELETE_TEST_POLICY =
        "DELETE FROM policies WHERE policy_number LIKE 'TEST-%'";

    private static final String DELETE_TEST_CLAIMS =
        "DELETE FROM claims WHERE claim_number LIKE 'CLM-TEST-%'";

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public DatabaseUtils() {
        this.config = ConfigManager.getInstance();
    }

    // ---------------------------------------------------------------
    // Connection management
    // ---------------------------------------------------------------

    /**
     * Opens a JDBC connection to the configured database.
     * Uses H2 in local/test environments, PostgreSQL in staging/prod.
     */
    public void connect() throws SQLException {
        String env = config.getEnv();
        String dbUrl;
        String dbUser;
        String dbPassword;

        if ("local".equals(env) || "test".equals(env)) {
            // Use H2 in-memory for local test runs (no real DB needed)
            dbUrl      = "jdbc:h2:mem:kemper_insurance;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
            dbUser     = "sa";
            dbPassword = "";
            logger.info("Connecting to H2 in-memory database (local/test mode)");
        } else {
            dbUrl      = config.getDbUrl();
            dbUser     = config.getDbUsername();
            dbPassword = config.getDbPassword();
            logger.info("Connecting to PostgreSQL database: " + dbUrl);
        }

        try {
            connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            connection.setAutoCommit(false); // Use explicit transactions
            logger.info("Database connection established successfully");
        } catch (SQLException e) {
            logger.error("Failed to connect to database: " + dbUrl, e);
            throw e;
        }
    }

    /**
     * Closes the JDBC connection, rolling back any uncommitted transactions.
     */
    public void disconnect() {
        if (connection != null) {
            try {
                connection.rollback(); // Rollback any uncommitted test data changes
                connection.close();
                logger.info("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }

    /**
     * Commits the current transaction.
     */
    public void commit() throws SQLException {
        if (connection != null) {
            connection.commit();
        }
    }

    // ---------------------------------------------------------------
    // Policy queries
    // ---------------------------------------------------------------

    /**
     * Returns a Map of column->value for the policy matching the given policy number.
     * Returns null if not found.
     */
    public Map<String, Object> getPolicyByNumber(String policyNumber) throws SQLException {
        logger.info("DB query: getting policy by number: " + policyNumber);
        return querySingleRow(GET_POLICY_BY_NUMBER, policyNumber);
    }

    /**
     * Returns the status of the policy with the given policy number.
     */
    public String getPolicyStatus(String policyNumber) throws SQLException {
        Map<String, Object> policy = getPolicyByNumber(policyNumber);
        return policy != null ? (String) policy.get("status") : null;
    }

    /**
     * Returns true if the policy exists in the database.
     */
    public boolean policyExists(String policyNumber) throws SQLException {
        return getPolicyByNumber(policyNumber) != null;
    }

    /**
     * Returns the count of active policies for a customer.
     */
    public int getActivePolicyCountForCustomer(String customerId) throws SQLException {
        logger.info("DB query: active policy count for customer: " + customerId);
        return queryCount(COUNT_ACTIVE_POLICIES, customerId);
    }

    // ---------------------------------------------------------------
    // Claim queries
    // ---------------------------------------------------------------

    /**
     * Returns a Map of column->value for the claim matching the given claim number.
     */
    public Map<String, Object> getClaimByNumber(String claimNumber) throws SQLException {
        logger.info("DB query: getting claim by number: " + claimNumber);
        return querySingleRow(GET_CLAIM_BY_NUMBER, claimNumber);
    }

    /**
     * Returns the current status of the claim from the database.
     */
    public String getClaimStatus(String claimNumber) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(GET_CLAIM_STATUS)) {
            stmt.setString(1, claimNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getString("status") : null;
            }
        }
    }

    /**
     * Returns all claims linked to a specific policy number.
     */
    public List<Map<String, Object>> getClaimsForPolicy(String policyNumber) throws SQLException {
        logger.info("DB query: getting all claims for policy: " + policyNumber);
        return queryMultipleRows(GET_CLAIMS_FOR_POLICY, policyNumber);
    }

    /**
     * Returns true if the claim exists in the database.
     */
    public boolean claimExists(String claimNumber) throws SQLException {
        return getClaimByNumber(claimNumber) != null;
    }

    /**
     * Updates the claim status directly (for test data setup, not UI-driven).
     */
    public void updateClaimStatus(String claimNumber, String newStatus) throws SQLException {
        logger.info("DB update: setting claim " + claimNumber + " status to " + newStatus);
        try (PreparedStatement stmt = connection.prepareStatement(UPDATE_CLAIM_STATUS)) {
            stmt.setString(1, newStatus);
            stmt.setString(2, claimNumber);
            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("No claim found with number: " + claimNumber);
            }
            commit();
        }
    }

    // ---------------------------------------------------------------
    // User queries
    // ---------------------------------------------------------------

    /**
     * Returns user record data for the given email address.
     */
    public Map<String, Object> getUserByEmail(String email) throws SQLException {
        logger.info("DB query: getting user by email: " + email);
        return querySingleRow(GET_USER_BY_EMAIL, email);
    }

    /**
     * Returns true if the user account exists.
     */
    public boolean userExists(String email) throws SQLException {
        return getUserByEmail(email) != null;
    }

    // ---------------------------------------------------------------
    // Test data cleanup
    // ---------------------------------------------------------------

    /**
     * Deletes all test policies (policy_number LIKE 'TEST-%').
     * Call in @AfterSuite or @AfterClass to clean up test data.
     */
    public void cleanupTestPolicies() throws SQLException {
        logger.info("DB cleanup: deleting test policies");
        executeUpdate(DELETE_TEST_POLICIES);
        commit();
    }

    /**
     * Deletes all test claims (claim_number LIKE 'CLM-TEST-%').
     */
    public void cleanupTestClaims() throws SQLException {
        logger.info("DB cleanup: deleting test claims");
        executeUpdate(DELETE_TEST_CLAIMS);
        commit();
    }

    // ---------------------------------------------------------------
    // Generic query helpers
    // ---------------------------------------------------------------

    /**
     * Executes a query that returns a single row and maps columns to values.
     */
    private Map<String, Object> querySingleRow(String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = prepareStatement(sql, params);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return resultSetRowToMap(rs);
            }
            return null;
        }
    }

    /**
     * Executes a query that returns multiple rows.
     */
    private List<Map<String, Object>> queryMultipleRows(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        try (PreparedStatement stmt = prepareStatement(sql, params);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(resultSetRowToMap(rs));
            }
        }
        return results;
    }

    /**
     * Executes a COUNT(*) query and returns the integer result.
     */
    private int queryCount(String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = prepareStatement(sql, params);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Executes an INSERT/UPDATE/DELETE statement.
     */
    private int executeUpdate(String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = prepareStatement(sql, params)) {
            return stmt.executeUpdate();
        }
    }

    /**
     * Creates a PreparedStatement with the given parameters bound.
     */
    private PreparedStatement prepareStatement(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        return stmt;
    }

    /**
     * Converts the current ResultSet row into a Map<columnName, value>.
     */
    private Map<String, Object> resultSetRowToMap(ResultSet rs) throws SQLException {
        Map<String, Object> row = new HashMap<>();
        ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            row.put(meta.getColumnName(i).toLowerCase(), rs.getObject(i));
        }
        return row;
    }
}
