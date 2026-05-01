package com.kemper.insurance.automation.listeners;

import org.apache.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer - TestNG IRetryAnalyzer implementation for automatic retry of
 * flaky tests in the Kemper Insurance test automation framework.
 *
 * <p>Retries failed tests up to a configurable maximum (default: 1 retry).
 * This reduces false failures caused by transient network issues,
 * browser startup delays, or sporadic rendering problems.
 *
 * <p>Usage: Annotate tests with {@code @Test(retryAnalyzer = RetryAnalyzer.class)}
 * or configure globally via the TestListener.
 *
 * <p>Do NOT retry tests that are intentionally failing (e.g., negative test cases).
 * Use the {@code flaky} group to identify tests eligible for retry:
 * <pre>
 * {@literal @}Test(groups = "flaky", retryAnalyzer = RetryAnalyzer.class)
 * </pre>
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger logger = Logger.getLogger(RetryAnalyzer.class);

    /** Maximum number of retry attempts (set to 1 for most tests). */
    private static final int MAX_RETRY_COUNT = 1;

    /** Thread-local counter to support parallel test execution. */
    private final ThreadLocal<Integer> retryCount = ThreadLocal.withInitial(() -> 0);

    @Override
    public boolean retry(ITestResult result) {
        int currentCount = retryCount.get();

        if (currentCount < MAX_RETRY_COUNT) {
            retryCount.set(currentCount + 1);

            String testName  = result.getMethod().getMethodName();
            String className = result.getTestClass().getName();
            Throwable cause  = result.getThrowable();

            logger.warn("==========================================================");
            logger.warn("  RETRYING FAILED TEST (attempt " + (currentCount + 1) +
                        " of " + MAX_RETRY_COUNT + ")");
            logger.warn("  Test: " + className + "." + testName);
            if (cause != null) {
                logger.warn("  Failure reason: " + cause.getMessage());
            }
            logger.warn("==========================================================");

            return true;  // Retry the test
        }

        // Max retries exceeded - mark as final failure
        logger.error("Max retries (" + MAX_RETRY_COUNT + ") exhausted for test: " +
                     result.getMethod().getMethodName());
        retryCount.remove(); // Clean up ThreadLocal
        return false;
    }

    /**
     * Resets the retry counter for this thread.
     * Call this if you need to reset between test classes.
     */
    public void resetCount() {
        retryCount.remove();
    }

    /**
     * Returns the current retry count for the current thread.
     */
    public int getCurrentRetryCount() {
        return retryCount.get();
    }

    /**
     * Returns the configured maximum retry count.
     */
    public static int getMaxRetryCount() {
        return MAX_RETRY_COUNT;
    }
}
