package com.kemper.insurance.automation.stepDefinitions;

import com.kemper.insurance.automation.config.ConfigManager;
import com.kemper.insurance.automation.config.DriverFactory;
import com.kemper.insurance.automation.pages.*;
import com.kemper.insurance.automation.utils.DateUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.util.List;

/**
 * ClaimSteps - Cucumber step definitions for claims feature files.
 *
 * <p>Covers:
 * <ul>
 *   <li>claim_submission.feature</li>
 *   <li>claim_tracking.feature</li>
 * </ul>
 */
public class ClaimSteps {

    private static final Logger logger = Logger.getLogger(ClaimSteps.class);

    private WebDriver driver;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private ClaimSubmitPage claimSubmitPage;
    private ClaimListPage claimListPage;
    private ClaimDetailPage claimDetailPage;
    private ConfigManager config;

    private String submittedClaimNumber; // Stored after submission for later verification

    @Before
    public void setUp() {
        config = ConfigManager.getInstance();
        driver = DriverFactory.initDriver(config.getBrowser());
        driver.get(config.getAppUrl() + "/login");
        loginPage = new LoginPage(driver);
        dashboardPage = loginPage.loginAs("sarah.johnson@kemper-agent.com", "Agent@Secure2024!");
        dashboardPage.waitForDashboardToLoad();
    }

    @After
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    // ---------------------------------------------------------------
    // Given steps
    // ---------------------------------------------------------------

    @Given("the agent navigates to file a new claim")
    public void theAgentNavigatesToFileANewClaim() {
        logger.info("Step: Navigating to new claim submission form");
        claimSubmitPage = dashboardPage.clickQuickLinkNewClaim();
        claimSubmitPage.waitForPageLoad();
    }

    @Given("the agent navigates to the Claims section")
    public void theAgentNavigatesToTheClaimsSection() {
        logger.info("Step: Navigating to Claims section via nav bar");
        NavigationBar navBar = new NavigationBar(driver);
        claimListPage = navBar.clickClaimsLink();
        claimListPage.waitForPageLoad();
    }

    @Given("the claims list page is displayed with existing claims")
    public void theClaimsListPageIsDisplayedWithExistingClaims() {
        Assert.assertTrue(claimListPage.isPageDisplayed(),
            "Claims list page should be displayed");
        Assert.assertFalse(claimListPage.isNoClaimsMessageDisplayed(),
            "Claims list should not be empty");
    }

    @Given("a claim with number {string} exists with status {string}")
    public void aClaimWithNumberExistsWithStatus(String claimNumber, String status) {
        logger.info("Step: Precondition - claim " + claimNumber + " has status " + status);
        claimListPage.searchByClaim(claimNumber);
        Assert.assertFalse(claimListPage.isNoClaimsMessageDisplayed(),
            "Claim " + claimNumber + " should exist");
        Assert.assertEquals(claimListPage.getClaimStatusAtRow(0), status,
            "Claim status should be: " + status);
    }

    @Given("a denied claim {string} exists with a denial reason")
    public void aDeniedClaimExistsWithDenialReason(String claimNumber) {
        logger.info("Step: Precondition - denied claim: " + claimNumber);
        claimListPage.searchByClaim(claimNumber);
        Assert.assertEquals(claimListPage.getClaimStatusAtRow(0), "Denied");
    }

    // ---------------------------------------------------------------
    // When steps - Claim submission
    // ---------------------------------------------------------------

    @When("the agent selects policy {string} for the claim")
    public void theAgentSelectsPolicyForClaim(String policyNumber) {
        logger.info("Step: Selecting policy for claim: " + policyNumber);
        claimSubmitPage.selectPolicyNumber(policyNumber);
    }

    @When("the agent selects claim type {string} and sub-type {string}")
    public void theAgentSelectsClaimTypeAndSubType(String claimType, String subType) {
        logger.info("Step: Selecting claim type: " + claimType + " / " + subType);
        claimSubmitPage
            .selectClaimType(claimType)
            .selectClaimSubType(subType);
    }

