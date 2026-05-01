package com.kemper.insurance.automation.base;

import com.kemper.insurance.automation.config.ConfigManager;
import com.kemper.insurance.automation.config.DriverFactory;
import com.kemper.insurance.automation.utils.ReportUtils;
import com.kemper.insurance.automation.utils.ScreenshotUtils;
import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * BaseTest - Abstract TestNG base class for all Kemper Insurance test classes.
 *
 * <p>Manages the full WebDriver lifecycle:
 * <ul>
 *   <li>{@code @BeforeSuite} - Initialize ExtentReports</li>
 *   <li>{@code @BeforeMethod} - Launch browser, navigate to app URL</li>
 *   <li>{@code @AfterMethod} - Capture screenshot on failure, quit driver</li>
 *   <li>{@code @AfterSuite} - Flush ExtentReports</li>
 * </ul>
 *
 * <p>The browser and environment can be overridden per TestNG XML parameter
 * or via JVM system properties (-Dbrowser=firefox, -Denv=staging).
 */
@Listeners({
    com.kemper.insurance.automation.listeners.TestListener.class
})
public abstract class BaseTest {

    protected static final Logger logger = Logger.getLogger(BaseTest.class);
    protected ConfigManager config;
    protected WebDriver driver;

    @BeforeSuite(alwaysRun = true)
    public void initSuite(ITestContext context) {
        logger.info("============================================================");
        logger.info("  Kemper Insurance - Test Automation Suite Starting");
        logger.info("  Suite: " + context.getSuite().getName());
        logger.info("  Environment: " + System.getProperty("env", "local"));
        logger.info("============================================================");
        config = ConfigManager.getInstance();
        ReportUtils.initReport(context.getSuite().getName());
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional String browserParam, ITestResult result) {
        config = ConfigManager.getInstance();

        // Priority: method parameter > system property > config.properties
        String browser = (browserParam != null && !browserParam.isEmpty())
            ? browserParam
            : System.getProperty("browser", config.getBrowser());

        logger.info("------------------------------------------------------------");
        logger.info("  Starting test: " + result.getMethod().getMethodName());
        logger.info("  Browser: " + browser);
        logger.info("  Thread: " + Thread.currentThread().getId());
        logger.info("------------------------------------------------------------");

        driver = DriverFactory.initDriver(browser);

        // Navigate to the application home page
        String appUrl = config.getAppUrl();
        logger.info("Navigating to application URL: " + appUrl);
        driver.get(appUrl);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        if (result.getStatus() == ITestResult.FAILURE) {
            logger.error("TEST FAILED: " + testName + " - " + result.getThrowable().getMessage());

            // Capture screenshot on failure
            if (config.isScreenshotOnFailure()) {
                try {
                    String screenshotPath = ScreenshotUtils.captureScreenshot(driver, testName);
                    logger.info("Failure screenshot saved: " + screenshotPath);
                } catch (Exception e) {
                    logger.warn("Could not capture failure screenshot: " + e.getMessage());
                }
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            logger.info("TEST PASSED: " + testName);
        } else if (result.getStatus() == ITestResult.SKIP) {
            logger.warn("TEST SKIPPED: " + testName);
        }

        // Always quit the driver after each test
        DriverFactory.quitDriver();
        logger.info("------------------------------------------------------------");
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        ReportUtils.flushReport();
        logger.info("============================================================");
        logger.info("  Kemper Insurance - Test Suite Completed");
        logger.info("  Reports available at: " + ConfigManager.getInstance().getReportPath());
        logger.info("============================================================");
    }

    // ---------------------------------------------------------------
    // Utility methods for subclasses
    // ---------------------------------------------------------------

    /**
     * Navigates the browser to the application login page.
     */
    protected void navigateToLoginPage() {
        String loginUrl = config.getAppUrl() + "/login";
        logger.info("Navigating to login page: " + loginUrl);
        driver.get(loginUrl);
    }

    /**
     * Navigates to a specific path within the application.
     */
    protected void navigateTo(String path) {
        String fullUrl = config.getAppUrl() + path;
        logger.info("Navigating to: " + fullUrl);
        driver.get(fullUrl);
    }

    /**
     * Returns the current WebDriver instance for this thread.
     */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /**
     * Performs a page refresh.
     */
    protected void refreshPage() {
        logger.debug("Refreshing page");
        driver.navigate().refresh();
    }

    /**
     * Navigates back in browser history.
     */
    protected void navigateBack() {
        logger.debug("Navigating back in browser history");
        driver.navigate().back();
    }
}
