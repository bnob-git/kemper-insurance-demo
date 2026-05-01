package com.kemper.insurance.automation.listeners;

import com.kemper.insurance.automation.config.ConfigManager;
import com.kemper.insurance.automation.config.DriverFactory;
import com.kemper.insurance.automation.utils.ReportUtils;
import com.kemper.insurance.automation.utils.ScreenshotUtils;
import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.*;

/**
 * TestListener - TestNG ITestListener implementation for the Kemper Insurance
 * test automation framework.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Create ExtentReports test nodes at the start of each test</li>
 *   <li>Capture screenshots and log failures in the report</li>
 *   <li>Log skipped tests with skip reason</li>
 *   <li>Print summary statistics after each test</li>
 *   <li>Integration with RetryAnalyzer for flaky test handling</li>
 * </ul>
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger logger = Logger.getLogger(TestListener.class);

    // ---------------------------------------------------------------
    // ISuiteListener
    // ---------------------------------------------------------------

    @Override
    public void onStart(ISuite suite) {
        logger.info("========================================================");
        logger.info("  SUITE STARTED: " + suite.getName());
        logger.info("  Thread: " + Thread.currentThread().getId());
        logger.info("========================================================");
        ReportUtils.initReport(suite.getName());
    }

    @Override
    public void onFinish(ISuite suite) {
        ReportUtils.flushReport();
        logger.info("========================================================");
        logger.info("  SUITE FINISHED: " + suite.getName());
        logger.info("  Report: " + ReportUtils.getReportFilePath());
        logger.info("========================================================");
    }

    // ---------------------------------------------------------------
    // ITestListener - Test lifecycle
    // ---------------------------------------------------------------

    @Override
    public void onTestStart(ITestResult result) {
        String testName        = result.getMethod().getMethodName();
        String className       = result.getTestClass().getName();
        String fullTestName    = className + "." + testName;
        String description     = result.getMethod().getDescription();
        String[] groups        = result.getMethod().getGroups();

        logger.info("------------------------------------------------------------");
        logger.info("  TEST STARTED: " + fullTestName);
        if (description != null && !description.isEmpty()) {
            logger.info("  Description: " + description);
        }
        if (groups.length > 0) {
            logger.info("  Groups: " + String.join(", ", groups));
        }
        logger.info("  Thread: " + Thread.currentThread().getId());
        logger.info("------------------------------------------------------------");

        // Create ExtentReports test node
        ReportUtils.createTest(fullTestName, description != null ? description : "");
        ReportUtils.assignCategory(groups);
        ReportUtils.logInfo("Test execution started on thread: " + Thread.currentThread().getId());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        long duration   = result.getEndMillis() - result.getStartMillis();

        logger.info("✓ TEST PASSED: " + testName + " [" + duration + "ms]");
        ReportUtils.logPass("Test passed in " + duration + "ms");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable cause = result.getThrowable();
        long duration   = result.getEndMillis() - result.getStartMillis();

        String failureMessage = cause != null ? cause.getMessage() : "Unknown failure";
        logger.error("✗ TEST FAILED: " + testName + " [" + duration + "ms]");
        logger.error("  Cause: " + failureMessage);

        // Capture screenshot and embed in report
        WebDriver driver = DriverFactory.getDriverOrNull();
        if (driver != null && ConfigManager.getInstance().isScreenshotOnFailure()) {
            try {
                String screenshotPath = ScreenshotUtils.captureScreenshot(driver, testName);
                ReportUtils.logFailWithScreenshot(
                    "FAILED: " + failureMessage + " | Screenshot: " + screenshotPath,
                    driver
                );
                if (screenshotPath != null) {
                    ReportUtils.attachScreenshot(screenshotPath);
                }
            } catch (Exception screenshotEx) {
                logger.warn("Could not capture failure screenshot: " + screenshotEx.getMessage());
                ReportUtils.logFail("FAILED: " + failureMessage + " (screenshot unavailable)");
            }
        } else {
            ReportUtils.logFail("FAILED: " + failureMessage);
        }

        // Log full stack trace at DEBUG level
        if (cause != null) {
            logger.debug("Full stack trace:", cause);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable cause = result.getThrowable();
        String skipReason = (cause != null) ? cause.getMessage() : "No reason provided";

        logger.warn("⊘ TEST SKIPPED: " + testName);
        logger.warn("  Skip reason: " + skipReason);

        ReportUtils.logSkip("Test skipped. Reason: " + skipReason);
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        logger.warn("TEST FAILED BUT WITHIN SUCCESS PERCENTAGE: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        logger.error("✗ TEST TIMED OUT: " + testName);
        ReportUtils.logFail("Test failed due to TIMEOUT: " + testName);
        onTestFailure(result); // Capture screenshot for timeout failures too
    }

    // ---------------------------------------------------------------
    // ITestListener - Context lifecycle
    // ---------------------------------------------------------------

    @Override
    public void onStart(ITestContext context) {
        logger.info("Test group starting: " + context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        int passed  = context.getPassedTests().size();
        int failed  = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();
        int total   = passed + failed + skipped;

        logger.info("------------------------------------------------------------");
        logger.info("  TEST GROUP FINISHED: " + context.getName());
        logger.info("  Total: " + total + " | Passed: " + passed +
                    " | Failed: " + failed + " | Skipped: " + skipped);
        logger.info("  Pass Rate: " + (total > 0 ? (passed * 100 / total) + "%" : "N/A"));
        logger.info("------------------------------------------------------------");
    }
}