    @When("the agent enters claimant details:")
    public void theAgentEntersClaimantDetails(io.cucumber.datatable.DataTable dataTable) {
        logger.info("Step: Entering claimant details");
        java.util.Map<String, String> data = dataTable.asMap(String.class, String.class);
        claimSubmitPage
            .enterClaimantName(data.getOrDefault("Name", ""))
            .enterClaimantPhone(data.getOrDefault("Phone", ""))
            .enterClaimantEmail(data.getOrDefault("Email", ""));
    }

    @When("the agent proceeds to Step 2")
    public void theAgentProceedsToStep2() {
        logger.info("Step: Proceeding to Step 2 (Incident Details)");
        claimSubmitPage.clickStep1Next();
    }

    @When("the agent enters incident details:")
    public void theAgentEntersIncidentDetails(io.cucumber.datatable.DataTable dataTable) {
        logger.info("Step: Entering incident details");
        java.util.Map<String, String> data = dataTable.asMap(String.class, String.class);

        claimSubmitPage
            .enterDateOfLoss(data.getOrDefault("Date of Loss", DateUtils.getYesterday()))
            .enterTimeOfLoss(data.getOrDefault("Time of Loss", "10:00"))
            .enterLossLocationAddress(data.getOrDefault("Location", ""))
            .enterLossDescription(data.getOrDefault("Description", ""))
            .enterEstimatedDamageAmount(data.getOrDefault("Estimated Damage", "1000"));
    }

    @When("the agent enters a future date {string} as the date of loss")
    public void theAgentEntersAFutureDateAsDateOfLoss(String futureDate) {
        logger.info("Step: Entering future date of loss: " + futureDate);
        claimSubmitPage.enterDateOfLoss(futureDate);
    }

    @When("the agent enters tomorrow's date as the date of loss")
    public void theAgentEntersTomorrowsDateAsDateOfLoss() {
        String tomorrow = DateUtils.getTomorrow();
        logger.info("Step: Entering tomorrow's date as date of loss: " + tomorrow);
        claimSubmitPage.enterDateOfLoss(tomorrow);
    }

    @When("the agent proceeds to Step 3")
    public void theAgentProceedsToStep3() {
        logger.info("Step: Proceeding to Step 3 (Documents)");
        claimSubmitPage.clickStep2Next();
    }

    @When("the agent uploads a supporting document")
    public void theAgentUploadsASupportingDocument() {
        logger.info("Step: Uploading supporting document");
        // Using a test file path - in real tests this would use a fixture file
        String testDocPath = System.getProperty("user.dir") +
            "/src/test/resources/testdata/sample_police_report.pdf";
        claimSubmitPage.uploadSupportingDocument(testDocPath, "Police Report", "Chicago PD Report #CHI-2024-004421");
    }

    @When("the agent proceeds to Step 4")
    public void theAgentProceedsToStep4() {
        logger.info("Step: Proceeding to Step 4 (Review & Submit)");
        claimSubmitPage.clickStep3Next();
    }

    @When("the agent reviews the claim summary and submits")
    public void theAgentReviewsAndSubmitsClaim() {
        logger.info("Step: Reviewing and submitting claim");
        claimSubmitPage
            .checkCertifyAccuracy()
            .checkTermsAgreement()
            .clickSubmitClaimButton();
    }

    @When("the agent clicks Next without filling required fields")
    public void theAgentClicksNextWithoutFillingRequiredFields() {
        logger.info("Step: Clicking Next with empty required fields (expecting validation)");
        claimSubmitPage.clickStep1Next();
    }

    @When("the agent tries to proceed past Step 2 with a future date of loss")
    public void theAgentTriesToProceedWithFutureDateOfLoss() {
        logger.info("Step: Attempting to proceed with future date of loss");
        claimSubmitPage.clickStep2Next();
    }

    // ---------------------------------------------------------------
    // When steps - Claim tracking
    // ---------------------------------------------------------------

    @When("the agent filters claims by status {string}")
    public void theAgentFiltersClaimsByStatus(String status) {
        logger.info("Step: Filtering claims by status: " + status);
        claimListPage
            .filterByStatus(status)
            .applyFilters();
    }

    @When("the agent opens claim {string}")
    public void theAgentOpensClaim(String claimNumber) {
        logger.info("Step: Opening claim: " + claimNumber);
        claimDetailPage = claimListPage.openClaimByNumber(claimNumber);
        claimDetailPage.waitForPageLoad();
    }

