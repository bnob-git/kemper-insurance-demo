import { Pool, QueryResult } from 'pg';

/**
 * Database utility for direct database validation in Kemper Insurance tests.
 * Ported from DatabaseUtils.java to use node-postgres.
 *
 * Connection configuration is read from environment variables:
 *   DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD, DB_POOL_SIZE
 *
 * In production, the configured DB user should be READ-ONLY. Tests must
 * NOT mutate production data.
 */

// SQL constants - identical to DatabaseUtils.java with `?` -> `$N` substitution.
const GET_POLICY_BY_NUMBER = 'SELECT * FROM policies WHERE policy_number = $1';
const GET_CLAIM_BY_NUMBER = 'SELECT * FROM claims WHERE claim_number = $1';
const GET_USER_BY_EMAIL = 'SELECT * FROM users WHERE email = $1';
const GET_CLAIMS_FOR_POLICY =
  'SELECT * FROM claims WHERE policy_id = (SELECT id FROM policies WHERE policy_number = $1)';
const COUNT_ACTIVE_POLICIES =
  "SELECT COUNT(*) FROM policies WHERE status = 'ACTIVE' AND customer_id = $1";
const GET_CLAIM_STATUS = 'SELECT status FROM claims WHERE claim_number = $1';
const UPDATE_CLAIM_STATUS =
  'UPDATE claims SET status = $1, updated_at = NOW() WHERE claim_number = $2';
const DELETE_TEST_POLICIES = "DELETE FROM policies WHERE policy_number LIKE 'TEST-%'";
const DELETE_TEST_CLAIMS = "DELETE FROM claims WHERE claim_number LIKE 'CLM-TEST-%'";

export type DbRow = Record<string, unknown>;

let pool: Pool | null = null;

function getPool(): Pool {
  if (pool) return pool;
  pool = new Pool({
    host: process.env.DB_HOST ?? 'localhost',
    port: Number(process.env.DB_PORT ?? '5432'),
    database: process.env.DB_NAME ?? 'kemper_insurance',
    user: process.env.DB_USERNAME ?? 'kemper_user',
    password: process.env.DB_PASSWORD ?? 'kemper_pass',
    max: Number(process.env.DB_POOL_SIZE ?? '5'),
    idleTimeoutMillis: 30_000,
    connectionTimeoutMillis: Number(process.env.DB_CONNECTION_TIMEOUT_MS ?? '30000'),
  });
  return pool;
}

async function querySingleRow(sql: string, ...params: unknown[]): Promise<DbRow | null> {
  const result: QueryResult<DbRow> = await getPool().query(sql, params);
  return result.rows.length > 0 ? result.rows[0] : null;
}

async function queryMultipleRows(sql: string, ...params: unknown[]): Promise<DbRow[]> {
  const result: QueryResult<DbRow> = await getPool().query(sql, params);
  return result.rows;
}

async function queryCount(sql: string, ...params: unknown[]): Promise<number> {
  const result = await getPool().query<{ count: string }>(sql, params);
  if (result.rows.length === 0) return 0;
  return Number(result.rows[0].count);
}

// ---------------------------------------------------------------
// Policy queries
// ---------------------------------------------------------------

export async function getPolicyByNumber(policyNumber: string): Promise<DbRow | null> {
  return querySingleRow(GET_POLICY_BY_NUMBER, policyNumber);
}

export async function getPolicyStatus(policyNumber: string): Promise<string | null> {
  const policy = await getPolicyByNumber(policyNumber);
  return policy ? ((policy.status as string) ?? null) : null;
}

export async function policyExists(policyNumber: string): Promise<boolean> {
  return (await getPolicyByNumber(policyNumber)) !== null;
}

export async function getActivePolicyCountForCustomer(customerId: string): Promise<number> {
  return queryCount(COUNT_ACTIVE_POLICIES, customerId);
}

// ---------------------------------------------------------------
// Claim queries
// ---------------------------------------------------------------

export async function getClaimByNumber(claimNumber: string): Promise<DbRow | null> {
  return querySingleRow(GET_CLAIM_BY_NUMBER, claimNumber);
}

export async function getClaimStatus(claimNumber: string): Promise<string | null> {
  const result = await getPool().query<{ status: string }>(GET_CLAIM_STATUS, [claimNumber]);
  return result.rows.length > 0 ? result.rows[0].status : null;
}

export async function getClaimsForPolicy(policyNumber: string): Promise<DbRow[]> {
  return queryMultipleRows(GET_CLAIMS_FOR_POLICY, policyNumber);
}

export async function claimExists(claimNumber: string): Promise<boolean> {
  return (await getClaimByNumber(claimNumber)) !== null;
}

export async function updateClaimStatus(
  claimNumber: string,
  newStatus: string,
): Promise<void> {
  const result = await getPool().query(UPDATE_CLAIM_STATUS, [newStatus, claimNumber]);
  if (result.rowCount === 0) {
    throw new Error(`No claim found with number: ${claimNumber}`);
  }
}

// ---------------------------------------------------------------
// User queries
// ---------------------------------------------------------------

export async function getUserByEmail(email: string): Promise<DbRow | null> {
  return querySingleRow(GET_USER_BY_EMAIL, email);
}

export async function userExists(email: string): Promise<boolean> {
  return (await getUserByEmail(email)) !== null;
}

// ---------------------------------------------------------------
// Test data cleanup
// ---------------------------------------------------------------

export async function cleanupTestPolicies(): Promise<number> {
  const result = await getPool().query(DELETE_TEST_POLICIES);
  return result.rowCount ?? 0;
}

export async function cleanupTestClaims(): Promise<number> {
  const result = await getPool().query(DELETE_TEST_CLAIMS);
  return result.rowCount ?? 0;
}

// ---------------------------------------------------------------
// Lifecycle
// ---------------------------------------------------------------

export async function closeDatabasePool(): Promise<void> {
  if (pool) {
    await pool.end();
    pool = null;
  }
}
