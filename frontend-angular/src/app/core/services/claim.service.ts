import { Injectable } from '@angular/core';
import { Observable, of, throwError, delay, tap } from 'rxjs';
import { Claim, ClaimSubmission } from '../models/claim.model';

@Injectable({ providedIn: 'root' })
export class ClaimService {
  private readonly mockClaims: Claim[] = [
    {
      id: 'CLM001',
      claimNumber: 'CLM-2024-001',
      policyNumber: 'KP-2024-001',
      policyType: 'Auto',
      claimantName: 'John Smith',
      dateOfLoss: '2024-01-10',
      dateReported: '2024-01-11',
      description:
        'Rear-end collision at intersection of Main St and Oak Ave. Other driver ran red light. Police report #2024-0145 filed. Minor bumper damage and trunk dent.',
      status: 'InReview',
      amount: 4250.0,
      deductible: 500,
      adjusterName: 'Patricia Williams',
      adjusterPhone: '(312) 555-0188',
      adjusterEmail: 'pwilliams@kemper.com',
      location: 'Springfield, IL',
      injuriesReported: false,
      policeReportFiled: true,
      estimatedRepairTime: '5-7 business days',
      notes: 'Awaiting body shop estimate. Photos uploaded 1/12.',
      lastUpdated: '2024-01-14T09:15:00Z',
    },
    {
      id: 'CLM002',
      claimNumber: 'CLM-2024-002',
      policyNumber: 'KP-2024-002',
      policyType: 'Home',
      claimantName: 'John Smith',
      dateOfLoss: '2024-01-05',
      dateReported: '2024-01-05',
      description:
        'Water damage in basement due to burst pipe during cold snap. Approx 200 sq ft of flooring damaged, drywall damage on two walls.',
      status: 'Open',
      amount: 8750.0,
      deductible: 1000,
      adjusterName: 'Robert Martinez',
      adjusterPhone: '(312) 555-0199',
      adjusterEmail: 'rmartinez@kemper.com',
      location: '742 Evergreen Terrace, Springfield, IL',
      injuriesReported: false,
      policeReportFiled: false,
      estimatedRepairTime: '2-3 weeks',
      notes: 'Plumber invoice received. Restoration company scheduled for 1/20.',
      lastUpdated: '2024-01-12T14:30:00Z',
    },
    {
      id: 'CLM003',
      claimNumber: 'CLM-2023-003',
      policyNumber: 'KP-2023-003',
      policyType: 'Auto',
      claimantName: 'Maria Garcia',
      dateOfLoss: '2023-11-15',
      dateReported: '2023-11-16',
      description:
        'Windshield cracked by road debris on I-55 South. No other damage to vehicle.',
      status: 'Settled',
      amount: 650.0,
      deductible: 100,
      adjusterName: 'Patricia Williams',
      adjusterPhone: '(312) 555-0188',
      adjusterEmail: 'pwilliams@kemper.com',
      location: 'I-55 Southbound, IL',
      injuriesReported: false,
      policeReportFiled: false,
      estimatedRepairTime: 'Same day',
      notes: 'Windshield replaced at Safelite 11/20. Payment issued 11/28.',
      lastUpdated: '2023-11-28T16:00:00Z',
    },
    {
      id: 'CLM004',
      claimNumber: 'CLM-2023-004',
      policyNumber: 'KP-2023-004',
      policyType: 'Commercial',
      claimantName: 'Robert Chen',
      dateOfLoss: '2023-09-22',
      dateReported: '2023-09-23',
      description:
        'Kitchen fire caused by grease buildup in exhaust hood. Fire department responded. Kitchen equipment damaged, smoke damage throughout dining area.',
      status: 'Settled',
      amount: 45000.0,
      deductible: 2500,
      adjusterName: 'Michael Torres',
      adjusterPhone: '(312) 555-0177',
      adjusterEmail: 'mtorres@kemper.com',
      location: '1200 Business Park Dr, Chicago, IL',
      injuriesReported: false,
      policeReportFiled: true,
      estimatedRepairTime: '6-8 weeks',
      notes: 'Full restoration completed 11/15. Business interruption claim of $12,000 included. Final payment issued 12/01.',
      lastUpdated: '2023-12-01T10:00:00Z',
    },
    {
      id: 'CLM005',
      claimNumber: 'CLM-2024-005',
      policyNumber: 'KP-2024-008',
      policyType: 'Auto',
      claimantName: 'Emily Davis',
      dateOfLoss: '2024-01-18',
      dateReported: '2024-01-18',
      description:
        'Hit a deer on Route 66 heading west. Front bumper, hood, and left headlight damaged. Vehicle towed to dealer.',
      status: 'Open',
      amount: 3200.0,
      deductible: 1000,
      adjusterName: null,
      adjusterPhone: null,
      adjusterEmail: null,
      location: 'Route 66, Pontiac, IL',
      injuriesReported: false,
      policeReportFiled: true,
      estimatedRepairTime: 'TBD',
      notes: 'Claim received. Pending adjuster assignment.',
      lastUpdated: '2024-01-18T15:45:00Z',
    },
  ];

  private nextClaimId = 6;

  getAllClaims(): Observable<Claim[]> {
    return of([...this.mockClaims]).pipe(delay(500));
  }

  getClaimById(claimId: string): Observable<Claim> {
    const claim = this.mockClaims.find((c) => c.id === claimId);
    if (claim) {
      return of({ ...claim }).pipe(delay(400));
    }
    return throwError(() => ({
      message: 'Claim not found',
      code: 'NOT_FOUND',
    })).pipe(delay(400));
  }

  getClaimsByPolicy(policyNumber: string): Observable<Claim[]> {
    const filtered = this.mockClaims.filter(
      (c) => c.policyNumber === policyNumber,
    );
    return of([...filtered]).pipe(delay(300));
  }

  submitClaim(data: ClaimSubmission): Observable<Claim> {
    const year = new Date().getFullYear();
    const claimNumber = `CLM-${year}-${String(this.nextClaimId).padStart(3, '0')}`;

    const newClaim: Claim = {
      id: `CLM${String(this.nextClaimId).padStart(3, '0')}`,
      claimNumber,
      policyNumber: data.policyNumber,
      policyType: data.policyType || 'Unknown',
      claimantName: data.claimantName,
      dateOfLoss: data.dateOfLoss,
      dateReported: new Date().toISOString().split('T')[0],
      description: data.description,
      status: 'Open',
      amount: parseFloat(String(data.estimatedAmount)) || 0,
      deductible: 0,
      adjusterName: null,
      adjusterPhone: null,
      adjusterEmail: null,
      location: data.location || '',
      injuriesReported: data.injuriesReported || false,
      policeReportFiled: data.policeReportFiled || false,
      estimatedRepairTime: 'TBD',
      notes: 'New claim submitted via portal.',
      lastUpdated: new Date().toISOString(),
    };

    return of(newClaim).pipe(
      delay(1000),
      tap(() => {
        this.mockClaims.push(newClaim);
        this.nextClaimId++;
      }),
    );
  }

  getClaimsByStatus(status: string): Observable<Claim[]> {
    const filtered = this.mockClaims.filter((c) => c.status === status);
    return of([...filtered]).pipe(delay(300));
  }
}
