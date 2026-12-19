import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  Prestamo,
  PrestamoDatos,
  PrestamoDetalle,
  PrestamoPagina,
  PrestamoFiltros,
  EstudiantePrestamo,
  EjemplarDisponible,
  PrestamoOperacionRespuesta
} from '../models/prestamo.model';

@Injectable({
  providedIn: 'root'
})
export class PrestamoService {

  private http = inject(HttpClient);

  private apiUrl =
    'http://localhost:8081/api/prestamos';

  // B-12: Listar préstamos

  obtenerPrestamos(
    filtros: PrestamoFiltros
  ): Observable<PrestamoPagina> {

    let params = new HttpParams()
      .set('pagina', filtros.pagina.toString());

    if (filtros.desde) {
      params = params.set('desde', filtros.desde);
    }

    if (filtros.hasta) {
      params = params.set('hasta', filtros.hasta);
    }

    if (filtros.estudiante.trim()) {
      params = params.set(
        'estudiante',
        filtros.estudiante.trim()
      );
    }

    if (filtros.estado !== null) {
      params = params.set(
        'estado',
        filtros.estado.toString()
      );
    }

    return this.http.get<PrestamoPagina>(
      this.apiUrl,
      { params }
    );
  }

  // B-12: Obtener préstamo completo

  obtenerPrestamo(
    codp: number
  ): Observable<Prestamo> {

    return this.http.get<Prestamo>(
      `${this.apiUrl}/${codp}`
    );
  }

  // B-12: Obtener detalle

  obtenerDetalle(
    codp: number
  ): Observable<PrestamoDetalle[]> {

    return this.http.get<PrestamoDetalle[]>(
      `${this.apiUrl}/${codp}/detalle`
    );
  }

  // B-12.1: Obtener estudiantes activos

  obtenerEstudiantes():
    Observable<EstudiantePrestamo[]> {

    return this.http.get<EstudiantePrestamo[]>(
      `${this.apiUrl}/estudiantes`
    );
  }

  // B-12.1: Obtener ejemplares disponibles

  obtenerEjemplaresDisponibles():
    Observable<EjemplarDisponible[]> {

    return this.http.get<EjemplarDisponible[]>(
      `${this.apiUrl}/ejemplares-disponibles`
    );
  }

  // B-12.1: Registrar préstamo

  guardarPrestamo(
    datos: PrestamoDatos
  ): Observable<PrestamoOperacionRespuesta> {

    return this.http.post<PrestamoOperacionRespuesta>(
      this.apiUrl,
      datos
    );
  }

  // B-12.2: Eliminar préstamo

  eliminarPrestamo(
    codp: number
  ): Observable<{ mensaje: string }> {

    return this.http.delete<{ mensaje: string }>(
      `${this.apiUrl}/${codp}`
    );
  }
}