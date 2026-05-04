import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent),
  },
  {
    path: 'policies',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/policies/policy-list/policy-list.component').then(
        (m) => m.PolicyListComponent,
      ),
  },
  {
    path: 'policies/:policyId',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/policies/policy-detail/policy-detail.component').then(
        (m) => m.PolicyDetailComponent,
      ),
  },
  {
    path: 'claims',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/claims/claim-list/claim-list.component').then(
        (m) => m.ClaimListComponent,
      ),
  },
  {
    path: 'claims/new',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/claims/claim-submit/claim-submit.component').then(
        (m) => m.ClaimSubmitComponent,
      ),
  },
  { path: '**', redirectTo: 'login' },
];
