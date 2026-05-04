import { Component, input } from '@angular/core';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

/**
 * Replaces the legacy `loading-spinner` AngularJS directive.
 *
 * Usage:
 *   <app-loading-spinner *ngIf="loading()" />
 *   <app-loading-spinner [overlay]="false" diameter="32" />
 */
@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  imports: [MatProgressSpinnerModule],
  template: `
    @if (overlay()) {
      <div class="loading-spinner-overlay">
        <div class="loading-spinner-container">
          <mat-spinner [diameter]="diameter()" />
          @if (label()) {
            <p class="loading-text">{{ label() }}</p>
          }
        </div>
      </div>
    } @else {
      <div class="loading-spinner-inline">
        <mat-spinner [diameter]="diameter()" />
        @if (label()) {
          <span class="loading-text">{{ label() }}</span>
        }
      </div>
    }
  `,
  styles: [
    `
      .loading-spinner-overlay {
        position: fixed;
        inset: 0;
        background: rgba(255, 255, 255, 0.6);
        display: flex;
        align-items: center;
        justify-content: center;
        z-index: 1000;
      }
      .loading-spinner-container {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 0.75rem;
      }
      .loading-spinner-inline {
        display: inline-flex;
        align-items: center;
        gap: 0.5rem;
      }
      .loading-text {
        margin: 0;
        font-size: 0.9rem;
        color: rgba(0, 0, 0, 0.6);
      }
    `,
  ],
})
export class LoadingSpinnerComponent {
  readonly overlay = input<boolean>(true);
  readonly diameter = input<number>(48);
  readonly label = input<string>('Loading...');
}
