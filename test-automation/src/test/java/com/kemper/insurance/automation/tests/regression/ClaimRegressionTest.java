package com.kemper.insurance.automation.tests.regression;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.models.ClaimTestData;
import com.kemper.insurance.automation.models.PolicyTestData;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.*;
import com.kemper.insurance.automation.utils.DateUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * ClaimRegressionTest - Regression test suite for the Kemper Insurance claims module.
 *
 * <p>Covers claim submission, tracking, and detail view tests.
 * Requirement coverage: FR-003 (Claim Submission)
 */
public class ClaimRegressionTest extends BaseTest {

    private DashboardPage dashboardPage;
    private ClaimListPage claimListPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndNavigateToClaims() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();
        NavigationBar navBar = new NavigationBar(driver);
        claimListPage = navBar.clickClaimsLink();
        claimListPage.waitForPageLoad();
    }

    // ---------------------------------------------------------------
    // Claim list tests
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim"},
        description = "FR-003-AC-001: Claims list should display all claims"
    )
    public void testViewAllClaims() {
        Assert.assertTrue(claimListPage.isPageDisplayed(), "Claims list should be displayed");
        int rowCount = claimListPage.getClaimRowCount();
        Assert.assertTrue(rowCount > 0, "Claims list should have at least one claim");
        logger.info("Total claims visible: " + rowCount);
    }

    @Test(
        groups  = {"regression", "claim"},
        description = "Filter claims by Open status should show only open claims"
    )
    public void testFilterClaimsByOpenStatus() {
        claimListPage.filterByStatus("Open").applyFilters();

        List<String> statuses = claimListPage.getAllClaimStatuses();
        if (!statuses.isEmpty()) {
            for (String status : statuses) {
                Assert.assertEquals(status, "Open",
                    "All filtered claims should have 'Open' status, but was: " + status);
            }
        }
        logger.info("Open claims found: " + statuses.size());
    }

    @Test(
        groups  = {"regression", "claim"},
        description = "Filter claims by Denied status should show only denied claims"
    )
    public void testFilterClaimsByDeniedStatus() {
        claimListPage.filterByStatus("Denied").applyFilters();

        List<String> statuses = claimListPage.getAllClaimStatuses();
        for (String status : statuses) {
            Assert.assertEquals(status, "Denied",
                "All filtered claims should be Denied, but was: " + status);
        }
    }

    // ---------------------------------------------------------------
    // Claim submission tests
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim"},
        description = "FR-003-AC-002: Submit a new auto insurance claim successfully"
    )
    public void testSubmitNewAutoClaimSuccess() {
        ClaimSubmitPage submitPage = claimListPage.clickFileNewClaim();
        submitPage.waitForPageLoad();

        submitPage
            .selectPolicyNumber(PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber())
            .selectClaimType("Auto")
            .selectClaimSubType("Collision")
            .enterClaimantName("Michael Chen")
            .enterClaimantPhone("773-555-0202")
            .enterClaimantEmail("michael.chen@gmail.com")
            .clickStep1Next()
            .enterDateOfLoss(DateUtils.getYesterday())
            .enterTimeOfLoss("14:35")
            .enterLossLocationAddress("Michigan Ave & E Wacker Dr, Chicago, IL 60601")
            .enterLossDescription("Vehicle was rear-ended at a stoplight on Michigan Ave. " +
                                  "Significant damage to rear bumper and trunk.")
            .enterEstimatedDamageAmount("4500")
            .clickStep2Next()
            .clickStep3Next()
            .checkCertifyAccuracy()
            .checkTermsAgreement()
            .clickSubmitClaimButton();

        Assert.assertTrue(submitPage.isSubmissionSuccessDisplayed(),
            "Claim submission success panel should be displayed");

        String claimNumber = submitPage.getGeneratedClaimNumber();
        Assert.assertFalse(claimNumber.isEmpty(), "A claim number should be generated");
        Assert.assertTrue(claimNumber.startsWith("CLM-"),
            "Claim number should start with 'CLM-' but was: " + claimNumber);
        logger.info("New auto claim submitted: " + claimNumber);
    }

    @Test(
        groups  = {"regression", "claim"},
        description = "FR-003-AC-003: Submit a new home insurance claim successfully"
    )
    public void testSubmitNewHomeClaimSuccess() {
        ClaimSubmitPage submitPage = claimListPage.clickFileNewClaim();
        submitPage.waitForPageLoad();

        submitPage
            .selectPolicyNumber(PolicyTestData.ACTIVE_HOME_POLICY.getPolicyNumber())
            .selectClaimType("Home")
            .selectClaimSubType("Water Damage")
            .enterClaimantName("Patricia Nguyen")
            .enterClaimantPhone("312-555-0303")
            .enterClaimantEmail("patricia.nguyen@email.com")
            .clickStep1Next()
            .enterDateOfLoss(DateUtils.getPastDateFormatted(10))
            .enterTimeOfLoss("02:00")
            .enterLossLocationAddress("1822 W Belmont Ave, Chicago, IL 60657")
            .enterLossDescription("Burst pipe in the second floor bathroom caused water damage to ceiling " +
                                  "and walls in the master bedroom.")
            .enterEstimatedDamageAmount("18500")
            .clickStep2Next()
            .clickStep3Next()
            .checkCertifyAccuracy()
            .checkTermsAgreement()
            .clickSubmitClaimButton();

        Assert.assertTrue(submitPage.isSubmissionSuccessDisplayed(),
            "Home claim submission should be successful");

        String claimNumber = submitPage.getGeneratedClaimNumber();
        Assert.assertFalse(claimNumber.isEmpty(), "Claim number should be assigned");
        logger.info("New home claim submitted: " + claimNumber);
    }

    // ---------------------------------------------------------------
    // Claim form validation tests
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim"},
        description = "FR-003-AC-004: Required fields validation - clicking Next with empty form"
    )
    public void testClaimFormValidationRequiredFields() {
        ClaimSubmitPage submitPage = claimListPage.clickFileNewClaim();
        submitPage.waitForPageLoad();

        // Try to proceed without filling required fields
        submitPage.clickStep1Next();

        Assert.assertTrue(submitPage.isRequiredFieldErrorDisplayed(),
            "Required field validation error should appear when submitting empty Step 1 form");
    }

    @Test(
        groups  = {"regression", "claim"},
        description = "FR-003-AC-005: Date of loss cannot be a future date"
    )
    public void testClaimDateOfLossCannotBeFutureDate() {
        ClaimSubmitPage submitPage = claimListPage.clickFileNewClaim();
        submitPage.waitForPageLoad();

        // Fill Step 1 with valid data
        submitPage
            .selectPolicyNumber(PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber())
            .selectClaimType("Auto")
            .selectClaimSubType("Collision")
            .enterClaimantName("Test User")
            .enterClaimantPhone("312-555-9999")
            .enterClaimantEmail("test@test.com")
            .clickStep1Next();

        // Enter a future date as date of loss
        String futureDate = DateUtils.getTomorrow();
        submitPage.enterDateOfLoss(futureDate);

        // Try to proceed to step 3
        submitPage.clickStep2Next();

        Assert.assertTrue(submitPage.isFutureDateErrorDisplayed(),
            "Future date error should be displayed when date of loss is in the future");

        String errorMsg = submitPage.getFutureDateErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
            "Future date error message should not be empty");
        logger.info("Future date validation error: " + errorMsg);
    }

    // ---------------------------------------------------------------
    // Claim detail tests
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim"},
        description = "View claim detail should show all claim information"
    )
    public void testViewClaimDetail() {
        ClaimDetailPage detailPage = claimListPage.openClaimByNumber(
            ClaimTestData.OPEN_AUTO_CLAIM.getClaimNumber()
        );

        Assert.assertTrue(detailPage.isPageDisplayed(), "Claim detail page should be visible");
        Assert.assertEquals(detailPage.getClaimNumber(),
            ClaimTestData.OPEN_AUTO_CLAIM.getClaimNumber(),
            "Claim number should match");
        Assert.assertEquals(detailPage.getClaimStatus(), "Open",
            "Claim status should be 'Open'");
        Assert.assertFalse(detailPage.getLossDescription().isEmpty(),
            "Loss description should be displayed");
    }

    @Test(
        groups  = {"regression", "claim"},
        description = "FR-003-AC-008: Denied claim should show denial reason"
    )
    public void testDeniedClaimShowsDenialReason() {
        ClaimDetailPage detailPage = claimListPage.openClaimByNumber(
            ClaimTestData.DENIED_AUTO_CLAIM.getClaimNumber()
        );

        Assert.assertEquals(detailPage.getClaimStatus(), "Denied",
            "Claim should have 'Denied' status");

        Assert.assertTrue(detailPage.isDenialReasonSectionDisplayed(),
            "Denial reason section should be visible for denied claims");

        String denialCode = detailPage.getDenialReasonCode();
        Assert.assertFalse(denialCode.isEmpty(), "Denial reason code should be displayed");
        Assert.assertTrue(denialCode.startsWith("DNL-"),
            "Denial code should start with 'DNL-' prefix");

        String denialDescription = detailPage.getDenialReasonDescription();
        Assert.assertFalse(denialDescription.isEmpty(),
            "Denial reason description should not be empty");
        logger.info("Denial reason: [" + denialCode + "] " + denialDescription);
    }

    @Test(
        groups  = {"regression", "claim"},
        description = "Claim status history timeline should show status progression"
    )
    public void testClaimStatusHistoryTimeline() {
        ClaimDetailPage detailPage = claimListPage.openClaimByNumber(
            ClaimTestData.APPROVED_HOME_CLAIM.getClaimNumber()
        );

        Assert.assertTrue(detailPage.isStatusHistorySectionDisplayed(),
            "Status history timeline should be visible");

        int historyEntries = detailPage.getStatusHistoryEntryCount();
        Assert.assertTrue(historyEntries >= 2,
            "An approved claim should have at least 2 status history entries (Submitted -> Approved)");
        logger.info("Status history entries for approved claim: " + historyEntries);
    }
}
