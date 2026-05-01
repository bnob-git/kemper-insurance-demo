package com.kemper.insurance.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.kemper.insurance.automation.config.ConfigManager;
import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ReportUtils - ExtentReports 5.x setup and management for the Kemper Insurance
 * test automation framework.
 *
 * <p>Generates an HTML test execution report with:
 * <ul>
 *   <li>Test pass/fail/skip status</li>
 *   <li>Step-by-step logs</li>
 *   <li>Embedded failure screenshots</li>
 *   <li>System and environment information</li>
 * </ul>
 */
public class ReportUtils {

    private static final Logger logger = Logger.getLogger(ReportUtils.class);

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    private static String reportFilePath;

    private ReportUtils() {}

    // ---------------------------------------------------------------
    // Report lifecycle
    // ---------------------------------------------------------------

    /**
     * Initializes the ExtentReports instance and attaches the Spark HTML reporter.
     * Should be called once in @BeforeSuite.
     *
     * @param suiteName the TestNG suite name (used in the report title)
     */
    public static synchronized void initReport(String suiteName) {
        if (extentReports != null) {
            logger.debug("ExtentReports already initialized - skipping re-init");
            return;
        }

        ConfigManager config = ConfigManager.getInstance();
        String reportDir = config.getReportPath();

        // Create reports directory if needed
        File dir = new File(reportDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        reportFilePath = reportDir + File.separator + "KemperInsurance_TestReport_" + timestamp + ".html";

        // Configure Spark (HTML) Reporter
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFilePath);
        sparkReporter.config().setDocumentTitle("Kemper Insurance - Automation Report");
        sparkReporter.config().setReportName(suiteName);
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setEncoding("UTF-8");
        sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);

        // Add system/environment metadata
        extentReports.setSystemInfo("Environment", config.getEnv());
        extentReports.setSystemInfo("Application URL", config.getAppUrl());
        extentReports.setSystemInfo("Browser", config.getBrowser());
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("OS", System.getProperty("os.name") + " " + System.getProperty("os.arch"));
        extentReports.setSystemInfo("Test Framework", "Selenium 4.x + TestNG 7.x + Cucumber 7.x");
        extentReports.setSystemInfo("Executed By", System.getProperty("user.name", "automation"));

        logger.info("ExtentReports initialized. Report will be saved to: " + reportFilePath);
    }

    /**
     * Flushes (writes) all pending test results to the HTML report file.
     * Must be called in @AfterSuite.
     */
    public static synchronized void flushReport() {
        if (extentReports != null) {
            extentReports.flush();
            logger.info("ExtentReports flushed. Report available at: " + reportFilePath);
        }
    }

    // ---------------------------------------------------------------
    // Test node management
    // ---------------------------------------------------------------

    /**
     * Creates a new test node in the report for the current thread.
     *
     * @param testName        display name of the test
     * @param testDescription optional description / requirement reference
     * @return the created ExtentTest node
     */
    public static ExtentTest createTest(String testName, String testDescription) {
        ExtentTest test = extentReports.createTest(testName, testDescription);
        extentTest.set(test);
        return test;
    }

    /**
     * Creates a test node from a TestNG ITestResult.
     */
    public static ExtentTest createTest(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        return createTest(testName, description != null ? description : "");
    }

    /**
     * Returns the ExtentTest for the current thread.
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /**
     * Removes the current thread's ExtentTest reference (call in @AfterMethod).
     */
    public static void removeTest() {
        extentTest.remove();
    }

    // ---------------------------------------------------------------
    // Logging to report
    // ---------------------------------------------------------------

    /**
     * Logs an informational step to the current test node.
     */
    public static void logInfo(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.INFO, message);
        }
        logger.info(message);
    }

    /**
     * Logs a passing assertion or step to the current test node.
     */
    public static void logPass(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.PASS, message);
        }
        logger.info("PASS: " + message);
    }

    /**
     * Logs a failure to the current test node.
     */
    public static void logFail(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.FAIL, message);
        }
        logger.error("FAIL: " + message);
    }

    /**
     * Logs a failure with an embedded screenshot to the current test node.
     */
    public static void logFailWithScreenshot(String message, WebDriver driver) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            String base64Screenshot = ScreenshotUtils.captureScreenshotAsBase64(driver);
            if (base64Screenshot != null) {
                test.fail(message,
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build()
                );
            } else {
                test.log(Status.FAIL, message);
            }
        }
        logger.error("FAIL: " + message);
    }

    /**
     * Logs a warning to the current test node.
     */
    public static void logWarning(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.WARNING, message);
        }
        logger.warn("WARNING: " + message);
    }

    /**
     * Logs a skipped test node.
     */
    public static void logSkip(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.SKIP, message);
        }
        logger.warn("SKIP: " + message);
    }

    /**
     * Attaches a screenshot from file path to the current test node.
     */
    public static void attachScreenshot(String screenshotPath) {
        ExtentTest test = extentTest.get();
        if (test != null && screenshotPath != null) {
            test.addScreenCaptureFromPath(screenshotPath);
        }
    }

    /**
     * Adds a category/tag to the current test node (e.g., "smoke", "regression").
     */
    public static void assignCategory(String... categories) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.assignCategory(categories);
        }
    }

    /**
     * Returns the file path of the current HTML report.
     */
    public static String getReportFilePath() {
        return reportFilePath;
    }
}
