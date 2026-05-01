package com.kemper.insurance.automation.utils;

import com.kemper.insurance.automation.config.ConfigManager;
import org.apache.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * ALMIntegrationUtils - Stub integration for HP ALM (MicroFocus Application Lifecycle
 * Management) used by the Kemper Insurance QA team.
 *
 * <p><strong>NOTE:</strong> This is a stub/simulation of the HP ALM REST client.
 * The actual MicroFocus ALM REST API client JAR is provided as a local dependency
 * (see pom.xml {@code system} scope dependency). This class demonstrates the
 * integration pattern without requiring a live ALM connection during demo runs.
 *
 * <p>Capabilities (stubbed):
 * <ul>
 *   <li>Report test run results back to ALM test lab</li>
 *   <li>Create defects for failed test cases</li>
 *   <li>Update test case execution status</li>
 *   <li>Link automation results to ALM requirements</li>
 * </ul>
 */
public class ALMIntegrationUtils {

    private static final Logger logger = Logger.getLogger(ALMIntegrationUtils.class);

    private final ConfigManager config;
    private boolean connected = false;
    private String sessionCookie;

    private static final String ALM_REST_API_PATH = "/qcbin/rest/domains/{domain}/projects/{project}";
    private static final String ALM_DOMAIN  = "KEMPER_QA";
    private static final String ALM_PROJECT = "InsurancePortal";
    private static final DateTimeFormatter ALM_DATE_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public ALMIntegrationUtils() {
        this.config = ConfigManager.getInstance();
    }

    // ---------------------------------------------------------------
    // Authentication / Connection
    // ---------------------------------------------------------------

    /**
     * Authenticates with the HP ALM server using configured credentials.
     * Sets a session cookie for subsequent API calls.
     *
     * @return true if authentication was successful
     */
    public boolean connect() {
        String almUrl  = config.getAlmUrl();
        String almUser = config.getAlmUsername();
        String almPass = config.getAlmPassword();

        logger.info("Connecting to HP ALM: " + almUrl + " as user: " + almUser);

        // STUB: In production, this would POST to /qcbin/authentication-point/authenticate
        // and store the ALM_USER cookie from the response headers.
        try {
            logger.info("[ALM STUB] POST " + almUrl + "/qcbin/authentication-point/authenticate");
            logger.info("[ALM STUB] Authorization: Basic " + maskPassword(almUser, almPass));

            // Simulate session cookie
            this.sessionCookie = "ALM_USER=stub_session_" + System.currentTimeMillis();
            this.connected = true;

            logger.info("[ALM STUB] Authentication successful. Session established.");
            return true;
        } catch (Exception e) {
            logger.error("Failed to connect to HP ALM: " + e.getMessage(), e);
            this.connected = false;
            return false;
        }
    }

    /**
     * Ends the HP ALM session.
     */
    public void disconnect() {
        if (connected) {
            logger.info("[ALM STUB] POST /qcbin/authentication-point/logout");
            this.sessionCookie = null;
            this.connected = false;
            logger.info("[ALM STUB] ALM session ended.");
        }
    }

    // ---------------------------------------------------------------
    // Test Run Reporting
    // ---------------------------------------------------------------

