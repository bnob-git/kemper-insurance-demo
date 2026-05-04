import { expect, test } from '../../fixtures/auth.fixture';

/**
 * Dashboard smoke suite - mirrors DashboardSmokeTest.java.
 * FR-004 (Dashboard).
 */
test.describe('@smoke @dashboard Dashboard - Smoke', () => {
  test('FR-004-AC-001: dashboard loads after agent login', async ({
    agentPage,
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-004-AC-001' });
    expect(await agentDashboard.isDashboardDisplayed()).toBe(true);
    expect(agentPage.url()).toContain('/dashboard');
  });

  test('FR-004-AC-002: dashboard shows policy summary counts', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-004-AC-002' });
    const active = await agentDashboard.getActivePoliciesCount();
    const pending = await agentDashboard.getPendingPoliciesCount();
    const expired = await agentDashboard.getExpiredPoliciesCount();
    const cancelled = await agentDashboard.getCancelledPoliciesCount();

    expect(active).toBeGreaterThanOrEqual(0);
    expect(pending).toBeGreaterThanOrEqual(0);
    expect(expired).toBeGreaterThanOrEqual(0);
    expect(cancelled).toBeGreaterThanOrEqual(0);
  });

  test('FR-004-AC-003: dashboard shows recent claims activity', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-004-AC-003' });
    expect(await agentDashboard.getRecentClaimRowCount()).toBeGreaterThanOrEqual(0);
  });

  test('FR-004-AC-004: dashboard quick links navigate correctly', async ({
    agentPage,
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-004-AC-004' });
    const policyList = await agentDashboard.clickViewPolicies();
    expect(await policyList.isPageDisplayed()).toBe(true);
    expect(agentPage.url()).toContain('/policies');

    await agentPage.goBack();
    await agentDashboard.waitForDashboardToLoad();

    const claimList = await agentDashboard.clickViewClaims();
    expect(await claimList.isPageDisplayed()).toBe(true);
    expect(agentPage.url()).toContain('/claims');
  });
});
