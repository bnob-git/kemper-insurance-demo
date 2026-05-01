import { Component, OnInit, signal } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import {
  ReactiveFormsModule,
  FormBuilder,
  FormGroup,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatRadioModule } from '@angular/material/radio';
import { MatStepperModule } from '@angular/material/stepper';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { PolicyService } from '../../core/services/policy.service';
import { ClaimService } from '../../core/services/claim.service';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { Policy } from '../../core/models/policy.model';
import { Claim, ClaimSubmission } from '../../core/models/claim.model';

@Component({
  selector: 'app-claim-submit',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    CurrencyPipe,
    DatePipe,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCheckboxModule,
    MatRadioModule,
    MatStepperModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './claim-submit.component.html',
  styleUrl: './claim-submit.component.scss',
})
export class ClaimSubmitComponent implements OnInit {
  isSubmitting = signal(false);
  submitSuccess = signal(false);
  submittedClaim = signal<Claim | null>(null);
  availablePolicies = signal<Policy[]>([]);
  isLoadingPolicies = signal(true);

  incidentForm!: FormGroup;
  damageForm!: FormGroup;
  contactForm!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private policyService: PolicyService,
    private claimService: ClaimService,
    private authService: AuthService,
    private notificationService: NotificationService,
  ) {}

  ngOnInit(): void {
    this.initForms();
    this.loadPolicies();
  }

  private initForms(): void {
    const user = this.authService.getCurrentUser();

    this.incidentForm = this.fb.group({
      policyNumber: ['', Validators.required],
      policyType: [{ value: '', disabled: true }],
      claimantName: [
        user ? `${user.firstName} ${user.lastName}` : '',
        Validators.required,
      ],
      dateOfLoss: ['', Validators.required],
      description: ['', [Validators.required, Validators.minLength(20)]],
    });

    this.damageForm = this.fb.group({
      location: ['', Validators.required],
      estimatedAmount: ['', [Validators.required, Validators.min(0.01)]],
      injuriesReported: [false],
      policeReportFiled: [false],
      policeReportNumber: [''],
    });

    this.contactForm = this.fb.group({
      contactPhone: [user?.phone || ''],
      contactEmail: [user?.email || '', Validators.email],
      preferredContact: ['email'],
      additionalNotes: [''],
    });
  }

  private loadPolicies(): void {
    this.isLoadingPolicies.set(true);
    this.policyService.getAllPolicies().subscribe({
      next: (policies) => {
        this.availablePolicies.set(
          policies.filter((p) => p.status === 'Active'),
        );
      },
      error: () => {
        this.notificationService.error('Failed to load policies.');
      },
      complete: () => this.isLoadingPolicies.set(false),
    });
  }

  onPolicySelected(): void {
    const policyNumber = this.incidentForm.get('policyNumber')?.value;
    const selectedPolicy = this.availablePolicies().find(
      (p) => p.policyNumber === policyNumber,
    );

    if (selectedPolicy) {
      this.incidentForm
        .get('policyType')
        ?.setValue(selectedPolicy.coverageType);
      if (selectedPolicy.propertyAddress) {
        this.damageForm
          .get('location')
          ?.setValue(selectedPolicy.propertyAddress);
      }
    }
  }

  submitClaim(): void {
    if (
      this.incidentForm.invalid ||
      this.damageForm.invalid ||
      this.contactForm.invalid
    ) {
      return;
    }

    this.isSubmitting.set(true);

    const formData: ClaimSubmission = {
      ...this.incidentForm.getRawValue(),
      ...this.damageForm.value,
      ...this.contactForm.value,
    };

    this.claimService.submitClaim(formData).subscribe({
      next: (newClaim) => {
        this.submitSuccess.set(true);
        this.submittedClaim.set(newClaim);

        this.notificationService.success(
          `Claim ${newClaim.claimNumber} has been submitted successfully! An adjuster will be assigned within 24-48 hours.`,
        );
      },
      error: () => {
        this.notificationService.error(
          'Failed to submit claim. Please try again or contact support.',
        );
      },
      complete: () => this.isSubmitting.set(false),
    });
  }

  goToClaims(): void {
    this.router.navigate(['/claims']);
  }

  startNewClaim(): void {
    this.submitSuccess.set(false);
    this.submittedClaim.set(null);
    this.incidentForm.reset();
    this.damageForm.reset();
    this.contactForm.reset({ preferredContact: 'email' });
  }
}
