import { Component, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import {
  trigger,
  style,
  animate,
  transition,
} from '@angular/animations';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCheckboxModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatDividerModule,
  ],
  animations: [
    trigger('shake', [
      transition('* => shake', [
        animate('100ms', style({ transform: 'translateX(-10px)' })),
        animate('100ms', style({ transform: 'translateX(10px)' })),
        animate('100ms', style({ transform: 'translateX(-10px)' })),
        animate('100ms', style({ transform: 'translateX(10px)' })),
        animate('100ms', style({ transform: 'translateX(0)' })),
      ]),
    ]),
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
})
export class LoginComponent {
  email = signal('');
  password = signal('');
  isLoading = signal(false);
  errorMessage = signal('');
  rememberMe = signal(false);
  shakeState = signal('');

  passwordStrength = computed(() => {
    const pwd = this.password();
    if (!pwd) return '';
    if (pwd.length < 6) return 'weak';
    if (pwd.length < 10) return 'medium';
    return 'strong';
  });

  constructor(
    private authService: AuthService,
    private notificationService: NotificationService,
    private router: Router,
  ) {
    const storedEmail = localStorage.getItem('rememberedEmail');
    if (storedEmail) {
      this.email.set(storedEmail);
      this.rememberMe.set(true);
    }
  }

  doLogin(): void {
    this.errorMessage.set('');

    if (!this.email() || !this.password()) {
      this.errorMessage.set('Please enter both email and password.');
      return;
    }

    this.isLoading.set(true);

    this.authService.login(this.email(), this.password()).subscribe({
      next: (response) => {
        if (this.rememberMe()) {
          localStorage.setItem('rememberedEmail', this.email());
        } else {
          localStorage.removeItem('rememberedEmail');
        }

        this.notificationService.success(
          `Welcome back, ${response.user.firstName}!`,
        );
        this.router.navigate(['/dashboard']);
      },
      error: (error) => {
        this.errorMessage.set(
          error.message || 'An unexpected error occurred.',
        );
        this.shakeState.set('shake');
        setTimeout(() => this.shakeState.set(''), 600);
      },
      complete: () => {
        this.isLoading.set(false);
      },
    });
  }

  quickLogin(type: 'agent' | 'admin' | 'customer'): void {
    switch (type) {
      case 'agent':
        this.email.set('jsmith@kemper.com');
        this.password.set('password123');
        break;
      case 'admin':
        this.email.set('admin@kemper.com');
        this.password.set('admin123');
        break;
      case 'customer':
        this.email.set('mgarcia@email.com');
        this.password.set('customer123');
        break;
    }
  }
}
