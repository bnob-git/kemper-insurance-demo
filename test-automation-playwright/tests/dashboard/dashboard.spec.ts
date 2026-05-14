import { test, expect } from '@playwright/test';
import { LoginPage } from '../../src/pages/LoginPage';
import { DashboardPage } from '../../src/pages/DashboardPage';
import { CommonElements } from '../../src/components/CommonElements';

test.describe('Dashboard @dashboard @smoke @regression', () => {
  let dashboardPage: DashboardPage;

  test.beforeEach(async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.loginAs('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    dashboardPage = new DashboardPage(page);
    await dashboardPage.waitForPageLoad();
  });

  test('Dashboard loads successfully with policy summary section @smoke', async () => {
    await dashboardPage.assertDashboardLoaded();
    await dashboardPage.assertActivePoliciesCount('5');
  });

  test('Dashboard shows the recent claims activity feed @smoke', async () => {
    await dashboardPage.assertRecentClaimsActivityDisplayed();
  });

  test('Dashboard "File a New Claim" quick link navigates to claim form @quick-links @smoke', async ({
    page,
  }) => {
    await dashboardPage.clickQuickLinkNewClaim();
    expect(page.url()).toContain('/claims/new');
  });

  test('Dashboard "View All Policies" quick link navigates to policy list @quick-links', async ({
    page,
  }) => {
    await dashboardPage.clickQuickLinkViewPolicies();
    expect(page.url()).toContain('/policies');
  });

  test('Dashboard "View All Claims" quick link navigates to claims list @quick-links', async ({
    page,
  }) => {
    await dashboardPage.clickQuickLinkViewClaims();
    expect(page.url()).toContain('/claims');
  });

  test('Dashboard displays total premium amount with dollar formatting @premium-display', async () => {
    await dashboardPage.assertTotalPremiumDisplayed();
  });

  test('Dashboard breadcrumb indicates user is on the Dashboard @navigation', async ({
    page,
  }) => {
    const common = new CommonElements(page);
    await common.assertBreadcrumb('Dashboard');
    expect(page.url()).toContain('/dashboard');
  });

  test('Dashboard welcome message includes the logged-in user\'s first name @personalization', async () => {
    await dashboardPage.assertDashboardLoaded();
    await dashboardPage.assertWelcomeMessage('Sarah');
  });

  test('Renewal alert banner appears when policies expire within 30 days @renewal-alert', async () => {
    await dashboardPage.assertRenewalAlertBannerDisplayed();
    await dashboardPage.assertRenewalAlertContainsText('expiring within the next 30 days');
    await expect(dashboardPage.renewalAlertBanner.locator('a')).toContainText('Renew Now');
  });

  test('Notifications panel displays at most 3 unread notifications @notifications', async () => {
    const count = await dashboardPage.getNotificationCount();
    expect(count).toBeLessThanOrEqual(3);
  });

  test('Dashboard policy summary shows all four count tiles @policy-summary', async () => {
    await dashboardPage.assertCountTileDisplayed('Active Policies');
    await dashboardPage.assertCountTileDisplayed('Pending Policies');
    await dashboardPage.assertCountTileDisplayed('Expired Policies');
    await dashboardPage.assertCountTileDisplayed('Renewals Due');
  });

  test('Clicking Active Policies tile navigates to filtered policy list @policy-summary @navigation', async ({
    page,
  }) => {
    await dashboardPage.clickCountTile('Active Policies');
    expect(page.url()).toContain('/policies');
  });

  test('Dashboard "Make a Payment" quick link navigates to payments page @quick-links', async ({
    page,
  }) => {
    await dashboardPage.clickQuickLinkMakePayment();
    expect(page.url()).toContain('/payments');
  });

  test('Dashboard "Request ID Card" quick link navigates to documents page @quick-links', async ({
    page,
  }) => {
    await dashboardPage.clickQuickLinkRequestIdCard();
    expect(page.url()).toContain('/documents');
  });

  test('Widget shows graceful error when API times out @exception', async ({ page }) => {
    await page.route('**/api/policies/summary**', (route) =>
      route.fulfill({ status: 504, body: 'Gateway Timeout' })
    );
    await page.reload();

    await expect(page.locator("[data-testid='policy-summary-error']")).toContainText(
      'Unable to load policy summary'
    );
    await expect(page.locator("[data-testid='retry-btn']")).toBeVisible();
  });

  test('Customer with no policies sees onboarding prompt @customer', async ({ page }) => {
    const loginPage = new LoginPage(page);
    await page.goto('/login');
    await loginPage.loginAs('new.customer@gmail.com', 'NewCustomer@2024!');

    const newDashboard = new DashboardPage(page);
    await newDashboard.waitForPageLoad();
    await newDashboard.assertDashboardContainsText(
      'Get started — get a free insurance quote today.'
    );
  });

  test('Unauthenticated user is redirected away from dashboard @security', async ({ page }) => {
    const newContext = await page.context().browser()!.newContext();
    const newPage = await newContext.newPage();
    await newPage.goto('/dashboard');

    expect(newPage.url()).toContain('/login');
    await newContext.close();
  });
});
