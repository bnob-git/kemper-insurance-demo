import { Routes } from '@angular/router';
import { authGuard, loginGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login.component').then(
        (m) => m.LoginComponent,
      ),
    canActivate: [loginGuard],
  },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then(
        (m) => m.DashboardComponent,
      ),
    canActivate: [authGuard],
  },
  {
    path: 'policies',
    loadComponent: () =>
      import('./features/policies/policy-list.component').then(
        (m) => m.PolicyListComponent,
      ),
    canActivate: [authGuard],
  },
  {
    path: 'policies/:id',
    loadComponent: () =>
      import('./features/policies/policy-detail.component').then(
        (m) => m.PolicyDetailComponent,
      ),
    canActivate: [authGuard],
  },
  {
    path: 'claims',
    loadComponent: () =>
      import('./features/claims/claim-list.component').then(
        (m) => m.ClaimListComponent,
      ),
    canActivate: [authGuard],
  },
  {
    path: 'claims/new',
    loadComponent: () =>
      import('./features/claims/claim-submit.component').then(
        (m) => m.ClaimSubmitComponent,
      ),
    canActivate: [authGuard],
  },
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' },
];
