import { Pool, PoolClient, QueryResult } from 'pg';
import dotenv from 'dotenv';

dotenv.config();

// Standard query constants for Kemper Insurance DB schema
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

let pool: Pool | null = null;

function getPool(): Pool {
  if (!pool) {
    pool = new Pool({
      host: process.env.DB_HOST || 'localhost',
      port: parseInt(process.env.DB_PORT || '5432', 10),
      database: process.env.DB_NAME || 'kemper_insurance',
      user: process.env.DB_USER || 'sa',
      password: process.env.DB_PASSWORD || '',
    });
  }
  return pool;
}

// ----------------------------------------------------------
// Connection management
// ----------------------------------------------------------

export async function connect(): Promise<PoolClient> {
  const client = await getPool().connect();
  return client;
}

export async function disconnect(): Promise<void> {
  if (pool) {
    await pool.end();
    pool = null;
  }
}

// ----------------------------------------------------------
// Policy queries
// ----------------------------------------------------------

export async function getPolicyByNumber(
  policyNumber: string
): Promise<Record<string, unknown> | null> {
  const result: QueryResult = await getPool().query(GET_POLICY_BY_NUMBER, [policyNumber]);
  return result.rows.length > 0 ? result.rows[0] : null;
}

export async function getPolicyStatus(policyNumber: string): Promise<string | null> {
  const policy = await getPolicyByNumber(policyNumber);
  return policy ? (policy.status as string) : null;
}

export async function policyExists(policyNumber: string): Promise<boolean> {
  return (await getPolicyByNumber(policyNumber)) !== null;
}

export async function getActivePolicyCountForCustomer(customerId: string): Promise<number> {
  const result = await getPool().query(COUNT_ACTIVE_POLICIES, [customerId]);
  return parseInt(result.rows[0]?.count || '0', 10);
}

// ----------------------------------------------------------
// Claim queries
// ----------------------------------------------------------

export async function getClaimByNumber(
  claimNumber: string
): Promise<Record<string, unknown> | null> {
  const result = await getPool().query(GET_CLAIM_BY_NUMBER, [claimNumber]);
  return result.rows.length > 0 ? result.rows[0] : null;
}

export async function getClaimStatus(claimNumber: string): Promise<string | null> {
  const result = await getPool().query(GET_CLAIM_STATUS, [claimNumber]);
  return result.rows.length > 0 ? (result.rows[0].status as string) : null;
}

export async function getClaimsForPolicy(
  policyNumber: string
): Promise<Record<string, unknown>[]> {
  const result = await getPool().query(GET_CLAIMS_FOR_POLICY, [policyNumber]);
  return result.rows;
}

export async function claimExists(claimNumber: string): Promise<boolean> {
  return (await getClaimByNumber(claimNumber)) !== null;
}

export async function updateClaimStatus(claimNumber: string, newStatus: string): Promise<void> {
  const result = await getPool().query(UPDATE_CLAIM_STATUS, [newStatus, claimNumber]);
  if (result.rowCount === 0) {
    throw new Error(`No claim found with number: ${claimNumber}`);
  }
}

// ----------------------------------------------------------
// User queries
// ----------------------------------------------------------

export async function getUserByEmail(email: string): Promise<Record<string, unknown> | null> {
  const result = await getPool().query(GET_USER_BY_EMAIL, [email]);
  return result.rows.length > 0 ? result.rows[0] : null;
}

export async function userExists(email: string): Promise<boolean> {
  return (await getUserByEmail(email)) !== null;
}

// ----------------------------------------------------------
// Test data cleanup
// ----------------------------------------------------------

export async function cleanupTestPolicies(): Promise<void> {
  await getPool().query(DELETE_TEST_POLICIES);
}

export async function cleanupTestClaims(): Promise<void> {
  await getPool().query(DELETE_TEST_CLAIMS);
}

// ----------------------------------------------------------
// Generic query helper
// ----------------------------------------------------------

export async function executeQuery(
  sql: string,
  params: unknown[] = []
): Promise<Record<string, unknown>[]> {
  const result = await getPool().query(sql, params);
  return result.rows;
}
