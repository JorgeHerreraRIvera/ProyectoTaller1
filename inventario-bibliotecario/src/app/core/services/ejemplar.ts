import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  Ejemplar,
  EjemplarDatos,
  EjemplarPagina,
  EjemplarMensaje,
  EjemplarOperacionRespuesta
} from '../models/ejemplar.model';

@Injectable({
  providedIn: 'root'
})
export class EjemplarService {

  private http = inject(HttpClient);

  private apiUrl =
    'http://localhost:8081/api/ejemplares';

  // B-11: Listar ejemplares

  obtenerEjemplares(
    codt: number,
    estado: number = 1,
    pagina: number = 0
  ): Observable<EjemplarPagina> {

    const params = new HttpParams()
      .set('codt', codt)
      .set('estado', estado)
      .set('pagina', pagina);

    return this.http.get<EjemplarPagina>(
      this.apiUrl,
      { params }
    );
  }

  // Obtener un ejemplar

  obtenerEjemplar(
    codinv: number
  ): Observable<Ejemplar> {

    return this.http.get<Ejemplar>(
      `${this.apiUrl}/${codinv}`
    );
  }

  // B-11.1: Adicionar

  guardarEjemplar(
    datos: EjemplarDatos
  ): Observable<EjemplarOperacionRespuesta> {

    return this.http.post<EjemplarOperacionRespuesta>(
      this.apiUrl,
      datos
    );
  }

  // B-11.2: Modificar

  modificarEjemplar(
    codinv: number,
    datos: EjemplarDatos
  ): Observable<EjemplarOperacionRespuesta> {

    return this.http.put<EjemplarOperacionRespuesta>(
      `${this.apiUrl}/${codinv}`,
      datos
    );
  }

  // B-11.3: Eliminar

  eliminarEjemplar(
    codinv: number
  ): Observable<EjemplarMensaje> {

    return this.http.delete<EjemplarMensaje>(
      `${this.apiUrl}/${codinv}`
    );
  }

  // B-11.4: Habilitar

  habilitarEjemplar(
    codinv: number
  ): Observable<EjemplarMensaje> {

    return this.http.put<EjemplarMensaje>(
      `${this.apiUrl}/${codinv}/habilitar`,
      {}
    );
  }
}