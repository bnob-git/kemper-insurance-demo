import { CommonModule, ViewportScroller } from '@angular/common';
import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { Policy } from '../../../core/models/policy.model';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { KemperCurrencyPipe } from '../../../shared/pipes/kemper-currency.pipe';
import { KemperDatePipe } from '../../../shared/pipes/kemper-date.pipe';
import { getCoverageIcon, getStatusClass } from '../../../shared/utils/status.utils';
import { PolicyService } from '../services/policy.service';

const ITEMS_PER_PAGE = 10;

@Component({
  selector: 'app-policy-list',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    LoadingSpinnerComponent,
    KemperCurrencyPipe,
    KemperDatePipe,
  ],
  templateUrl: './policy-list.component.html',
  styleUrls: ['./policy-list.component.scss'],
})
export class PolicyListComponent {
  private readonly fb = inject(FormBuilder);
  private readonly policyService = inject(PolicyService);
  private readonly notification = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly viewport = inject(ViewportScroller);
  private readonly destroyRef = inject(DestroyRef);

  readonly pageTitle = 'My Policies';
  readonly isLoading = signal<boolean>(true);
  readonly policies = signal<Policy[]>([]);

  readonly filtersForm = this.fb.nonNullable.group({
    searchQuery: [''],
    coverageType: [''],
    status: [''],
  });

  readonly sortBy = signal<keyof Policy>('policyNumber');
  readonly sortReverse = signal<boolean>(false);
  readonly currentPage = signal<number>(1);
  readonly itemsPerPage = ITEMS_PER_PAGE;

  private readonly searchQuery = signal<string>('');
  private readonly coverageType = signal<string>('');
  private readonly status = signal<string>('');

  readonly sortedFiltered = computed<Policy[]>(() => {
    let result = [...this.policies()];
    const q = this.searchQuery().toLowerCase();
    if (q) {
      result = result.filter(
        (p) =>
          p.policyNumber.toLowerCase().indexOf(q) > -1 ||
          p.holderName.toLowerCase().indexOf(q) > -1 ||
          p.description.toLowerCase().indexOf(q) > -1,
      );
    }

    const ct = this.coverageType();
    if (ct) {
      result = result.filter((p) => p.coverageType === ct);
    }

    const st = this.status();
    if (st) {
      result = result.filter((p) => p.status === st);
    }

    const field = this.sortBy();
    const reverse = this.sortReverse();
    result.sort((a, b) => {
      let va: unknown = a[field];
      let vb: unknown = b[field];
      if (typeof va === 'string') va = (va as string).toLowerCase();
      if (typeof vb === 'string') vb = (vb as string).toLowerCase();
      if ((va as number) < (vb as number)) return reverse ? 1 : -1;
      if ((va as number) > (vb as number)) return reverse ? -1 : 1;
      return 0;
    });

    return result;
  });

  readonly totalItems = computed(() => this.sortedFiltered().length);
  readonly totalPages = computed(() =>
    Math.max(1, Math.ceil(this.totalItems() / this.itemsPerPage)),
  );

  readonly pagedPolicies = computed<Policy[]>(() => {
    const items = this.sortedFiltered();
    const totalPages = Math.max(1, Math.ceil(items.length / this.itemsPerPage));
    const page = Math.min(this.currentPage(), totalPages);
    const start = (page - 1) * this.itemsPerPage;
    return items.slice(start, start + this.itemsPerPage);
  });

  readonly pageNumbers = computed<number[]>(() => {
    const total = this.totalPages();
    return Array.from({ length: total }, (_, i) => i + 1);
  });

  readonly hasFilters = computed(() => {
    const v = this.filtersForm.getRawValue();
    return !!(v.searchQuery || v.coverageType || v.status);
  });

  readonly getStatusClass = getStatusClass;
  readonly getCoverageIcon = getCoverageIcon;

  constructor() {
    this.filtersForm.controls.searchQuery.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((v) => {
        this.searchQuery.set(v ?? '');
        this.currentPage.set(1);
      });

    this.filtersForm.controls.coverageType.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((v) => {
        this.coverageType.set(v ?? '');
        this.currentPage.set(1);
      });

    this.filtersForm.controls.status.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((v) => {
        this.status.set(v ?? '');
        this.currentPage.set(1);
      });

    this.loadPolicies();
    console.log('[PolicyListComponent] Initialized');
  }

  private loadPolicies(): void {
    this.isLoading.set(true);
    this.policyService
      .getAllPolicies()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (policies) => {
          this.policies.set(policies);
          this.isLoading.set(false);
        },
        error: (err) => {
          this.notification.error('Failed to load policies. Please try again.');
          console.error('[PolicyListComponent] Error:', err);
          this.isLoading.set(false);
        },
      });
  }

  toggleSort(field: keyof Policy): void {
    if (this.sortBy() === field) {
      this.sortReverse.update((v) => !v);
    } else {
      this.sortBy.set(field);
      this.sortReverse.set(false);
    }
  }

  getSortIcon(field: keyof Policy): string {
    if (this.sortBy() !== field) return 'fa-sort';
    return this.sortReverse() ? 'fa-sort-desc' : 'fa-sort-asc';
  }

  goToPage(page: number): void {
    if (page < 1 || page > this.totalPages()) return;
    this.currentPage.set(page);
    setTimeout(() => this.viewport.scrollToAnchor('policy-table-anchor'), 0);
  }

  viewPolicy(policyId: string, event?: Event): void {
    event?.stopPropagation();
    this.router.navigate(['/policies', policyId]);
  }

  clearFilters(): void {
    this.filtersForm.reset({ searchQuery: '', coverageType: '', status: '' });
    this.sortBy.set('policyNumber');
    this.sortReverse.set(false);
    this.currentPage.set(1);
  }

  exportToCsv(): void {
    this.notification.info('Export feature coming soon!');
    console.warn('[PolicyListComponent] exportToCsv not yet implemented');
  }
}
