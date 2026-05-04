import { Injectable, inject } from '@angular/core';
import { AppStateService } from './app-state.service';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly state = inject(AppStateService);

  success(message: string, duration = 5000): void {
    this.state.notify(message, 'success', duration);
  }

  info(message: string, duration = 5000): void {
    this.state.notify(message, 'info', duration);
  }

  warning(message: string, duration = 5000): void {
    this.state.notify(message, 'warning', duration);
  }

  error(message: string, duration = 8000): void {
    this.state.notify(message, 'error', duration);
  }

  clear(): void {
    this.state.clearNotification();
  }
}
