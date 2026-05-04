/**
 * Policy test data model for insurance policy records in the
 * Kemper Insurance portal automation suite.
 */
export type PolicyCoverageType = 'Auto' | 'Home' | 'Life' | 'Commercial';
export type PolicyStatus = 'Active' | 'Pending' | 'Cancelled' | 'Expired';

export interface PolicyTestData {
  policyNumber: string | null;
  coverageType: PolicyCoverageType | string;
  status: PolicyStatus | string;
  policyholderName: string;
  policyholderDob: string;
  effectiveDate: string;
  expirationDate: string;
  coverageLimit: string;
  deductibleAmount: string;
  annualPremium: string;
  insuredPropertyAddress: string;

  // Auto-specific
  vehicleVin: string | null;
  vehicleMake: string | null;
  vehicleModel: string | null;
  vehicleYear: string | null;
  vehicleLicensePlate: string | null;

  // Home-specific
  propertyType: string | null;
  yearBuilt: string | null;
  squareFootage: string | null;
  constructionType: string | null;
}
