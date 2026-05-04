import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, map, catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  ApiResponse,
  LoginRequest,
  LoginResponseData,
  User,
  UserRole,
} from '../models/user.model';
import { StorageService } from './storage.service';

const TOKEN_KEY = 'authToken';
const USER_KEY = 'currentUser';

/**
 * Reactive auth state via Angular Signals — replaces the legacy
 * `$rootScope.$broadcast('user:login' / 'user:logout')` pattern.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly storage = inject(StorageService);

  private readonly _token = signal<string | null>(this.storage.get(TOKEN_KEY));
  private readonly _user = signal<User | null>(this.storage.getObject<User>(USER_KEY));

  readonly token = this._token.asReadonly();
  readonly currentUser = this._user.asReadonly();
  readonly isAuthenticated = computed(() => !!this._token());

  login(credentials: LoginRequest): Observable<LoginResponseData> {
    return this.http
      .post<ApiResponse<LoginResponseData>>(`${environment.apiBaseUrl}/auth/login`, credentials)
      .pipe(
        map((response) => {
          if (!response.success || !response.data) {
            throw new Error(response.message || 'Login failed');
          }
          return response.data;
        }),
        tap((data) => this.persistSession(data.token, data.user)),
        catchError((err) => {
          const message =
            err?.error?.message || err?.message || 'Invalid email or password. Please try again.';
          return throwError(() => ({ message, code: 'INVALID_CREDENTIALS', original: err }));
        }),
      );
  }

  logout(): void {
    this.storage.remove(TOKEN_KEY);
    this.storage.remove(USER_KEY);
    this._token.set(null);
    this._user.set(null);
  }

  hasRole(role: UserRole): boolean {
    const user = this._user();
    return !!user && user.role?.toString().toLowerCase() === role.toString().toLowerCase();
  }

  private persistSession(token: string, user: User): void {
    this.storage.set(TOKEN_KEY, token);
    this.storage.set(USER_KEY, user);
    this._token.set(token);
    this._user.set(user);
  }
}