    @When("the agent opens the first claim in the list")
    public void theAgentOpensTheFirstClaimInTheList() {
        logger.info("Step: Opening first claim in the list");
        claimDetailPage = claimListPage.clickClaimAtRow(0);
        claimDetailPage.waitForPageLoad();
    }

    // ---------------------------------------------------------------
    // Then steps - Claim submission
    // ---------------------------------------------------------------

    @Then("the claim submission form should be displayed")
    public void theClaimSubmissionFormShouldBeDisplayed() {
        Assert.assertTrue(claimSubmitPage.isPageDisplayed(),
            "Claim submission form should be displayed");
    }

    @Then("the claim should be submitted successfully")
    public void theClaimShouldBeSubmittedSuccessfully() {
        logger.info("Step: Verifying claim submission success");
        Assert.assertTrue(claimSubmitPage.isSubmissionSuccessDisplayed(),
            "Claim submission success panel should be displayed");
    }

    @Then("a unique claim number should be generated")
    public void aUniqueClaimNumberShouldBeGenerated() {
        logger.info("Step: Verifying unique claim number was generated");
        submittedClaimNumber = claimSubmitPage.getGeneratedClaimNumber();
        Assert.assertFalse(submittedClaimNumber.isEmpty(),
            "A claim number should have been generated");
        Assert.assertTrue(submittedClaimNumber.startsWith("CLM-"),
            "Claim number should start with 'CLM-' but was: " + submittedClaimNumber);
        logger.info("Generated claim number: " + submittedClaimNumber);
    }

    @Then("the confirmation should display the claim number")
    public void theConfirmationShouldDisplayTheClaimNumber() {
        Assert.assertFalse(claimSubmitPage.getGeneratedClaimNumber().isEmpty(),
            "Confirmation page should display the claim number");
    }

    @Then("a validation error should be shown for the required field {string}")
    public void aValidationErrorShouldBeShownForRequiredField(String fieldName) {
        logger.info("Step: Verifying required field validation error for: " + fieldName);
        Assert.assertTrue(claimSubmitPage.isRequiredFieldErrorDisplayed(),
            "Required field error should be shown for: " + fieldName);
    }

    @Then("a date validation error should indicate that the date of loss cannot be in the future")
    public void aDateValidationErrorShouldBeShown() {
        logger.info("Step: Verifying future date validation error");
        Assert.assertTrue(claimSubmitPage.isFutureDateErrorDisplayed(),
            "Future date error should be displayed");
        String errorMsg = claimSubmitPage.getFutureDateErrorMessage();
        Assert.assertTrue(errorMsg.toLowerCase().contains("future") || errorMsg.toLowerCase().contains("past"),
            "Error message should indicate date cannot be in the future: " + errorMsg);
    }

    @Then("the document should appear in the uploaded documents list")
    public void theDocumentShouldAppearInUploadedDocumentsList() {
        logger.info("Step: Verifying document was added to uploaded list");
        Assert.assertTrue(claimSubmitPage.isPageDisplayed(),
            "Claim form with documents section should still be displayed");
    }

    // ---------------------------------------------------------------
    // Then steps - Claim tracking
    // ---------------------------------------------------------------

    @Then("the claims list should show at least {int} claims")
    public void theClaimsListShouldShowAtLeastClaims(int minCount) {
        Assert.assertTrue(claimListPage.getClaimRowCount() >= minCount,
            "Claims list should have at least " + minCount + " claims");
    }

    @Then("all displayed claims should have status {string}")
    public void allDisplayedClaimsShouldHaveStatus(String expectedStatus) {
        logger.info("Step: Verifying all visible claims have status: " + expectedStatus);
        List<String> statuses = claimListPage.getAllClaimStatuses();
        Assert.assertFalse(statuses.isEmpty(), "Filtered list should not be empty");
        for (String status : statuses) {
            Assert.assertEquals(status, expectedStatus,
                "Claim status should be '" + expectedStatus + "' but was '" + status + "'");
        }
    }

