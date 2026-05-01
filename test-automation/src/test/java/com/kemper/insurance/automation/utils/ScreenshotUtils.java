package com.kemper.insurance.automation.utils;

import com.kemper.insurance.automation.config.ConfigManager;
import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtils - Utility class for capturing and managing WebDriver screenshots.
 *
 * <p>Screenshots are saved to the configured screenshot directory with
 * timestamped filenames to prevent overwriting.
 */
public class ScreenshotUtils {

    private static final Logger logger = Logger.getLogger(ScreenshotUtils.class);
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {}

    /**
     * Captures a screenshot and saves it to the configured screenshot directory.
     *
     * @param driver   active WebDriver instance
     * @param testName name of the test (used in the filename)
     * @return absolute path of the saved screenshot file, or null on failure
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            logger.warn("Cannot capture screenshot - driver is null");
            return null;
        }
        try {
            String screenshotDir = ConfigManager.getInstance().getScreenshotPath();
            File directory = new File(screenshotDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            String timestamp = DATE_FORMAT.format(new Date());
            String sanitizedTestName = testName.replaceAll("[^a-zA-Z0-9_\\-]", "_");
            String fileName = sanitizedTestName + "_" + timestamp + ".png";
            String filePath = screenshotDir + File.separator + fileName;

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destFile = new File(filePath);
            FileUtils.copyFile(srcFile, destFile);

            logger.info("Screenshot saved: " + filePath);
            return filePath;
        } catch (IOException e) {
            logger.error("Failed to save screenshot for test: " + testName, e);
            return null;
        }
    }

    /**
     * Captures a screenshot and returns it as a Base64-encoded string.
     * Useful for embedding directly in ExtentReports HTML.
     *
     * @param driver active WebDriver instance
     * @return Base64 string of the screenshot, or null on failure
     */
    public static String captureScreenshotAsBase64(WebDriver driver) {
        if (driver == null) {
            logger.warn("Cannot capture screenshot as Base64 - driver is null");
            return null;
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            logger.error("Failed to capture screenshot as Base64", e);
            return null;
        }
    }

    /**
     * Captures a screenshot and returns it as a raw byte array.
     *
     * @param driver active WebDriver instance
     * @return byte array of the screenshot image, or null on failure
     */
    public static byte[] captureScreenshotAsBytes(WebDriver driver) {
        if (driver == null) return null;
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            logger.error("Failed to capture screenshot as bytes", e);
            return null;
        }
    }

    /**
     * Deletes all screenshots from the screenshot directory.
     * Typically called in @BeforeSuite to clean up previous run artifacts.
     */
    public static void clearScreenshotDirectory() {
        String screenshotDir = ConfigManager.getInstance().getScreenshotPath();
        File directory = new File(screenshotDir);
        if (directory.exists() && directory.isDirectory()) {
            File[] screenshots = directory.listFiles(
                (dir, name) -> name.toLowerCase().endsWith(".png")
            );
            if (screenshots != null) {
                for (File screenshot : screenshots) {
                    if (screenshot.delete()) {
                        logger.debug("Deleted old screenshot: " + screenshot.getName());
                    }
                }
                logger.info("Cleared " + screenshots.length + " old screenshots from: " + screenshotDir);
            }
        }
    }
}
