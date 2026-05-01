import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { NotificationService } from '../services/notification.service';
import { environment } from '../../../environments/environment';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const notificationService = inject(NotificationService);

  let authReq = req;

  if (req.url.startsWith(environment.apiBaseUrl)) {
    const token = authService.getToken();
    if (token) {
      authReq = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`,
          'X-Kemper-Client': `agent-portal/${environment.appVersion}`,
        },
      });
    }
  }

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {
      switch (error.status) {
        case 401:
          authService.logout();
          notificationService.error(
            'Your session has expired. Please log in again.',
          );
          break;
        case 403:
          notificationService.error(
            'You do not have permission to perform this action.',
          );
          break;
        case 500:
        case 502:
        case 503:
          notificationService.error(
            `A server error occurred. Please try again later or contact support at ${environment.supportPhone}.`,
          );
          break;
        case 0:
          notificationService.warning(
            'Network error. Please check your connection and try again.',
          );
          break;
      }
      return throwError(() => error);
    }),
  );
};
