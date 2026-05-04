import { CommonModule } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  effect,
  inject,
} from '@angular/core';
import { AppStateService } from '../../../core/services/app-state.service';

@Component({
  selector: 'app-notification',
  standalone: true,
  imports: [CommonModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (state.globalNotification(); as notification) {
      <div id="notification-area" class="container">
        <div
          id="notification-alert"
          class="alert"
          [class.alert-success]="notification.type === 'success'"
          [class.alert-info]="notification.type === 'info'"
          [class.alert-warning]="notification.type === 'warning'"
          [class.alert-danger]="notification.type === 'error'"
          role="alert"
        >
          <button type="button" class="close" (click)="state.clearNotification()">&times;</button>
          <span id="notification-message">{{ notification.message }}</span>
        </div>
      </div>
    }
  `,
  styles: [
    `
      #notification-area {
        position: fixed;
        top: 70px;
        left: 0;
        right: 0;
        z-index: 1050;
        animation: kemper-fade-in 0.3s ease-in;
      }
      @keyframes kemper-fade-in {
        from {
          opacity: 0;
          transform: translateY(-10px);
        }
        to {
          opacity: 1;
          transform: translateY(0);
        }
      }
    `,
  ],
})
export class NotificationComponent {
  readonly state = inject(AppStateService);

  private dismissTimer: ReturnType<typeof setTimeout> | null = null;

  constructor() {
    effect(() => {
      const notification = this.state.globalNotification();
      if (this.dismissTimer) {
        clearTimeout(this.dismissTimer);
        this.dismissTimer = null;
      }
      if (notification && notification.duration && notification.duration > 0) {
        this.dismissTimer = setTimeout(() => {
          this.state.clearNotification();
        }, notification.duration);
      }
    });
  }
}
