import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
  LoginRequest,
  AuthResponse
} from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private http = inject(HttpClient);

  private apiUrl = environment.apiUrl;

  private sesion: AuthResponse | null = null;

  login(datos: LoginRequest): Observable<AuthResponse> {

    return this.http.post<AuthResponse>(
      `${this.apiUrl}/auth/login`,
      datos
    ).pipe(

      tap(respuesta => {

        if (respuesta.status && respuesta.jwt) {

          this.sesion = respuesta;

        } else {

          this.sesion = null;

        }

      })

    );

  }

  obtenerToken(): string | null {

    return this.sesion?.jwt ?? null;

  }

  obtenerUsuario(): AuthResponse | null {

    return this.sesion;

  }

  estaConectado(): boolean {

    return !!this.obtenerToken();

  }

  logout(): void {

    this.sesion = null;

  }

}