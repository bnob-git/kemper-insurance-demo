import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { delay, map } from 'rxjs/operators';
import { User, LoginResponse, AuthenticatedUser } from '../models/user.model';
import { StorageService } from './storage.service';
import { AppStateService } from './app-state.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly storage = inject(StorageService);
  private readonly appState = inject(AppStateService);

  private readonly mockUsers: AuthenticatedUser[] = [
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

  private readonly _currentUser = signal<User | null>(null);
  readonly currentUser = this._currentUser.asReadonly();
  readonly isAuthenticatedSignal = computed(() => this._currentUser() !== null);

  constructor() {
    const stored = this.storage.getObject<User>('currentUser');
    if (stored) {
      this._currentUser.set(stored);
      this.appState.setUser(stored);
    }
  }

  login(email: string, password: string): Observable<LoginResponse> {
    const matched = this.mockUsers.find(
      (u) => u.email === email && u.password === password,
    );

    if (!matched) {
      return throwError(() => ({
        message: 'Invalid email or password. Please try again.',
        code: 'INVALID_CREDENTIALS',
      })).pipe(delay(800));
    }

    const { password: _password, ...user } = matched;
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

    return new Observable<LoginResponse>((subscriber) => {
      const handle = setTimeout(() => {
        this.storage.set('authToken', token);
        this.storage.set('currentUser', user);
        this._currentUser.set(user);
        this.appState.setUser(user);
        subscriber.next({ user, token });
        subscriber.complete();
      }, 800);

      return () => clearTimeout(handle);
    });
  }

  logout(): void {
    this.storage.remove('authToken');
    this.storage.remove('currentUser');
    this._currentUser.set(null);
    this.appState.clearUser();
  }

  getCurrentUser(): User | null {
    return this._currentUser() ?? this.storage.getObject<User>('currentUser');
  }

  isAuthenticated(): boolean {
    return !!this.storage.get('authToken');
  }

  hasRole(role: string): boolean {
    const user = this.getCurrentUser();
    return !!user && user.role === role;
  }
}
