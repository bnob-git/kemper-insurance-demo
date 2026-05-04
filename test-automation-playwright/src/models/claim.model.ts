/**
 * Claim test data model for insurance claim records in the
 * Kemper Insurance portal automation suite.
 */
export type ClaimType = 'Auto' | 'Home';
export type ClaimStatus = 'Open' | 'Pending Review' | 'Approved' | 'Denied' | 'Closed';

export interface ClaimTestData {
  claimNumber: string | null;
  policyNumber: string;
  claimType: ClaimType | string;
  claimSubType: string;
  status: ClaimStatus | string | null;
  claimantName: string;
  claimantPhone: string;
  claimantEmail: string;
  dateOfLoss: string;
  timeOfLoss: string;
  lossLocationAddress: string;
  lossDescription: string;
  estimatedDamageAmount: string;
  approvedAmount: string | null;
  policeReportFiled: string;
  policeReportNumber: string | null;
  thirdPartyInvolved: string;
  thirdPartyName: string | null;
  thirdPartyInsurer: string | null;
  denialReasonCode: string | null;
  denialReasonDescription: string | null;
  adjusterName: string | null;
  dateSubmitted: string | null;
}