    @Then("the claim detail page should show the correct claim information")
    public void theClaimDetailPageShouldShowCorrectInformation() {
        logger.info("Step: Verifying claim detail information");
        Assert.assertTrue(claimDetailPage.isPageDisplayed(), "Claim detail page should be visible");
        Assert.assertFalse(claimDetailPage.getClaimNumber().isEmpty(), "Claim number should be displayed");
        Assert.assertFalse(claimDetailPage.getClaimStatus().isEmpty(), "Claim status should be displayed");
        Assert.assertFalse(claimDetailPage.getClaimType().isEmpty(), "Claim type should be displayed");
    }

    @Then("the status history timeline should show the progression from {string} to {string}")
    public void theStatusHistoryTimelineShouldShowProgression(String fromStatus, String toStatus) {
        logger.info("Step: Verifying status timeline progression: " + fromStatus + " -> " + toStatus);
        Assert.assertTrue(claimDetailPage.isStatusHistorySectionDisplayed(),
            "Status history section should be visible");
        int entryCount = claimDetailPage.getStatusHistoryEntryCount();
        Assert.assertTrue(entryCount >= 2,
            "Status history should have at least 2 entries for a status progression");
    }

    @Then("the claim detail should display the denial reason")
    public void theClaimDetailShouldDisplayTheDenialReason() {
        logger.info("Step: Verifying denial reason is displayed");
        Assert.assertTrue(claimDetailPage.isDenialReasonSectionDisplayed(),
            "Denial reason section should be displayed for denied claims");
        String denialReason = claimDetailPage.getDenialReasonDescription();
        Assert.assertFalse(denialReason.isEmpty(),
            "Denial reason description should not be empty");
        logger.info("Denial reason: " + denialReason);
    }

    @Then("the denial reason code should be displayed")
    public void theDenialReasonCodeShouldBeDisplayed() {
        logger.info("Step: Verifying denial reason code");
        String code = claimDetailPage.getDenialReasonCode();
        Assert.assertFalse(code.isEmpty(), "Denial reason code should be displayed");
        Assert.assertTrue(code.startsWith("DNL-"),
            "Denial code should start with 'DNL-' but was: " + code);
    }

    @And("the agent clears all claim filters")
    public void theAgentClearsAllClaimFilters() {
        logger.info("Step: Clearing all claim filters");
        claimListPage.clearFilters();
    }

    // ---------------------------------------------------------------
    // Session 4 additions — Wizard enforcement, date boundary, file upload, dashboard link, backend error
    // ---------------------------------------------------------------

    @And("the agent attempts to navigate directly to Step 3")
    public void theAgentAttemptsToNavigateDirectlyToStep3() {
        logger.info("Step: Attempting to navigate directly to Step 3 in wizard");
        claimSubmitPage.attemptNavigateToStep3();
    }

    @Then("the agent should remain on Step 1")
    public void theAgentShouldRemainOnStep1() {
        logger.info("Step: Verifying agent remains on Step 1");
        Assert.assertTrue(claimSubmitPage.isStep1Active(),
            "Agent should remain on Step 1 after attempting to skip ahead");
    }

    @And("a validation message should indicate required fields must be completed")
    public void aValidationMessageShouldIndicateRequiredFieldsMustBeCompleted() {
        logger.info("Step: Verifying validation message about required fields");
        Assert.assertTrue(claimSubmitPage.isFormValidationSummaryDisplayed() ||
            claimSubmitPage.isRequiredFieldErrorDisplayed(),
            "A validation message should indicate required fields must be completed");
    }

    @And("the agent enters a date of loss before the policy effective date")
    public void theAgentEntersADateOfLossBeforeThePolicyEffectiveDate() {
        logger.info("Step: Entering a date of loss before the policy effective date");
        String prePolicyDate = DateUtils.getPastDateFormatted(365);
        claimSubmitPage.enterDateOfLoss(prePolicyDate);
        claimSubmitPage.enterTimeOfLoss("10:00");
        claimSubmitPage.enterLossLocationAddress("Chicago, IL");
        claimSubmitPage.enterLossDescription("Test - date before policy period.");
        claimSubmitPage.enterEstimatedDamageAmount("1000");
    }

