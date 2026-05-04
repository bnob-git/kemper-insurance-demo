import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';

/**
 * Functional HTTP interceptor — replaces the legacy `$httpProvider.interceptors`
 * + `HttpInterceptorService` pair from the AngularJS app.
 *
 * - Attaches `Authorization: Bearer <token>` to API requests.
 * - On 401 responses, clears the session and redirects to /login.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const isApiRequest =
    req.url.startsWith(environment.apiBaseUrl) || req.url.includes('/kemper/api');
  const token = auth.token();

  const authedReq =
    isApiRequest && token
      ? req.clone({
          setHeaders: {
            Authorization: `Bearer ${token}`,
            'X-Kemper-Client': `agent-portal/${environment.appVersion}`,
          },
        })
      : req;

  return next(authedReq).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401 && isApiRequest) {
        auth.logout();
        router.navigate(['/login']);
      }
      return throwError(() => err);
    }),
  );
};
