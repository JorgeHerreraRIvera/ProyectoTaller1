import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface LoginRequest {
  login: string;
  password: string;
}

export interface AuthResponse {
  login: string | null;
  message: string;
  jwt: string | null;
  status: boolean;

  fecha: string | null;
  cedula: number | null;
  user: string | null;
  username: string | null;
  foto: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly apiUrl = 'http://localhost:8081/auth';

  private conectadoSignal = signal(
    localStorage.getItem('jwt') !== null
  );

  readonly conectado = this.conectadoSignal.asReadonly();

  constructor(private http: HttpClient) {}

  login(datos: LoginRequest): Observable<AuthResponse> {

    console.log('Enviando credenciales:', {
      login: datos.login,
      password: '***'
    });

    return this.http.post<AuthResponse>(
      `${this.apiUrl}/login`,
      datos
    ).pipe(

      tap(respuesta => {

        console.log(
          'Respuesta completa del Backend:',
          respuesta
        );

        if (respuesta.status && respuesta.jwt) {

          // Guardamos el JWT
          localStorage.setItem(
            'jwt',
            respuesta.jwt
          );

          // Guardamos los datos del usuario
          localStorage.setItem(
            'login',
            respuesta.login ?? ''
          );

          localStorage.setItem(
            'fecha',
            respuesta.fecha ?? ''
          );

          localStorage.setItem(
            'cedula',
            respuesta.cedula?.toString() ?? ''
          );

          localStorage.setItem(
            'user',
            respuesta.user ?? ''
          );

          localStorage.setItem(
            'username',
            respuesta.username ?? ''
          );

          localStorage.setItem(
            'foto',
            respuesta.foto ?? ''
          );

          this.conectadoSignal.set(true);

          console.log('JWT recibido correctamente.');

          console.log(
            'Usuario autenticado:',
            respuesta.user
          );

          console.log(
            'Cédula:',
            respuesta.cedula
          );

          console.log(
            'Foto:',
            respuesta.foto
          );
        }
      })
    );
  }

  logout(): void {

    localStorage.removeItem('jwt');
    localStorage.removeItem('login');

    localStorage.removeItem('fecha');
    localStorage.removeItem('cedula');
    localStorage.removeItem('user');
    localStorage.removeItem('username');
    localStorage.removeItem('foto');

    this.conectadoSignal.set(false);

    console.log('Sesión cerrada.');
  }

  getToken(): string | null {

    return localStorage.getItem('jwt');
  }

  getLogin(): string | null {

    return localStorage.getItem('login');
  }

  getFecha(): string | null {

    return localStorage.getItem('fecha');
  }

  getCedula(): number | null {

    const cedula = localStorage.getItem('cedula');

    return cedula ? Number(cedula) : null;
  }

  getUser(): string | null {

    return localStorage.getItem('user');
  }

  getUsername(): string | null {

    return localStorage.getItem('username');
  }

  getFoto(): string | null {

    return localStorage.getItem('foto');
  }

  
  // B-3.2: Actualizar la fotografía del usuario conectado
  actualizarFoto(rutaFoto: string): void {
    localStorage.setItem('foto', rutaFoto);
  }

}