
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// B-4.5 Datos necesarios para asignar acceso
export interface AsignarAcceso {
  codper: number;
  login: string;
  password: string;
  repetirPassword: string;
}

@Injectable({
  providedIn: 'root'
})
export class Usuario {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/usuarios';

  // Método existente: comprobar autenticación
  probarAcceso(): Observable<string> {

    return this.http.get(
      `${this.apiUrl}/prueba`,
      {
        responseType: 'text'
      }
    );
  }

  // B-4.5 Consultar personas que ya tienen cuenta
  obtenerPersonasConAcceso(): Observable<number[]> {

    return this.http.get<number[]>(
      `${this.apiUrl}/personas-con-acceso`
    );
  }

  // B-4.5 Asignar datos de acceso
  asignarDatosAcceso(
    datos: AsignarAcceso
  ): Observable<void> {

    return this.http.post<void>(
      `${this.apiUrl}/asignar-acceso`,
      datos
    );
  }
  
  // B-4.6 Consultar usuario de una persona
  obtenerUsuarioPersona(
    codper: number
  ): Observable<{ login: string }> {

    return this.http.get<{ login: string }>(
      `${this.apiUrl}/persona/${codper}`
    );
  }

  // B-4.6 Modificar contraseña
  modificarPassword(
    codper: number,
    password: string,
    repetirPassword: string
  ): Observable<void> {

    return this.http.put<void>(
      `${this.apiUrl}/modificar-password`,
      {
        codper,
        password,
        repetirPassword
      }
    );
  }

}
