import { Page, Locator, expect } from '@playwright/test';

export class DashboardPage {
  readonly page: Page;

  // Policy summary cards
  readonly dashboardContainer: Locator;
  readonly activePoliciesCount: Locator;
  readonly pendingPoliciesCount: Locator;
  readonly expiredPoliciesCount: Locator;
  readonly cancelledPoliciesCount: Locator;
  readonly totalPremiumAmount: Locator;
  readonly policiesDueForRenewalCount: Locator;

  // Recent claims activity
  readonly recentClaimsSection: Locator;
  readonly recentClaimRows: Locator;
  readonly openClaimsCount: Locator;
  readonly pendingReviewClaimsCount: Locator;
  readonly closedClaimsCount: Locator;

  // Quick action links
  readonly quickLinkNewClaim: Locator;
  readonly quickLinkViewPolicies: Locator;
  readonly quickLinkViewClaims: Locator;
  readonly quickLinkMakePayment: Locator;
  readonly quickLinkRequestIdCard: Locator;
  readonly quickLinkContactAgent: Locator;

  // Notifications / Alerts
  readonly notificationsPanel: Locator;
  readonly notificationItems: Locator;
  readonly renewalAlertBanner: Locator;
  readonly paymentDueAlert: Locator;

  // Header / User info
  readonly welcomeMessage: Locator;
  readonly loggedInUserName: Locator;
  readonly lastLoginTimestamp: Locator;

  // State indicators
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;

    this.dashboardContainer = page.locator("[data-testid='dashboard-container']");
    this.activePoliciesCount = page.locator("[data-testid='active-policies-count']");
    this.pendingPoliciesCount = page.locator("[data-testid='pending-policies-count']");
    this.expiredPoliciesCount = page.locator("[data-testid='expired-policies-count']");
    this.cancelledPoliciesCount = page.locator("[data-testid='cancelled-policies-count']");
    this.totalPremiumAmount = page.locator("[data-testid='total-premium-amount']");
    this.policiesDueForRenewalCount = page.locator("[data-testid='policies-due-for-renewal']");

    this.recentClaimsSection = page.locator("[data-testid='recent-claims-section']");
    this.recentClaimRows = page.locator("[data-testid='recent-claim-row']");
    this.openClaimsCount = page.locator("[data-testid='open-claims-count']");
    this.pendingReviewClaimsCount = page.locator("[data-testid='pending-review-claims-count']");
    this.closedClaimsCount = page.locator("[data-testid='closed-claims-count']");

    this.quickLinkNewClaim = page.locator("[data-testid='quick-link-new-claim']");
    this.quickLinkViewPolicies = page.locator("[data-testid='quick-link-view-policies']");
    this.quickLinkViewClaims = page.locator("[data-testid='quick-link-view-claims']");
    this.quickLinkMakePayment = page.locator("[data-testid='quick-link-make-payment']");
    this.quickLinkRequestIdCard = page.locator("[data-testid='quick-link-request-id-card']");
    this.quickLinkContactAgent = page.locator("[data-testid='quick-link-contact-agent']");

    this.notificationsPanel = page.locator("[data-testid='notifications-panel']");
    this.notificationItems = page.locator("[data-testid='notification-item']");
    this.renewalAlertBanner = page.locator("[data-testid='renewal-alert-banner']");
    this.paymentDueAlert = page.locator("[data-testid='payment-due-alert']");

    this.welcomeMessage = page.locator("[data-testid='welcome-message']");
    this.loggedInUserName = page.locator("[data-testid='logged-in-user-name']");
    this.lastLoginTimestamp = page.locator("[data-testid='last-login-timestamp']");

