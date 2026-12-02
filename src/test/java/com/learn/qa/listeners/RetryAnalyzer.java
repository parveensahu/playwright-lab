package com.learn.qa.listeners;

import com.learn.qa.config.ConfigReader;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test up to {@code maxRetries} times (config key, default 1 in config.properties;
 * {@code -DmaxRetries=0} turns retries off).
 *
 * A retry must never HIDE a problem: a test that fails and then passes is flaky, and
 * ResultsJsonListener reports it as {@code "flaky": true} with its number of attempts.
 *
 * TestNG creates one instance per test method and data row, so the counter is not shared
 * between tests (and needs no synchronisation: one test's attempts run one after another).
 * It is attached to every @Test by {@link RetryTransformer}.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private final int maxRetries = ConfigReader.getInt("maxRetries");
    private int retries = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retries >= maxRetries) {
            return false;                       // give up: the last failure is the reported result
        }
        retries++;
        System.out.printf("[RetryAnalyzer] %s%s failed, retry %d of %d%n",
                result.getMethod().getQualifiedName(),
                result.getParameters().length > 0 ? " [" + result.getParameters()[0] + "]" : "",
                retries, maxRetries);
        return true;                            // TestNG marks this attempt SKIPPED + wasRetried() and runs again
    }
}
