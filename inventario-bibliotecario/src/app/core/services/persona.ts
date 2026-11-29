import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Persona } from '../models/persona.model';

import { PersonaDetalle } from '../models/persona-detalle.model';

@Injectable({
  providedIn: 'root'
})
export class PersonaService {

  private http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:8081/personas';

  private readonly urlFotos = 'http://localhost:8081';

  obtenerPersonas(): Observable<Persona[]> {

    console.log(
      'Consultando personas.'
    );

    return this.http.get<Persona[]>(
      this.apiUrl
    );
  }

  // B-3.2: Modificar fotografía del usuario conectado
  modificarFoto(archivo: File): Observable<Persona> {

    const datos = new FormData();

    datos.append('foto', archivo);

    return this.http.post<Persona>(
      `${this.apiUrl}/modificar-foto`,
      datos
    );
  }

  
  // Obtener la fotografía del usuario
  obtenerFoto(rutaFoto: string): Observable<Blob> {

    return this.http.get(
      `${this.urlFotos}/${rutaFoto}`,
      { responseType: 'blob' }
    );

  }

  
  // B-4.1: Registrar nueva persona
  guardarPersona(datosPersona: object, foto: File | null): Observable<Persona> {

    const datos = new FormData();

    datos.append('datos', JSON.stringify(datosPersona));

    if (foto) {
      datos.append('foto', foto);
    }

    return this.http.post<Persona>(
      `${this.apiUrl}/con-foto`,
      datos
    );
  }

  
  // Consultar datos completos de una persona
  obtenerDetallePersona(codper: number): Observable<PersonaDetalle> {
    return this.http.get<PersonaDetalle>(
      `${this.apiUrl}/${codper}/detalle`
    );
  }
  
  // B-4.2 Actualizar datos de una persona
  modificarPersona(
    codper: number,
    datos: FormData
  ): Observable<Persona> {

    return this.http.put<Persona>(
      `${this.apiUrl}/${codper}`,
      datos
    );
  }

  // B-4.3 Eliminar lógicamente una persona
  eliminarPersona(codper: number): Observable<Persona> {

    return this.http.delete<Persona>(
      `${this.apiUrl}/${codper}`
    );
  }

  // B-4.4 Habilitar persona dada de baja
  habilitarPersona(codper: number): Observable<Persona> {

    return this.http.put<Persona>(
      `${this.apiUrl}/${codper}/habilitar`,
      {}
    );
  }

}