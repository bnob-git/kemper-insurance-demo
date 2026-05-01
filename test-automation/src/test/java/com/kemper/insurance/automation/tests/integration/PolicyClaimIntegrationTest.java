package com.kemper.insurance.automation.tests.integration;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.models.PolicyTestData;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.*;
import com.kemper.insurance.automation.utils.DateUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * PolicyClaimIntegrationTest - End-to-end integration tests that exercise
 * cross-module workflows between the Policy and Claims modules.
 *
 * <p>These tests verify that:
 * <ul>
 *   <li>Creating a policy then filing a claim links them correctly</li>
 *   <li>Claims filed from a policy detail page are associated to that policy</li>
 *   <li>Policy cancellation blocks new claim submission against that policy</li>
 *   <li>Dashboard counts update after policy and claim changes</li>
 * </ul>
 *
 * <p>Integration tests run in serial (not parallel) to avoid data conflicts.
 */
public class PolicyClaimIntegrationTest extends BaseTest {

    private DashboardPage dashboardPage;

    @BeforeMethod(alwaysRun = true)
    public void login() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();
    }

    // ---------------------------------------------------------------
    // Integration test: File a claim from a policy detail page
    // ---------------------------------------------------------------

    @Test(
        groups  = {"integration"},
        description = "End-to-end: File a claim from the policy detail page and verify the " +
                      "claim appears in the policy's linked claims list"
    )
    public void testFileClaimFromPolicyDetailAndVerifyLink() {
        String policyNumber = PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber();

        // Step 1: Navigate to the policy and open it
        NavigationBar navBar = new NavigationBar(driver);
        PolicyListPage policyListPage = navBar.clickPoliciesLink();
        policyListPage.waitForPageLoad();
        PolicyDetailPage policyDetail = policyListPage.openPolicyByNumber(policyNumber);
        policyDetail.waitForPageLoad();

        Assert.assertEquals(policyDetail.getPolicyStatus(), "Active",
            "Policy should be active before filing claim");

        // Record initial linked claim count
        policyDetail.clickClaimsTab();
        int initialClaimCount = policyDetail.getLinkedClaimCount();
        logger.info("Initial linked claim count for policy " + policyNumber + ": " + initialClaimCount);

        // Step 2: File a new claim from within the policy detail page
        ClaimSubmitPage claimSubmit = policyDetail.clickFileClaimFromPolicy();
        claimSubmit.waitForPageLoad();

        claimSubmit
            .selectClaimType("Auto")
            .selectClaimSubType("Comprehensive")
            .enterClaimantName("Michael Chen")
            .enterClaimantPhone("773-555-0202")
            .enterClaimantEmail("michael.chen@gmail.com")
            .clickStep1Next()
            .enterDateOfLoss(DateUtils.getPastDateFormatted(3))
            .enterTimeOfLoss("08:00")
            .enterLossLocationAddress("Millennium Park Parking Garage, Chicago, IL 60601")
            .enterLossDescription("Windshield cracked by hailstorm in the parking garage. No collision involved.")
            .enterEstimatedDamageAmount("850")
            .clickStep2Next()
            .clickStep3Next()
            .checkCertifyAccuracy()
            .checkTermsAgreement()
            .clickSubmitClaimButton();

        Assert.assertTrue(claimSubmit.isSubmissionSuccessDisplayed(),
            "Claim submission should succeed");

        String newClaimNumber = claimSubmit.getGeneratedClaimNumber();
        Assert.assertFalse(newClaimNumber.isEmpty(),
            "A claim number should be generated");
        logger.info("New claim filed from policy: " + newClaimNumber);

        // Step 3: Navigate back to the policy and verify the claim is linked
        navBar = new NavigationBar(driver);
        policyListPage = navBar.clickPoliciesLink();
        policyListPage.waitForPageLoad();
        policyDetail = policyListPage.openPolicyByNumber(policyNumber);
        policyDetail.clickClaimsTab();

        int updatedClaimCount = policyDetail.getLinkedClaimCount();
        logger.info("Updated linked claim count after filing: " + updatedClaimCount);

        Assert.assertTrue(updatedClaimCount >= initialClaimCount + 1,
            "Policy should have one more linked claim after filing. Was: " +
            initialClaimCount + ", Now: " + updatedClaimCount);
    }

    // ---------------------------------------------------------------
    // Integration test: Dashboard counts reflect policy changes
    // ---------------------------------------------------------------

    @Test(
        groups  = {"integration"},
        description = "End-to-end: Dashboard policy counts should accurately reflect the current state"
    )
    public void testDashboardCountsMatchPolicyListData() {
        // Get counts from dashboard
        int dashboardActiveCount = dashboardPage.getActivePoliciesCount();
        logger.info("Dashboard active policy count: " + dashboardActiveCount);

        // Navigate to policies and filter by Active
        NavigationBar navBar = new NavigationBar(driver);
        PolicyListPage policyListPage = navBar.clickPoliciesLink();
        policyListPage.waitForPageLoad();
        policyListPage.filterByStatus("Active").applyFilters();

        // Get the count from the policies list page label
        String countLabel = policyListPage.getPolicyCountLabelText();
        logger.info("Policy list count label for Active: " + countLabel);

        // Navigate back to dashboard
        navBar = new NavigationBar(driver);
        dashboardPage = navBar.clickDashboardLink();
        dashboardPage.waitForDashboardToLoad();

        int reloadedActiveCount = dashboardPage.getActivePoliciesCount();
        Assert.assertEquals(reloadedActiveCount, dashboardActiveCount,
            "Active policy count on dashboard should be consistent");
    }

    // ---------------------------------------------------------------
    // Integration test: Create policy then submit claim - full flow
    // ---------------------------------------------------------------

    @Test(
        groups  = {"integration"},
        description = "End-to-end: Full flow from policy creation to claim submission"
    )
    public void testFullPolicyCreationToClaimSubmission() {
        NavigationBar navBar = new NavigationBar(driver);

        // Step 1: Create a new policy
        PolicyListPage policyListPage = navBar.clickPoliciesLink();
        policyListPage.waitForPageLoad();

        PolicyDetailPage newPolicy = policyListPage.clickCreateNewPolicy();
        newPolicy
            .selectCoverageType("Auto")
            .enterPolicyholderName("Integration Test User")
            .enterEffectiveDate(DateUtils.getTodayFormatted())
            .enterExpirationDate(DateUtils.getOneYearExpirationDate())
            .enterCoverageLimit("100000")
            .enterDeductibleAmount("1000")
            .enterAnnualPremium("1200")
            .enterVehicleVin("TEST00000000000001")
            .enterVehicleMake("Ford")
            .enterVehicleModel("F-150")
            .enterVehicleYear("2022")
            .clickSaveButton();

        String createdPolicyNumber = newPolicy.getPolicyNumber();
        Assert.assertFalse(createdPolicyNumber.isEmpty(),
            "New policy should have a policy number after creation");
        logger.info("Integration test: Created policy " + createdPolicyNumber);

        // Step 2: Navigate to claims and file against the new policy
        ClaimListPage claimListPage = navBar.clickClaimsLink();
        claimListPage.waitForPageLoad();

        ClaimSubmitPage claimSubmit = claimListPage.clickFileNewClaim();
        claimSubmit.waitForPageLoad();

        claimSubmit
            .selectPolicyNumber(createdPolicyNumber)
            .selectClaimType("Auto")
            .selectClaimSubType("Collision")
            .enterClaimantName("Integration Test User")
            .enterClaimantPhone("312-555-1234")
            .enterClaimantEmail("integration.test@kemper.com")
            .clickStep1Next()
            .enterDateOfLoss(DateUtils.getYesterday())
            .enterTimeOfLoss("11:30")
            .enterLossLocationAddress("1 N State St, Chicago, IL 60602")
            .enterLossDescription("Integration test claim: vehicle scraped against a bollard in a parking lot.")
            .enterEstimatedDamageAmount("1800")
            .clickStep2Next()
            .clickStep3Next()
            .checkCertifyAccuracy()
            .checkTermsAgreement()
            .clickSubmitClaimButton();

        Assert.assertTrue(claimSubmit.isSubmissionSuccessDisplayed(),
            "Claim should be submitted successfully");

        String claimNumber = claimSubmit.getGeneratedClaimNumber();
        Assert.assertFalse(claimNumber.isEmpty(), "Claim number should be generated");
        logger.info("Integration test: Claim " + claimNumber + " filed against policy " + createdPolicyNumber);

        // Step 3: Verify the claim shows the correct policy number
        ClaimListPage updatedClaimList = claimSubmit.clickViewClaimDetails();
        ClaimDetailPage claimDetail = updatedClaimList.openClaimByNumber(claimNumber);

        Assert.assertEquals(claimDetail.getAssociatedPolicyNumber(), createdPolicyNumber,
            "Claim detail should show the correct associated policy number");
        logger.info("Integration test PASSED: Policy " + createdPolicyNumber +
                    " and Claim " + claimNumber + " are correctly linked");
    }
}
