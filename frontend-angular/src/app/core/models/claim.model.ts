export enum ClaimStatus {
  OPEN = 'Open',
  IN_REVIEW = 'InReview',
  SETTLED = 'Settled',
  DENIED = 'Denied',
}

export interface Claim {
  id: string;
  claimNumber: string;
  policyNumber: string;
  policyType: string;
  claimantName: string;
  dateOfLoss: string;
  dateReported: string;
  description: string;
  status: ClaimStatus | string;
  amount: number;
  deductible: number;
  adjusterName: string | null;
  adjusterPhone: string | null;
  adjusterEmail: string | null;
  location: string;
  injuriesReported: boolean;
  policeReportFiled: boolean;
  estimatedRepairTime: string;
  notes: string;
  lastUpdated: string;
}

export interface ClaimSubmission {
  policyNumber: string;
  policyType: string;
  claimantName: string;
  dateOfLoss: string;
  description: string;
  location: string;
  estimatedAmount: number | string;
  injuriesReported: boolean;
  policeReportFiled: boolean;
  policeReportNumber: string;
  contactPhone: string;
  contactEmail: string;
  preferredContact: string;
  additionalNotes: string;
}
