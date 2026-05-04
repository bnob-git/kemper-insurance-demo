import { Locator, Page } from '@playwright/test';
import { ClaimListPage } from '../pages/claim-list.page';
import { DashboardPage } from '../pages/dashboard.page';
import { PolicyListPage } from '../pages/policy-list.page';

/**
 * NavigationBar - shared header navigation across the portal.
 * Ported from NavigationBar.java.
 */
export class NavigationBar {
  protected readonly page: Page;

  readonly dashboardLink: Locator;
  readonly policiesLink: Locator;
  readonly claimsLink: Locator;
  readonly reportsLink: Locator;
  readonly userMenuButton: Locator;
  readonly userMenuLogoutItem: Locator;
  readonly userMenuProfileItem: Locator;
  readonly userMenuSettingsItem: Locator;
  readonly loggedInUserName: Locator;

  constructor(page: Page) {
    this.page = page;
    this.dashboardLink = page.locator("[data-testid='nav-dashboard']");
    this.policiesLink = page.locator("[data-testid='nav-policies']");
    this.claimsLink = page.locator("[data-testid='nav-claims']");
    this.reportsLink = page.locator("[data-testid='nav-reports']");
    this.userMenuButton = page.locator("[data-testid='user-menu-btn']");
    this.userMenuLogoutItem = page.locator("[data-testid='user-menu-logout']");
    this.userMenuProfileItem = page.locator("[data-testid='user-menu-profile']");
    this.userMenuSettingsItem = page.locator("[data-testid='user-menu-settings']");
    this.loggedInUserName = page.locator("[data-testid='nav-logged-in-user']");
  }

  async clickDashboardLink(): Promise<DashboardPage> {
    await this.dashboardLink.click();
    return new DashboardPage(this.page);
  }

  async clickPoliciesLink(): Promise<PolicyListPage> {
    await this.policiesLink.click();
    return new PolicyListPage(this.page);
  }

  async clickClaimsLink(): Promise<ClaimListPage> {
    await this.claimsLink.click();
    return new ClaimListPage(this.page);
  }

  async clickReportsLink(): Promise<void> {
    await this.reportsLink.click();
  }

  async openUserMenu(): Promise<this> {
    await this.userMenuButton.click();
    await this.userMenuLogoutItem.waitFor({ state: 'visible' });
    return this;
  }

  async logout(): Promise<void> {
    await this.openUserMenu();
    await this.userMenuLogoutItem.click();
  }

  async openProfile(): Promise<void> {
    await this.openUserMenu();
    await this.userMenuProfileItem.click();
  }

  async openSettings(): Promise<void> {
    await this.openUserMenu();
    await this.userMenuSettingsItem.click();
  }

  async getLoggedInUserName(): Promise<string> {
    return (await this.loggedInUserName.textContent())?.trim() ?? '';
  }
}
