package com.kemper.insurance.automation.tests.regression;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.DashboardPage;
import com.kemper.insurance.automation.pages.LoginPage;
import com.kemper.insurance.automation.pages.PolicyListPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * PolicyPaginationTest - Regression tests for the pagination behaviour on the
 * policy list page.
 *
 * <p>Requirement coverage: FR-002 (Policy Management) NFR-002 / NFR-003.
 */
public class PolicyPaginationTest extends BaseTest {

    private PolicyListPage policyListPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndNavigateToPolicies() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        DashboardPage dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();
        policyListPage = dashboardPage.clickQuickLinkViewPolicies();
        policyListPage.waitForPageLoad();
    }

    // ---------------------------------------------------------------
    // FR-002 NFR-002: Default pagination
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-NFR-002: Policy list should display pagination controls and a default page size"
    )
    public void testPolicyListDefaultPagination() {
        Assert.assertTrue(policyListPage.isPageDisplayed(),
            "Policy list page should be displayed");

        String paginationInfo = policyListPage.getPaginationInfo();
        Assert.assertFalse(paginationInfo.isEmpty(),
            "Pagination info should be displayed (e.g. 'Page 1 of N')");

        int defaultRowCount = policyListPage.getPolicyRowCount();
        Assert.assertTrue(defaultRowCount > 0,
            "Default policy list page should display at least one row");
        logger.info("Default page size showed " + defaultRowCount
            + " rows. Pagination info: " + paginationInfo);
    }

    // ---------------------------------------------------------------
    // FR-002 NFR-002: Page size dropdown changes the row count
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-NFR-002: Changing the page size dropdown should change the visible row count"
    )
    public void testPolicyListChangePageSize() {
        int initialRowCount = policyListPage.getPolicyRowCount();
        logger.info("Initial policy row count: " + initialRowCount);

        policyListPage.setPageSize("10");
        int smallPageRowCount = policyListPage.getPolicyRowCount();
        logger.info("Row count after setting page size to 10: " + smallPageRowCount);
        Assert.assertTrue(smallPageRowCount <= 10,
            "After setting page size to 10, the table should show at most 10 rows but had: "
                + smallPageRowCount);

        policyListPage.setPageSize("50");
        int largePageRowCount = policyListPage.getPolicyRowCount();
        logger.info("Row count after setting page size to 50: " + largePageRowCount);
        Assert.assertTrue(largePageRowCount >= smallPageRowCount,
            "Larger page size (50) should show at least as many rows as the smaller page size (10), "
                + "but was: " + largePageRowCount + " vs " + smallPageRowCount);
    }

    // ---------------------------------------------------------------
    // FR-002 NFR-003: Navigating to the next page shows different policies
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-NFR-003: Clicking next page should display a different set of policies"
    )
    public void testPolicyListNavigateToNextPage() {
        // Use a small page size so a "next page" definitely exists in the test data.
        policyListPage.setPageSize("10");

        List<String> firstPageNumbers = policyListPage.getAllPolicyNumbers();
        Assert.assertFalse(firstPageNumbers.isEmpty(),
            "First page should contain at least one policy");
        logger.info("First page policies: " + firstPageNumbers);

        policyListPage.clickNextPage();

        List<String> secondPageNumbers = policyListPage.getAllPolicyNumbers();
        Assert.assertFalse(secondPageNumbers.isEmpty(),
            "Second page should contain at least one policy");
        logger.info("Second page policies: " + secondPageNumbers);

        // No policy from the first page should appear on the second page.
        for (String policyNumber : secondPageNumbers) {
            Assert.assertFalse(firstPageNumbers.contains(policyNumber),
                "Policy '" + policyNumber + "' should not appear on both page 1 and page 2");
        }
    }
}
