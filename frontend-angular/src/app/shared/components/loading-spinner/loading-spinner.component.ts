import { Component } from '@angular/core';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  imports: [MatProgressSpinnerModule],
  template: `
    <div class="loading-overlay">
      <mat-spinner diameter="48"></mat-spinner>
      <p>Loading...</p>
    </div>
  `,
  styles: [
    `
      .loading-overlay {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 48px;
        gap: 16px;
      }

      p {
        color: rgba(0, 0, 0, 0.54);
        margin: 0;
      }
    `,
  ],
})
export class LoadingSpinnerComponent {}
