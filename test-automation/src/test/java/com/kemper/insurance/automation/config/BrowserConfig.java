package com.kemper.insurance.automation.config;

import org.apache.log4j.Logger;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BrowserConfig - Provides browser-specific WebDriver options/capabilities
 * for Chrome, Firefox, and Edge. Supports headless mode for CI/CD execution.
 */
public class BrowserConfig {

    private static final Logger logger = Logger.getLogger(BrowserConfig.class);
    private final ConfigManager config;

    // Standard window dimensions for consistent test runs
    private static final int WINDOW_WIDTH  = 1920;
    private static final int WINDOW_HEIGHT = 1080;

    // Chrome download/profile directory
    private static final String DOWNLOAD_DIR = System.getProperty("user.dir") + "/target/downloads";

    public BrowserConfig() {
        this.config = ConfigManager.getInstance();
    }

    // ---------------------------------------------------------------
    // Chrome Options
    // ---------------------------------------------------------------

    /**
     * Builds ChromeOptions with standard Kemper automation settings.
     * Disables unnecessary Chrome features that can interfere with tests.
     */
    public ChromeOptions getChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = config.isHeadless();

        if (headless) {
            logger.info("Configuring Chrome in headless mode");
            options.addArguments("--headless=new");
            options.addArguments("--disable-gpu");
            options.addArguments("--window-size=" + WINDOW_WIDTH + "," + WINDOW_HEIGHT);
        }

        // Standard arguments for stable automation
        List<String> chromeArgs = Arrays.asList(
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--disable-extensions",
            "--disable-infobars",
            "--disable-notifications",
            "--disable-popup-blocking",
            "--disable-translate",
            "--disable-default-apps",
            "--disable-background-networking",
            "--ignore-certificate-errors",
            "--allow-insecure-localhost",
            "--remote-allow-origins=*",
            "--start-maximized"
        );
        options.addArguments(chromeArgs);

        // Suppress Chrome's "automation controlled" infobar
        options.setExperimentalOption("excludeSwitches", Arrays.asList("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);

        // Set download preferences
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", DOWNLOAD_DIR);
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("safebrowsing.enabled", true);
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        logger.debug("ChromeOptions configured: headless=" + headless);
        return options;
    }

    /**
     * Builds ChromeOptions for mobile device emulation (responsive testing).
     */
    public ChromeOptions getChromeOptionsMobileEmulation(String deviceName) {
        ChromeOptions options = getChromeOptions();
        Map<String, String> mobileEmulation = new HashMap<>();
        mobileEmulation.put("deviceName", deviceName); // e.g., "iPhone 12 Pro"
        options.setExperimentalOption("mobileEmulation", mobileEmulation);
        logger.info("Chrome mobile emulation enabled for device: " + deviceName);
        return options;
    }

    // ---------------------------------------------------------------
    // Firefox Options
    // ---------------------------------------------------------------

    /**
     * Builds FirefoxOptions with standard Kemper automation settings.
     */
    public FirefoxOptions getFirefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        FirefoxProfile profile = new FirefoxProfile();
        boolean headless = config.isHeadless();

        if (headless) {
            logger.info("Configuring Firefox in headless mode");
            options.addArguments("-headless");
        }

        // Disable Firefox update prompts
        profile.setPreference("app.update.enabled", false);

        // Download preferences - auto-download without dialog
        profile.setPreference("browser.download.folderList", 2);
        profile.setPreference("browser.download.dir", DOWNLOAD_DIR);
        profile.setPreference("browser.download.useDownloadDir", true);
        profile.setPreference("browser.helperApps.neverAsk.saveToDisk",
            "application/pdf,application/octet-stream,application/vnd.ms-excel," +
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        profile.setPreference("browser.download.manager.showWhenStarting", false);
        profile.setPreference("pdfjs.disabled", true);

        // Disable notifications
        profile.setPreference("dom.webnotifications.enabled", false);
        profile.setPreference("dom.push.enabled", false);

        // Suppress auto-fill password manager
        profile.setPreference("signon.rememberSignons", false);

        options.setProfile(profile);
        options.addArguments("--width=" + WINDOW_WIDTH);
        options.addArguments("--height=" + WINDOW_HEIGHT);

        logger.debug("FirefoxOptions configured: headless=" + headless);
        return options;
    }

    // ---------------------------------------------------------------
    // Edge Options
    // ---------------------------------------------------------------

    /**
     * Builds EdgeOptions (Chromium-based) with standard Kemper automation settings.
     */
    public EdgeOptions getEdgeOptions() {
        EdgeOptions options = new EdgeOptions();
        boolean headless = config.isHeadless();

        if (headless) {
            logger.info("Configuring Edge in headless mode");
            options.addArguments("--headless=new");
            options.addArguments("--window-size=" + WINDOW_WIDTH + "," + WINDOW_HEIGHT);
        }

        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-notifications");
        options.addArguments("--ignore-certificate-errors");
        options.addArguments("--start-maximized");

        // Suppress automation infobar
        options.setExperimentalOption("excludeSwitches", Arrays.asList("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);

        // Download preferences
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", DOWNLOAD_DIR);
        prefs.put("download.prompt_for_download", false);
        prefs.put("credentials_enable_service", false);
        options.setExperimentalOption("prefs", prefs);

        logger.debug("EdgeOptions configured: headless=" + headless);
        return options;
    }

    // ---------------------------------------------------------------
    // Utility
    // ---------------------------------------------------------------

    public int getWindowWidth() {
        return WINDOW_WIDTH;
    }

    public int getWindowHeight() {
        return WINDOW_HEIGHT;
    }
}
