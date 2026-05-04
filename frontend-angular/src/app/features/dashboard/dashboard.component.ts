import { Component, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../../core/services/auth.service';

/**
 * Placeholder dashboard — first guarded route. Replaced by the full migration
 * in a later phase, but exists today so the post-login redirect has a target.
 */
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [MatCardModule, MatIconModule],
  template: `
    <mat-card appearance="outlined" class="dashboard-card">
      <mat-card-header>
        <mat-icon mat-card-avatar>dashboard</mat-icon>
        <mat-card-title>Dashboard</mat-card-title>
        <mat-card-subtitle>Welcome back, {{ user()?.firstName }}</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <p>
          You are signed in as <strong>{{ user()?.email }}</strong> ({{ user()?.role }}).
        </p>
        <p>
          This Angular 19 dashboard is a stub for the migrated portal. Policies, claims, and quotes
          will land in subsequent vertical slices.
        </p>
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .dashboard-card {
        max-width: 720px;
        margin: 1rem auto;
      }
    `,
  ],
})
export class DashboardComponent {
  private readonly auth = inject(AuthService);
  readonly user = this.auth.currentUser;
}