    /**
     * Reports the result of an automated test run to HP ALM Test Lab.
     *
     * @param testSetId    ALM Test Set ID (e.g., "1042")
     * @param testCaseId   ALM Test Case (instance) ID
     * @param status       "Passed", "Failed", or "Blocked"
     * @param duration     execution duration in seconds
     * @param comments     optional comments or failure details
     * @return ALM Run entity ID if successful, null otherwise
     */
    public String reportTestRunResult(String testSetId, String testCaseId,
                                       String status, long duration, String comments) {
        if (!connected) {
            logger.warn("Not connected to ALM - skipping test run report for: " + testCaseId);
            return null;
        }

        logger.info("[ALM] Reporting test run: TestSet=" + testSetId +
                    ", TestCase=" + testCaseId + ", Status=" + status);

        Map<String, Object> runEntity = new HashMap<>();
        runEntity.put("name", "Auto_Run_" + LocalDateTime.now().format(ALM_DATE_FORMAT));
        runEntity.put("status", status);
        runEntity.put("test-id", testCaseId);
        runEntity.put("testcycl-id", testSetId);
        runEntity.put("duration", duration);
        runEntity.put("comments", comments != null ? comments : "");
        runEntity.put("exec-date", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        runEntity.put("exec-time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        runEntity.put("owner", config.getAlmUsername());
        runEntity.put("subtype-id", "hp.qc.run.MANUAL");

        // STUB: In production, POST to ALM REST API and return new entity ID
        String stubRunId = "RUN-" + System.currentTimeMillis();
        logger.info("[ALM STUB] POST " + buildApiUrl("test-runs") +
                    " -> Created Run ID: " + stubRunId);
        logger.info("[ALM STUB] Run entity: " + runEntity);
        return stubRunId;
    }

    /**
     * Updates the execution status of a test instance in ALM Test Lab.
     *
     * @param testInstanceId ALM test instance ID
     * @param status         "Passed", "Failed", "Not Completed", "Blocked"
     */
    public void updateTestInstanceStatus(String testInstanceId, String status) {
        if (!connected) {
            logger.warn("Not connected to ALM - cannot update test instance: " + testInstanceId);
            return;
        }
        logger.info("[ALM STUB] PUT " + buildApiUrl("test-instances/" + testInstanceId) +
                    " -> status: " + status);
    }

    // ---------------------------------------------------------------
    // Defect Management
    // ---------------------------------------------------------------

    /**
     * Creates a new defect in HP ALM linked to the failed test.
     *
     * @param testName    name of the failed automated test
     * @param summary     short defect summary (maps to ALM 'name' field)
     * @param description full description including steps to reproduce
     * @param severity    defect severity ("1-Low", "2-Medium", "3-High", "4-Critical")
     * @param assignedTo  assignee user name
     * @return ALM Defect ID if created successfully, null otherwise
     */
    public String createDefect(String testName, String summary, String description,
                                String severity, String assignedTo) {
        if (!connected) {
            logger.warn("Not connected to ALM - cannot create defect for: " + testName);
            return null;
        }

        Map<String, Object> defectEntity = new HashMap<>();
        defectEntity.put("name", "[AUTO] " + summary);
        defectEntity.put("description", description);
        defectEntity.put("severity", severity);
        defectEntity.put("status", "New");
        defectEntity.put("detected-by", config.getAlmUsername());
        defectEntity.put("assigned-to", assignedTo);
        defectEntity.put("priority", "2-Medium");
        defectEntity.put("detected-in-release", "2024.Q1");
        defectEntity.put("user-template-03", "Automation");  // Custom field: Source
        defectEntity.put("user-template-04", testName);      // Custom field: Failing Test

        String stubDefectId = "DEF-" + (10000 + (int)(Math.random() * 89999));
        logger.info("[ALM STUB] POST " + buildApiUrl("defects") +
                    " -> Created Defect ID: " + stubDefectId);
        logger.info("[ALM STUB] Defect entity: " + defectEntity);
        return stubDefectId;
    }

    /**
     * Links an existing defect to a test run.
     *
     * @param runId    ALM Run ID (from reportTestRunResult)
     * @param defectId ALM Defect ID (from createDefect)
     */
    public void linkDefectToRun(String runId, String defectId) {
        if (!connected) return;
        logger.info("[ALM STUB] POST " + buildApiUrl("runs/" + runId + "/linked-defects") +
                    " -> Linked defect: " + defectId);
    }

    // ---------------------------------------------------------------
    // Requirements traceability
    // ---------------------------------------------------------------

    /**
     * Retrieves ALM requirement details by requirement ID.
     * Used to verify that automated tests cover documented requirements.
     *
     * @param requirementId ALM Requirement entity ID (e.g., "REQ-101")
     * @return Map of requirement properties or null if not found
     */
    public Map<String, String> getRequirementById(String requirementId) {
        if (!connected) return null;
        logger.info("[ALM STUB] GET " + buildApiUrl("requirements?query={id['" + requirementId + "']}"));

        // Return simulated requirement data
        Map<String, String> requirement = new HashMap<>();
        requirement.put("id", requirementId);
        requirement.put("name", "Requirement " + requirementId);
        requirement.put("status", "Approved");
        requirement.put("type-id", "Functional");
        return requirement;
    }

    // ---------------------------------------------------------------
    // Utility
    // ---------------------------------------------------------------

    private String buildApiUrl(String resource) {
        return config.getAlmUrl() +
            ALM_REST_API_PATH
                .replace("{domain}", ALM_DOMAIN)
                .replace("{project}", ALM_PROJECT)
            + "/" + resource;
    }

    private String maskPassword(String user, String pass) {
        String credentials = user + ":" + pass;
        return java.util.Base64.getEncoder().encodeToString(credentials.getBytes())
            .replaceAll("(?<=.{4}).", "*");
    }

    public boolean isConnected() {
        return connected;
    }
}
