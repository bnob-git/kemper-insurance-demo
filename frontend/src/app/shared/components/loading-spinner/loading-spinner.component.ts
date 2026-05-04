import { Component } from '@angular/core';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  template: `
    <div class="loading-spinner-overlay">
      <div class="loading-spinner-container">
        <div class="loading-spinner">
          <i class="fa fa-spinner fa-spin fa-3x"></i>
        </div>
        <p class="loading-text">Loading...</p>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        animation: kemper-fade-in 0.2s ease-in;
      }
      @keyframes kemper-fade-in {
        from {
          opacity: 0;
        }
        to {
          opacity: 1;
        }
      }
    `,
  ],
})
export class LoadingSpinnerComponent {}
