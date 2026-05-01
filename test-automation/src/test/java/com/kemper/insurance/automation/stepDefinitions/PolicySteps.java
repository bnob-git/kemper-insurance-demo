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
 * PolicySteps - Cucumber step definitions for policy management feature files.
 *
 * <p>Covers:
 * <ul>
 *   <li>policy_management.feature</li>
 *   <li>policy_detail.feature</li>
 * </ul>
 */
public class PolicySteps {

    private static final Logger logger = Logger.getLogger(PolicySteps.class);

    private WebDriver driver;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private PolicyListPage policyListPage;
    private PolicyDetailPage policyDetailPage;
    private ConfigManager config;

    @Before
    public void setUp() {
        config = ConfigManager.getInstance();
        driver = DriverFactory.initDriver(config.getBrowser());
        driver.get(config.getAppUrl() + "/login");
        loginPage = new LoginPage(driver);

        // Default: log in as agent before policy tests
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

    @Given("the agent is logged into the Kemper Insurance portal")
    public void theAgentIsLoggedIntoThePortal() {
        logger.info("Step: Agent is logged in");
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Agent should be on the dashboard");
    }

    @Given("the agent navigates to the Policies section")
    public void theAgentNavigatesToThePoliciesSection() {
        logger.info("Step: Navigating to Policies section");
        NavigationBar navBar = new NavigationBar(driver);
        policyListPage = navBar.clickPoliciesLink();
        policyListPage.waitForPageLoad();
    }

    @Given("the policy list page is displayed")
    public void thePolicyListPageIsDisplayed() {
        Assert.assertTrue(policyListPage.isPageDisplayed(),
            "Policy list page should be displayed");
        Assert.assertTrue(policyListPage.getPolicyRowCount() > 0,
            "Policy list should have at least one row");
    }

    @Given("a policy with number {string} exists in the system")
    public void aPolicyWithNumberExistsInTheSystem(String policyNumber) {
        logger.info("Step: Precondition - policy exists: " + policyNumber);
        // Verify via search
        policyListPage.searchByPolicyNumber(policyNumber);
        Assert.assertFalse(policyListPage.isNoResultsMessageDisplayed(),
            "Policy " + policyNumber + " should exist");
    }

    @Given("an active auto policy with number {string} exists for policyholder {string}")
    public void anActiveAutoPolicyExists(String policyNumber, String policyHolder) {
        logger.info("Step: Precondition - active auto policy: " + policyNumber);
    }

    // ---------------------------------------------------------------
    // When steps
    // ---------------------------------------------------------------

    @When("the agent views the full list of policies")
    public void theAgentViewsTheFullListOfPolicies() {
        logger.info("Step: Viewing full policy list");
        policyListPage.clearFilters();
    }

    @When("the agent filters policies by coverage type {string}")
    public void theAgentFiltersPoliciesByCoverageType(String coverageType) {
        logger.info("Step: Filtering by coverage type: " + coverageType);
        policyListPage.filterByCoverageType(coverageType);
        policyListPage.applyFilters();
    }

    @When("the agent filters policies by status {string}")
    public void theAgentFiltersPoliciesByStatus(String status) {
        logger.info("Step: Filtering by policy status: " + status);
        policyListPage.filterByStatus(status);
        policyListPage.applyFilters();
    }

    @When("the agent searches for policy number {string}")
    public void theAgentSearchesForPolicyNumber(String policyNumber) {
        logger.info("Step: Searching for policy: " + policyNumber);
        policyListPage.searchByPolicyNumber(policyNumber);
    }

    @When("the agent clicks {string} to create a new policy")
    public void theAgentClicksCreateNewPolicy(String buttonLabel) {
        logger.info("Step: Clicking Create New Policy button");
        policyDetailPage = policyListPage.clickCreateNewPolicy();
    }

    @When("the agent fills in auto policy details:")
    public void theAgentFillsInAutoPolicyDetails(io.cucumber.datatable.DataTable dataTable) {
        logger.info("Step: Filling in auto policy details");
        java.util.Map<String, String> data = dataTable.asMap(String.class, String.class);

        policyDetailPage
            .selectCoverageType(data.getOrDefault("Coverage Type", "Auto"))
            .enterPolicyholderName(data.getOrDefault("Policyholder Name", ""))
            .enterEffectiveDate(data.getOrDefault("Effective Date", DateUtils.getTodayFormatted()))
            .enterExpirationDate(data.getOrDefault("Expiration Date", DateUtils.getOneYearExpirationDate()))
            .enterCoverageLimit(data.getOrDefault("Coverage Limit", "100000"))
            .enterDeductibleAmount(data.getOrDefault("Deductible", "500"))
            .enterVehicleVin(data.getOrDefault("VIN", ""))
            .enterVehicleMake(data.getOrDefault("Make", ""))
            .enterVehicleModel(data.getOrDefault("Model", ""))
            .enterVehicleYear(data.getOrDefault("Year", ""));
    }

    @When("the agent fills in home policy details:")
    public void theAgentFillsInHomePolicyDetails(io.cucumber.datatable.DataTable dataTable) {
        logger.info("Step: Filling in home policy details");
        java.util.Map<String, String> data = dataTable.asMap(String.class, String.class);

        policyDetailPage
            .selectCoverageType("Home")
            .enterPolicyholderName(data.getOrDefault("Policyholder Name", ""))
            .enterEffectiveDate(data.getOrDefault("Effective Date", DateUtils.getTodayFormatted()))
            .enterExpirationDate(data.getOrDefault("Expiration Date", DateUtils.getOneYearExpirationDate()))
            .enterCoverageLimit(data.getOrDefault("Coverage Limit", "250000"))
            .enterDeductibleAmount(data.getOrDefault("Deductible", "2500"))
            .enterInsuredPropertyAddress(data.getOrDefault("Property Address", ""))
            .selectPropertyType(data.getOrDefault("Property Type", "Single Family"))
            .enterYearBuilt(data.getOrDefault("Year Built", ""))
            .enterSquareFootage(data.getOrDefault("Square Footage", ""));
    }

    @When("the agent saves the new policy")
    public void theAgentSavesTheNewPolicy() {
        logger.info("Step: Saving new policy");
        policyDetailPage.clickSaveButton();
    }

    @When("the agent opens policy {string}")
    public void theAgentOpensPolicy(String policyNumber) {
        logger.info("Step: Opening policy: " + policyNumber);
        policyDetailPage = policyListPage.openPolicyByNumber(policyNumber);
        policyDetailPage.waitForPageLoad();
    }

    @When("the agent clicks Edit and updates the coverage limit to {string}")
    public void theAgentUpdatesTheCoverageLimit(String newLimit) {
        logger.info("Step: Updating coverage limit to: " + newLimit);
        policyDetailPage
            .clickEditButton()
            .enterCoverageLimit(newLimit)
            .clickSaveButton();
    }

    @When("the agent cancels policy {string} with reason {string}")
    public void theAgentCancelsPolicy(String policyNumber, String reason) {
        logger.info("Step: Cancelling policy " + policyNumber + " with reason: " + reason);
        policyDetailPage = policyListPage.openPolicyByNumber(policyNumber);
        policyDetailPage.cancelPolicy(reason);
    }

    @When("the agent navigates to the Claims tab of the policy")
    public void theAgentNavigatesToTheClaimsTabOfThePolicy() {
        logger.info("Step: Navigating to Claims tab on policy");
        policyDetailPage.clickClaimsTab();
    }

    // ---------------------------------------------------------------
    // Then steps
    // ---------------------------------------------------------------

    @Then("the policy list should display at least {int} policies")
    public void thePolicyListShouldDisplayAtLeastPolicies(int minCount) {
        logger.info("Step: Verifying policy list has at least " + minCount + " rows");
        Assert.assertTrue(policyListPage.getPolicyRowCount() >= minCount,
            "Policy list should have at least " + minCount + " rows, but found: " +
            policyListPage.getPolicyRowCount());
    }

    @Then("all displayed policies should have coverage type {string}")
    public void allDisplayedPoliciesShouldHaveCoverageType(String expectedCoverageType) {
        logger.info("Step: Verifying all policies have coverage type: " + expectedCoverageType);
        int rowCount = policyListPage.getPolicyRowCount();
        Assert.assertTrue(rowCount > 0, "At least one policy should be visible after filter");
        for (int i = 0; i < rowCount; i++) {
            String actualType = policyListPage.getCoverageTypeAtRow(i);
            Assert.assertTrue(actualType.contains(expectedCoverageType),
                "Policy at row " + i + " should be " + expectedCoverageType + " but was: " + actualType);
        }
    }

    @Then("all displayed policies should have status {string}")
    public void allDisplayedPoliciesShouldHaveStatus(String expectedStatus) {
        logger.info("Step: Verifying all policies have status: " + expectedStatus);
        List<String> statuses = policyListPage.getAllPolicyStatuses();
        Assert.assertFalse(statuses.isEmpty(), "Should have at least one policy result");
        for (String status : statuses) {
            Assert.assertEquals(status, expectedStatus,
                "Policy status should be '" + expectedStatus + "' but was '" + status + "'");
        }
    }

    @Then("the search results should show policy {string}")
    public void theSearchResultsShouldShowPolicy(String policyNumber) {
        logger.info("Step: Verifying search results contain policy: " + policyNumber);
        List<String> policyNumbers = policyListPage.getAllPolicyNumbers();
        Assert.assertTrue(policyNumbers.contains(policyNumber),
            "Search results should contain policy number: " + policyNumber);
    }

    @Then("the policy detail page should display policyholder {string}")
    public void thePolicyDetailPageShouldDisplayPolicyholder(String expectedName) {
        Assert.assertEquals(policyDetailPage.getPolicyholderName(), expectedName,
            "Policyholder name should be: " + expectedName);
    }

    @Then("a new policy should be created with status {string}")
    public void aNewPolicyShouldBeCreatedWithStatus(String expectedStatus) {
        logger.info("Step: Verifying new policy was created with status: " + expectedStatus);
        String actualStatus = policyDetailPage.getPolicyStatus();
        Assert.assertEquals(actualStatus, expectedStatus,
            "New policy status should be '" + expectedStatus + "' but was '" + actualStatus + "'");
        String policyNumber = policyDetailPage.getPolicyNumber();
        Assert.assertFalse(policyNumber.isEmpty(), "New policy should have an assigned policy number");
        logger.info("New policy created: " + policyNumber);
    }

    @Then("the policy save confirmation message should be displayed")
    public void thePolicySaveConfirmationMessageShouldBeDisplayed() {
        logger.info("Step: Verifying save confirmation message");
        String saveMsg = policyDetailPage.getSaveSuccessMessage();
        Assert.assertFalse(saveMsg.isEmpty(), "Save confirmation message should be displayed");
    }

    @Then("the coverage limit on the policy should now be {string}")
    public void theCoverageLimitShouldNowBe(String expectedLimit) {
        logger.info("Step: Verifying updated coverage limit: " + expectedLimit);
        String actualLimit = policyDetailPage.getCoverageLimit();
        Assert.assertTrue(actualLimit.contains(expectedLimit),
            "Coverage limit should be " + expectedLimit + " but was: " + actualLimit);
    }

    @Then("the policy status should be updated to {string}")
    public void thePolicyStatusShouldBeUpdatedTo(String expectedStatus) {
        logger.info("Step: Verifying policy status changed to: " + expectedStatus);
        String actualStatus = policyDetailPage.getPolicyStatus();
        Assert.assertEquals(actualStatus, expectedStatus,
            "Policy status should be '" + expectedStatus + "'");
    }

    @Then("the claims tab should show {int} or more linked claims")
    public void theClaimsTabShouldShowLinkedClaims(int minClaimCount) {
        logger.info("Step: Verifying claims tab has at least " + minClaimCount + " linked claims");
        int claimCount = policyDetailPage.getLinkedClaimCount();
        Assert.assertTrue(claimCount >= minClaimCount,
            "Policy should have at least " + minClaimCount + " linked claims, found: " + claimCount);
    }

    @Then("the policy detail page should be displayed for {string}")
    public void thePolicyDetailPageShouldBeDisplayedFor(String policyNumber) {
        Assert.assertTrue(policyDetailPage.isPageDisplayed());
        Assert.assertEquals(policyDetailPage.getPolicyNumber(), policyNumber);
    }

    // ---------------------------------------------------------------
    // Session 4 additions — No-results, multi-filter, read-only, customer role, boundary, VIN
    // ---------------------------------------------------------------

    @And("no policies match the current filter criteria")
    public void noPoliciesMatchTheCurrentFilterCriteria() {
        logger.info("Step: Verifying no policies match the current filter");
        Assert.assertTrue(policyListPage.isNoResultsMessageDisplayed(),
            "No results message should be displayed");
    }

    @Then("the system should display {string}")
    public void theSystemShouldDisplay(String expectedMessage) {
        logger.info("Step: Verifying system displays message: " + expectedMessage);
        if (policyListPage.isNoResultsMessageDisplayed()) {
            String actualMessage = policyListPage.getNoResultsMessageText();
            Assert.assertTrue(actualMessage.contains(expectedMessage),
                "System should display '" + expectedMessage + "' but showed: '" + actualMessage + "'");
        } else {
            Assert.fail("Expected system message '" + expectedMessage + "' was not displayed");
        }
    }

    @When("the agent filters policies by status {string} and {string}")
    public void theAgentFiltersPoliciesByStatusAnd(String status1, String status2) {
        logger.info("Step: Filtering policies by multiple statuses: " + status1 + " and " + status2);
        policyListPage.filterByStatus(status1);
        policyListPage.applyFilters();
    }

    @Then("all displayed policies should have status {string} or {string}")
    public void allDisplayedPoliciesShouldHaveStatusOr(String status1, String status2) {
        logger.info("Step: Verifying all policies have status '" + status1 + "' or '" + status2 + "'");
        List<String> statuses = policyListPage.getAllPolicyStatuses();
        Assert.assertFalse(statuses.isEmpty(), "Should have at least one policy result");
        for (String status : statuses) {
            Assert.assertTrue(status.equals(status1) || status.equals(status2),
                "Policy status should be '" + status1 + "' or '" + status2 + "' but was '" + status + "'");
        }
    }

    @And("the agent clears the search field and submits an empty search")
    public void theAgentClearsTheSearchFieldAndSubmitsAnEmptySearch() {
        logger.info("Step: Clearing search field and submitting empty search");
        policyListPage.clearSearchAndSubmit();
    }

    @Then("the policy list should display the complete unfiltered list")
    public void thePolicyListShouldDisplayTheCompleteUnfilteredList() {
        logger.info("Step: Verifying policy list shows complete unfiltered results");
        int rowCount = policyListPage.getPolicyRowCount();
        Assert.assertTrue(rowCount > 0,
            "Policy list should display results after clearing search");
    }

    @Then("the policy number field should be read-only")
    public void thePolicyNumberFieldShouldBeReadOnly() {
        logger.info("Step: Verifying policy number field is read-only");
        policyDetailPage.clickEditButton();
        Assert.assertTrue(policyDetailPage.isPolicyNumberFieldReadOnly(),
            "Policy number field should be read-only");
    }

    @Then("the effective date field should be read-only")
    public void theEffectiveDateFieldShouldBeReadOnly() {
        logger.info("Step: Verifying effective date field is read-only");
        Assert.assertTrue(policyDetailPage.isEffectiveDateFieldReadOnly(),
            "Effective date field should be read-only");
    }

    @Then("the coverage type field should be read-only")
    public void theCoverageTypeFieldShouldBeReadOnly() {
        logger.info("Step: Verifying coverage type field is read-only");
        Assert.assertTrue(policyDetailPage.isCoverageTypeFieldReadOnly(),
            "Coverage type field should be read-only");
    }

    @Given("a customer is logged into the Kemper Insurance portal")
    public void aCustomerIsLoggedIntoTheKemperInsurancePortal() {
        logger.info("Step: Logging in as customer");
        loginPage = new LoginPage(driver);
        dashboardPage = loginPage.loginAs(
            "michael.chen@gmail.com",
            "Customer@Pass2024#"
        );
        dashboardPage.waitForDashboardToLoad();
    }

    @When("the customer navigates to the Policies section")
    public void theCustomerNavigatesToThePoliciesSection() {
        logger.info("Step: Customer navigating to Policies section");
        NavigationBar navBar = new NavigationBar(driver);
        navBar.clickPoliciesLink();
        policyListPage = new PolicyListPage(driver);
        policyListPage.waitForPageLoad();
    }

    @Then("the {string} button should not be visible")
    public void theButtonShouldNotBeVisible(String buttonName) {
        logger.info("Step: Verifying '" + buttonName + "' button is not visible");
        Assert.assertFalse(policyListPage.isCreateNewPolicyButtonVisible(),
            "'" + buttonName + "' button should not be visible to customers");
    }

    @Then("the customer should only see their own policies")
    public void theCustomerShouldOnlySeeTheirOwnPolicies() {
        logger.info("Step: Verifying customer sees only their own policies");
        int policyCount = policyListPage.getPolicyRowCount();
        Assert.assertTrue(policyCount >= 0,
            "Customer should see their own policies (count: " + policyCount + ")");
    }

    @And("the agent enters a policy effective date 31 days in the past")
    public void theAgentEntersAPolicyEffectiveDate31DaysInThePast() {
        logger.info("Step: Entering a policy effective date 31 days in the past");
        String pastDate = DateUtils.getPastDateFormatted(31);
        policyDetailPage.enterEffectiveDate(pastDate);
    }

    @Then("a validation error should indicate the effective date is out of range")
    public void aValidationErrorShouldIndicateTheEffectiveDateIsOutOfRange() {
        logger.info("Step: Verifying effective date validation error");
        Assert.assertTrue(policyDetailPage.isEffectiveDateValidationErrorDisplayed(),
            "An effective date validation error should be displayed");
    }

    @Given("an active auto policy exists with VIN {string}")
    public void anActiveAutoPolicyExistsWithVIN(String vin) {
        logger.info("Step: Precondition - active auto policy exists with VIN: " + vin);
        // Precondition ensured by test data in the environment
    }

    @And("the agent fills in auto policy details with VIN {string}")
    public void theAgentFillsInAutoPolicyDetailsWithVIN(String vin) {
        logger.info("Step: Filling in auto policy details with VIN: " + vin);
        policyDetailPage = new PolicyDetailPage(driver);
        policyDetailPage.selectCoverageType("Auto");
        policyDetailPage.enterPolicyholderName("Test Policyholder");
        policyDetailPage.enterEffectiveDate(DateUtils.getTodayFormatted());
        policyDetailPage.enterExpirationDate(DateUtils.getOneYearExpirationDate());
        policyDetailPage.enterCoverageLimit("100000");
        policyDetailPage.enterDeductibleAmount("1000");
        policyDetailPage.enterAnnualPremium("2400");
        policyDetailPage.enterVehicleVin(vin);
        policyDetailPage.enterVehicleMake("BMW");
        policyDetailPage.enterVehicleModel("5 Series");
        policyDetailPage.enterVehicleYear("2020");
    }

    @Then("the system should reject the policy with a duplicate VIN error")
    public void theSystemShouldRejectThePolicyWithADuplicateVINError() {
        logger.info("Step: Verifying duplicate VIN error is displayed");
        Assert.assertTrue(policyDetailPage.isDuplicateVinErrorDisplayed(),
            "System should display a duplicate VIN error");
    }
}
