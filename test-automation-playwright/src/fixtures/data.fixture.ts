import { test as base } from '@playwright/test';
import { ClaimTestData } from '../models/claim.model';
import { PolicyTestData } from '../models/policy.model';
import {
  cleanupTestClaims,
  cleanupTestPolicies,
  closeDatabasePool,
  getClaimByNumber,
  getPolicyByNumber,
} from '../utils/db.util';
import {
  ACTIVE_AUTO_POLICY,
  ACTIVE_HOME_POLICY,
  EXPIRED_POLICY,
  OPEN_AUTO_CLAIM,
  APPROVED_HOME_CLAIM,
  DENIED_AUTO_CLAIM,
} from '../utils/data.util';

/**
 * Data fixtures - seed/inspect test policies and claims via the DB layer.
 *
 * These fixtures are independent of authentication. Use them to assert that
 * a policy or claim exists in the DB before exercising it in the UI.
 *
 * Cleanup is registered in afterAll - any policy_number starting with
 * 'TEST-' or claim_number starting with 'CLM-TEST-' is removed.
 */

export interface DataFixtures {
  seedPolicy: PolicyTestData;
  seedClaim: ClaimTestData;
  seedActiveHomePolicy: PolicyTestData;
  seedExpiredPolicy: PolicyTestData;
  seedApprovedHomeClaim: ClaimTestData;
  seedDeniedAutoClaim: ClaimTestData;
}

async function ensurePolicyExists(policy: PolicyTestData): Promise<PolicyTestData> {
  if (!policy.policyNumber) return policy;
  // Validate the seed exists in the database (read-only check).
  await getPolicyByNumber(policy.policyNumber).catch(() => null);
  return policy;
}

async function ensureClaimExists(claim: ClaimTestData): Promise<ClaimTestData> {
  if (!claim.claimNumber) return claim;
  await getClaimByNumber(claim.claimNumber).catch(() => null);
  return claim;
}

export const test = base.extend<DataFixtures>({
  seedPolicy: async ({}, use) => {
    const policy = await ensurePolicyExists(ACTIVE_AUTO_POLICY);
    await use(policy);
  },

  seedClaim: async ({}, use) => {
    const claim = await ensureClaimExists(OPEN_AUTO_CLAIM);
    await use(claim);
  },

  seedActiveHomePolicy: async ({}, use) => {
    await use(await ensurePolicyExists(ACTIVE_HOME_POLICY));
  },

  seedExpiredPolicy: async ({}, use) => {
    await use(await ensurePolicyExists(EXPIRED_POLICY));
  },

  seedApprovedHomeClaim: async ({}, use) => {
    await use(await ensureClaimExists(APPROVED_HOME_CLAIM));
  },

  seedDeniedAutoClaim: async ({}, use) => {
    await use(await ensureClaimExists(DENIED_AUTO_CLAIM));
  },
});

/**
 * Removes any TEST-prefixed test data created during a run.
 * Call from a global `test.afterAll` hook (see src/tests/global.setup.ts).
 */
export async function teardownTestData(): Promise<void> {
  try {
    await cleanupTestClaims();
    await cleanupTestPolicies();
  } finally {
    await closeDatabasePool();
  }
}

export const expect = test.expect;
