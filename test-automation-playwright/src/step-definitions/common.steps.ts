import { Given, When, Then } from '@cucumber/cucumber';
import { strict as assert } from 'node:assert';
import { NavigationBar } from '../components/navigation-bar';
import { KemperWorld } from './world';

/**
 * Step definitions for cross-cutting steps reused across feature files.
 * Ported from CommonSteps.java.
 */

Given('the user is on the {string} page', async function (
  this: KemperWorld,
  pageName: string,
) {
  const path = mapPageNameToPath(pageName);
  await this.getPage().goto(path);
});

When('the user navigates to the {string} section', async function (
  this: KemperWorld,
  section: string,
) {
  const navBar = new NavigationBar(this.getPage());
  switch (section.toLowerCase()) {
    case 'dashboard':
      this.dashboardPage = await navBar.clickDashboardLink();
      await this.dashboardPage.waitForDashboardToLoad();
      break;
    case 'policies':
      this.policyListPage = await navBar.clickPoliciesLink();
      await this.policyListPage.waitForPageLoad();
      break;
    case 'claims':
      this.claimListPage = await navBar.clickClaimsLink();
      await this.claimListPage.waitForPageLoad();
      break;
    default:
      throw new Error(`Unknown navigation section: ${section}`);
  }
});

Then('the URL should contain {string}', async function (
  this: KemperWorld,
  fragment: string,
) {
  assert.ok(
    this.getPage().url().includes(fragment),
    `Expected URL to contain '${fragment}', but got: ${this.getPage().url()}`,
  );
});

Then('the page should display text {string}', async function (
  this: KemperWorld,
  text: string,
) {
  const content = await this.getPage().content();
  assert.ok(content.includes(text), `Page should contain text: ${text}`);
});

Then('the page title should contain {string}', async function (
  this: KemperWorld,
  expectedTitle: string,
) {
  const title = await this.getPage().title();
  assert.ok(
    title.includes(expectedTitle),
    `Title should contain '${expectedTitle}' but was '${title}'`,
  );
});

function mapPageNameToPath(pageName: string): string {
  const map: Record<string, string> = {
    Login: '/login',
    Dashboard: '/dashboard',
    Policies: '/policies',
    Claims: '/claims',
  };
  return map[pageName] ?? '/';
}
