import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../services/auth.service';
import { ErrorService } from '../services/error.service';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const authService = inject(AuthService);
  const errorService = inject(ErrorService);
  const router = inject(Router);

  const token = authService.getToken();

  if (token) {
    request = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        authService.logout();
        router.navigate(['/login']);
        return throwError(() => error);
      }
      if (error.status === 403) {
        errorService.error('No tienes permisos para realizar esta acción.');
        return throwError(() => error);
      }
      if (error.status >= 500) {
        errorService.error('Ocurrió un error en el servidor. Intenta nuevamente.');
        return throwError(() => error);
      }
      return throwError(() => error);
    })
  );
};
