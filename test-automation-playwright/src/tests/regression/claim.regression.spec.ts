import { expect, test } from '../../fixtures/auth.fixture';
import { NavigationBar } from '../../components/navigation-bar';
import {
  ACTIVE_AUTO_POLICY,
  ACTIVE_HOME_POLICY,
  APPROVED_HOME_CLAIM,
  DENIED_AUTO_CLAIM,
  OPEN_AUTO_CLAIM,
} from '../../utils/data.util';
import {
  getPastDateFormatted,
  getTomorrow,
  getYesterday,
} from '../../utils/date.util';

/**
 * Claim regression suite. Mirrors ClaimRegressionTest.java.
 * FR-003 (Claim Submission).
 */
test.describe('@regression @claim Claim regression', () => {
  test('FR-003-AC-001: claims list shows all claims', async ({ agentPage }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-003-AC-001' });
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    expect(await claimList.isPageDisplayed()).toBe(true);
    expect(await claimList.getClaimRowCount()).toBeGreaterThan(0);
  });

  test('filter claims by Open status shows only Open claims', async ({
    agentPage,
  }) => {
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    await claimList.filterByStatus('Open');
    await claimList.applyFilters();

    const statuses = await claimList.getAllClaimStatuses();
    for (const s of statuses) {
      expect(s).toBe('Open');
    }
  });

  test('filter claims by Denied status shows only Denied claims', async ({
    agentPage,
  }) => {
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    await claimList.filterByStatus('Denied');
    await claimList.applyFilters();

    const statuses = await claimList.getAllClaimStatuses();
    for (const s of statuses) {
      expect(s).toBe('Denied');
    }
  });

  test('FR-003-AC-002: submit a new auto insurance claim successfully', async ({
    agentPage,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-003-AC-002' });
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    const submit = await claimList.clickFileNewClaim();
    await submit.waitForPageLoad();

    await submit.selectPolicyNumber(ACTIVE_AUTO_POLICY.policyNumber!);
    await submit.selectClaimType('Auto');
    await submit.selectClaimSubType('Collision');
    await submit.enterClaimantName('Michael Chen');
    await submit.enterClaimantPhone('773-555-0202');
    await submit.enterClaimantEmail('michael.chen@gmail.com');
    await submit.clickStep1Next();

    await submit.enterDateOfLoss(getYesterday());
    await submit.enterTimeOfLoss('14:35');
    await submit.enterLossLocationAddress(
      'Michigan Ave & E Wacker Dr, Chicago, IL 60601',
    );
    await submit.enterLossDescription(
      'Vehicle was rear-ended at a stoplight on Michigan Ave. Significant damage to rear bumper and trunk.',
    );
    await submit.enterEstimatedDamageAmount('4500');
    await submit.clickStep2Next();

    await submit.clickStep3Next();

    await submit.checkCertifyAccuracy();
    await submit.checkTermsAgreement();
    await submit.clickSubmitClaimButton();

    expect(await submit.isSubmissionSuccessDisplayed()).toBe(true);
    const claimNumber = await submit.getGeneratedClaimNumber();
    expect(claimNumber.length).toBeGreaterThan(0);
    expect(claimNumber.startsWith('CLM-')).toBe(true);
  });

  test('FR-003-AC-003: submit a new home insurance claim successfully', async ({
    agentPage,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-003-AC-003' });
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    const submit = await claimList.clickFileNewClaim();
    await submit.waitForPageLoad();

    await submit.selectPolicyNumber(ACTIVE_HOME_POLICY.policyNumber!);
    await submit.selectClaimType('Home');
    await submit.selectClaimSubType('Water Damage');
    await submit.enterClaimantName('Patricia Nguyen');
    await submit.enterClaimantPhone('312-555-0303');
    await submit.enterClaimantEmail('patricia.nguyen@email.com');
    await submit.clickStep1Next();

    await submit.enterDateOfLoss(getPastDateFormatted(10));
    await submit.enterTimeOfLoss('02:00');
    await submit.enterLossLocationAddress('1822 W Belmont Ave, Chicago, IL 60657');
    await submit.enterLossDescription(
      'Burst pipe in the second floor bathroom caused water damage to ceiling and walls in the master bedroom.',
    );
    await submit.enterEstimatedDamageAmount('18500');
    await submit.clickStep2Next();
    await submit.clickStep3Next();

    await submit.checkCertifyAccuracy();
    await submit.checkTermsAgreement();
    await submit.clickSubmitClaimButton();

    expect(await submit.isSubmissionSuccessDisplayed()).toBe(true);
    expect((await submit.getGeneratedClaimNumber()).length).toBeGreaterThan(0);
  });

  test('FR-003-AC-004: required field validation when submitting empty Step 1', async ({
    agentPage,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-003-AC-004' });
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    const submit = await claimList.clickFileNewClaim();
    await submit.waitForPageLoad();
    await submit.clickStep1Next();

    expect(await submit.isRequiredFieldErrorDisplayed()).toBe(true);
  });

  test('FR-003-AC-005: date of loss cannot be a future date', async ({
    agentPage,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-003-AC-005' });
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    const submit = await claimList.clickFileNewClaim();
    await submit.waitForPageLoad();

    await submit.selectPolicyNumber(ACTIVE_AUTO_POLICY.policyNumber!);
    await submit.selectClaimType('Auto');
    await submit.selectClaimSubType('Collision');
    await submit.enterClaimantName('Test User');
    await submit.enterClaimantPhone('312-555-9999');
    await submit.enterClaimantEmail('test@test.com');
    await submit.clickStep1Next();

    await submit.enterDateOfLoss(getTomorrow());
    await submit.clickStep2Next();

    expect(await submit.isFutureDateErrorDisplayed()).toBe(true);
    expect((await submit.getFutureDateErrorMessage()).length).toBeGreaterThan(0);
  });

  test('view claim detail shows all claim information', async ({ agentPage }) => {
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    const detail = await claimList.openClaimByNumber(OPEN_AUTO_CLAIM.claimNumber!);
    expect(await detail.isPageDisplayed()).toBe(true);
    expect(await detail.getClaimNumber()).toBe(OPEN_AUTO_CLAIM.claimNumber);
    expect(await detail.getClaimStatus()).toBe('Open');
    expect((await detail.getLossDescription()).length).toBeGreaterThan(0);
  });

  test('FR-003-AC-008: denied claim shows denial reason', async ({ agentPage }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-003-AC-008' });
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    const detail = await claimList.openClaimByNumber(
      DENIED_AUTO_CLAIM.claimNumber!,
    );
    expect(await detail.getClaimStatus()).toBe('Denied');
    const code = await detail.getDenialReasonCode();
    expect(code.length).toBeGreaterThan(0);
    expect(code.startsWith('DNL-')).toBe(true);
    expect((await detail.getDenialReasonDescription()).length).toBeGreaterThan(0);
  });

  test('claim status history timeline shows status progression', async ({
    agentPage,
  }) => {
    const navBar = new NavigationBar(agentPage);
    const claimList = await navBar.clickClaimsLink();
    await claimList.waitForPageLoad();

    const detail = await claimList.openClaimByNumber(
      APPROVED_HOME_CLAIM.claimNumber!,
    );
    const history = await detail.getStatusHistory();
    expect(history.length).toBeGreaterThanOrEqual(2);
  });
});
