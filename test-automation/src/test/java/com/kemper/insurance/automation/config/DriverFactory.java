package com.kemper.insurance.automation.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * DriverFactory - Thread-safe WebDriver factory for the Kemper Insurance
 * test automation framework. Uses ThreadLocal to support parallel test execution.
 *
 * <p>Supports browsers: Chrome, Firefox, Edge, and Remote (Selenium Grid).
 * Uses WebDriverManager to automatically resolve driver binaries.
 */
public class DriverFactory {

    private static final Logger logger = Logger.getLogger(DriverFactory.class);

    /** Thread-local WebDriver instance - supports parallel test execution */
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverFactory() {
        // Prevent instantiation - static factory pattern
    }

    // ---------------------------------------------------------------
    // Driver lifecycle
    // ---------------------------------------------------------------

    /**
     * Initializes a new WebDriver instance for the current thread.
     * If a driver already exists for this thread, it is quit first.
     *
     * @param browserName browser to launch (chrome, firefox, edge, remote)
     * @return configured WebDriver instance
     */
    public static WebDriver initDriver(String browserName) {
        ConfigManager config = ConfigManager.getInstance();
        BrowserConfig browserConfig = new BrowserConfig();

        if (driverThreadLocal.get() != null) {
            logger.warn("Driver already exists for this thread - quitting existing session before creating new one");
            quitDriver();
        }

        WebDriver driver;
        String browser = (browserName != null ? browserName : config.getBrowser()).toLowerCase().trim();
        logger.info("Initializing WebDriver: browser=" + browser + ", thread=" + Thread.currentThread().getId());

        switch (browser) {
            case "chrome":
            case "google chrome":
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver(browserConfig.getChromeOptions());
                logger.info("ChromeDriver initialized successfully");
                break;

            case "chrome-headless":
            case "headless":
                System.setProperty("headless", "true");
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver(browserConfig.getChromeOptions());
                logger.info("ChromeDriver (headless) initialized successfully");
                break;

            case "firefox":
            case "mozilla firefox":
            case "gecko":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver(browserConfig.getFirefoxOptions());
                logger.info("FirefoxDriver initialized successfully");
                break;

            case "edge":
            case "microsoft edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver(browserConfig.getEdgeOptions());
                logger.info("EdgeDriver initialized successfully");
                break;

            case "remote":
            case "grid":
                driver = createRemoteDriver(config, browserConfig);
                logger.info("RemoteWebDriver initialized: " + config.getRemoteDriverUrl());
                break;

            default:
                logger.warn("Unknown browser '" + browser + "' - defaulting to Chrome");
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver(browserConfig.getChromeOptions());
                break;
        }

        configureDriver(driver, config);
        driverThreadLocal.set(driver);
        return driver;
    }

    /**
     * Creates a RemoteWebDriver for Selenium Grid or cloud execution.
     */
    private static WebDriver createRemoteDriver(ConfigManager config, BrowserConfig browserConfig) {
        String remoteUrl = config.getRemoteDriverUrl();
        if (remoteUrl == null || remoteUrl.trim().isEmpty()) {
            throw new IllegalStateException(
                "Remote driver URL is not configured. Set 'remote.driver.url' in config.properties " +
                "or pass -Dremote.driver.url=<url> as a JVM argument.");
        }

        String browser = config.getBrowser();
        try {
            switch (browser) {
                case "firefox":
                    return new RemoteWebDriver(new URL(remoteUrl), browserConfig.getFirefoxOptions());
                case "edge":
                    return new RemoteWebDriver(new URL(remoteUrl), browserConfig.getEdgeOptions());
                default: // chrome
                    return new RemoteWebDriver(new URL(remoteUrl), browserConfig.getChromeOptions());
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid remote driver URL: " + remoteUrl, e);
        }
    }

    /**
     * Applies standard timeout and window settings to the driver.
     */
    private static void configureDriver(WebDriver driver, ConfigManager config) {
        // Implicit wait (legacy - prefer explicit waits via WebDriverWait)
        driver.manage().timeouts().implicitlyWait(
            Duration.ofSeconds(config.getImplicitWait())
        );

        // Page load timeout
        driver.manage().timeouts().pageLoadTimeout(
            Duration.ofSeconds(config.getPageLoadTimeout())
        );

        // Script execution timeout
        driver.manage().timeouts().scriptTimeout(
            Duration.ofSeconds(30)
        );

        // Maximize window (for non-headless runs)
        try {
            driver.manage().window().maximize();
        } catch (Exception e) {
            logger.warn("Could not maximize browser window: " + e.getMessage());
        }

        // Clear all cookies for a clean session
        driver.manage().deleteAllCookies();

        logger.debug("Driver configured: implicitWait=" + config.getImplicitWait() +
                     "s, pageLoadTimeout=" + config.getPageLoadTimeout() + "s");
    }

    // ---------------------------------------------------------------
    // Driver access and teardown
    // ---------------------------------------------------------------

    /**
     * Returns the WebDriver instance for the current thread.
     *
     * @throws IllegalStateException if driver has not been initialized
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException(
                "WebDriver has not been initialized for thread: " + Thread.currentThread().getId() +
                ". Call DriverFactory.initDriver() before using getDriver().");
        }
        return driver;
    }

    /**
     * Returns the WebDriver instance, or null if not initialized.
     * Prefer {@link #getDriver()} in production test code.
     */
    public static WebDriver getDriverOrNull() {
        return driverThreadLocal.get();
    }

    /**
     * Quits the WebDriver and removes it from the ThreadLocal.
     * Should be called in @AfterMethod to ensure clean teardown.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
                logger.info("WebDriver session ended for thread: " + Thread.currentThread().getId());
            } catch (Exception e) {
                logger.error("Error quitting WebDriver: " + e.getMessage(), e);
            } finally {
                driverThreadLocal.remove();
            }
        }
    }

    /**
     * Returns true if a driver exists and appears to be alive for the current thread.
     */
    public static boolean isDriverAlive() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) return false;
        try {
            driver.getTitle(); // Lightweight health check
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
