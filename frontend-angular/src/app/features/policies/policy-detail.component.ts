import { Component, OnInit, signal } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { MatChipsModule } from '@angular/material/chips';
import { MatListModule } from '@angular/material/list';
import { MatDividerModule } from '@angular/material/divider';
import { PolicyService } from '../../core/services/policy.service';
import { ClaimService } from '../../core/services/claim.service';
import { NotificationService } from '../../core/services/notification.service';
import { Policy } from '../../core/models/policy.model';
import { Claim } from '../../core/models/claim.model';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-policy-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    CurrencyPipe,
    DatePipe,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTabsModule,
    MatChipsModule,
    MatListModule,
    MatDividerModule,
    LoadingSpinnerComponent,
  ],
  templateUrl: './policy-detail.component.html',
  styleUrl: './policy-detail.component.scss',
})
export class PolicyDetailComponent implements OnInit {
  isLoading = signal(true);
  policy = signal<Policy | null>(null);
  relatedClaims = signal<Claim[]>([]);
  policyNotFound = signal(false);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private policyService: PolicyService,
    private claimService: ClaimService,
    private notificationService: NotificationService,
  ) {}

  ngOnInit(): void {
    const policyId = this.route.snapshot.paramMap.get('id');
    if (policyId) {
      this.loadPolicy(policyId);
    }
  }

  private loadPolicy(policyId: string): void {
    this.isLoading.set(true);
    this.policyService.getPolicyById(policyId).subscribe({
      next: (policy) => {
        this.policy.set(policy);
        this.loadRelatedClaims(policy.policyNumber);
      },
      error: () => {
        this.policyNotFound.set(true);
        this.notificationService.error('Policy not found.');
        this.isLoading.set(false);
      },
      complete: () => this.isLoading.set(false),
    });
  }

  private loadRelatedClaims(policyNumber: string): void {
    this.claimService.getClaimsByPolicy(policyNumber).subscribe({
      next: (claims) => this.relatedClaims.set(claims),
    });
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

  isExpiringSoon(): boolean {
    const p = this.policy();
    if (!p) return false;
    const expDate = new Date(p.expirationDate);
    const now = new Date();
    const diffDays = Math.ceil(
      (expDate.getTime() - now.getTime()) / (1000 * 60 * 60 * 24),
    );
    return diffDays > 0 && diffDays <= 30;
  }

  daysUntilExpiry(): number {
    const p = this.policy();
    if (!p) return 0;
    const expDate = new Date(p.expirationDate);
    const now = new Date();
    return Math.ceil(
      (expDate.getTime() - now.getTime()) / (1000 * 60 * 60 * 24),
    );
  }

  getStatusClass(status: string): string {
    const classMap: Record<string, string> = {
      Active: 'status-success',
      Pending: 'status-warning',
      Cancelled: 'status-danger',
      Expired: 'status-default',
      Open: 'status-info',
      InReview: 'status-warning',
      Settled: 'status-success',
      Denied: 'status-danger',
    };
    return classMap[status] || 'status-default';
  }

  getCoverageIcon(type: string): string {
    const iconMap: Record<string, string> = {
      Auto: 'directions_car',
      Home: 'home',
      Life: 'favorite',
      Commercial: 'business',
    };
    return iconMap[type] || 'description';
  }
}
