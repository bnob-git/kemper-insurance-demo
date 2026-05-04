import { CommonModule, ViewportScroller } from '@angular/common';
import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { environment } from '../../../../environments/environment';
import { Claim, ClaimSubmission } from '../../../core/models/claim.model';
import { Policy } from '../../../core/models/policy.model';
import { AppStateService } from '../../../core/services/app-state.service';
import { NotificationService } from '../../../core/services/notification.service';
import { KemperCurrencyPipe } from '../../../shared/pipes/kemper-currency.pipe';
import { KemperDatePipe } from '../../../shared/pipes/kemper-date.pipe';
import { PolicyService } from '../../policies/services/policy.service';
import { ClaimService } from '../services/claim.service';

const MIN_DESCRIPTION_LEN = 20;

@Component({
  selector: 'app-claim-submit',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, KemperCurrencyPipe, KemperDatePipe],
  templateUrl: './claim-submit.component.html',
  styleUrls: ['./claim-submit.component.scss'],
})
export class ClaimSubmitComponent {
  private readonly fb = inject(FormBuilder);
  private readonly policyService = inject(PolicyService);
  private readonly claimService = inject(ClaimService);
  private readonly notification = inject(NotificationService);
  private readonly appState = inject(AppStateService);
  private readonly router = inject(Router);
  private readonly viewport = inject(ViewportScroller);
  private readonly destroyRef = inject(DestroyRef);

  readonly currentStep = signal<number>(1);
  readonly totalSteps = 3;
  readonly isSubmitting = signal<boolean>(false);
  readonly submitSuccess = signal<boolean>(false);
  readonly submittedClaim = signal<Claim | null>(null);
  readonly availablePolicies = signal<Policy[]>([]);
  readonly isLoadingPolicies = signal<boolean>(true);
  readonly shakeStep = signal<number | null>(null);
  readonly policyTypeHighlight = signal<boolean>(false);

  readonly today = new Date().toISOString().split('T')[0];
  readonly supportPhone = environment.appConfig.SUPPORT_PHONE;

  readonly progressPercent = computed(
    () => (this.currentStep() / this.totalSteps) * 100,
  );

  readonly currentUser = this.appState.currentUser;

  readonly claimForm = this.fb.nonNullable.group({
    policyNumber: ['', Validators.required],
    policyType: [''],
    claimantName: [''],
    dateOfLoss: ['', Validators.required],
    description: [
      '',
      [Validators.required, Validators.minLength(MIN_DESCRIPTION_LEN), Validators.maxLength(2000)],
    ],
    location: ['', Validators.required],
    estimatedAmount: [
      '' as string | number,
      [Validators.required, Validators.min(0.01)],
    ],
    injuriesReported: [false],
    policeReportFiled: [false],
    policeReportNumber: [''],
    contactPhone: [''],
    contactEmail: [''],
    preferredContact: ['email' as 'email' | 'phone'],
    additionalNotes: [''],
  });

  readonly validationErrors = signal<Record<string, string>>({});

  readonly descriptionCharCount = signal<number>(0);

  constructor() {
    const u = this.currentUser();
    if (u) {
      this.claimForm.patchValue({
        claimantName: `${u.firstName} ${u.lastName}`,
        contactEmail: u.email || '',
        contactPhone: u.phone || '',
      });
    }

    this.claimForm.controls.description.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((v) => this.descriptionCharCount.set(v ? v.length : 0));

    this.claimForm.controls.policyNumber.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((policyNumber) => this.onPolicySelected(policyNumber ?? ''));

    this.loadPolicies();

    console.log('[ClaimSubmitComponent] Initialized');
  }

