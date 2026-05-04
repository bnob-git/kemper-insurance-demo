import { Locator, Page } from '@playwright/test';
import { BasePage } from './base.page';
import { ClaimListPage } from './claim-list.page';
import { ClaimSubmitPage } from './claim-submit.page';
import { PolicyListPage } from './policy-list.page';

/**
 * DashboardPage - landing page after login. Contains policy and claim
 * summary widgets plus quick-action navigation links.
 *
 * Ported from DashboardPage.java.
 */
export class DashboardPage extends BasePage {
  readonly welcomeMessage: Locator;
  readonly loggedInUserName: Locator;
  readonly userRoleBadge: Locator;
  readonly logoutButton: Locator;
  readonly notificationsBadge: Locator;

  // Policy summary
  readonly activePoliciesCount: Locator;
  readonly pendingPoliciesCount: Locator;
  readonly expiredPoliciesCount: Locator;
  readonly cancelledPoliciesCount: Locator;
  readonly totalPremiumAmount: Locator;
  readonly policiesDueForRenewalCount: Locator;

  // Claims summary
  readonly openClaimsCount: Locator;
  readonly pendingReviewClaimsCount: Locator;
  readonly closedClaimsCount: Locator;
  readonly recentClaimRows: Locator;

  // Quick links
  readonly quickLinkNewClaim: Locator;
  readonly quickLinkViewPolicies: Locator;
  readonly quickLinkViewClaims: Locator;
  readonly quickLinkMakePayment: Locator;
  readonly quickLinkContactAgent: Locator;
  readonly quickLinkRenewPolicy: Locator;
  readonly quickLinkAccountSettings: Locator;
  readonly quickLinkPaymentHistory: Locator;

  constructor(page: Page) {
    super(page);
    this.welcomeMessage = page.locator("[data-testid='dashboard-welcome-msg']");
    this.loggedInUserName = page.locator("[data-testid='logged-in-user-name']");
    this.userRoleBadge = page.locator("[data-testid='user-role-badge']");
    this.logoutButton = page.locator("[data-testid='logout-btn']");
    this.notificationsBadge = page.locator("[data-testid='notifications-badge']");

    this.activePoliciesCount = page.locator("[data-testid='active-policies-count']");
    this.pendingPoliciesCount = page.locator("[data-testid='pending-policies-count']");
    this.expiredPoliciesCount = page.locator("[data-testid='expired-policies-count']");
    this.cancelledPoliciesCount = page.locator(
      "[data-testid='cancelled-policies-count']",
    );
    this.totalPremiumAmount = page.locator("[data-testid='total-premium-amount']");
    this.policiesDueForRenewalCount = page.locator(
      "[data-testid='policies-due-renewal-count']",
    );

    this.openClaimsCount = page.locator("[data-testid='open-claims-count']");
    this.pendingReviewClaimsCount = page.locator(
      "[data-testid='pending-review-claims-count']",
    );
    this.closedClaimsCount = page.locator("[data-testid='closed-claims-count']");
    this.recentClaimRows = page.locator("[data-testid='recent-claim-row']");

    this.quickLinkNewClaim = page.locator("[data-testid='quick-link-new-claim']");
    this.quickLinkViewPolicies = page.locator(
      "[data-testid='quick-link-view-policies']",
    );
    this.quickLinkViewClaims = page.locator("[data-testid='quick-link-view-claims']");
    this.quickLinkMakePayment = page.locator("[data-testid='quick-link-make-payment']");
    this.quickLinkContactAgent = page.locator(
      "[data-testid='quick-link-contact-agent']",
    );
    this.quickLinkRenewPolicy = page.locator(
      "[data-testid='quick-link-renew-policy']",
    );
    this.quickLinkAccountSettings = page.locator(
      "[data-testid='quick-link-account-settings']",
    );
    this.quickLinkPaymentHistory = page.locator(
      "[data-testid='quick-link-payment-history']",
    );
  }

