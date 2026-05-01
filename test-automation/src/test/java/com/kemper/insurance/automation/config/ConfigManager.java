package com.kemper.insurance.automation.config;

import org.apache.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigManager - Centralized configuration reader for the Kemper Insurance
 * test automation framework. Loads properties from environment-specific
 * config files and supports system property overrides for CI/CD pipelines.
 *
 * <p>Config resolution order (highest priority first):
 * <ol>
 *   <li>JVM system properties (-Dproperty=value)</li>
 *   <li>Environment-specific properties file (config-{env}.properties)</li>
 *   <li>Default config.properties</li>
 * </ol>
 */
public class ConfigManager {

    private static final Logger logger = Logger.getLogger(ConfigManager.class);

    private static ConfigManager instance;
    private final Properties properties = new Properties();

    private static final String DEFAULT_CONFIG_FILE = "config/config.properties";
    private static final String ENV_CONFIG_PREFIX   = "config/config-";
    private static final String ENV_CONFIG_SUFFIX   = ".properties";

    // ---------------------------------------------------------------
    // Property key constants
    // ---------------------------------------------------------------
    public static final String APP_URL               = "app.url";
    public static final String API_URL               = "api.url";
    public static final String BROWSER               = "browser";
    public static final String IMPLICIT_WAIT         = "implicit.wait";
    public static final String EXPLICIT_WAIT         = "explicit.wait";
    public static final String PAGE_LOAD_TIMEOUT     = "page.load.timeout";
    public static final String SCREENSHOT_ON_FAILURE = "screenshot.on.failure";
    public static final String DB_URL                = "db.url";
    public static final String DB_USERNAME           = "db.username";
    public static final String DB_PASSWORD           = "db.password";
    public static final String ALM_URL               = "alm.url";
    public static final String ALM_USERNAME          = "alm.username";
    public static final String ALM_PASSWORD          = "alm.password";
    public static final String REPORT_PATH           = "report.path";
    public static final String SCREENSHOT_PATH       = "screenshot.path";
    public static final String HEADLESS              = "headless";
    public static final String REMOTE_DRIVER_URL     = "remote.driver.url";

    private ConfigManager() {
        loadConfiguration();
    }

    /**
     * Returns the singleton ConfigManager instance (thread-safe).
     */
    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    /**
     * Loads properties from the default config file and optionally an
     * environment-specific override file based on the "env" system property.
     */
    private void loadConfiguration() {
        // 1. Load base config
        loadPropertiesFile(DEFAULT_CONFIG_FILE);

        // 2. Load env-specific overrides if requested
        String env = System.getProperty("env");
        if (env != null && !env.trim().isEmpty()) {
            String envFile = ENV_CONFIG_PREFIX + env.trim().toLowerCase() + ENV_CONFIG_SUFFIX;
            logger.info("Loading environment-specific config: " + envFile);
            loadPropertiesFile(envFile);
        }

        // 3. Apply JVM system property overrides
        applySystemPropertyOverrides();

        logger.info("Configuration loaded. Environment: " + getEnv() + ", Browser: " + getBrowser());
    }

    /**
     * Loads a properties file from the classpath.
     */
    private void loadPropertiesFile(String filePath) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(filePath)) {
            if (is != null) {
                properties.load(is);
                logger.debug("Loaded config file: " + filePath);
            } else {
                // Fallback: try loading from filesystem
                try (FileInputStream fis = new FileInputStream("src/test/resources/" + filePath)) {
                    properties.load(fis);
                    logger.debug("Loaded config file from filesystem: " + filePath);
                } catch (IOException fsEx) {
                    logger.warn("Config file not found (classpath or filesystem): " + filePath);
                }
            }
        } catch (IOException e) {
            logger.error("Error loading config file: " + filePath, e);
        }
    }

    /**
     * Allows JVM -D system properties to override loaded file properties.
     * Useful for CI/CD parameterization.
     */
    private void applySystemPropertyOverrides() {
        String[] overridableKeys = {
            BROWSER, APP_URL, API_URL, IMPLICIT_WAIT, EXPLICIT_WAIT,
            DB_URL, DB_USERNAME, DB_PASSWORD, HEADLESS, REMOTE_DRIVER_URL
        };
        for (String key : overridableKeys) {
            String sysProp = System.getProperty(key);
            if (sysProp != null && !sysProp.trim().isEmpty()) {
                properties.setProperty(key, sysProp.trim());
                logger.debug("System property override applied: " + key + "=" + sysProp);
            }
        }
    }

    // ---------------------------------------------------------------
    // Typed getters
    // ---------------------------------------------------------------

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getIntProperty(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for property [" + key + "]: " + value + ". Using default: " + defaultValue);
            return defaultValue;
        }
    }

    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) return defaultValue;
        return Boolean.parseBoolean(value.trim());
    }

    // ---------------------------------------------------------------
    // Convenience accessors
    // ---------------------------------------------------------------

    public String getAppUrl() {
        return getProperty(APP_URL, "http://localhost:4200");
    }

    public String getApiUrl() {
        return getProperty(API_URL, "http://localhost:8080/api");
    }

    public String getBrowser() {
        return getProperty(BROWSER, "chrome").toLowerCase().trim();
    }

    public int getImplicitWait() {
        return getIntProperty(IMPLICIT_WAIT, 10);
    }

    public int getExplicitWait() {
        return getIntProperty(EXPLICIT_WAIT, 20);
    }

    public int getPageLoadTimeout() {
        return getIntProperty(PAGE_LOAD_TIMEOUT, 60);
    }

    public boolean isScreenshotOnFailure() {
        return getBooleanProperty(SCREENSHOT_ON_FAILURE, true);
    }

    public boolean isHeadless() {
        return getBooleanProperty(HEADLESS, false);
    }

    public String getDbUrl() {
        return getProperty(DB_URL, "jdbc:postgresql://localhost:5432/kemper_insurance");
    }

    public String getDbUsername() {
        return getProperty(DB_USERNAME, "kemper_user");
    }

    public String getDbPassword() {
        return getProperty(DB_PASSWORD, "kemper_pass");
    }

    public String getAlmUrl() {
        return getProperty(ALM_URL, "https://alm.kemper.com");
    }

    public String getAlmUsername() {
        return getProperty(ALM_USERNAME, "automation_user");
    }

    public String getAlmPassword() {
        return getProperty(ALM_PASSWORD, "");
    }

    public String getReportPath() {
        return getProperty(REPORT_PATH, "src/test/resources/reports");
    }

    public String getScreenshotPath() {
        return getProperty(SCREENSHOT_PATH, "src/test/resources/screenshots");
    }

    public String getRemoteDriverUrl() {
        return getProperty(REMOTE_DRIVER_URL);
    }

    public String getEnv() {
        String env = System.getProperty("env");
        return (env != null && !env.isEmpty()) ? env : "local";
    }

    /**
     * Resets the singleton - useful for unit testing ConfigManager itself.
     */
    public static synchronized void reset() {
        instance = null;
    }
}
