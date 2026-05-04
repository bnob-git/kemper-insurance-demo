import { CommonModule } from '@angular/common';
import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { Claim } from '../../core/models/claim.model';
import { Policy } from '../../core/models/policy.model';
import { AppStateService } from '../../core/services/app-state.service';
import { NotificationService } from '../../core/services/notification.service';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { KemperCurrencyPipe } from '../../shared/pipes/kemper-currency.pipe';
import { KemperDatePipe } from '../../shared/pipes/kemper-date.pipe';
import { getCoverageIcon, getStatusClass } from '../../shared/utils/status.utils';
import { ClaimService } from '../claims/services/claim.service';
import { PolicyService } from '../policies/services/policy.service';

interface ActivityItem {
  id: number;
  type: 'policy' | 'claim' | 'payment' | 'system';
  icon: string;
  message: string;
  timestamp: string;
  color: 'success' | 'info' | 'warning' | 'danger';
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    LoadingSpinnerComponent,
    KemperCurrencyPipe,
    KemperDatePipe,
  ],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
})
export class DashboardComponent {
  private readonly policyService = inject(PolicyService);
  private readonly claimService = inject(ClaimService);
  private readonly notification = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly appState = inject(AppStateService);
  private readonly destroyRef = inject(DestroyRef);

  readonly pageTitle = 'Dashboard';
  readonly currentUser = this.appState.currentUser;

  readonly isLoadingPolicies = signal<boolean>(true);
  readonly isLoadingClaims = signal<boolean>(true);
  readonly isLoadingActivity = signal<boolean>(true);

  readonly policies = signal<Policy[]>([]);
  readonly recentClaims = signal<Claim[]>([]);
  readonly recentActivity = signal<ActivityItem[]>([]);

  readonly summaryStats = computed(() => {
    const policies = this.policies();
    const claims = this.recentClaims();
    return {
      totalPolicies: policies.length,
      activePolicies: policies.filter((p) => p.status === 'Active').length,
      totalPremium: policies.reduce((s, p) => s + (parseFloat(String(p.premium)) || 0), 0),
      openClaims: claims.filter((c) => c.status === 'Open').length,
      pendingClaims: claims.filter((c) => c.status === 'InReview').length,
      totalClaimAmount: claims.reduce((s, c) => s + (parseFloat(String(c.amount)) || 0), 0),
    };
  });

  readonly greeting = (() => {
    const hour = new Date().getHours();
    if (hour < 12) return 'Good morning';
    if (hour < 17) return 'Good afternoon';
    return 'Good evening';
  })();

  readonly topPolicies = computed(() => this.policies().slice(0, 5));

  readonly getStatusClass = getStatusClass;
  readonly getCoverageIcon = getCoverageIcon;

  constructor() {
    this.loadPolicies();
    this.loadClaims();
    this.loadRecentActivity();

    this.claimService.claimSubmitted$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.loadClaims());

    const u = this.currentUser();
    console.log(
      '[DashboardComponent] Initialized for user:',
      u ? u.firstName : 'unknown',
    );
  }

  private loadPolicies(): void {
    this.isLoadingPolicies.set(true);
    this.policyService
      .getAllPolicies()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (policies) => {
          this.policies.set(policies);
          this.isLoadingPolicies.set(false);
        },
        error: (err) => {
          this.notification.error('Failed to load policies. Please try again.');
          console.error('[DashboardComponent] Error loading policies:', err);
          this.isLoadingPolicies.set(false);
        },
      });
  }

  private loadClaims(): void {
    this.isLoadingClaims.set(true);
    this.claimService
      .getAllClaims()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (claims) => {
          this.recentClaims.set(claims.slice(0, 5));
          this.isLoadingClaims.set(false);
        },
        error: (err) => {
          this.notification.error('Failed to load claims.');
          console.error('[DashboardComponent] Error loading claims:', err);
          this.isLoadingClaims.set(false);
        },
      });
  }

  private loadRecentActivity(): void {
    this.isLoadingActivity.set(true);
    setTimeout(() => {
      this.recentActivity.set([
        {
          id: 1,
          type: 'policy',
          icon: 'fa-file-text-o',
          message: 'Policy KP-2024-001 renewed successfully',
          timestamp: '2024-01-15T14:30:00Z',
          color: 'success',
        },
        {
          id: 2,
          type: 'claim',
          icon: 'fa-folder-open-o',
          message: 'Claim CLM-2024-003 status changed to In Review',
          timestamp: '2024-01-14T09:15:00Z',
          color: 'info',
        },
        {
          id: 3,
          type: 'payment',
          icon: 'fa-credit-card',
          message: 'Payment of $1,247.50 received for policy KP-2023-005',
          timestamp: '2024-01-13T16:45:00Z',
          color: 'success',
        },
        {
          id: 4,
          type: 'claim',
          icon: 'fa-folder-open-o',
          message: 'New claim CLM-2024-005 submitted',
          timestamp: '2024-01-12T11:20:00Z',
          color: 'warning',
        },
        {
          id: 5,
          type: 'policy',
          icon: 'fa-exclamation-triangle',
          message: 'Policy KP-2023-008 expiring in 30 days',
          timestamp: '2024-01-11T08:00:00Z',
          color: 'warning',
        },
        {
          id: 6,
          type: 'system',
          icon: 'fa-info-circle',
          message: 'System maintenance scheduled for Jan 20, 2024',
          timestamp: '2024-01-10T12:00:00Z',
          color: 'info',
        },
      ]);
      this.isLoadingActivity.set(false);
    }, 600);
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
