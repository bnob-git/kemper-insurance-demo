import { expect, test } from '../../fixtures/auth.fixture';
import { NavigationBar } from '../../components/navigation-bar';
import { ACTIVE_AUTO_POLICY } from '../../utils/data.util';
import {
  getOneYearExpirationDate,
  getPastDateFormatted,
  getTodayFormatted,
  getYesterday,
} from '../../utils/date.util';

/**
 * Policy / Claim integration suite. Mirrors PolicyClaimIntegrationTest.java.
 *
 * Tests run serially (test.describe.serial) because they share state across
 * the dashboard / policy / claim modules.
 */
test.describe.configure({ mode: 'serial' });
test.describe('@integration Policy & Claim integration', () => {
  test('end-to-end: file a claim from policy detail page and verify link', async ({
    agentPage,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'INT-001' });
    const policyNumber = ACTIVE_AUTO_POLICY.policyNumber!;

    let navBar = new NavigationBar(agentPage);
    let policyList = await navBar.clickPoliciesLink();
    await policyList.waitForPageLoad();
    let detail = await policyList.openPolicyByNumber(policyNumber);
    await detail.waitForPageLoad();

    expect(await detail.getPolicyStatus()).toBe('Active');

    await detail.clickClaimsTab();
    const initialClaimCount = await detail.getLinkedClaimCount();

    const submit = await detail.clickFileClaimFromPolicy();
    await submit.waitForPageLoad();

    await submit.selectClaimType('Auto');
    await submit.selectClaimSubType('Comprehensive');
    await submit.enterClaimantName('Michael Chen');
    await submit.enterClaimantPhone('773-555-0202');
    await submit.enterClaimantEmail('michael.chen@gmail.com');
    await submit.clickStep1Next();

    await submit.enterDateOfLoss(getPastDateFormatted(3));
    await submit.enterTimeOfLoss('08:00');
    await submit.enterLossLocationAddress(
      'Millennium Park Parking Garage, Chicago, IL 60601',
    );
    await submit.enterLossDescription(
      'Windshield cracked by hailstorm in the parking garage. No collision involved.',
    );
    await submit.enterEstimatedDamageAmount('850');
    await submit.clickStep2Next();
    await submit.clickStep3Next();

    await submit.checkCertifyAccuracy();
    await submit.checkTermsAgreement();
    await submit.clickSubmitClaimButton();

    expect(await submit.isSubmissionSuccessDisplayed()).toBe(true);
    expect((await submit.getGeneratedClaimNumber()).length).toBeGreaterThan(0);

    navBar = new NavigationBar(agentPage);
    policyList = await navBar.clickPoliciesLink();
    await policyList.waitForPageLoad();
    detail = await policyList.openPolicyByNumber(policyNumber);
    await detail.clickClaimsTab();

    const updatedClaimCount = await detail.getLinkedClaimCount();
    expect(updatedClaimCount).toBeGreaterThanOrEqual(initialClaimCount + 1);
  });

  test('dashboard active-policy count is consistent across navigation', async ({
    agentPage,
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'INT-002' });
    const dashboardActiveCount = await agentDashboard.getActivePoliciesCount();

    let navBar = new NavigationBar(agentPage);
    const policyList = await navBar.clickPoliciesLink();
    await policyList.waitForPageLoad();
    await policyList.filterByStatus('Active');
    await policyList.applyFilters();

    navBar = new NavigationBar(agentPage);
    const dashboard = await navBar.clickDashboardLink();
    await dashboard.waitForDashboardToLoad();

    expect(await dashboard.getActivePoliciesCount()).toBe(dashboardActiveCount);
  });

  test('end-to-end: full flow from policy creation to claim submission', async ({
    agentPage,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'INT-003' });
    let navBar = new NavigationBar(agentPage);
    const policyList = await navBar.clickPoliciesLink();
    await policyList.waitForPageLoad();

    const newPolicy = await policyList.clickCreateNewPolicy();
    await newPolicy.selectCoverageType('Auto');
    await newPolicy.enterPolicyholderName('Integration Test User');
    await newPolicy.enterEffectiveDate(getTodayFormatted());
    await newPolicy.enterExpirationDate(getOneYearExpirationDate());
    await newPolicy.enterCoverageLimit('100000');
    await newPolicy.enterDeductibleAmount('1000');
    await newPolicy.enterAnnualPremium('1200');
    await newPolicy.enterVehicleVin('TEST00000000000001');
    await newPolicy.enterVehicleMake('Ford');
    await newPolicy.enterVehicleModel('F-150');
    await newPolicy.enterVehicleYear('2022');
    await newPolicy.clickSaveButton();

    const createdPolicyNumber = await newPolicy.getPolicyNumber();
    expect(createdPolicyNumber.length).toBeGreaterThan(0);

    navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    const submit = await claimList.clickFileNewClaim();
    await submit.waitForPageLoad();

    await submit.selectPolicyNumber(createdPolicyNumber);
    await submit.selectClaimType('Auto');
    await submit.selectClaimSubType('Collision');
    await submit.enterClaimantName('Integration Test User');
    await submit.enterClaimantPhone('312-555-1234');
    await submit.enterClaimantEmail('integration.test@kemper.com');
    await submit.clickStep1Next();

    await submit.enterDateOfLoss(getYesterday());
    await submit.enterTimeOfLoss('11:30');
    await submit.enterLossLocationAddress('1 N State St, Chicago, IL 60602');
    await submit.enterLossDescription(
      'Integration test claim: vehicle scraped against a bollard in a parking lot.',
    );
    await submit.enterEstimatedDamageAmount('1800');
    await submit.clickStep2Next();
    await submit.clickStep3Next();

    await submit.checkCertifyAccuracy();
    await submit.checkTermsAgreement();
    await submit.clickSubmitClaimButton();

    expect(await submit.isSubmissionSuccessDisplayed()).toBe(true);
    const claimNumber = await submit.getGeneratedClaimNumber();
    expect(claimNumber.length).toBeGreaterThan(0);

    const updatedClaimList = await submit.clickViewClaimDetails();
    const claimDetail = await updatedClaimList.openClaimByNumber(claimNumber);
    expect(await claimDetail.getAssociatedPolicyNumber()).toBe(createdPolicyNumber);
  });
});
