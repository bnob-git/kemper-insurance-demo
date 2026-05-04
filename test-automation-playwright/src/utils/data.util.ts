import { ClaimTestData } from '../models/claim.model';
import { PolicyTestData } from '../models/policy.model';
import { UserTestData } from '../models/user.model';

/**
 * Pre-defined test users (mirrors UserTestData.java constants).
 */
export const VALID_AGENT: UserTestData = {
  email: 'sarah.johnson@kemper-agent.com',
  password: 'Agent@Secure2024!',
  role: 'AGENT',
  firstName: 'Sarah',
  lastName: 'Johnson',
  phoneNumber: '312-555-0101',
  agentId: 'AGT-10042',
  active: true,
};

export const VALID_CUSTOMER: UserTestData = {
  email: 'michael.chen@gmail.com',
  password: 'Customer@Pass2024#',
  role: 'CUSTOMER',
  firstName: 'Michael',
  lastName: 'Chen',
  phoneNumber: '773-555-0202',
  agentId: null,
  active: true,
};

export const VALID_ADMIN: UserTestData = {
  email: 'admin@kemper.com',
  password: 'Admin@KemperIT2024$',
  role: 'ADMIN',
  firstName: 'System',
  lastName: 'Administrator',
  phoneNumber: '800-555-0001',
  agentId: null,
  active: true,
};

export const LOCKED_ACCOUNT: UserTestData = {
  email: 'locked.user@kemper.com',
  password: 'AnyPassword123',
  role: 'CUSTOMER',
  firstName: 'Locked',
  lastName: 'User',
  phoneNumber: '555-555-5555',
  agentId: null,
  active: false,
};

export const INVALID_EMAIL: UserTestData = {
  email: 'nonexistent@nowhere.com',
  password: 'WrongPass123',
  role: null,
  firstName: null,
  lastName: null,
  phoneNumber: null,
  agentId: null,
  active: false,
};

/**
 * Pre-defined test policies (mirrors PolicyTestData.java constants).
 */
export const ACTIVE_AUTO_POLICY: PolicyTestData = {
  policyNumber: 'POL-AUTO-20240115-001',
  coverageType: 'Auto',
  status: 'Active',
  policyholderName: 'Michael Chen',
  policyholderDob: '03/14/1985',
  effectiveDate: '01/15/2024',
  expirationDate: '01/15/2025',
  coverageLimit: '100000',
  deductibleAmount: '500',
  annualPremium: '1248.00',
  insuredPropertyAddress: '4521 N Lincoln Ave, Chicago, IL 60625',
  vehicleVin: '1HGBH41JXMN109186',
  vehicleMake: 'Honda',
  vehicleModel: 'Accord',
  vehicleYear: '2021',
  vehicleLicensePlate: 'IL 8FX 2341',
  propertyType: null,
  yearBuilt: null,
  squareFootage: null,
  constructionType: null,
};

export const ACTIVE_HOME_POLICY: PolicyTestData = {
  policyNumber: 'POL-HOME-20231001-042',
  coverageType: 'Home',
  status: 'Active',
  policyholderName: 'Patricia Nguyen',
  policyholderDob: '07/22/1978',
  effectiveDate: '10/01/2023',
  expirationDate: '10/01/2024',
  coverageLimit: '350000',
  deductibleAmount: '2500',
  annualPremium: '2184.00',
  insuredPropertyAddress: '1822 W Belmont Ave, Chicago, IL 60657',
  vehicleVin: null,
  vehicleMake: null,
  vehicleModel: null,
  vehicleYear: null,
  vehicleLicensePlate: null,
  propertyType: 'Single Family',
  yearBuilt: '1998',
  squareFootage: '1850',
  constructionType: 'Brick',
};

