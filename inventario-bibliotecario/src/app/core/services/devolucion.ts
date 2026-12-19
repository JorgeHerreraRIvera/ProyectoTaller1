import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  PrestamoPagina,
  PrestamoDetalle
} from '../models/prestamo.model';

import {
  DevolucionDatos,
  DevolucionDetalle,
  DevolucionPagina,
  DevolucionFiltros,
  PrestamoDevolucionFiltros,
  DevolucionRespuesta,
  DevolucionMensaje
} from '../models/devolucion.model';

@Injectable({
  providedIn: 'root'
})
export class DevolucionService {

  private http = inject(HttpClient);

  private apiUrl =
    'http://localhost:8081/api/devoluciones';

  // ==========================================
  // B-13: LISTAR PRESTAMOS
  // ==========================================

  obtenerPrestamos(
    filtros: PrestamoDevolucionFiltros
  ): Observable<PrestamoPagina> {

    let params = new HttpParams()
      .set('pagina', filtros.pagina.toString())
      .set(
        'estadoDetalle',
        filtros.estadoDetalle.toString()
      );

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

    if (filtros.codinv !== null) {
      params = params.set(
        'codinv',
        filtros.codinv.toString()
      );
    }

    return this.http.get<PrestamoPagina>(
      `${this.apiUrl}/prestamos`,
      { params }
    );
  }

  // ==========================================
  // B-13: DETALLE DEL PRESTAMO
  // ==========================================

  obtenerDetallePrestamo(
    codp: number
  ): Observable<PrestamoDetalle[]> {

    return this.http.get<PrestamoDetalle[]>(
      `${this.apiUrl}/prestamos/${codp}/detalle`
    );
  }

  // ==========================================
  // B-13: REGISTRAR DEVOLUCION
  // ==========================================

  guardarDevolucion(
    datos: DevolucionDatos
  ): Observable<DevolucionRespuesta> {

    return this.http.post<DevolucionRespuesta>(
      this.apiUrl,
      datos
    );
  }

  // ==========================================
  // B-14: LISTAR DEVOLUCIONES
  // ==========================================

  obtenerDevoluciones(
    filtros: DevolucionFiltros
  ): Observable<DevolucionPagina> {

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

    return this.http.get<DevolucionPagina>(
      this.apiUrl,
      { params }
    );
  }

  // ==========================================
  // B-14: DETALLE DE DEVOLUCION
  // ==========================================

  obtenerDetalleDevolucion(
    codd: number
  ): Observable<DevolucionDetalle[]> {

    return this.http.get<DevolucionDetalle[]>(
      `${this.apiUrl}/${codd}/detalle`
    );
  }

  // ==========================================
  // B-14: ANULAR DEVOLUCION
  // ==========================================

  anularDevolucion(
    codd: number
  ): Observable<DevolucionMensaje> {

    return this.http.delete<DevolucionMensaje>(
      `${this.apiUrl}/${codd}`
    );
  }
}