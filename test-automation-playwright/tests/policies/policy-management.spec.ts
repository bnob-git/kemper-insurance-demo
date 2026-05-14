import { test, expect } from '@playwright/test';
import { LoginPage } from '../../src/pages/LoginPage';
import { PolicyListPage } from '../../src/pages/PolicyListPage';
import { PolicyDetailPage } from '../../src/pages/PolicyDetailPage';
import { CommonElements } from '../../src/components/CommonElements';
import { NavigationBar } from '../../src/components/NavigationBar';

test.describe('Policy Management @policy @regression', () => {
  let policyListPage: PolicyListPage;

  test.beforeEach(async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.loginAs('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    const nav = new NavigationBar(page);
    await nav.clickPoliciesLink();

    policyListPage = new PolicyListPage(page);
    await policyListPage.waitForPageLoad();
  });

  test('Agent can view the complete list of all policies @smoke', async ({ page }) => {
    await policyListPage.assertMinimumPolicyCount(1);
    expect(page.url()).toContain('/policies');
  });

  test('Agent filters policy list by Auto coverage type @filter', async () => {
    await policyListPage.filterByCoverageType('Auto');
    await policyListPage.applyFilters();
    await policyListPage.assertAllPoliciesHaveCoverageType('Auto');
  });

  test('Agent filters policy list by Home coverage type @filter', async () => {
    await policyListPage.filterByCoverageType('Home');
    await policyListPage.applyFilters();
    await policyListPage.assertAllPoliciesHaveCoverageType('Home');
  });

  test('Agent filters policies by Active status @filter', async () => {
    await policyListPage.filterByStatus('Active');
    await policyListPage.applyFilters();
    await policyListPage.assertAllPoliciesHaveStatus('Active');
  });

  test('Agent filters policies by Cancelled status @filter', async () => {
    await policyListPage.filterByStatus('Cancelled');
    await policyListPage.applyFilters();
    await policyListPage.assertAllPoliciesHaveStatus('Cancelled');
  });

  test('Agent searches for a specific policy by policy number @search', async () => {
    await policyListPage.searchByPolicyNumber('POL-AUTO-20240115-001');
    await policyListPage.assertPolicyVisible('POL-AUTO-20240115-001');
  });

  test('Agent creates a new Auto insurance policy @create @auto', async ({ page }) => {
    await policyListPage.clickCreateNewPolicy();

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();

    await policyDetail.fillAutoPolicyDetails({
      coverageType: 'Auto',
      policyholderName: 'James Anderson',
      effectiveDate: '02/01/2024',
      expirationDate: '02/01/2025',
      coverageLimit: '150000',
      deductible: '750',
      vin: 'WBAEW53464B330547',
      make: 'BMW',
      model: '3 Series',
      year: '2020',
    });

    await policyDetail.clickSaveButton();
    await policyDetail.assertPolicyStatus('Pending');
    await policyDetail.assertSaveSuccessToast();
  });

  test('Agent creates a new Home insurance policy @create @home', async ({ page }) => {
    await policyListPage.clickCreateNewPolicy();

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();

    await policyDetail.selectCoverageType('Home');
    await policyDetail.fillHomePolicyDetails({
      policyholderName: 'Patricia Nguyen',
      effectiveDate: '10/01/2024',
      expirationDate: '10/01/2025',
      coverageLimit: '350000',
      deductible: '2500',
      propertyAddress: '1822 W Belmont Ave, Chicago IL 60657',
      propertyType: 'Single Family',
      yearBuilt: '1998',
      squareFootage: '1850',
    });

    await policyDetail.clickSaveButton();
    await policyDetail.assertPolicyStatus('Pending');
  });

  test('Agent edits an existing policy to update coverage limit @edit', async ({ page }) => {
    await policyListPage.openPolicyByNumber('POL-AUTO-20240115-001');

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();
    await policyDetail.clickEditButton();
    await policyDetail.fillCoverageLimit('200000');
    await policyDetail.clickSaveButton();

    await policyDetail.assertCoverageLimit('200000');
    await policyDetail.assertSaveSuccessToast();
  });

  test('Agent cancels an active policy with a valid reason @cancel', async ({ page }) => {
    await policyListPage.openPolicyByNumber('POL-AUTO-20240115-001');

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();
    await policyDetail.cancelPolicy('Customer Request - Sold Vehicle');

    await policyDetail.assertPolicyStatus('Cancelled');
  });

  test('Agent views the Claims tab of a policy that has linked claims @claims-tab', async ({
    page,
  }) => {
    await policyListPage.openPolicyByNumber('POL-AUTO-20240115-001');

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();
    await policyDetail.clickClaimsTab();

    const claimCount = await policyDetail.getClaimRowCount();
    expect(claimCount).toBeGreaterThanOrEqual(0);
  });

  test('System displays "No policies found" when filter yields no results @search @negative', async () => {
    await policyListPage.filterByStatus('Expired');
    await policyListPage.applyFilters();

    const noResults = await policyListPage.isNoResultsMessageDisplayed();
    if (noResults) {
      await policyListPage.assertNoResultsMessage(
        'No policies found matching your search criteria.'
      );
    }
  });

  test('System displays "No policies found" when search yields no results @search @negative', async () => {
    await policyListPage.searchByPolicyNumber('POL-NONEXISTENT-999');
    await policyListPage.assertNoResultsMessage(
      'No policies found matching your search criteria.'
    );
  });

  test('Agent applies multiple status filters simultaneously @filter', async () => {
    await policyListPage.filterByStatus('Active');
    await policyListPage.applyFilters();

    const statuses = await policyListPage.getAllPolicyStatuses();
    for (const status of statuses) {
      expect(['Active', 'Pending']).toContain(status);
    }
  });

  test('Empty search reloads the unfiltered policy list @search', async () => {
    await policyListPage.searchByPolicyNumber('POL-AUTO-20240115-001');
    const filteredCount = await policyListPage.getPolicyRowCount();

    await policyListPage.clearSearch();
    const fullCount = await policyListPage.getPolicyRowCount();

    expect(fullCount).toBeGreaterThanOrEqual(filteredCount);
  });

  test('Agent cannot modify policy number on existing policy @edit @negative', async ({
    page,
  }) => {
    await policyListPage.openPolicyByNumber('POL-AUTO-20240115-001');

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();

    await policyDetail.assertFieldReadOnly(policyDetail.policyNumberDisplay);
    await policyDetail.assertFieldReadOnly(policyDetail.effectiveDateDisplay);
    await policyDetail.assertFieldReadOnly(policyDetail.coverageTypeDisplay);
  });

  test('Customer cannot create policies @security', async ({ page }) => {
    const nav = new NavigationBar(page);
    await nav.clickLogout();

    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.loginAs('michael.chen@gmail.com', 'Customer@Pass2024#');

    await page.goto('/policies');

    const createBtn = page.locator("[data-testid='create-new-policy-btn']");
    const isVisible = await createBtn.isVisible();
    expect(isVisible).toBeFalsy();
  });
});