  private loadPolicies(): void {
    this.isLoadingPolicies.set(true);
    this.policyService
      .getAllPolicies()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (policies) => {
          this.availablePolicies.set(policies.filter((p) => p.status === 'Active'));
          this.isLoadingPolicies.set(false);
        },
        error: (err) => {
          this.notification.error('Failed to load policies.');
          console.error('[ClaimSubmitComponent] Error loading policies:', err);
          this.isLoadingPolicies.set(false);
        },
      });
  }

  private onPolicySelected(policyNumber: string): void {
    if (!policyNumber) {
      this.claimForm.patchValue({ policyType: '' }, { emitEvent: false });
      return;
    }
    const selected = this.availablePolicies().find((p) => p.policyNumber === policyNumber);
    if (selected) {
      const patch: Partial<typeof this.claimForm.value> = {
        policyType: selected.coverageType,
      };
      if (selected.propertyAddress) {
        patch.location = selected.propertyAddress;
      }
      this.claimForm.patchValue(patch, { emitEvent: false });

      this.policyTypeHighlight.set(true);
      setTimeout(() => this.policyTypeHighlight.set(false), 1500);
    }
  }

  private validateStep(step: number): boolean {
    const errors: Record<string, string> = {};
    const v = this.claimForm.getRawValue();
    switch (step) {
      case 1:
        if (!v.policyNumber) errors['policyNumber'] = 'Please select a policy.';
        if (!v.dateOfLoss) errors['dateOfLoss'] = 'Date of loss is required.';
        if (!v.description || v.description.length < MIN_DESCRIPTION_LEN) {
          errors['description'] =
            'Please provide a detailed description (at least 20 characters).';
        }
        break;
      case 2:
        if (!v.location) errors['location'] = 'Location of incident is required.';
        if (
          !v.estimatedAmount ||
          isNaN(parseFloat(String(v.estimatedAmount))) ||
          parseFloat(String(v.estimatedAmount)) <= 0
        ) {
          errors['estimatedAmount'] = 'Please enter a valid estimated amount.';
        }
        break;
      case 3:
        if (!v.contactPhone && !v.contactEmail) {
          errors['contact'] = 'Please provide at least one contact method.';
        }
        break;
    }
    this.validationErrors.set(errors);
    return Object.keys(errors).length === 0;
  }

  nextStep(): void {
    if (!this.validateStep(this.currentStep())) {
      this.shakeStep.set(this.currentStep());
      setTimeout(() => this.shakeStep.set(null), 600);
      return;
    }
    if (this.currentStep() < this.totalSteps) {
      this.currentStep.update((s) => s + 1);
      this.scrollToTop();
    }
  }

  prevStep(): void {
    if (this.currentStep() > 1) {
      this.currentStep.update((s) => s - 1);
      this.scrollToTop();
    }
  }

  private scrollToTop(): void {
    setTimeout(() => this.viewport.scrollToPosition([0, 0]), 0);
  }

  submitClaim(): void {
    if (!this.validateStep(3)) return;

    this.isSubmitting.set(true);
    const data = this.claimForm.getRawValue() as ClaimSubmission;

    this.claimService
      .submitClaim(data)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (claim) => {
          this.submittedClaim.set(claim);
          this.submitSuccess.set(true);
          this.notification.success(
            `Claim ${claim.claimNumber} has been submitted successfully! ` +
              'An adjuster will be assigned within 24-48 hours.',
          );
          this.isSubmitting.set(false);
          console.log('[ClaimSubmitComponent] Claim submitted:', claim.claimNumber);
        },
        error: (err) => {
          this.notification.error('Failed to submit claim. Please try again or contact support.');
          console.error('[ClaimSubmitComponent] Submit error:', err);
          this.isSubmitting.set(false);
        },
      });
  }

  startNewClaim(): void {
    this.currentStep.set(1);
    this.submitSuccess.set(false);
    this.submittedClaim.set(null);
    const u = this.currentUser();
    this.claimForm.reset({
      policyNumber: '',
      policyType: '',
      claimantName: u ? `${u.firstName} ${u.lastName}` : '',
      dateOfLoss: '',
      description: '',
      location: '',
      estimatedAmount: '',
      injuriesReported: false,
      policeReportFiled: false,
      policeReportNumber: '',
      contactPhone: u?.phone || '',
      contactEmail: u?.email || '',
      preferredContact: 'email',
      additionalNotes: '',
    });
    this.validationErrors.set({});
  }

  goToClaims(): void {
    this.router.navigate(['/claims']);
  }

  hasError(field: string): boolean {
    return !!this.validationErrors()[field];
  }

  errorFor(field: string): string | undefined {
    return this.validationErrors()[field];
  }

  control(name: keyof typeof this.claimForm.controls): AbstractControl {
    return this.claimForm.controls[name];
  }
}
