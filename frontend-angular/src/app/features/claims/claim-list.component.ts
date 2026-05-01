import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatChipsModule } from '@angular/material/chips';
import { MatBadgeModule } from '@angular/material/badge';
import { ClaimService } from '../../core/services/claim.service';
import { NotificationService } from '../../core/services/notification.service';
import { Claim, ClaimStatus } from '../../core/models/claim.model';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-claim-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CurrencyPipe,
    DatePipe,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonToggleModule,
    MatChipsModule,
    MatBadgeModule,
    LoadingSpinnerComponent,
  ],
  templateUrl: './claim-list.component.html',
  styleUrl: './claim-list.component.scss',
})
export class ClaimListComponent implements OnInit {
  isLoading = signal(true);
  claims = signal<Claim[]>([]);
  viewMode = signal<'table' | 'cards'>('table');

  searchQuery = signal('');
  statusFilter = signal('');
  sortBy = signal('dateReported');
  sortReverse = signal(true);

  claimStatuses = Object.values(ClaimStatus);

  displayedColumns = [
    'claimNumber',
    'policyNumber',
    'claimantName',
    'status',
    'amount',
    'dateReported',
    'actions',
  ];

  filteredClaims = computed(() => {
    let result = [...this.claims()];

    const query = this.searchQuery().toLowerCase();
    if (query) {
      result = result.filter(
        (c) =>
          c.claimNumber.toLowerCase().includes(query) ||
          c.description.toLowerCase().includes(query) ||
          c.claimantName.toLowerCase().includes(query) ||
          c.policyNumber.toLowerCase().includes(query),
      );
    }

    if (this.statusFilter()) {
      result = result.filter((c) => c.status === this.statusFilter());
    }

    const sortField = this.sortBy() as keyof Claim;
    const reverse = this.sortReverse();
    result.sort((a, b) => {
      let valA = a[sortField];
      let valB = b[sortField];

      if (typeof valA === 'string') valA = valA.toLowerCase();
      if (typeof valB === 'string') valB = valB.toLowerCase();

      if (valA != null && valB != null) {
        if (valA < valB) return reverse ? 1 : -1;
        if (valA > valB) return reverse ? -1 : 1;
      }
      return 0;
    });

    return result;
  });

  constructor(
    private claimService: ClaimService,
    private notificationService: NotificationService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.loadClaims();
  }

  private loadClaims(): void {
    this.isLoading.set(true);
    this.claimService.getAllClaims().subscribe({
      next: (claims) => this.claims.set(claims),
      error: () =>
        this.notificationService.error(
          'Failed to load claims. Please try again.',
        ),
      complete: () => this.isLoading.set(false),
    });
  }

  toggleSort(field: string): void {
    if (this.sortBy() === field) {
      this.sortReverse.set(!this.sortReverse());
    } else {
      this.sortBy.set(field);
      this.sortReverse.set(false);
    }
  }

  submitNewClaim(): void {
    this.router.navigate(['/claims/new']);
  }

  clearFilters(): void {
    this.searchQuery.set('');
    this.statusFilter.set('');
    this.sortBy.set('dateReported');
    this.sortReverse.set(true);
  }

  getStatusClass(status: string): string {
    const classMap: Record<string, string> = {
      Open: 'status-info',
      InReview: 'status-warning',
      Settled: 'status-success',
      Denied: 'status-danger',
    };
    return classMap[status] || 'status-default';
  }

  getStatusDisplayName(status: string): string {
    const nameMap: Record<string, string> = {
      Open: 'Open',
      InReview: 'In Review',
      Settled: 'Settled',
      Denied: 'Denied',
    };
    return nameMap[status] || status;
  }

  getStatusIcon(status: string): string {
    const iconMap: Record<string, string> = {
      Open: 'folder_open',
      InReview: 'schedule',
      Settled: 'check_circle',
      Denied: 'cancel',
    };
    return iconMap[status] || 'help';
  }

  getStatusCount(status: string): number {
    return this.claims().filter((c) => c.status === status).length;
  }
}
