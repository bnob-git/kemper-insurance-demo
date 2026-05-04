import { Given, When, Then, DataTable } from '@cucumber/cucumber';
import { strict as assert } from 'node:assert';
import { LoginPage } from '../pages/login.page';
import { NavigationBar } from '../components/navigation-bar';
import { KemperWorld } from './world';

/**
 * Step definitions for policy_management.feature and policy_detail.feature.
 * Ported from PolicySteps.java.
 */

Given('the agent is logged into the Kemper Insurance portal', async function (
  this: KemperWorld,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  this.dashboardPage = await this.loginPage.loginAs(
    'sarah.johnson@kemper-agent.com',
    'Agent@Secure2024!',
  );
  await this.dashboardPage.waitForDashboardToLoad();
  assert.ok(
    await this.dashboardPage.isDashboardDisplayed(),
    'Agent should be on the dashboard',
  );
});

Given('the agent navigates to the Policies section', async function (
  this: KemperWorld,
) {
  const navBar = new NavigationBar(this.getPage());
  this.policyListPage = await navBar.clickPoliciesLink();
  await this.policyListPage.waitForPageLoad();
});

Given('the policy list page is displayed', async function (this: KemperWorld) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  assert.ok(
    await this.policyListPage.isPageDisplayed(),
    'Policy list page should be displayed',
  );
  assert.ok(
    (await this.policyListPage.getPolicyRowCount()) > 0,
    'Policy list should have at least one row',
  );
});

Given('a policy with number {string} exists in the system', async function (
  this: KemperWorld,
  policyNumber: string,
) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  await this.policyListPage.searchByPolicyNumber(policyNumber);
  assert.ok(
    !(await this.policyListPage.isNoResultsMessageDisplayed()),
    `Policy ${policyNumber} should exist`,
  );
});

Given(
  'an active auto policy with number {string} exists for policyholder {string}',
  async function (
    this: KemperWorld,
    _policyNumber: string,
    _policyholder: string,
  ) {
    // Precondition only - data seeded externally.
  },
);

When('the agent views the full list of policies', async function (this: KemperWorld) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  await this.policyListPage.clearFilters();
});

When('the agent filters policies by coverage type {string}', async function (
  this: KemperWorld,
  coverageType: string,
) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  await this.policyListPage.filterByCoverageType(coverageType);
  await this.policyListPage.applyFilters();
});

When('the agent filters policies by status {string}', async function (
  this: KemperWorld,
  status: string,
) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  await this.policyListPage.filterByStatus(status);
  await this.policyListPage.applyFilters();
});

When('the agent searches for policy number {string}', async function (
  this: KemperWorld,
  policyNumber: string,
) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  await this.policyListPage.searchByPolicyNumber(policyNumber);
});

When('the agent clicks {string} to create a new policy', async function (
  this: KemperWorld,
  _buttonLabel: string,
) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  this.policyDetailPage = await this.policyListPage.clickCreateNewPolicy();
});

When(
  'the agent fills in the new policy form with the following details:',
  async function (this: KemperWorld, table: DataTable) {
    assert.ok(this.policyDetailPage, 'policyDetailPage should be set');
    const data = table.rowsHash() as Record<string, string>;
    if (data['Coverage Type']) await this.policyDetailPage.selectCoverageType(data['Coverage Type']);
    if (data['Policyholder Name'])
      await this.policyDetailPage.enterPolicyholderName(data['Policyholder Name']);
    if (data['Effective Date'])
      await this.policyDetailPage.enterEffectiveDate(data['Effective Date']);
    if (data['Expiration Date'])
      await this.policyDetailPage.enterExpirationDate(data['Expiration Date']);
    if (data['Coverage Limit'])
      await this.policyDetailPage.enterCoverageLimit(data['Coverage Limit']);
    if (data['Deductible Amount'])
      await this.policyDetailPage.enterDeductibleAmount(data['Deductible Amount']);
    if (data['Annual Premium'])
      await this.policyDetailPage.enterAnnualPremium(data['Annual Premium']);
    if (data['Vehicle VIN'])
      await this.policyDetailPage.enterVehicleVin(data['Vehicle VIN']);
    if (data['Vehicle Make'])
      await this.policyDetailPage.enterVehicleMake(data['Vehicle Make']);
    if (data['Vehicle Model'])
      await this.policyDetailPage.enterVehicleModel(data['Vehicle Model']);
    if (data['Vehicle Year'])
      await this.policyDetailPage.enterVehicleYear(data['Vehicle Year']);
  },
);

When('the agent saves the policy', async function (this: KemperWorld) {
  assert.ok(this.policyDetailPage, 'policyDetailPage should be set');
  await this.policyDetailPage.clickSaveButton();
});

When('the agent opens the policy with number {string}', async function (
  this: KemperWorld,
  policyNumber: string,
) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  this.policyDetailPage = await this.policyListPage.openPolicyByNumber(policyNumber);
  await this.policyDetailPage.waitForPageLoad();
});

When('the agent edits the policy coverage limit to {string}', async function (
  this: KemperWorld,
  newLimit: string,
) {
  assert.ok(this.policyDetailPage, 'policyDetailPage should be set');
  await this.policyDetailPage.clickEditButton();
  await this.policyDetailPage.enterCoverageLimit(newLimit);
  await this.policyDetailPage.clickSaveButton();
});

Then(
  'all displayed policies should have coverage type {string}',
  async function (this: KemperWorld, expectedType: string) {
    assert.ok(this.policyListPage, 'policyListPage should be set');
    const types = await this.policyListPage.getAllCoverageTypes();
    for (const t of types) {
      assert.ok(
        t.includes(expectedType),
        `Expected coverage type ${expectedType}, got ${t}`,
      );
    }
  },
);

Then(
  'all displayed policies should have status {string}',
  async function (this: KemperWorld, expectedStatus: string) {
    assert.ok(this.policyListPage, 'policyListPage should be set');
    const statuses = await this.policyListPage.getAllPolicyStatuses();
    for (const s of statuses) {
      assert.equal(s, expectedStatus, `Expected status ${expectedStatus}, got ${s}`);
    }
  },
);

Then(
  'the search results should contain policy number {string}',
  async function (this: KemperWorld, policyNumber: string) {
    assert.ok(this.policyListPage, 'policyListPage should be set');
    const numbers = await this.policyListPage.getAllPolicyNumbers();
    assert.ok(
      numbers.includes(policyNumber),
      `Search results should contain ${policyNumber}`,
    );
  },
);

Then('a no-results message should be displayed', async function (this: KemperWorld) {
  assert.ok(this.policyListPage, 'policyListPage should be set');
  assert.ok(
    await this.policyListPage.isNoResultsMessageDisplayed(),
    'No-results message should be displayed',
  );
});

Then('the new policy should be assigned a policy number', async function (
  this: KemperWorld,
) {
  assert.ok(this.policyDetailPage, 'policyDetailPage should be set');
  assert.ok(
    (await this.policyDetailPage.getPolicyNumber()).length > 0,
    'New policy should have a policy number',
  );
});

Then('the policy coverage limit should be {string}', async function (
  this: KemperWorld,
  expectedLimit: string,
) {
  assert.ok(this.policyDetailPage, 'policyDetailPage should be set');
  const saved = await this.policyDetailPage.getCoverageLimit();
  assert.ok(
    saved.includes(expectedLimit) || saved.replace(/,/g, '').includes(expectedLimit.replace(/,/g, '')),
    `Coverage limit should be ${expectedLimit} but was ${saved}`,
  );
});