    this.loadingSpinner = page.locator("[data-testid='loading-indicator']");
  }

  // Navigation
  async goto(): Promise<void> {
    await this.page.goto('/dashboard');
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<void> {
    await this.dashboardContainer.waitFor({ state: 'visible' });
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Actions
  async clickQuickLinkNewClaim(): Promise<void> {
    await this.quickLinkNewClaim.click();
  }

  async clickQuickLinkViewPolicies(): Promise<void> {
    await this.quickLinkViewPolicies.click();
  }

  async clickQuickLinkViewClaims(): Promise<void> {
    await this.quickLinkViewClaims.click();
  }

  async clickQuickLinkMakePayment(): Promise<void> {
    await this.quickLinkMakePayment.click();
  }

  async clickQuickLinkRequestIdCard(): Promise<void> {
    await this.quickLinkRequestIdCard.click();
  }

  async clickQuickLinkContactAgent(): Promise<void> {
    await this.quickLinkContactAgent.click();
  }

  async clickCountTile(tileName: string): Promise<void> {
    const tileLocator = this.page.locator(
      `[data-testid='count-tile-${tileName.toLowerCase().replace(/ /g, '-')}']`
    );
    await tileLocator.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Assertions
  async assertDashboardLoaded(): Promise<void> {
    await expect(this.dashboardContainer).toBeVisible();
  }

  async assertActivePoliciesCount(expected: string): Promise<void> {
    await expect(this.activePoliciesCount).toContainText(expected);
  }

  async assertWelcomeMessage(firstName: string): Promise<void> {
    await expect(this.welcomeMessage).toContainText(firstName);
  }

  async assertRecentClaimsActivityDisplayed(): Promise<void> {
    await expect(this.recentClaimsSection).toBeVisible();
  }

  async assertTotalPremiumDisplayed(): Promise<void> {
    await expect(this.totalPremiumAmount).toBeVisible();
  }

  async assertRenewalAlertBannerDisplayed(): Promise<void> {
    await expect(this.renewalAlertBanner).toBeVisible();
  }

  async assertRenewalAlertContainsText(expected: string): Promise<void> {
    await expect(this.renewalAlertBanner).toContainText(expected);
  }

  async assertCountTileDisplayed(tileName: string): Promise<void> {
    const tileLocator = this.page.locator(
      `[data-testid='count-tile-${tileName.toLowerCase().replace(/ /g, '-')}']`
    );
    await expect(tileLocator).toBeVisible();
  }

  async assertDashboardContainsText(expected: string): Promise<void> {
    await expect(this.dashboardContainer).toContainText(expected);
  }

  // Query methods
  async getActivePoliciesCount(): Promise<number> {
    const text = (await this.activePoliciesCount.textContent()) || '0';
    return parseInt(text.replace(/[^0-9]/g, ''), 10);
  }

  async getPendingPoliciesCount(): Promise<number> {
    const text = (await this.pendingPoliciesCount.textContent()) || '0';
    return parseInt(text.replace(/[^0-9]/g, ''), 10);
  }

  async getExpiredPoliciesCount(): Promise<number> {
    const text = (await this.expiredPoliciesCount.textContent()) || '0';
    return parseInt(text.replace(/[^0-9]/g, ''), 10);
  }

  async getCancelledPoliciesCount(): Promise<number> {
    const text = (await this.cancelledPoliciesCount.textContent()) || '0';
    return parseInt(text.replace(/[^0-9]/g, ''), 10);
  }

  async getTotalPremiumAmount(): Promise<string> {
    return (await this.totalPremiumAmount.textContent()) || '';
  }

  async getOpenClaimsCount(): Promise<number> {
    const text = (await this.openClaimsCount.textContent()) || '0';
    return parseInt(text.replace(/[^0-9]/g, ''), 10);
  }

  async getWelcomeMessage(): Promise<string> {
    return (await this.welcomeMessage.textContent()) || '';
  }

  async getRecentClaimNumber(rowIndex: number): Promise<string> {
    const row = this.recentClaimRows.nth(rowIndex);
    return (await row.locator("[data-testid='claim-number-cell']").textContent()) || '';
  }

  async getRecentClaimRowCount(): Promise<number> {
    return this.recentClaimRows.count();
  }

  async getNotificationCount(): Promise<number> {
    return this.notificationItems.count();
  }

  async isDashboardDisplayed(): Promise<boolean> {
    return this.dashboardContainer.isVisible();
  }

  async isRenewalAlertBannerDisplayed(): Promise<boolean> {
    return this.renewalAlertBanner.isVisible();
  }

  async getDashboardText(): Promise<string> {
    return (await this.dashboardContainer.textContent()) || '';
  }
}
