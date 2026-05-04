import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';
import { NotificationService } from '../services/notification.service';
import { StorageService } from '../services/storage.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const storage = inject(StorageService);
  const auth = inject(AuthService);
  const notification = inject(NotificationService);
  const router = inject(Router);
  const apiBase = environment.appConfig.API_BASE_URL;

  let request = req;
  if (request.url.indexOf(apiBase) !== -1) {
    const token = storage.get('authToken');
    if (token) {
      request = request.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`,
          'X-Kemper-Client': `agent-portal/${environment.appConfig.APP_VERSION}`,
        },
      });
    }
  }

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      const status = error.status;
      switch (status) {
        case 401:
          console.warn('[HttpInterceptor] 401 Unauthorized - logging out');
          auth.logout();
          notification.error('Your session has expired. Please log in again.');
          router.navigate(['/login']);
          break;
        case 403:
          notification.error('You do not have permission to perform this action.');
          break;
        case 404:
          console.warn('[HttpInterceptor] 404 Not Found:', request.url);
          break;
        case 500:
        case 502:
        case 503:
          notification.error(
            `A server error occurred. Please try again later or contact support at ${environment.appConfig.SUPPORT_PHONE}.`,
          );
          break;
        case 0:
        case -1:
          notification.warning('Network error. Please check your connection and try again.');
          break;
        default:
          console.error('[HttpInterceptor] Unhandled error status:', status);
      }
      return throwError(() => error);
    }),
  );
};
