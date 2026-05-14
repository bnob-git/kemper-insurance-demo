import { Injectable, signal, computed } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, of, throwError, delay } from 'rxjs';
import { StorageService } from './storage.service';
import { User, AuthResponse, AuthError } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private currentUser = signal<User | null>(null);
  private authenticated = signal(false);

  readonly user = this.currentUser.asReadonly();
  readonly isAuthenticated = this.authenticated.asReadonly();
  readonly userFullName = computed(() => {
    const u = this.currentUser();
    return u ? `${u.firstName} ${u.lastName}` : '';
  });

  private readonly mockUsers: (User & { password: string })[] = [
    {
      id: 1,
      email: 'jsmith@kemper.com',
      password: 'password123',
      firstName: 'John',
      lastName: 'Smith',
      agentCode: 'KA-4521',
      role: 'agent',
      region: 'Midwest',
      phone: '(312) 555-0142',
    },
    {
      id: 2,
      email: 'admin@kemper.com',
      password: 'admin123',
      firstName: 'Sarah',
      lastName: 'Johnson',
      agentCode: 'KA-0001',
      role: 'admin',
      region: 'National',
      phone: '(212) 555-0198',
    },
    {
      id: 3,
      email: 'mgarcia@email.com',
      password: 'customer123',
      firstName: 'Maria',
      lastName: 'Garcia',
      agentCode: null,
      role: 'customer',
      region: null,
      phone: '(555) 555-0167',
    },
  ];

  constructor(
    private storage: StorageService,
    private router: Router,
  ) {
    const stored = this.storage.getObject<User>('currentUser');
    if (stored) {
      this.currentUser.set(stored);
      this.authenticated.set(true);
    }
  }

  login(email: string, password: string): Observable<AuthResponse> {
    const match = this.mockUsers.find(
      (u) => u.email === email && u.password === password,
    );

    if (match) {
      const { password: _, ...userData } = match;
      const user: User = userData;

      const token =
        'eyJhbGciOiJIUzI1NiJ9.' +
        btoa(
          JSON.stringify({
            userId: user.id,
            email: user.email,
            role: user.role,
            exp: Date.now() + 1800000,
          }),
        );

      this.storage.set('authToken', token);
      this.storage.set('currentUser', user);
      this.currentUser.set(user);
      this.authenticated.set(true);

      return of({ user, token }).pipe(delay(800));
    }

    return throwError(() => ({
      message: 'Invalid email or password. Please try again.',
      code: 'INVALID_CREDENTIALS',
    } as AuthError)).pipe(delay(800));
  }

  logout(): void {
    this.storage.remove('authToken');
    this.storage.remove('currentUser');
    this.currentUser.set(null);
    this.authenticated.set(false);
    this.router.navigate(['/login']);
  }

  getCurrentUser(): User | null {
    return this.currentUser();
  }

  hasRole(role: string): boolean {
    const user = this.currentUser();
    return !!user && user.role === role;
  }

  getToken(): string | null {
    return this.storage.get('authToken');
  }
}
