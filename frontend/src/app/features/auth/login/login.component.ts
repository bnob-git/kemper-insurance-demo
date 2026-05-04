import { CommonModule } from '@angular/common';
import {
  Component,
  DestroyRef,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { StorageService } from '../../../core/services/storage.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss'],
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly notification = inject(NotificationService);
  private readonly storage = inject(StorageService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    rememberMe: [false],
  });

  readonly isLoading = signal<boolean>(false);
  readonly errorMessage = signal<string>('');
  readonly shake = signal<boolean>(false);

  readonly passwordValue = signal<string>('');
  readonly passwordStrength = computed<'' | 'weak' | 'medium' | 'strong'>(() => {
    const v = this.passwordValue();
    if (!v) return '';
    if (v.length < 6) return 'weak';
    if (v.length < 10) return 'medium';
    return 'strong';
  });

  constructor() {
    const storedEmail = this.storage.get('rememberedEmail');
    if (storedEmail) {
      this.loginForm.patchValue({ email: storedEmail, rememberMe: true });
    }

    this.loginForm.controls.password.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((value) => this.passwordValue.set(value ?? ''));

    console.log('[LoginComponent] Initialized');
  }

  doLogin(): void {
    this.errorMessage.set('');

    const { email, password, rememberMe } = this.loginForm.getRawValue();

    if (!email || !password) {
      this.errorMessage.set('Please enter both email and password.');
      return;
    }

    this.isLoading.set(true);

    this.auth
      .login(email, password)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (response) => {
          if (rememberMe) {
            this.storage.set('rememberedEmail', email);
          } else {
            this.storage.remove('rememberedEmail');
          }
          this.notification.success('Welcome back, ' + response.user.firstName + '!');
          this.isLoading.set(false);
          this.router.navigate(['/dashboard']);
        },
        error: (err) => {
          this.errorMessage.set(err?.message || 'An unexpected error occurred.');
          this.shake.set(true);
          setTimeout(() => this.shake.set(false), 600);
          this.isLoading.set(false);
        },
      });
  }

  quickLogin(type: 'agent' | 'admin' | 'customer'): void {
    switch (type) {
      case 'agent':
        this.loginForm.patchValue({ email: 'jsmith@kemper.com', password: 'password123' });
        break;
      case 'admin':
        this.loginForm.patchValue({ email: 'admin@kemper.com', password: 'admin123' });
        break;
      case 'customer':
        this.loginForm.patchValue({ email: 'mgarcia@email.com', password: 'customer123' });
        break;
    }
  }
}
