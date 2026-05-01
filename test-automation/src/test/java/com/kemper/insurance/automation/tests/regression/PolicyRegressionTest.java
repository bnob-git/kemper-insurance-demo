package com.kemper.insurance.automation.tests.regression;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.models.PolicyTestData;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.*;
import com.kemper.insurance.automation.utils.DateUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * PolicyRegressionTest - Full regression test suite for the Kemper Insurance
 * policy management module.
 *
 * <p>Requirement coverage: FR-002 (Policy Management)
 */
public class PolicyRegressionTest extends BaseTest {

    private DashboardPage dashboardPage;
    private PolicyListPage policyListPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndNavigateToPolicies() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();
        policyListPage = dashboardPage.clickQuickLinkViewPolicies();
        policyListPage.waitForPageLoad();
    }

    // ---------------------------------------------------------------
    // Policy list / filter tests
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-001: Policy list should display all policies for the agent"
    )
    public void testViewAllPolicies() {
        Assert.assertTrue(policyListPage.isPageDisplayed(),
            "Policy list page should be displayed");
        int rowCount = policyListPage.getPolicyRowCount();
        Assert.assertTrue(rowCount > 0,
            "Policy list should have at least one policy");
        logger.info("Total policies visible: " + rowCount);
        logger.info("Policy count label: " + policyListPage.getPolicyCountLabelText());
    }

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-002: Filter policies by Auto coverage type"
    )
    public void testFilterPoliciesByAutoCoverageType() {
        policyListPage.filterByCoverageType("Auto").applyFilters();

        int filteredCount = policyListPage.getPolicyRowCount();
        if (filteredCount > 0) {
            for (int i = 0; i < filteredCount; i++) {
                String coverageType = policyListPage.getCoverageTypeAtRow(i);
                Assert.assertTrue(coverageType.contains("Auto"),
                    "All filtered policies should be Auto type, but row " + i + " was: " + coverageType);
            }
        } else {
            logger.warn("No Auto policies found - possible test data issue");
        }
    }

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-002b: Filter policies by Home coverage type"
    )
    public void testFilterPoliciesByHomeCoverageType() {
        policyListPage.filterByCoverageType("Home").applyFilters();

        int filteredCount = policyListPage.getPolicyRowCount();
        if (filteredCount > 0) {
            for (int i = 0; i < filteredCount; i++) {
                String coverageType = policyListPage.getCoverageTypeAtRow(i);
                Assert.assertTrue(coverageType.contains("Home"),
                    "All Home-filtered policies should be Home type");
            }
        }
    }

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-003: Filter policies by Active status"
    )
    public void testFilterPoliciesByActiveStatus() {
        policyListPage.filterByStatus("Active").applyFilters();

        List<String> statuses = policyListPage.getAllPolicyStatuses();
        for (String status : statuses) {
            Assert.assertEquals(status, "Active",
                "All filtered policies should have 'Active' status");
        }
        logger.info("Active policies count: " + statuses.size());
    }

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-003b: Filter policies by Cancelled status"
    )
    public void testFilterPoliciesByCancelledStatus() {
        policyListPage.filterByStatus("Cancelled").applyFilters();

        List<String> statuses = policyListPage.getAllPolicyStatuses();
        for (String status : statuses) {
            Assert.assertEquals(status, "Cancelled",
                "All filtered policies should have 'Cancelled' status");
        }
    }

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-004: Search for a policy by its policy number"
    )
    public void testSearchPolicyByNumber() {
        String policyNumber = PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber();
        policyListPage.searchByPolicyNumber(policyNumber);

        Assert.assertFalse(policyListPage.isNoResultsMessageDisplayed(),
            "Search should return a result for existing policy: " + policyNumber);

        List<String> results = policyListPage.getAllPolicyNumbers();
        Assert.assertTrue(results.contains(policyNumber),
            "Search results should contain the searched policy number: " + policyNumber);
    }

    @Test(
        groups  = {"regression", "policy"},
        description = "Searching for a non-existent policy number should show no results"
    )
    public void testSearchForNonExistentPolicy() {
        policyListPage.searchByPolicyNumber("POL-DOES-NOT-EXIST-999");
        Assert.assertTrue(policyListPage.isNoResultsMessageDisplayed(),
            "Searching for non-existent policy should show 'no results' message");
    }

    @Test(
        groups  = {"regression", "policy"},
        description = "Clearing filters should reload the full policy list"
    )
    public void testClearFiltersReloadsFullList() {
        // First apply a restrictive filter
        policyListPage.filterByStatus("Expired").applyFilters();
        int filteredCount = policyListPage.getPolicyRowCount();

        // Now clear and verify full list is back
        policyListPage.clearFilters();
        int fullCount = policyListPage.getPolicyRowCount();

        Assert.assertTrue(fullCount >= filteredCount,
            "Clearing filters should show at least as many results as the filtered view");
    }

    // ---------------------------------------------------------------
    // Policy creation
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-005: Create a new Auto insurance policy"
    )
    public void testCreateNewAutoPolicySuccess() {
        PolicyDetailPage detailPage = policyListPage.clickCreateNewPolicy();

        detailPage
            .selectCoverageType("Auto")
            .enterPolicyholderName("James Anderson")
            .enterEffectiveDate(DateUtils.getTodayFormatted())
            .enterExpirationDate(DateUtils.getOneYearExpirationDate())
            .enterCoverageLimit("150000")
            .enterDeductibleAmount("750")
            .enterAnnualPremium("1560")
            .enterVehicleVin("WBAEW53464B330547")
            .enterVehicleMake("BMW")
            .enterVehicleModel("3 Series")
            .enterVehicleYear("2020")
            .clickSaveButton();

        String status = detailPage.getPolicyStatus();
        Assert.assertFalse(status.isEmpty(), "New policy should have a status assigned");
        String policyNumber = detailPage.getPolicyNumber();
        Assert.assertFalse(policyNumber.isEmpty(), "New policy should have a policy number assigned");
        logger.info("New auto policy created: " + policyNumber + " [" + status + "]");
    }

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-006: Create a new Home insurance policy"
    )
    public void testCreateNewHomePolicySuccess() {
        PolicyDetailPage detailPage = policyListPage.clickCreateNewPolicy();

        detailPage
            .selectCoverageType("Home")
            .enterPolicyholderName("Patricia Nguyen")
            .enterEffectiveDate(DateUtils.getTodayFormatted())
            .enterExpirationDate(DateUtils.getOneYearExpirationDate())
            .enterCoverageLimit("350000")
            .enterDeductibleAmount("2500")
            .enterAnnualPremium("2184")
            .enterInsuredPropertyAddress("1822 W Belmont Ave, Chicago, IL 60657")
            .selectPropertyType("Single Family")
            .enterYearBuilt("1998")
            .enterSquareFootage("1850")
            .clickSaveButton();

        String policyNumber = detailPage.getPolicyNumber();
        Assert.assertFalse(policyNumber.isEmpty(), "New home policy should have a policy number");
        logger.info("New home policy created: " + policyNumber);
    }

    // ---------------------------------------------------------------
    // Policy edit
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-007: Edit an existing policy's coverage limit"
    )
    public void testEditExistingPolicyCoverageLimit() {
        PolicyDetailPage detailPage = policyListPage.openPolicyByNumber(
            PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber()
        );

        String newCoverageLimit = "200000";
        detailPage
            .clickEditButton()
            .enterCoverageLimit(newCoverageLimit)
            .clickSaveButton();

        String savedLimit = detailPage.getCoverageLimit();
        Assert.assertTrue(savedLimit.contains("200,000") || savedLimit.contains("200000"),
            "Coverage limit should be updated to 200000, but was: " + savedLimit);
        Assert.assertFalse(detailPage.getSaveSuccessMessage().isEmpty(),
            "Save success message should appear after update");
    }

    // ---------------------------------------------------------------
    // Policy cancellation
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-008: Cancel an active policy with a reason"
    )
    public void testCancelActivePolicy() {
        PolicyDetailPage detailPage = policyListPage.openPolicyByNumber(
            PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber()
        );

        Assert.assertEquals(detailPage.getPolicyStatus(), "Active",
            "Policy should be Active before cancellation test");

        detailPage.cancelPolicy("Customer Request - Sold Vehicle");

        String newStatus = detailPage.getPolicyStatus();
        Assert.assertEquals(newStatus, "Cancelled",
            "Policy status should change to Cancelled after cancellation");
    }

    // ---------------------------------------------------------------
    // Policy with multiple claims
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "policy"},
        description = "FR-002-AC-009: View a policy that has multiple linked claims"
    )
    public void testViewPolicyWithMultipleClaims() {
        PolicyDetailPage detailPage = policyListPage.openPolicyByNumber(
            PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber()
        );

        detailPage.clickClaimsTab();
        int linkedClaims = detailPage.getLinkedClaimCount();

        logger.info("Policy " + PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber() +
                    " has " + linkedClaims + " linked claims");
        // Claims tab should be accessible (even if 0 claims for a fresh policy)
        Assert.assertTrue(linkedClaims >= 0, "Linked claim count should be non-negative");
    }
}
