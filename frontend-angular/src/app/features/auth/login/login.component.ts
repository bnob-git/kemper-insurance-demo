import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AuthService } from '../../../core/services/auth.service';

const REMEMBERED_EMAIL_KEY = 'rememberedEmail';

/**
 * Migrated from the legacy `LoginController` + `login.template.html`:
 *  - `$scope.credentials` → reactive form
 *  - `ng-submit` → `(ngSubmit)`
 *  - `ng-if` → `@if`
 *  - `ng-disabled` → `[disabled]`
 *  - `$watch('credentials.password')` → computed signal on the password control
 *  - jQuery DOM mutations on the submit button removed (handled by reactive disabled state)
 */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    rememberMe: [false],
  });

  readonly isLoading = signal(false);
  readonly errorMessage = signal('');
  readonly passwordValue = signal(this.form.controls.password.value);

  readonly passwordStrength = computed(() => {
    const value = this.passwordValue();
    if (!value) return '';
    if (value.length < 6) return 'weak';
    if (value.length < 10) return 'medium';
    return 'strong';
  });

  constructor() {
    const stored = this.readRememberedEmail();
    if (stored) {
      this.form.patchValue({ email: stored, rememberMe: true });
    }

    this.form.controls.password.valueChanges.subscribe((value) => {
      this.passwordValue.set(value ?? '');
    });
  }

  doLogin(): void {
    this.errorMessage.set('');

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errorMessage.set('Please enter both email and password.');
      return;
    }

    const { email, password, rememberMe } = this.form.getRawValue();
    this.isLoading.set(true);

    this.auth.login({ email, password }).subscribe({
      next: (data) => {
        this.persistRememberedEmail(rememberMe ? email : null);
        this.isLoading.set(false);
        this.router.navigate(['/dashboard']);
        // Surface a transient welcome — full notification service comes later.
        console.info(`[Login] Welcome back, ${data.user.firstName}!`);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(
          err?.message || 'An unexpected error occurred. Please try again.',
        );
      },
    });
  }

  quickLogin(type: 'agent' | 'admin' | 'customer'): void {
    const presets = {
      agent: { email: 'jsmith@kemper.com', password: 'password123' },
      admin: { email: 'admin@kemper.com', password: 'admin123' },
      customer: { email: 'mgarcia@email.com', password: 'customer123' },
    } as const;
    this.form.patchValue(presets[type]);
  }

  private readRememberedEmail(): string | null {
    try {
      return localStorage.getItem(REMEMBERED_EMAIL_KEY);
    } catch {
      return null;
    }
  }

  private persistRememberedEmail(email: string | null): void {
    try {
      if (email) {
        localStorage.setItem(REMEMBERED_EMAIL_KEY, email);
      } else {
        localStorage.removeItem(REMEMBERED_EMAIL_KEY);
      }
    } catch {
      // localStorage unavailable — non-fatal.
    }
  }
}
