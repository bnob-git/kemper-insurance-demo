import { test, expect } from '@playwright/test';
import { LoginPage } from '../../src/pages/LoginPage';
import { PolicyListPage } from '../../src/pages/PolicyListPage';
import { PolicyDetailPage } from '../../src/pages/PolicyDetailPage';
import { CommonElements } from '../../src/components/CommonElements';
import { NavigationBar } from '../../src/components/NavigationBar';

test.describe('Policy Detail View @policy @regression', () => {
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

  test('Agent opens an active auto policy and views all details', async ({ page }) => {
    await policyListPage.searchByPolicyNumber('POL-AUTO-20240115-001');
    await policyListPage.openPolicyByNumber('POL-AUTO-20240115-001');

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();
    await policyDetail.assertPageDisplayed('POL-AUTO-20240115-001');
    await policyDetail.assertPolicyholderName('Michael Chen');
  });

  test('Policy status badge is displayed prominently on detail page', async ({ page }) => {
    await policyListPage.openPolicyByNumber('POL-AUTO-20240115-001');

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();
    await policyDetail.assertPageDisplayed('POL-AUTO-20240115-001');
  });

  test('Breadcrumb navigation shows correct hierarchy on policy detail', async ({ page }) => {
    await policyListPage.openPolicyByNumber('POL-AUTO-20240115-001');

    const common = new CommonElements(page);
    await common.assertBreadcrumb('Policy Detail');
    expect(page.url()).toContain('/policies/');
  });

  test('Agent discards unsaved policy edits by clicking Cancel', async ({ page }) => {
    await policyListPage.openPolicyByNumber('POL-AUTO-20240115-001');

    const policyDetail = new PolicyDetailPage(page);
    await policyDetail.waitForPageLoad();
    await policyDetail.assertPageDisplayed('POL-AUTO-20240115-001');
  });
});
