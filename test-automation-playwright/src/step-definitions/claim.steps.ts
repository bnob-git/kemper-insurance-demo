import { Given, When, Then, DataTable } from '@cucumber/cucumber';
import { strict as assert } from 'node:assert';
import { LoginPage } from '../pages/login.page';
import { NavigationBar } from '../components/navigation-bar';
import { KemperWorld } from './world';

/**
 * Step definitions for claim_submission.feature and claim_tracking.feature.
 * Ported from ClaimSteps.java.
 */

Given('the agent is logged into the portal and on the Claims section', async function (
  this: KemperWorld,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  this.dashboardPage = await this.loginPage.loginAs(
    'sarah.johnson@kemper-agent.com',
    'Agent@Secure2024!',
  );
  await this.dashboardPage.waitForDashboardToLoad();

  const navBar = new NavigationBar(this.getPage());
  this.claimListPage = await navBar.clickClaimsLink();
  await this.claimListPage.waitForPageLoad();
});

Given('a claim with number {string} exists in the system', async function (
  this: KemperWorld,
  _claimNumber: string,
) {
  // Precondition only - claim is seeded externally.
});

When('the agent clicks {string} on the claims list page', async function (
  this: KemperWorld,
  _buttonLabel: string,
) {
  assert.ok(this.claimListPage, 'claimListPage should be set');
  this.claimSubmitPage = await this.claimListPage.clickFileNewClaim();
  await this.claimSubmitPage.waitForPageLoad();
});

When(
  'the agent fills in the claim Step 1 form with the following:',
  async function (this: KemperWorld, table: DataTable) {
    assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
    const data = table.rowsHash() as Record<string, string>;
    if (data['Policy Number']) await this.claimSubmitPage.selectPolicyNumber(data['Policy Number']);
    if (data['Claim Type']) await this.claimSubmitPage.selectClaimType(data['Claim Type']);
    if (data['Claim Sub-Type']) await this.claimSubmitPage.selectClaimSubType(data['Claim Sub-Type']);
    if (data['Claimant Name']) await this.claimSubmitPage.enterClaimantName(data['Claimant Name']);
    if (data['Claimant Phone']) await this.claimSubmitPage.enterClaimantPhone(data['Claimant Phone']);
    if (data['Claimant Email']) await this.claimSubmitPage.enterClaimantEmail(data['Claimant Email']);
  },
);

When('the agent proceeds to the next claim step', async function (this: KemperWorld) {
  assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
  await this.claimSubmitPage.clickStep1Next();
});

When(
  'the agent fills in the incident details with the following:',
  async function (this: KemperWorld, table: DataTable) {
    assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
    const data = table.rowsHash() as Record<string, string>;
    if (data['Date of Loss']) await this.claimSubmitPage.enterDateOfLoss(data['Date of Loss']);
    if (data['Time of Loss']) await this.claimSubmitPage.enterTimeOfLoss(data['Time of Loss']);
    if (data['Loss Location']) await this.claimSubmitPage.enterLossLocationAddress(data['Loss Location']);
    if (data['Loss Description']) await this.claimSubmitPage.enterLossDescription(data['Loss Description']);
    if (data['Estimated Damage']) await this.claimSubmitPage.enterEstimatedDamageAmount(data['Estimated Damage']);
  },
);

When('the agent proceeds past document upload', async function (this: KemperWorld) {
  assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
  await this.claimSubmitPage.clickStep2Next();
  await this.claimSubmitPage.clickStep3Next();
});

When('the agent certifies and submits the claim', async function (this: KemperWorld) {
  assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
  await this.claimSubmitPage.checkCertifyAccuracy();
  await this.claimSubmitPage.checkTermsAgreement();
  await this.claimSubmitPage.clickSubmitClaimButton();
});

When('the agent opens the claim with number {string}', async function (
  this: KemperWorld,
  claimNumber: string,
) {
  assert.ok(this.claimListPage, 'claimListPage should be set');
  this.claimDetailPage = await this.claimListPage.openClaimByNumber(claimNumber);
  await this.claimDetailPage.waitForPageLoad();
});

When('the agent filters claims by status {string}', async function (
  this: KemperWorld,
  status: string,
) {
  assert.ok(this.claimListPage, 'claimListPage should be set');
  await this.claimListPage.filterByStatus(status);
  await this.claimListPage.applyFilters();
});

Then('the claim should be submitted successfully', async function (this: KemperWorld) {
  assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
  assert.ok(
    await this.claimSubmitPage.isSubmissionSuccessDisplayed(),
    'Claim submission success panel should be visible',
  );
});

Then('a claim number starting with {string} should be generated', async function (
  this: KemperWorld,
  prefix: string,
) {
  assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
  const claimNumber = await this.claimSubmitPage.getGeneratedClaimNumber();
  assert.ok(claimNumber.length > 0, 'Claim number should be generated');
  assert.ok(
    claimNumber.startsWith(prefix),
    `Claim number should start with '${prefix}', got ${claimNumber}`,
  );
});

Then('the claim status should be {string}', async function (
  this: KemperWorld,
  expectedStatus: string,
) {
  assert.ok(this.claimDetailPage, 'claimDetailPage should be set');
  assert.equal(await this.claimDetailPage.getClaimStatus(), expectedStatus);
});

Then('the denial reason code should start with {string}', async function (
  this: KemperWorld,
  prefix: string,
) {
  assert.ok(this.claimDetailPage, 'claimDetailPage should be set');
  const code = await this.claimDetailPage.getDenialReasonCode();
  assert.ok(code.startsWith(prefix), `Denial code should start with ${prefix}, got ${code}`);
});

Then('all displayed claims should have status {string}', async function (
  this: KemperWorld,
  expectedStatus: string,
) {
  assert.ok(this.claimListPage, 'claimListPage should be set');
  const statuses = await this.claimListPage.getAllClaimStatuses();
  for (const s of statuses) {
    assert.equal(s, expectedStatus, `Expected status ${expectedStatus}, got ${s}`);
  }
});

Then('a future-date validation error should be displayed', async function (
  this: KemperWorld,
) {
  assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
  assert.ok(
    await this.claimSubmitPage.isFutureDateErrorDisplayed(),
    'Future-date validation error should be displayed',
  );
});

Then('a required-field validation error should be displayed', async function (
  this: KemperWorld,
) {
  assert.ok(this.claimSubmitPage, 'claimSubmitPage should be set');
  assert.ok(
    await this.claimSubmitPage.isRequiredFieldErrorDisplayed(),
    'Required-field validation error should be displayed',
  );
});
