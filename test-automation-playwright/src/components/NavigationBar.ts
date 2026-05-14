import { Page, Locator, expect } from '@playwright/test';

export class NavigationBar {
  readonly page: Page;

  // Primary navigation links
  readonly kemperNavLogo: Locator;
  readonly dashboardNavLink: Locator;
  readonly policiesNavLink: Locator;
  readonly claimsNavLink: Locator;
  readonly paymentsNavLink: Locator;
  readonly documentsNavLink: Locator;
  readonly reportsNavLink: Locator;

  // User menu
  readonly userMenuTrigger: Locator;
  readonly userMenuProfileLink: Locator;
  readonly userMenuSettingsLink: Locator;
  readonly userMenuLogoutLink: Locator;
  readonly userDisplayName: Locator;
  readonly userRoleBadge: Locator;

  // Notifications
  readonly notificationsBell: Locator;
  readonly notificationsBadgeCount: Locator;
  readonly notificationsDropdown: Locator;

  // Search
  readonly globalSearchInput: Locator;
  readonly globalSearchButton: Locator;

  constructor(page: Page) {
    this.page = page;

    this.kemperNavLogo = page.locator("[data-testid='nav-logo']");
    this.dashboardNavLink = page.locator("[data-testid='nav-dashboard']");
    this.policiesNavLink = page.locator("[data-testid='nav-policies']");
    this.claimsNavLink = page.locator("[data-testid='nav-claims']");
    this.paymentsNavLink = page.locator("[data-testid='nav-payments']");
    this.documentsNavLink = page.locator("[data-testid='nav-documents']");
    this.reportsNavLink = page.locator("[data-testid='nav-reports']");

    this.userMenuTrigger = page.locator("[data-testid='user-menu-trigger']");
    this.userMenuProfileLink = page.locator("[data-testid='user-menu-profile']");
    this.userMenuSettingsLink = page.locator("[data-testid='user-menu-settings']");
    this.userMenuLogoutLink = page.locator("[data-testid='user-menu-logout']");
    this.userDisplayName = page.locator("[data-testid='user-display-name']");
    this.userRoleBadge = page.locator("[data-testid='user-role-badge']");

    this.notificationsBell = page.locator("[data-testid='notifications-bell']");
    this.notificationsBadgeCount = page.locator("[data-testid='notifications-badge-count']");
    this.notificationsDropdown = page.locator("[data-testid='notifications-dropdown']");

    this.globalSearchInput = page.locator("[data-testid='global-search-input']");
    this.globalSearchButton = page.locator("[data-testid='global-search-btn']");
  }

  // Navigation actions
  async clickLogo(): Promise<void> {
    await this.kemperNavLogo.click();
  }

  async clickDashboardLink(): Promise<void> {
    await this.dashboardNavLink.click();
  }

  async clickPoliciesLink(): Promise<void> {
    await this.policiesNavLink.click();
  }

  async clickClaimsLink(): Promise<void> {
    await this.claimsNavLink.click();
  }

  async clickPaymentsLink(): Promise<void> {
    await this.paymentsNavLink.click();
  }

  async clickDocumentsLink(): Promise<void> {
    await this.documentsNavLink.click();
  }

  async clickReportsLink(): Promise<void> {
    await this.reportsNavLink.click();
  }

  // User menu actions
  async openUserMenu(): Promise<void> {
    await this.userMenuTrigger.click();
    await this.userMenuLogoutLink.waitFor({ state: 'visible' });
  }

  async clickLogout(): Promise<void> {
    await this.openUserMenu();
    await this.userMenuLogoutLink.click();
  }

  async clickUserProfile(): Promise<void> {
    await this.openUserMenu();
    await this.userMenuProfileLink.click();
  }

  async clickSettings(): Promise<void> {
    await this.openUserMenu();
    await this.userMenuSettingsLink.click();
  }

  // Notifications
  async clickNotificationsBell(): Promise<void> {
    await this.notificationsBell.click();
    await this.notificationsDropdown.waitFor({ state: 'visible' });
  }

  // Global search
  async performGlobalSearch(searchTerm: string): Promise<void> {
    await this.globalSearchInput.fill(searchTerm);
    await this.globalSearchButton.click();
  }

  // Assertions
  async assertUserRole(expectedRole: string): Promise<void> {
    await expect(this.userRoleBadge).toContainText(expectedRole);
  }

  async assertUserDisplayName(expectedName: string): Promise<void> {
    await expect(this.userDisplayName).toContainText(expectedName);
  }

  // Query methods
  async getLoggedInUserDisplayName(): Promise<string> {
    return (await this.userDisplayName.textContent()) || '';
  }

  async getUserRoleBadge(): Promise<string> {
    return (await this.userRoleBadge.textContent()) || '';
  }

  async getNotificationsBadgeCount(): Promise<number> {
    const visible = await this.notificationsBadgeCount.isVisible();
    if (!visible) return 0;
    const text = ((await this.notificationsBadgeCount.textContent()) || '').replace(/[^0-9]/g, '');
    return text ? parseInt(text, 10) : 0;
  }

  async isPoliciesLinkActive(): Promise<boolean> {
    const ariaCurrent = await this.policiesNavLink.getAttribute('aria-current');
    const className = (await this.policiesNavLink.getAttribute('class')) || '';
    return ariaCurrent === 'true' || className.includes('active');
  }

  async isClaimsLinkActive(): Promise<boolean> {
    const ariaCurrent = await this.claimsNavLink.getAttribute('aria-current');
    const className = (await this.claimsNavLink.getAttribute('class')) || '';
    return ariaCurrent === 'true' || className.includes('active');
  }

  async isDashboardLinkActive(): Promise<boolean> {
    const ariaCurrent = await this.dashboardNavLink.getAttribute('aria-current');
    const className = (await this.dashboardNavLink.getAttribute('class')) || '';
    return ariaCurrent === 'true' || className.includes('active');
  }
}
