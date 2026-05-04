import { CommonModule } from '@angular/common';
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
import { Claim } from '../../../core/models/claim.model';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { KemperCurrencyPipe } from '../../../shared/pipes/kemper-currency.pipe';
import { KemperDatePipe } from '../../../shared/pipes/kemper-date.pipe';
import {
  getClaimStatusDisplayName,
  getClaimStatusIcon,
  getStatusClass,
} from '../../../shared/utils/status.utils';
import { ClaimService } from '../services/claim.service';

@Component({
  selector: 'app-claim-list',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    LoadingSpinnerComponent,
    KemperCurrencyPipe,
    KemperDatePipe,
  ],
  templateUrl: './claim-list.component.html',
  styleUrls: ['./claim-list.component.scss'],
})
export class ClaimListComponent {
  private readonly fb = inject(FormBuilder);
  private readonly claimService = inject(ClaimService);
  private readonly notification = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly pageTitle = 'My Claims';
  readonly isLoading = signal<boolean>(true);
  readonly claims = signal<Claim[]>([]);
  readonly viewMode = signal<'table' | 'cards'>('table');

  readonly filtersForm = this.fb.nonNullable.group({
    searchQuery: [''],
    status: [''],
  });

  readonly sortBy = signal<keyof Claim>('dateReported');
  readonly sortReverse = signal<boolean>(true);

  private readonly searchQuery = signal<string>('');
  private readonly statusFilter = signal<string>('');

  readonly filteredClaims = computed<Claim[]>(() => {
    let result = [...this.claims()];

    const q = this.searchQuery().toLowerCase();
    if (q) {
      result = result.filter(
        (c) =>
          c.claimNumber.toLowerCase().indexOf(q) > -1 ||
          c.description.toLowerCase().indexOf(q) > -1 ||
          c.claimantName.toLowerCase().indexOf(q) > -1 ||
          c.policyNumber.toLowerCase().indexOf(q) > -1,
      );
    }

    const st = this.statusFilter();
    if (st) {
      result = result.filter((c) => c.status === st);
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

  readonly getStatusClass = getStatusClass;
  readonly getStatusIcon = getClaimStatusIcon;
  readonly getStatusDisplayName = getClaimStatusDisplayName;

  constructor() {
    this.filtersForm.controls.searchQuery.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((v) => this.searchQuery.set(v ?? ''));

    this.filtersForm.controls.status.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((v) => this.statusFilter.set(v ?? ''));

    this.loadClaims();

    this.claimService.claimSubmitted$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.loadClaims();
        this.notification.success('A new claim has been submitted and added to the list.');
      });

    console.log('[ClaimListComponent] Initialized');
  }

  private loadClaims(): void {
    this.isLoading.set(true);
    this.claimService
      .getAllClaims()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (claims) => {
          this.claims.set(claims);
          this.isLoading.set(false);
        },
        error: (err) => {
          this.notification.error('Failed to load claims. Please try again.');
          console.error('[ClaimListComponent] Error:', err);
          this.isLoading.set(false);
        },
      });
  }

  toggleSort(field: keyof Claim): void {
    if (this.sortBy() === field) {
      this.sortReverse.update((v) => !v);
    } else {
      this.sortBy.set(field);
      this.sortReverse.set(false);
    }
  }

  getSortIcon(field: keyof Claim): string {
    if (this.sortBy() !== field) return 'fa-sort';
    return this.sortReverse() ? 'fa-sort-desc' : 'fa-sort-asc';
  }

  setViewMode(mode: 'table' | 'cards'): void {
    this.viewMode.set(mode);
  }

  setStatusFilter(status: string): void {
    this.filtersForm.controls.status.setValue(status);
  }

  submitNewClaim(): void {
    this.router.navigate(['/claims/new']);
  }

  clearFilters(): void {
    this.filtersForm.reset({ searchQuery: '', status: '' });
    this.sortBy.set('dateReported');
    this.sortReverse.set(true);
  }

  getStatusCount(status: string): number {
    return this.claims().filter((c) => c.status === status).length;
  }

  truncate(value: string, max: number): string {
    if (!value) return '';
    return value.length > max ? value.slice(0, max) + '...' : value;
  }
}
