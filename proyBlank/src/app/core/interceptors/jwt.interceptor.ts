import { inject } from '@angular/core';
import { HttpInterceptorFn } from '@angular/common/http';

import { AuthService } from '../services/auth.service';
import { environment } from '../../../environments/environment';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);

  const token = authService.obtenerToken();

  const apiUrl = environment.apiUrl;

  const esPeticionBackend =
    req.url.startsWith(`${apiUrl}/`);

  const esLogin =
    req.url === `${apiUrl}/auth/login`;

  if (token && esPeticionBackend && !esLogin) {

    const solicitud = req.clone({

      setHeaders: {
        Authorization: `Bearer ${token}`
      }

    });

    return next(solicitud);

  }

  return next(req);

};