
import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  Proceso,
  ProcesoPagina,
  ProcesoFiltros
} from '../models/proceso.model';

@Injectable({
  providedIn: 'root'
})
export class ProcesoService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/menus';

  private readonly apiGestion =
    'http://localhost:8081/api/menus';

  // METODO EXISTENTE

  obtenerProcesos(
    codm: number
  ): Observable<Proceso[]> {

    console.log(
      'Consultando procesos del menú:',
      codm
    );

    return this.http.get<Proceso[]>(
      `${this.apiUrl}/${codm}/procesos`
    );
  }

  // B-17: LISTAR PROCESOS

  listarParaAsignacion(
    codm: number,
    filtros: ProcesoFiltros
  ): Observable<ProcesoPagina> {

    const params = new HttpParams()
      .set('filtro', filtros.filtro.trim())
      .set('tipo', filtros.tipo.toString())
      .set('pagina', filtros.pagina.toString());

    return this.http.get<ProcesoPagina>(
      `${this.apiGestion}/${codm}/procesos`,
      { params }
    );
  }

  // B-17: ASIGNAR

  asignarProceso(
    codm: number,
    codp: number
  ): Observable<{ mensaje: string }> {

    return this.http.put<{ mensaje: string }>(
      `${this.apiGestion}/${codm}/procesos/${codp}`,
      {}
    );
  }

  // B-17: QUITAR ASIGNACION

  quitarProceso(
    codm: number,
    codp: number
  ): Observable<{ mensaje: string }> {

    return this.http.delete<{ mensaje: string }>(
      `${this.apiGestion}/${codm}/procesos/${codp}`
    );
  }
}