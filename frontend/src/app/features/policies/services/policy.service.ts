import { Injectable } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { delay } from 'rxjs/operators';
import { Policy } from '../../../core/models/policy.model';

@Injectable({ providedIn: 'root' })
export class PolicyService {
  private readonly mockPolicies: Policy[] = [
    {
      id: 'POL001',
      policyNumber: 'KP-2024-001',
      holderName: 'John Smith',
      holderEmail: 'jsmith@kemper.com',
      coverageType: 'Auto',
      status: 'Active',
      effectiveDate: '2024-01-01',
      expirationDate: '2025-01-01',
      premium: 1247.5,
      deductible: 500,
      coverageLimit: 100000,
      description: '2022 Toyota Camry - Full Coverage',
      vehicleVin: '4T1BF1FK5CU123456',
      agentCode: 'KA-4521',
      paymentFrequency: 'Monthly',
      lastPaymentDate: '2024-01-15',
      createdDate: '2023-12-15',
      notes: 'Customer requested increased liability coverage in renewal.',
    },
    {
      id: 'POL002',
      policyNumber: 'KP-2024-002',
      holderName: 'John Smith',
      holderEmail: 'jsmith@kemper.com',
      coverageType: 'Home',
      status: 'Active',
      effectiveDate: '2024-02-01',
      expirationDate: '2025-02-01',
      premium: 2150.0,
      deductible: 1000,
      coverageLimit: 350000,
      description: "742 Evergreen Terrace - Homeowner's Policy",
      propertyAddress: '742 Evergreen Terrace, Springfield, IL 62704',
      agentCode: 'KA-4521',
      paymentFrequency: 'Semi-Annual',
      lastPaymentDate: '2024-02-01',
      createdDate: '2024-01-20',
      notes: 'Includes flood coverage rider.',
    },
    {
      id: 'POL003',
      policyNumber: 'KP-2023-003',
      holderName: 'Maria Garcia',
      holderEmail: 'mgarcia@email.com',
      coverageType: 'Auto',
      status: 'Active',
      effectiveDate: '2023-06-15',
      expirationDate: '2024-06-15',
      premium: 980.0,
      deductible: 750,
      coverageLimit: 50000,
      description: '2020 Honda Civic - Liability + Collision',
      vehicleVin: '2HGFC2F59LH123789',
      agentCode: 'KA-4521',
      paymentFrequency: 'Quarterly',
      lastPaymentDate: '2024-01-15',
      createdDate: '2023-06-01',
      notes: '',
    },
    {
      id: 'POL004',
      policyNumber: 'KP-2023-004',
      holderName: 'Robert Chen',
      holderEmail: 'rchen@business.com',
      coverageType: 'Commercial',
      status: 'Active',
      effectiveDate: '2023-03-01',
      expirationDate: '2024-03-01',
      premium: 5400.0,
      deductible: 2500,
      coverageLimit: 1000000,
      description: "Chen's Restaurant - Commercial Property & Liability",
      propertyAddress: '1200 Business Park Dr, Chicago, IL 60601',
      agentCode: 'KA-4521',
      paymentFrequency: 'Annual',
      lastPaymentDate: '2023-03-01',
      createdDate: '2023-02-15',
      notes: 'Includes liquor liability endorsement. Renewal pending review.',
    },
    {
      id: 'POL005',
      policyNumber: 'KP-2023-005',
      holderName: 'Sarah Johnson',
      holderEmail: 'sjohnson@email.com',
      coverageType: 'Life',
      status: 'Active',
      effectiveDate: '2023-01-01',
      expirationDate: '2053-01-01',
      premium: 3600.0,
      deductible: 0,
      coverageLimit: 500000,
      description: '30-Year Term Life Insurance',
      beneficiary: 'Michael Johnson (Spouse)',
      agentCode: 'KA-4521',
      paymentFrequency: 'Monthly',
      lastPaymentDate: '2024-01-01',
      createdDate: '2022-11-20',
      notes: 'Medical exam completed. Preferred rate class.',
    },
    {
      id: 'POL006',
      policyNumber: 'KP-2023-006',
      holderName: 'Lisa Williams',
      holderEmail: 'lwilliams@email.com',
      coverageType: 'Auto',
      status: 'Pending',
      effectiveDate: '2024-02-01',
      expirationDate: '2025-02-01',
      premium: 1100.0,
      deductible: 500,
      coverageLimit: 75000,
      description: '2023 Ford Escape - Full Coverage (Pending Underwriting)',
      vehicleVin: '1FMCU9J94NUA98765',
      agentCode: 'KA-4521',
      paymentFrequency: 'Monthly',
      lastPaymentDate: null,
      createdDate: '2024-01-18',
      notes: 'Awaiting motor vehicle report. Expected approval 2/1.',
    },
    {
      id: 'POL007',
      policyNumber: 'KP-2022-007',
      holderName: 'Tom Anderson',
      holderEmail: 'tanderson@email.com',
      coverageType: 'Home',
      status: 'Cancelled',
      effectiveDate: '2022-07-01',
      expirationDate: '2023-07-01',
      premium: 1875.0,
      deductible: 1500,
      coverageLimit: 275000,
      description: "456 Oak Street - Homeowner's Policy (Cancelled)",
      propertyAddress: '456 Oak Street, Naperville, IL 60540',
      agentCode: 'KA-4521',
      paymentFrequency: 'Annual',
      lastPaymentDate: '2022-07-01',
      createdDate: '2022-06-15',
      notes: 'Cancelled by insured. Property sold 06/2023.',
    },
    {
      id: 'POL008',
      policyNumber: 'KP-2024-008',
      holderName: 'Emily Davis',
      holderEmail: 'edavis@email.com',
      coverageType: 'Auto',
      status: 'Active',
      effectiveDate: '2024-01-15',
      expirationDate: '2025-01-15',
      premium: 890.0,
      deductible: 1000,
      coverageLimit: 50000,
      description: '2021 Chevrolet Malibu - Liability Only',
      vehicleVin: '1G1ZD5ST8MF234567',
      agentCode: 'KA-4521',
      paymentFrequency: 'Monthly',
      lastPaymentDate: '2024-01-15',
      createdDate: '2024-01-10',
      notes: 'New customer referral from Tom Anderson.',
    },
  ];