export const EXPIRED_POLICY: PolicyTestData = {
  policyNumber: 'POL-AUTO-20220601-088',
  coverageType: 'Auto',
  status: 'Expired',
  policyholderName: 'Robert Williams',
  policyholderDob: '11/30/1970',
  effectiveDate: '06/01/2022',
  expirationDate: '06/01/2023',
  coverageLimit: '50000',
  deductibleAmount: '1000',
  annualPremium: '876.00',
  insuredPropertyAddress: '2200 S Michigan Ave, Chicago, IL 60616',
  vehicleVin: '2T1BURHE0JC026285',
  vehicleMake: 'Toyota',
  vehicleModel: 'Corolla',
  vehicleYear: '2018',
  vehicleLicensePlate: 'IL 4MZ 9870',
  propertyType: null,
  yearBuilt: null,
  squareFootage: null,
  constructionType: null,
};

export const PENDING_NEW_AUTO_POLICY: PolicyTestData = {
  policyNumber: null,
  coverageType: 'Auto',
  status: 'Pending',
  policyholderName: 'James Anderson',
  policyholderDob: '05/08/1990',
  effectiveDate: '02/01/2024',
  expirationDate: '02/01/2025',
  coverageLimit: '150000',
  deductibleAmount: '750',
  annualPremium: '1560.00',
  insuredPropertyAddress: '333 W Wacker Dr, Chicago, IL 60606',
  vehicleVin: 'WBAEW53464B330547',
  vehicleMake: 'BMW',
  vehicleModel: '3 Series',
  vehicleYear: '2020',
  vehicleLicensePlate: 'IL 6TK 4521',
  propertyType: null,
  yearBuilt: null,
  squareFootage: null,
  constructionType: null,
};

/**
 * Pre-defined test claims (mirrors ClaimTestData.java constants).
 */
export const OPEN_AUTO_CLAIM: ClaimTestData = {
  claimNumber: 'CLM-2024-AUTO-00441',
  policyNumber: 'POL-AUTO-20240115-001',
  claimType: 'Auto',
  claimSubType: 'Collision',
  status: 'Open',
  claimantName: 'Michael Chen',
  claimantPhone: '773-555-0202',
  claimantEmail: 'michael.chen@gmail.com',
  dateOfLoss: '01/28/2024',
  timeOfLoss: '14:35',
  lossLocationAddress: 'Michigan Ave & E Wacker Dr, Chicago, IL 60601',
  lossDescription:
    'Vehicle was rear-ended at a stoplight. Significant damage to rear bumper and trunk. ' +
    'No injuries reported. Other driver was at fault.',
  estimatedDamageAmount: '4500',
  approvedAmount: null,
  policeReportFiled: 'Yes',
  policeReportNumber: 'CHI-2024-004421',
  thirdPartyInvolved: 'Yes',
  thirdPartyName: 'David Rodriguez',
  thirdPartyInsurer: 'State Farm Insurance',
  denialReasonCode: null,
  denialReasonDescription: null,
  adjusterName: 'Mark Thompson',
  dateSubmitted: '01/29/2024',
};

export const APPROVED_HOME_CLAIM: ClaimTestData = {
  claimNumber: 'CLM-2024-HOME-00187',
  policyNumber: 'POL-HOME-20231001-042',
  claimType: 'Home',
  claimSubType: 'Water Damage',
  status: 'Approved',
  claimantName: 'Patricia Nguyen',
  claimantPhone: '312-555-0303',
  claimantEmail: 'patricia.nguyen@email.com',
  dateOfLoss: '12/15/2023',
  timeOfLoss: '02:00',
  lossLocationAddress: '1822 W Belmont Ave, Chicago, IL 60657',
  lossDescription:
    'Burst pipe in the second floor bathroom caused water damage to ceiling, walls, ' +
    'and flooring in the master bedroom and hallway. Emergency plumber was called at 2am.',
  estimatedDamageAmount: '18500',
  approvedAmount: '16200',
  policeReportFiled: 'No',
  policeReportNumber: null,
  thirdPartyInvolved: 'No',
  thirdPartyName: null,
  thirdPartyInsurer: null,
  denialReasonCode: null,
  denialReasonDescription: null,
  adjusterName: 'Lisa Park',
  dateSubmitted: '12/16/2023',
};

