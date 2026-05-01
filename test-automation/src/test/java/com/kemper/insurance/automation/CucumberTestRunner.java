package com.kemper.insurance.automation;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * CucumberTestRunner - TestNG runner for Cucumber BDD feature file execution
 * in the Kemper Insurance test automation framework.
 *
 * <p>Runs all feature files under {@code src/test/resources/features/}.
 * Connects Gherkin scenarios to Java step definitions via package scanning.
 *
 * <p>Reports:
 * <ul>
 *   <li>Cucumber HTML report - {@code target/cucumber-reports/}</li>
 *   <li>Cucumber JSON - {@code target/cucumber.json} (for CI integration)</li>
 * </ul>
 */
@CucumberOptions(
    features = "src/test/resources/features",
    glue = {
        "com.kemper.insurance.automation.stepDefinitions"
    },
    plugin = {
        "pretty",
        "html:target/cucumber-reports/cucumber-report.html",
        "json:target/cucumber-reports/cucumber.json",
        "junit:target/cucumber-reports/cucumber-junit.xml",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    tags = "not @skip and not @wip",
    monochrome = true,
    publish = false
)
public class CucumberTestRunner extends AbstractTestNGCucumberTests {

    /**
     * Override to enable parallel Cucumber scenario execution.
     * Set parallel=true in testng.xml or via system property to enable.
     */
    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
