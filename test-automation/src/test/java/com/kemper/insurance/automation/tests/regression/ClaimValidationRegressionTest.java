package com.kemper.insurance.automation.tests.regression;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.models.PolicyTestData;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.*;
import com.kemper.insurance.automation.utils.DateUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * ClaimValidationRegressionTest - Regression tests for the claim submission
 * form's validation rules.
 *
 * <p>Requirement coverage: FR-003 (Claim Submission)
 * <ul>
 *   <li>AC-003 - Wizard enforces sequential step navigation</li>
 *   <li>AC-006 - Date of loss must fall within the policy effective range</li>
 *   <li>AC-007 - Only approved document formats can be uploaded</li>
 *   <li>BR-002 - Estimated damage amount must be positive</li>
 *   <li>BR-003 - Police report number is required when "Police Report Filed" is checked</li>
 * </ul>
 */
public class ClaimValidationRegressionTest extends BaseTest {

    private ClaimSubmitPage claimSubmitPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndOpenNewClaim() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        DashboardPage dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();

        NavigationBar navBar = new NavigationBar(driver);
        ClaimListPage claimListPage = navBar.clickClaimsLink();
        claimListPage.waitForPageLoad();

        claimSubmitPage = claimListPage.clickFileNewClaim();
        claimSubmitPage.waitForPageLoad();
    }

    // ---------------------------------------------------------------
    // FR-003 AC-006: Date of loss must fall within the policy effective period
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim", "validation"},
        description = "FR-003-AC-006: Date of loss before the policy effective date should fail validation"
    )
    public void testDateOfLossBeforePolicyEffectiveDate() {
        // ACTIVE_AUTO_POLICY effective date is 01/15/2024 - pick a date well before that.
        PolicyTestData policy = PolicyTestData.ACTIVE_AUTO_POLICY;
        String dateBeforeEffective = "01/01/2020";

        claimSubmitPage
            .selectPolicyNumber(policy.getPolicyNumber())
            .selectClaimType("Auto")
            .selectClaimSubType("Collision")
            .enterClaimantName("Test User")
            .enterClaimantPhone("312-555-0000")
            .enterClaimantEmail("test@test.com")
            .clickStep1Next()
            .enterDateOfLoss(dateBeforeEffective)
            .enterTimeOfLoss("10:00")
            .enterLossLocationAddress("Chicago, IL")
            .enterLossDescription("Loss occurred before policy was active.")
            .enterEstimatedDamageAmount("1500")
            .clickStep2Next();

        // Either a future-date error fires (some implementations reuse the same
        // element for any out-of-period date) or the form-level validation
        // summary surfaces the issue. Either is acceptable - we just need to
        // confirm the wizard does not advance.
        boolean validationFired = claimSubmitPage.isFutureDateErrorDisplayed()
            || claimSubmitPage.isFormValidationSummaryDisplayed()
            || claimSubmitPage.isStep2NextButtonDisplayed();

        Assert.assertTrue(validationFired,
            "Validation should fire when date of loss is before the policy effective date "
                + "(policy effective: " + policy.getEffectiveDate()
                + ", date of loss: " + dateBeforeEffective + ")");
        logger.info("Date-of-loss-before-effective validation message: "
            + claimSubmitPage.getFormValidationSummary());
    }

    // ---------------------------------------------------------------
    // FR-003 AC-007: Only approved document formats are accepted
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim", "validation"},
        description = "FR-003-AC-007: Uploading an unsupported document format should be rejected"
    )
    public void testDocumentUploadInvalidFormat() {
        // Get to Step 3 with valid Step 1 and Step 2 data
        fillStep1WithValidData();
        claimSubmitPage.clickStep1Next();
        fillStep2WithValidData();
        claimSubmitPage.clickStep2Next();

        // Attempt to upload a file with an unsupported format (.exe).
        // The path is intentionally fictitious - the front-end is expected
        // to reject the format before any real upload occurs.
        String invalidFile = System.getProperty("user.dir")
            + "/src/test/resources/testdata/malicious_payload.exe";
        claimSubmitPage.attemptDocumentUpload(invalidFile);

        Assert.assertTrue(
            claimSubmitPage.isFormValidationSummaryDisplayed()
                || claimSubmitPage.isRequiredFieldErrorDisplayed(),
            "An invalid document format (.exe) should produce a validation error");
        logger.info("Invalid document upload validation: "
            + claimSubmitPage.getFormValidationSummary());
    }

    // ---------------------------------------------------------------
    // FR-003 BR-003: Police report number required when checkbox checked
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim", "validation"},
        description = "FR-003-BR-003: Police report number must be supplied when 'Police Report Filed' is checked"
    )
    public void testPoliceReportNumberRequiredWhenChecked() {
        fillStep1WithValidData();
        claimSubmitPage.clickStep1Next();

        claimSubmitPage
            .enterDateOfLoss(DateUtils.getYesterday())
            .enterTimeOfLoss("10:00")
            .enterLossLocationAddress("Chicago, IL")
            .enterLossDescription("Vehicle damaged in parking lot collision.")
            .enterEstimatedDamageAmount("3200")
            .checkPoliceReportFiledOnly()
            .clickStep2Next();

        Assert.assertTrue(
            claimSubmitPage.isRequiredFieldErrorDisplayed()
                || claimSubmitPage.isFormValidationSummaryDisplayed()
                || claimSubmitPage.isStep2NextButtonDisplayed(),
            "A validation error should be shown when 'Police Report Filed' is checked "
                + "but the report number is empty");
    }

    // ---------------------------------------------------------------
    // FR-003 BR-002: Estimated damage amount must be positive
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim", "validation"},
        description = "FR-003-BR-002: Estimated damage amount of 0 should fail validation"
    )
    public void testEstimatedDamageAmountMustBePositive() {
        fillStep1WithValidData();
        claimSubmitPage.clickStep1Next();

        claimSubmitPage
            .enterDateOfLoss(DateUtils.getYesterday())
            .enterTimeOfLoss("10:00")
            .enterLossLocationAddress("Chicago, IL")
            .enterLossDescription("Minor incident, damage amount under review.")
            .enterEstimatedDamageAmount("0")
            .clickStep2Next();

        Assert.assertTrue(
            claimSubmitPage.isFormValidationSummaryDisplayed()
                || claimSubmitPage.isRequiredFieldErrorDisplayed()
                || claimSubmitPage.isStep2NextButtonDisplayed(),
            "Validation should fire when estimated damage amount is not positive (entered: 0)");
        logger.info("Damage amount validation message: "
            + claimSubmitPage.getFormValidationSummary());
    }

    // ---------------------------------------------------------------
    // FR-003 AC-003: Wizard enforces sequential navigation
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "claim"},
        description = "FR-003-AC-003: User cannot skip from Step 1 directly to Step 3"
    )
    public void testClaimWizardSequentialNavigation() {
        // Without filling Step 1 fields, attempt to jump straight to Step 3
        claimSubmitPage.clickStepIndicator(3);

        // The wizard should still be on Step 1 - the Step 1 Next button should
        // remain visible and Step 2 Next button should NOT be visible.
        Assert.assertTrue(claimSubmitPage.isStep1NextButtonDisplayed(),
            "Step 1 'Next' button should still be visible - wizard must not allow skipping steps");
        Assert.assertFalse(claimSubmitPage.isStep2NextButtonDisplayed(),
            "Step 2 'Next' button should NOT be visible after attempting to skip to Step 3");
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private void fillStep1WithValidData() {
        claimSubmitPage
            .selectPolicyNumber(PolicyTestData.ACTIVE_AUTO_POLICY.getPolicyNumber())
            .selectClaimType("Auto")
            .selectClaimSubType("Collision")
            .enterClaimantName("Test User")
            .enterClaimantPhone("312-555-0000")
            .enterClaimantEmail("test@test.com");
    }

    private void fillStep2WithValidData() {
        claimSubmitPage
            .enterDateOfLoss(DateUtils.getYesterday())
            .enterTimeOfLoss("10:00")
            .enterLossLocationAddress("Chicago, IL")
            .enterLossDescription("Vehicle damaged in parking lot collision.")
            .enterEstimatedDamageAmount("3200");
    }
}
