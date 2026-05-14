export enum PolicyType {
  AUTO = 'Auto',
  HOME = 'Home',
  LIFE = 'Life',
  COMMERCIAL = 'Commercial',
}

export enum PolicyStatus {
  ACTIVE = 'Active',
  PENDING = 'Pending',
  CANCELLED = 'Cancelled',
  EXPIRED = 'Expired',
}

export interface Policy {
  id: string;
  policyNumber: string;
  holderName: string;
  holderEmail: string;
  coverageType: PolicyType | string;
  status: PolicyStatus | string;
  effectiveDate: string;
  expirationDate: string;
  premium: number;
  deductible: number;
  coverageLimit: number;
  description: string;
  vehicleVin?: string;
  propertyAddress?: string;
  beneficiary?: string;
  agentCode: string;
  paymentFrequency: string;
  lastPaymentDate: string | null;
  createdDate: string;
  notes: string;
}
