import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { MatListModule } from '@angular/material/list';
import { AuthService } from '../../core/services/auth.service';
import { PolicyService } from '../../core/services/policy.service';
import { ClaimService } from '../../core/services/claim.service';
import { NotificationService } from '../../core/services/notification.service';
import { Policy } from '../../core/models/policy.model';
import { Claim } from '../../core/models/claim.model';
import { Activity } from '../../core/models/activity.model';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';

interface SummaryStats {
  totalPolicies: number;
  activePolicies: number;
  totalPremium: number;
  openClaims: number;
  pendingClaims: number;
  totalClaimAmount: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    DatePipe,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatChipsModule,
    MatProgressSpinnerModule,
    MatDividerModule,
    MatListModule,
    LoadingSpinnerComponent,
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  isLoadingPolicies = signal(true);
  isLoadingClaims = signal(true);
  isLoadingActivity = signal(true);

  policies = signal<Policy[]>([]);
  recentClaims = signal<Claim[]>([]);
  recentActivity = signal<Activity[]>([]);
  summaryStats = signal<SummaryStats>({
    totalPolicies: 0,
    activePolicies: 0,
    totalPremium: 0,
    openClaims: 0,
    pendingClaims: 0,
    totalClaimAmount: 0,
  });

  greeting = computed(() => {
    const hour = new Date().getHours();
    if (hour < 12) return 'Good morning';
    if (hour < 17) return 'Good afternoon';
    return 'Good evening';
  });

  userName = computed(() => this.authService.user()?.firstName ?? '');

  policyColumns = [
    'policyNumber',
    'holderName',
    'coverageType',
    'status',
    'premium',
  ];

  constructor(
    public authService: AuthService,
    private policyService: PolicyService,
    private claimService: ClaimService,
    private notificationService: NotificationService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.loadPolicies();
    this.loadClaims();
    this.loadRecentActivity();
  }

  private loadPolicies(): void {
    this.isLoadingPolicies.set(true);
    this.policyService.getAllPolicies().subscribe({
      next: (policies) => {
        this.policies.set(policies);
        this.calculatePolicyStats(policies);
      },
      error: () => {
        this.notificationService.error(
          'Failed to load policies. Please try again.',
        );
      },
      complete: () => this.isLoadingPolicies.set(false),
    });
  }

  private loadClaims(): void {
    this.isLoadingClaims.set(true);
    this.claimService.getAllClaims().subscribe({
      next: (claims) => {
        this.recentClaims.set(claims.slice(0, 5));
        this.calculateClaimStats(claims);
      },
      error: () => {
        this.notificationService.error('Failed to load claims.');
      },
      complete: () => this.isLoadingClaims.set(false),
    });
  }

  private loadRecentActivity(): void {
    this.isLoadingActivity.set(true);
    setTimeout(() => {
      this.recentActivity.set([
        {
          id: 1,
          type: 'policy',
          icon: 'description',
          message: 'Policy KP-2024-001 renewed successfully',
          timestamp: '2024-01-15T14:30:00Z',
          color: 'primary',
        },
        {
          id: 2,
          type: 'claim',
          icon: 'folder_open',
          message: 'Claim CLM-2024-003 status changed to In Review',
          timestamp: '2024-01-14T09:15:00Z',
          color: 'accent',
        },
        {
          id: 3,
          type: 'payment',
          icon: 'credit_card',
          message: 'Payment of $1,247.50 received for policy KP-2023-005',
          timestamp: '2024-01-13T16:45:00Z',
          color: 'primary',
        },
        {
          id: 4,
          type: 'claim',
          icon: 'folder_open',
          message: 'New claim CLM-2024-005 submitted',
          timestamp: '2024-01-12T11:20:00Z',
          color: 'warn',
        },
        {
          id: 5,
          type: 'policy',
          icon: 'warning',
          message: 'Policy KP-2023-008 expiring in 30 days',
          timestamp: '2024-01-11T08:00:00Z',
          color: 'warn',
        },
        {
          id: 6,
          type: 'system',
          icon: 'info',
          message: 'System maintenance scheduled for Jan 20, 2024',
          timestamp: '2024-01-10T12:00:00Z',
          color: 'accent',
        },
      ]);
      this.isLoadingActivity.set(false);
    }, 600);
  }

  private calculatePolicyStats(policies: Policy[]): void {
    const stats = this.summaryStats();
    let activePolicies = 0;
    let totalPremium = 0;

    for (const policy of policies) {
      if (policy.status === 'Active') activePolicies++;
      totalPremium += parseFloat(String(policy.premium)) || 0;
    }

    this.summaryStats.set({
      ...stats,
      totalPolicies: policies.length,
      activePolicies,
      totalPremium,
    });
  }

  private calculateClaimStats(claims: Claim[]): void {
    const stats = this.summaryStats();
    let openClaims = 0;
    let pendingClaims = 0;
    let totalClaimAmount = 0;

    for (const claim of claims) {
      if (claim.status === 'Open') openClaims++;
      if (claim.status === 'InReview') pendingClaims++;
      totalClaimAmount += parseFloat(String(claim.amount)) || 0;
    }

    this.summaryStats.set({
      ...stats,
      openClaims,
      pendingClaims,
      totalClaimAmount,
    });
  }

  getStatusClass(status: string): string {
    const classMap: Record<string, string> = {
      Active: 'status-success',
      Settled: 'status-success',
      Pending: 'status-warning',
      InReview: 'status-warning',
      Open: 'status-info',
      Cancelled: 'status-danger',
      Denied: 'status-danger',
      Expired: 'status-default',
    };
    return classMap[status] || 'status-default';
  }

  goToPolicies(): void {
    this.router.navigate(['/policies']);
  }

  goToClaims(): void {
    this.router.navigate(['/claims']);
  }

  goToPolicy(policyId: string): void {
    this.router.navigate(['/policies', policyId]);
  }

  submitNewClaim(): void {
    this.router.navigate(['/claims/new']);
  }
}
