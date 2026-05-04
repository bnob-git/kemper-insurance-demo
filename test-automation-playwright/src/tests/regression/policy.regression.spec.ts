import { expect, test } from '../../fixtures/auth.fixture';
import { ACTIVE_AUTO_POLICY } from '../../utils/data.util';
import { getOneYearExpirationDate, getTodayFormatted } from '../../utils/date.util';

/**
 * Policy regression suite. Mirrors PolicyRegressionTest.java.
 * FR-002 (Policy Management).
 */
test.describe('@regression @policy Policy regression', () => {
  test('FR-002-AC-001: policy list shows all policies for the agent', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-001' });
    const policyList = await agentDashboard.clickViewPolicies();
    expect(await policyList.isPageDisplayed()).toBe(true);
    expect(await policyList.getPolicyRowCount()).toBeGreaterThan(0);
  });

  test('FR-002-AC-002: filter policies by Auto coverage type', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-002' });
    const policyList = await agentDashboard.clickViewPolicies();
    await policyList.filterByCoverageType('Auto');
    await policyList.applyFilters();

    const filteredCount = await policyList.getPolicyRowCount();
    if (filteredCount > 0) {
      const types = await policyList.getAllCoverageTypes();
      for (const type of types) {
        expect(type).toContain('Auto');
      }
    }
  });

  test('FR-002-AC-002b: filter policies by Home coverage type', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-002b' });
    const policyList = await agentDashboard.clickViewPolicies();
    await policyList.filterByCoverageType('Home');
    await policyList.applyFilters();

    const types = await policyList.getAllCoverageTypes();
    for (const type of types) {
      expect(type).toContain('Home');
    }
  });

  test('FR-002-AC-003: filter policies by Active status', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-003' });
    const policyList = await agentDashboard.clickViewPolicies();
    await policyList.filterByStatus('Active');
    await policyList.applyFilters();

    const statuses = await policyList.getAllPolicyStatuses();
    for (const status of statuses) {
      expect(status).toBe('Active');
    }
  });

  test('FR-002-AC-003b: filter policies by Cancelled status', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-003b' });
    const policyList = await agentDashboard.clickViewPolicies();
    await policyList.filterByStatus('Cancelled');
    await policyList.applyFilters();

    const statuses = await policyList.getAllPolicyStatuses();
    for (const status of statuses) {
      expect(status).toBe('Cancelled');
    }
  });

  test('FR-002-AC-004: search policy by policy number', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-004' });
    const policyList = await agentDashboard.clickViewPolicies();
    const policyNumber = ACTIVE_AUTO_POLICY.policyNumber!;
    await policyList.searchByPolicyNumber(policyNumber);

    expect(await policyList.isNoResultsMessageDisplayed()).toBe(false);
    const results = await policyList.getAllPolicyNumbers();
    expect(results).toContain(policyNumber);
  });

  test('searching for a non-existent policy shows no-results message', async ({
    agentDashboard,
  }) => {
    const policyList = await agentDashboard.clickViewPolicies();
    await policyList.searchByPolicyNumber('POL-DOES-NOT-EXIST-999');
    expect(await policyList.isNoResultsMessageDisplayed()).toBe(true);
  });

  test('clearing filters reloads the full policy list', async ({
    agentDashboard,
  }) => {
    const policyList = await agentDashboard.clickViewPolicies();

    await policyList.filterByStatus('Expired');
    await policyList.applyFilters();
    const filteredCount = await policyList.getPolicyRowCount();

    await policyList.clearFilters();
    const fullCount = await policyList.getPolicyRowCount();

    expect(fullCount).toBeGreaterThanOrEqual(filteredCount);
  });

  test('FR-002-AC-005: create a new Auto insurance policy', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-005' });
    const policyList = await agentDashboard.clickViewPolicies();
    const detail = await policyList.clickCreateNewPolicy();

    await detail.selectCoverageType('Auto');
    await detail.enterPolicyholderName('James Anderson');
    await detail.enterEffectiveDate(getTodayFormatted());
    await detail.enterExpirationDate(getOneYearExpirationDate());
    await detail.enterCoverageLimit('150000');
    await detail.enterDeductibleAmount('750');
    await detail.enterAnnualPremium('1560');
    await detail.enterVehicleVin('WBAEW53464B330547');
    await detail.enterVehicleMake('BMW');
    await detail.enterVehicleModel('3 Series');
    await detail.enterVehicleYear('2020');
    await detail.clickSaveButton();

    expect((await detail.getPolicyStatus()).length).toBeGreaterThan(0);
    expect((await detail.getPolicyNumber()).length).toBeGreaterThan(0);
  });

  test('FR-002-AC-006: create a new Home insurance policy', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-006' });
    const policyList = await agentDashboard.clickViewPolicies();
    const detail = await policyList.clickCreateNewPolicy();

    await detail.selectCoverageType('Home');
    await detail.enterPolicyholderName('Patricia Nguyen');
    await detail.enterEffectiveDate(getTodayFormatted());
    await detail.enterExpirationDate(getOneYearExpirationDate());
    await detail.enterCoverageLimit('350000');
    await detail.enterDeductibleAmount('2500');
    await detail.enterAnnualPremium('2184');
    await detail.enterInsuredPropertyAddress('1822 W Belmont Ave, Chicago, IL 60657');
    await detail.selectPropertyType('Single Family');
    await detail.enterYearBuilt('1998');
    await detail.enterSquareFootage('1850');
    await detail.clickSaveButton();

    expect((await detail.getPolicyNumber()).length).toBeGreaterThan(0);
  });

  test('FR-002-AC-007: edit an existing policy coverage limit', async ({
    agentDashboard,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-002-AC-007' });
    const policyList = await agentDashboard.clickViewPolicies();
    const detail = await policyList.openPolicyByNumber(
      ACTIVE_AUTO_POLICY.policyNumber!,
    );

    await detail.clickEditButton();
    await detail.enterCoverageLimit('200000');
    await detail.clickSaveButton();

    const saved = await detail.getCoverageLimit();
    expect(saved).toMatch(/200,?000/);
  });
});
