import { Injectable, computed, signal } from '@angular/core';
import { User } from '../models/user.model';

export type NotificationType = 'success' | 'info' | 'warning' | 'error';

export interface AppNotification {
  id: number;
  message: string;
  type: NotificationType;
  duration?: number;
}

@Injectable({ providedIn: 'root' })
export class AppStateService {
  private readonly _currentUser = signal<User | null>(null);
  readonly currentUser = this._currentUser.asReadonly();
  readonly isAuthenticated = computed(() => this._currentUser() !== null);

  private readonly _isLoading = signal<boolean>(false);
  readonly isLoading = this._isLoading.asReadonly();

  private readonly _globalNotification = signal<AppNotification | null>(null);
  readonly globalNotification = this._globalNotification.asReadonly();

  private nextNotificationId = 1;

  setUser(user: User): void {
    this._currentUser.set(user);
  }

  clearUser(): void {
    this._currentUser.set(null);
  }

  setLoading(value: boolean): void {
    this._isLoading.set(value);
  }

  notify(message: string, type: NotificationType = 'info', duration = 5000): void {
    this._globalNotification.set({
      id: this.nextNotificationId++,
      message,
      type,
      duration,
    });
  }

  clearNotification(): void {
    this._globalNotification.set(null);
  }
}