  getAllPolicies(): Observable<Policy[]> {
    return of(this.cloneAll(this.mockPolicies)).pipe(delay(500));
  }

  getPolicyById(policyId: string): Observable<Policy> {
    const found = this.mockPolicies.find((p) => p.id === policyId);
    if (!found) {
      return throwError(() => ({ message: 'Policy not found', code: 'NOT_FOUND' })).pipe(delay(400));
    }
    return of(this.clone(found)).pipe(delay(400));
  }

  getPoliciesByStatus(status: string): Observable<Policy[]> {
    const filtered = this.mockPolicies.filter((p) => p.status === status);
    return of(this.cloneAll(filtered)).pipe(delay(300));
  }

  searchPolicies(query: string): Observable<Policy[]> {
    if (!query) {
      return of(this.cloneAll(this.mockPolicies)).pipe(delay(300));
    }
    const q = query.toLowerCase();
    const results = this.mockPolicies.filter(
      (p) =>
        p.policyNumber.toLowerCase().indexOf(q) !== -1 ||
        p.holderName.toLowerCase().indexOf(q) !== -1 ||
        p.coverageType.toLowerCase().indexOf(q) !== -1 ||
        p.description.toLowerCase().indexOf(q) !== -1,
    );
    return of(this.cloneAll(results)).pipe(delay(300));
  }

  private clone(policy: Policy): Policy {
    return JSON.parse(JSON.stringify(policy)) as Policy;
  }

  private cloneAll(policies: Policy[]): Policy[] {
    return policies.map((p) => this.clone(p));
  }
}
