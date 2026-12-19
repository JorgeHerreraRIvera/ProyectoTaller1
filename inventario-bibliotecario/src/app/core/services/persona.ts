import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Persona,
  PersonaRespuesta
} from '../models/persona.model';

import { PersonaDetalle } from '../models/persona-detalle.model';

@Injectable({
  providedIn: 'root'
})
export class PersonaService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/personas';

  private readonly urlFotos =
    'http://localhost:8081';

  // B-4 Consultar personas
  obtenerPersonas(): Observable<Persona[]> {

    return this.http.get<Persona[]>(
      this.apiUrl
    );
  }

  // B-3.2 Modificar fotografía
  modificarFoto(archivo: File): Observable<Persona> {

    const datos = new FormData();

    datos.append('foto', archivo);

    return this.http.post<Persona>(
      `${this.apiUrl}/modificar-foto`,
      datos
    );
  }

  // Obtener fotografía
  obtenerFoto(rutaFoto: string): Observable<Blob> {

    return this.http.get(
      `${this.urlFotos}/${rutaFoto}`,
      { responseType: 'blob' }
    );
  }

  // B-4.1 Registrar persona
  guardarPersona(
    datosPersona: object,
    foto: File | null
  ): Observable<PersonaRespuesta> {

    const datos = new FormData();

    datos.append(
      'datos',
      JSON.stringify(datosPersona)
    );

    if (foto) {
      datos.append('foto', foto);
    }

    return this.http.post<PersonaRespuesta>(
      `${this.apiUrl}/con-foto`,
      datos
    );
  }

  // Consultar detalle
  obtenerDetallePersona(
    codper: number
  ): Observable<PersonaDetalle> {

    return this.http.get<PersonaDetalle>(
      `${this.apiUrl}/${codper}/detalle`
    );
  }

  // B-4.2 Modificar persona
  modificarPersona(
    codper: number,
    datos: FormData
  ): Observable<PersonaRespuesta> {

    return this.http.put<PersonaRespuesta>(
      `${this.apiUrl}/${codper}`,
      datos
    );
  }

  // B-4.3 Eliminar persona
  eliminarPersona(
    codper: number
  ): Observable<PersonaRespuesta> {

    return this.http.delete<PersonaRespuesta>(
      `${this.apiUrl}/${codper}`
    );
  }

  // B-4.4 Habilitar persona
  habilitarPersona(
    codper: number
  ): Observable<PersonaRespuesta> {

    return this.http.put<PersonaRespuesta>(
      `${this.apiUrl}/${codper}/habilitar`,
      {}
    );
  }
}