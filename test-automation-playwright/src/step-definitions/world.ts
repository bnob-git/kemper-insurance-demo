import {
  Before,
  After,
  setWorldConstructor,
  setDefaultTimeout,
  World,
  IWorldOptions,
} from '@cucumber/cucumber';
import { Browser, BrowserContext, Page, chromium } from '@playwright/test';
import { LoginPage } from '../pages/login.page';
import { DashboardPage } from '../pages/dashboard.page';
import { PolicyListPage } from '../pages/policy-list.page';
import { PolicyDetailPage } from '../pages/policy-detail.page';
import { ClaimListPage } from '../pages/claim-list.page';
import { ClaimDetailPage } from '../pages/claim-detail.page';
import { ClaimSubmitPage } from '../pages/claim-submit.page';

setDefaultTimeout(60_000);

/**
 * KemperWorld - Cucumber.js custom World shared across step definitions.
 *
 * Provides the browser, context, and page references plus convenience
 * accessors for the page object instances used by the step files.
 */
export class KemperWorld extends World {
  browser?: Browser;
  context?: BrowserContext;
  page?: Page;

  loginPage?: LoginPage;
  dashboardPage?: DashboardPage;
  policyListPage?: PolicyListPage;
  policyDetailPage?: PolicyDetailPage;
  claimListPage?: ClaimListPage;
  claimDetailPage?: ClaimDetailPage;
  claimSubmitPage?: ClaimSubmitPage;

  constructor(options: IWorldOptions) {
    super(options);
  }

  getPage(): Page {
    if (!this.page) {
      throw new Error('Browser page is not initialized; check Before hook');
    }
    return this.page;
  }
}

setWorldConstructor(KemperWorld);

Before(async function (this: KemperWorld) {
  const headless = process.env.HEADLESS !== 'false';
  this.browser = await chromium.launch({ headless });
  this.context = await this.browser.newContext({
    baseURL: process.env.BASE_URL ?? 'http://localhost:4200',
  });
  this.page = await this.context.newPage();
  this.loginPage = new LoginPage(this.page);
  await this.loginPage.goto();
});

After(async function (this: KemperWorld) {
  if (this.context) await this.context.close();
  if (this.browser) await this.browser.close();
});