export const DENIED_AUTO_CLAIM: ClaimTestData = {
  claimNumber: 'CLM-2023-AUTO-00892',
  policyNumber: 'POL-AUTO-20220601-088',
  claimType: 'Auto',
  claimSubType: 'Comprehensive',
  status: 'Denied',
  claimantName: 'Robert Williams',
  claimantPhone: '312-555-0404',
  claimantEmail: 'r.williams@email.com',
  dateOfLoss: '11/05/2023',
  timeOfLoss: '08:20',
  lossLocationAddress: 'Parking Lot - 350 N Orleans St, Chicago, IL 60654',
  lossDescription:
    'Vehicle hood and roof were dented by large hailstorm during weekend event.',
  estimatedDamageAmount: '3200',
  approvedAmount: null,
  policeReportFiled: 'No',
  policeReportNumber: null,
  thirdPartyInvolved: 'No',
  thirdPartyName: null,
  thirdPartyInsurer: null,
  denialReasonCode: 'DNL-004',
  denialReasonDescription:
    'Policy expired prior to date of loss. Policy expired on 06/01/2023. ' +
    'Claimed date of loss is 11/05/2023.',
  adjusterName: 'Jennifer Walsh',
  dateSubmitted: '11/07/2023',
};

export const NEW_AUTO_CLAIM: ClaimTestData = {
  claimNumber: null,
  policyNumber: 'POL-AUTO-20240115-001',
  claimType: 'Auto',
  claimSubType: 'Collision',
  status: null,
  claimantName: 'Michael Chen',
  claimantPhone: '773-555-0202',
  claimantEmail: 'michael.chen@gmail.com',
  dateOfLoss: '02/14/2024',
  timeOfLoss: '09:15',
  lossLocationAddress: '2400 W Lawrence Ave, Chicago, IL 60625',
  lossDescription:
    'Minor fender bender in grocery store parking lot. Backed into another vehicle. ' +
    'Both vehicles sustained minor scratches and dents.',
  estimatedDamageAmount: '1200',
  approvedAmount: null,
  policeReportFiled: 'No',
  policeReportNumber: null,
  thirdPartyInvolved: 'Yes',
  thirdPartyName: 'Unknown Driver - Left Scene',
  thirdPartyInsurer: 'Unknown',
  denialReasonCode: null,
  denialReasonDescription: null,
  adjusterName: null,
  dateSubmitted: null,
};

/**
 * Factory: build a fresh "valid agent" record. Useful when a test wants to
 * mutate the user without affecting the shared constant.
 */
export function createValidAgent(overrides: Partial<UserTestData> = {}): UserTestData {
  return { ...VALID_AGENT, ...overrides };
}

export function createValidCustomer(overrides: Partial<UserTestData> = {}): UserTestData {
  return { ...VALID_CUSTOMER, ...overrides };
}

export function createValidAdmin(overrides: Partial<UserTestData> = {}): UserTestData {
  return { ...VALID_ADMIN, ...overrides };
}

export function createOpenAutoClaim(overrides: Partial<ClaimTestData> = {}): ClaimTestData {
  return { ...OPEN_AUTO_CLAIM, ...overrides };
}

export function createNewAutoClaim(overrides: Partial<ClaimTestData> = {}): ClaimTestData {
  return { ...NEW_AUTO_CLAIM, ...overrides };
}

export function createNewAutoPolicy(overrides: Partial<PolicyTestData> = {}): PolicyTestData {
  return { ...PENDING_NEW_AUTO_POLICY, ...overrides };
}

export function createActiveAutoPolicy(overrides: Partial<PolicyTestData> = {}): PolicyTestData {
  return { ...ACTIVE_AUTO_POLICY, ...overrides };
}

export function createActiveHomePolicy(overrides: Partial<PolicyTestData> = {}): PolicyTestData {
  return { ...ACTIVE_HOME_POLICY, ...overrides };
}
