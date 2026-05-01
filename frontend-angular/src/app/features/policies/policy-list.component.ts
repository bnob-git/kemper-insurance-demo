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
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSortModule, Sort } from '@angular/material/sort';
import { PolicyService } from '../../core/services/policy.service';
import { NotificationService } from '../../core/services/notification.service';
import { Policy, PolicyType, PolicyStatus } from '../../core/models/policy.model';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-policy-list',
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
    MatPaginatorModule,
    MatSortModule,
    LoadingSpinnerComponent,
  ],
  templateUrl: './policy-list.component.html',
  styleUrl: './policy-list.component.scss',
})
export class PolicyListComponent implements OnInit {
  isLoading = signal(true);
  policies = signal<Policy[]>([]);

  searchQuery = signal('');
  coverageTypeFilter = signal('');
  statusFilter = signal('');
  sortBy = signal('policyNumber');
  sortDirection = signal<'asc' | 'desc'>('asc');

  pageIndex = signal(0);
  pageSize = signal(10);

  policyTypes = Object.values(PolicyType);
  policyStatuses = Object.values(PolicyStatus);

  displayedColumns = [
    'policyNumber',
    'holderName',
    'coverageType',
    'status',
    'premium',
    'effectiveDate',
    'expirationDate',
    'actions',
  ];

  filteredPolicies = computed(() => {
    let result = [...this.policies()];

    const query = this.searchQuery().toLowerCase();
    if (query) {
      result = result.filter(
        (p) =>
          p.policyNumber.toLowerCase().includes(query) ||
          p.holderName.toLowerCase().includes(query) ||
          p.description.toLowerCase().includes(query),
      );
    }

    if (this.coverageTypeFilter()) {
      result = result.filter(
        (p) => p.coverageType === this.coverageTypeFilter(),
      );
    }

    if (this.statusFilter()) {
      result = result.filter((p) => p.status === this.statusFilter());
    }

    const field = this.sortBy() as keyof Policy;
    const dir = this.sortDirection() === 'asc' ? 1 : -1;
    result.sort((a, b) => {
      const valA = a[field];
      const valB = b[field];
      if (typeof valA === 'string' && typeof valB === 'string') {
        return valA.localeCompare(valB) * dir;
      }
      if (typeof valA === 'number' && typeof valB === 'number') {
        return (valA - valB) * dir;
      }
      return 0;
    });

    return result;
  });

  paginatedPolicies = computed(() => {
    const start = this.pageIndex() * this.pageSize();
    return this.filteredPolicies().slice(start, start + this.pageSize());
  });

  totalItems = computed(() => this.filteredPolicies().length);

  constructor(
    private policyService: PolicyService,
    private notificationService: NotificationService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.loadPolicies();
  }

  private loadPolicies(): void {
    this.isLoading.set(true);
    this.policyService.getAllPolicies().subscribe({
      next: (policies) => this.policies.set(policies),
      error: () =>
        this.notificationService.error(
          'Failed to load policies. Please try again.',
        ),
      complete: () => this.isLoading.set(false),
    });
  }

  onSortChange(sort: Sort): void {
    this.sortBy.set(sort.active);
    this.sortDirection.set(sort.direction === 'desc' ? 'desc' : 'asc');
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
  }

  clearFilters(): void {
    this.searchQuery.set('');
    this.coverageTypeFilter.set('');
    this.statusFilter.set('');
    this.pageIndex.set(0);
  }

  viewPolicy(policyId: string): void {
    this.router.navigate(['/policies', policyId]);
  }

  getStatusClass(status: string): string {
    const classMap: Record<string, string> = {
      Active: 'status-success',
      Pending: 'status-warning',
      Cancelled: 'status-danger',
      Expired: 'status-default',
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

  exportToCsv(): void {
    this.notificationService.info('Export feature coming soon!');
  }
}
