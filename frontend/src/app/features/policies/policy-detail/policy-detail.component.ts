import { CommonModule } from '@angular/common';
import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Claim } from '../../../core/models/claim.model';
import { Policy } from '../../../core/models/policy.model';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { KemperCurrencyPipe } from '../../../shared/pipes/kemper-currency.pipe';
import { KemperDatePipe } from '../../../shared/pipes/kemper-date.pipe';
import {
  getClaimStatusDisplayName,
  getCoverageIcon,
  getStatusClass,
} from '../../../shared/utils/status.utils';
import { ClaimService } from '../../claims/services/claim.service';
import { PolicyService } from '../services/policy.service';

type TabName = 'details' | 'coverage' | 'claims';

@Component({
  selector: 'app-policy-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    LoadingSpinnerComponent,
    KemperCurrencyPipe,
    KemperDatePipe,
  ],
  templateUrl: './policy-detail.component.html',
})
export class PolicyDetailComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly policyService = inject(PolicyService);
  private readonly claimService = inject(ClaimService);
  private readonly notification = inject(NotificationService);
  private readonly title = inject(Title);
  private readonly destroyRef = inject(DestroyRef);

  readonly isLoading = signal<boolean>(true);
  readonly policy = signal<Policy | null>(null);
  readonly relatedClaims = signal<Claim[]>([]);
  readonly activeTab = signal<TabName>('details');
  readonly policyNotFound = signal<boolean>(false);

  readonly daysUntilExpiry = computed(() => {
    const p = this.policy();
    if (!p) return 0;
    const exp = new Date(p.expirationDate).getTime();
    const now = Date.now();
    return Math.ceil((exp - now) / (1000 * 60 * 60 * 24));
  });

  readonly isExpiringSoon = computed(() => {
    const days = this.daysUntilExpiry();
    return days > 0 && days <= 60;
  });

  readonly getStatusClass = getStatusClass;
  readonly getCoverageIcon = getCoverageIcon;
  readonly getClaimStatusDisplayName = getClaimStatusDisplayName;

  constructor() {
    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const policyId = params.get('policyId');
        if (policyId) {
          this.loadPolicy(policyId);
        } else {
          this.policyNotFound.set(true);
          this.isLoading.set(false);
        }
      });
  }

  private loadPolicy(policyId: string): void {
    this.isLoading.set(true);
    this.policyService
      .getPolicyById(policyId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (policy) => {
          this.policy.set(policy);
          this.title.setTitle('Kemper Insurance - ' + policy.policyNumber);
          this.loadRelatedClaims(policy.policyNumber);
          this.isLoading.set(false);
        },
        error: (err) => {
          console.error('[PolicyDetailComponent] Error loading policy:', err);
          this.policyNotFound.set(true);
          this.notification.error('Policy not found.');
          this.isLoading.set(false);
        },
      });
  }

  private loadRelatedClaims(policyNumber: string): void {
    this.claimService
      .getClaimsByPolicy(policyNumber)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (claims) => this.relatedClaims.set(claims),
        error: (err) =>
          console.warn('[PolicyDetailComponent] Error loading related claims:', err),
      });
  }

  setActiveTab(tab: TabName): void {
    this.activeTab.set(tab);
  }

  goBack(): void {
    this.router.navigate(['/policies']);
  }

  fileClaim(): void {
    this.router.navigate(['/claims/new']);
  }

  printPolicy(): void {
    window.print();
  }
}
