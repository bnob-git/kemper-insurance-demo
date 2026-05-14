import { getTodayFormatted, getFutureDateInMonths, getPastDateFormatted, getTomorrow } from './date.util';

// ----------------------------------------------------------
// Claim test data factories
// ----------------------------------------------------------

export interface ClaimTestData {
  policyNumber: string;
  claimType: string;
  claimSubType: string;
  claimantName: string;
  claimantPhone: string;
  claimantEmail: string;
  dateOfLoss: string;
  timeOfLoss: string;
  lossLocation: string;
  lossDescription: string;
  estimatedDamage: string;
}

export function createValidAutoCollisionClaim(
  overrides: Partial<ClaimTestData> = {}
): ClaimTestData {
  return {
    policyNumber: 'POL-AUTO-20240115-001',
    claimType: 'Auto',
    claimSubType: 'Collision',
    claimantName: 'Michael Chen',
    claimantPhone: '773-555-0202',
    claimantEmail: 'michael.chen@gmail.com',
    dateOfLoss: '01/28/2024',
    timeOfLoss: '14:35',
    lossLocation: 'Michigan Ave & E Wacker Dr, Chicago, IL 60601',
    lossDescription: 'Vehicle rear-ended at a stoplight. Damage to bumper and trunk.',
    estimatedDamage: '4500',
    ...overrides,
  };
}

export function createValidHomeWaterDamageClaim(
  overrides: Partial<ClaimTestData> = {}
): ClaimTestData {
  return {
    policyNumber: 'POL-HOME-20231001-042',
    claimType: 'Home',
    claimSubType: 'Water Damage',
    claimantName: 'Patricia Nguyen',
    claimantPhone: '312-555-0303',
    claimantEmail: 'patricia.nguyen@email.com',
    dateOfLoss: '12/15/2023',
    timeOfLoss: '02:00',
    lossLocation: '1822 W Belmont Ave, Chicago, IL 60657',
    lossDescription: 'Burst pipe in second floor bathroom. Water damage to ceiling and walls.',
    estimatedDamage: '18500',
    ...overrides,
  };
}

export function createClaimWithFutureDateOfLoss(
  overrides: Partial<ClaimTestData> = {}
): ClaimTestData {
  return createValidAutoCollisionClaim({
    dateOfLoss: getTomorrow(),
    ...overrides,
  });
}

export function createMinimalClaimData(
  overrides: Partial<ClaimTestData> = {}
): ClaimTestData {
  return {
    policyNumber: 'POL-AUTO-20240115-001',
    claimType: 'Auto',
    claimSubType: 'Comprehensive',
    claimantName: 'Test Claimant',
    claimantPhone: '555-000-0000',
    claimantEmail: 'test@test.com',
    dateOfLoss: getPastDateFormatted(7),
    timeOfLoss: '12:00',
    lossLocation: 'Test Location',
    lossDescription: 'Test description for automated claim submission.',
    estimatedDamage: '1000',
    ...overrides,
  };
}

export function createBoundaryDescriptionClaim(descriptionLength: number): ClaimTestData {
  return createValidAutoCollisionClaim({
    lossDescription: 'A'.repeat(descriptionLength),
  });
}

// ----------------------------------------------------------
// Policy test data factories
// ----------------------------------------------------------

export interface PolicyTestData {
  coverageType: string;
  policyholderName: string;
  effectiveDate: string;
  expirationDate: string;
  coverageLimit: string;
  deductible: string;
}

export interface AutoPolicyTestData extends PolicyTestData {
  vin: string;
  make: string;
  model: string;
  year: string;
}

export interface HomePolicyTestData extends PolicyTestData {
  propertyAddress: string;
  propertyType: string;
  yearBuilt: string;
  squareFootage: string;
}

export function createValidAutoPolicy(
  overrides: Partial<AutoPolicyTestData> = {}
): AutoPolicyTestData {
  return {
    coverageType: 'Auto',
    policyholderName: 'James Anderson',
    effectiveDate: getTodayFormatted(),
    expirationDate: getFutureDateInMonths(12),
    coverageLimit: '150000',
    deductible: '750',
    vin: 'WBAEW53464B330547',
    make: 'BMW',
    model: '3 Series',
    year: '2020',
    ...overrides,
  };
}

export function createValidHomePolicy(
  overrides: Partial<HomePolicyTestData> = {}
): HomePolicyTestData {
  return {
    coverageType: 'Home',
    policyholderName: 'Patricia Nguyen',
    effectiveDate: getTodayFormatted(),
    expirationDate: getFutureDateInMonths(12),
    coverageLimit: '350000',
    deductible: '2500',
    propertyAddress: '1822 W Belmont Ave, Chicago IL 60657',
    propertyType: 'Single Family',
    yearBuilt: '1998',
    squareFootage: '1850',
    ...overrides,
  };
}

export function createExpiredPolicy(
  overrides: Partial<AutoPolicyTestData> = {}
): AutoPolicyTestData {
  return createValidAutoPolicy({
    effectiveDate: getPastDateFormatted(365),
    expirationDate: getPastDateFormatted(1),
    ...overrides,
  });
}

// ----------------------------------------------------------
// User credentials
// ----------------------------------------------------------

export interface UserCredentials {
  email: string;
  password: string;
  role: string;
  displayName: string;
}

export function getAgentCredentials(): UserCredentials {
  return {
    email: 'sarah.johnson@kemper-agent.com',
    password: 'Agent@Secure2024!',
    role: 'Agent',
    displayName: 'Sarah Johnson',
  };
}

export function getCustomerCredentials(): UserCredentials {
  return {
    email: 'michael.chen@gmail.com',
    password: 'Customer@Pass2024#',
    role: 'Customer',
    displayName: 'Michael Chen',
  };
}

export function getAdminCredentials(): UserCredentials {
  return {
    email: 'admin@kemper.com',
    password: 'Admin@KemperIT2024$',
    role: 'Admin',
    displayName: 'Admin',
  };
}

export function getAdjusterCredentials(): UserCredentials {
  return {
    email: 'james.smith@kemper-adjuster.com',
    password: 'Adjuster@Secure2024!',
    role: 'Adjuster',
    displayName: 'James Smith',
  };
}