  async waitForDashboardToLoad(): Promise<this> {
    await this.welcomeMessage.waitFor({ state: 'visible' });
    await this.waitForLoadingSpinner();
    return this;
  }

  async isDashboardDisplayed(): Promise<boolean> {
    return this.welcomeMessage.isVisible();
  }

  async getWelcomeMessage(): Promise<string> {
    return (await this.welcomeMessage.textContent())?.trim() ?? '';
  }

  async getLoggedInUserName(): Promise<string> {
    return (await this.loggedInUserName.textContent())?.trim() ?? '';
  }

  async getUserRoleBadge(): Promise<string> {
    return (await this.userRoleBadge.textContent())?.trim() ?? '';
  }

  async clickLogout(): Promise<void> {
    await this.logoutButton.click();
    await this.waitForLoadingSpinner();
  }

  // ---- Policy summary ----

  async getActivePoliciesCount(): Promise<number> {
    return parseCount(await this.activePoliciesCount.textContent());
  }

  async getPendingPoliciesCount(): Promise<number> {
    return parseCount(await this.pendingPoliciesCount.textContent());
  }

  async getExpiredPoliciesCount(): Promise<number> {
    return parseCount(await this.expiredPoliciesCount.textContent());
  }

  async getCancelledPoliciesCount(): Promise<number> {
    return parseCount(await this.cancelledPoliciesCount.textContent());
  }

  async getTotalPremiumAmount(): Promise<string> {
    return (await this.totalPremiumAmount.textContent())?.trim() ?? '';
  }

  async getPoliciesDueForRenewalCount(): Promise<number> {
    return parseCount(await this.policiesDueForRenewalCount.textContent());
  }

  // ---- Claim summary ----

  async getOpenClaimsCount(): Promise<number> {
    return parseCount(await this.openClaimsCount.textContent());
  }

  async getPendingReviewClaimsCount(): Promise<number> {
    return parseCount(await this.pendingReviewClaimsCount.textContent());
  }

  async getClosedClaimsCount(): Promise<number> {
    return parseCount(await this.closedClaimsCount.textContent());
  }

  async getRecentClaimRowCount(): Promise<number> {
    return this.recentClaimRows.count();
  }

  // ---- Quick action navigation ----

  async clickFileNewClaim(): Promise<ClaimSubmitPage> {
    await this.quickLinkNewClaim.click();
    await this.waitForLoadingSpinner();
    return new ClaimSubmitPage(this.page);
  }

  async clickViewPolicies(): Promise<PolicyListPage> {
    await this.quickLinkViewPolicies.click();
    await this.waitForLoadingSpinner();
    return new PolicyListPage(this.page);
  }

  async clickViewClaims(): Promise<ClaimListPage> {
    await this.quickLinkViewClaims.click();
    await this.waitForLoadingSpinner();
    return new ClaimListPage(this.page);
  }

  async clickMakePayment(): Promise<void> {
    await this.quickLinkMakePayment.click();
    await this.waitForLoadingSpinner();
  }

  async clickContactAgent(): Promise<void> {
    await this.quickLinkContactAgent.click();
  }

  async clickRenewPolicy(): Promise<void> {
    await this.quickLinkRenewPolicy.click();
    await this.waitForLoadingSpinner();
  }

  async clickAccountSettings(): Promise<void> {
    await this.quickLinkAccountSettings.click();
    await this.waitForLoadingSpinner();
  }

  async clickPaymentHistory(): Promise<void> {
    await this.quickLinkPaymentHistory.click();
    await this.waitForLoadingSpinner();
  }

  async hasUnreadNotifications(): Promise<boolean> {
    if (!(await this.notificationsBadge.count())) return false;
    return this.notificationsBadge.isVisible();
  }

  async getNotificationCount(): Promise<number> {
    return parseCount(await this.notificationsBadge.textContent());
  }
}

function parseCount(text: string | null | undefined): number {
  if (!text) return 0;
  const match = text.match(/\d+/);
  return match ? Number(match[0]) : 0;
}