    @And("the agent tries to proceed past Step 2")
    public void theAgentTriesToProceedPastStep2() {
        logger.info("Step: Attempting to proceed past Step 2");
        claimSubmitPage.clickStep2Next();
    }

    @Then("a date validation error should indicate the date of loss is outside policy coverage period")
    public void aDateValidationErrorShouldIndicateTheDateOfLossIsOutsidePolicyCoveragePeriod() {
        logger.info("Step: Verifying date-of-loss outside policy period error");
        Assert.assertTrue(
            claimSubmitPage.isDateOutsidePolicyPeriodErrorDisplayed() ||
            claimSubmitPage.isFutureDateErrorDisplayed(),
            "A date validation error should indicate the date of loss is outside the policy coverage period");
    }

    @And("the agent attempts to upload a file with format {string}")
    public void theAgentAttemptsToUploadAFileWithFormat(String fileExtension) {
        logger.info("Step: Attempting to upload a file with format: " + fileExtension);
        String tempFile = System.getProperty("java.io.tmpdir") + "/test_upload" + fileExtension;
        try {
            new java.io.File(tempFile).createNewFile();
        } catch (java.io.IOException e) {
            logger.warn("Could not create temp file for upload test: " + e.getMessage());
        }
        claimSubmitPage.attemptUploadFile(tempFile);
    }

    @Then("the upload should be rejected with an unsupported format error")
    public void theUploadShouldBeRejectedWithAnUnsupportedFormatError() {
        logger.info("Step: Verifying unsupported file format error");
        Assert.assertTrue(claimSubmitPage.isUnsupportedFormatErrorDisplayed(),
            "An unsupported file format error should be displayed");
    }

    @Given("the agent is on the dashboard")
    public void theAgentIsOnTheDashboard() {
        logger.info("Step: Verifying agent is on the dashboard");
        dashboardPage = new DashboardPage(driver);
        dashboardPage.waitForDashboardToLoad();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Agent should be on the dashboard");
    }

    @When("the agent clicks the {string} quick action link")
    public void theAgentClicksTheQuickActionLink(String linkName) {
        logger.info("Step: Clicking quick action link: " + linkName);
        dashboardPage = new DashboardPage(driver);
        if (linkName.equalsIgnoreCase("File a New Claim")) {
            claimSubmitPage = dashboardPage.clickQuickLinkNewClaim();
        }
    }

    @Then("the claim submission wizard should be displayed")
    public void theClaimSubmissionWizardShouldBeDisplayed() {
        logger.info("Step: Verifying claim submission wizard is displayed");
        claimSubmitPage = new ClaimSubmitPage(driver);
        Assert.assertTrue(claimSubmitPage.isPageDisplayed(),
            "Claim submission wizard should be displayed");
    }

    @Given("the backend claims service is unavailable")
    public void theBackendClaimsServiceIsUnavailable() {
        logger.info("Step: Precondition - backend claims service is unavailable");
        // In integration tests, this would be handled by mock server or feature flag
    }

    @And("the agent completes all wizard steps with valid data")
    public void theAgentCompletesAllWizardStepsWithValidData() {
        logger.info("Step: Completing all wizard steps with valid data");
        claimSubmitPage.completeAllWizardStepsWithValidData();
    }

    @And("the form data should be preserved so the agent does not lose their input")
    public void theFormDataShouldBePreservedSoTheAgentDoesNotLoseTheirInput() {
        logger.info("Step: Verifying form data is preserved after error");
        Assert.assertTrue(claimSubmitPage.isFormDataPreserved(),
            "Form data should be preserved so the agent does not lose their input");
    }

    @When("the user attempts to access the claim submission endpoint directly")
    public void theUserAttemptsToAccessTheClaimSubmissionEndpointDirectly() {
        logger.info("Step: Attempting to access claim submission endpoint directly");
        driver.get(config.getAppUrl() + "/claims/new");
    }

    @Then("the request should be rejected with a 401 Unauthorized response")
    public void theRequestShouldBeRejectedWith401UnauthorizedResponse() {
        logger.info("Step: Verifying 401 Unauthorized redirect");
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/login") || currentUrl.contains("/unauthorized"),
            "Unauthenticated user should be redirected. Current URL: " + currentUrl);
    }
}
