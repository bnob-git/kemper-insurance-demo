import { test, expect } from '@playwright/test';
import { LoginPage } from '../../src/pages/LoginPage';
import { ClaimListPage } from '../../src/pages/ClaimListPage';
import { ClaimDetailPage } from '../../src/pages/ClaimDetailPage';
import { NavigationBar } from '../../src/components/NavigationBar';

test.describe('Claim Tracking @claim @claim-tracking @regression', () => {
  let claimListPage: ClaimListPage;

  test.beforeEach(async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.loginAs('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    const nav = new NavigationBar(page);
    await nav.clickClaimsLink();

    claimListPage = new ClaimListPage(page);
    await claimListPage.waitForPageLoad();
  });

  test('Agent views the complete list of all claims @smoke', async ({ page }) => {
    await claimListPage.assertMinimumClaimCount(1);
    expect(page.url()).toContain('/claims');
  });

  test('Agent filters claims by Open status @filter', async () => {
    await claimListPage.filterByStatus('Open');
    await claimListPage.applyFilters();
    await claimListPage.assertAllClaimsHaveStatus('Open');
  });

  test('Agent filters claims by Denied status @filter', async () => {
    await claimListPage.filterByStatus('Denied');
    await claimListPage.applyFilters();
    await claimListPage.assertAllClaimsHaveStatus('Denied');
  });

  test('Agent filters claims by Approved status @filter', async () => {
    await claimListPage.filterByStatus('Approved');
    await claimListPage.applyFilters();
    await claimListPage.assertAllClaimsHaveStatus('Approved');
  });

  test('Agent opens a claim to view full claim details @claim-detail @smoke', async ({
    page,
  }) => {
    await claimListPage.openClaimByNumber('CLM-2024-AUTO-00441');

    const claimDetail = new ClaimDetailPage(page);
    await claimDetail.waitForPageLoad();
    await claimDetail.assertPageDisplayed();
    await claimDetail.assertClaimNumber('CLM-2024-AUTO-00441');
  });

  test('Approved claim shows full status progression in timeline @status-history', async ({
    page,
  }) => {
    await claimListPage.openClaimByNumber('CLM-2024-HOME-00187');

    const claimDetail = new ClaimDetailPage(page);
    await claimDetail.waitForPageLoad();
    await claimDetail.assertStatusHistoryProgression('Submitted', 'Approved');
  });

  test('Denied claim displays the denial reason code and explanation @denied-claim @high-priority', async ({
    page,
  }) => {
    await claimListPage.openClaimByNumber('CLM-2023-AUTO-00892');

    const claimDetail = new ClaimDetailPage(page);
    await claimDetail.waitForPageLoad();
    await claimDetail.assertDenialReasonDisplayed();
    await claimDetail.assertDenialReasonCodeDisplayed();
  });

  test('Clearing claim filters reloads the full unfiltered list @filter', async () => {
    await claimListPage.filterByStatus('Open');
    await claimListPage.applyFilters();

    await claimListPage.clearFilters();

    await claimListPage.assertMinimumClaimCount(1);
  });
});
