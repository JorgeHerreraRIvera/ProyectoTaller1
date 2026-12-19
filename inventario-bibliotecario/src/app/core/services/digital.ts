import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  DigitalPagina,
  DigitalFiltros,
  DigitalCatalogos
} from '../models/digital.model';

@Injectable({
  providedIn: 'root'
})
export class DigitalService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/api/digital';

  // ==========================================
  // B-20: BUSCAR DOCUMENTOS DIGITALES
  // ==========================================

  buscarDigitales(
    filtros: DigitalFiltros
  ): Observable<DigitalPagina> {

    let params = new HttpParams()

      .set('titulo', filtros.titulo.trim())

      .set('autor', filtros.autor.trim())

      .set('pagina', filtros.pagina.toString());

    if (filtros.coda !== null) {

      params = params.set(
        'coda',
        filtros.coda.toString()
      );
    }

    if (filtros.code !== null) {

      params = params.set(
        'code',
        filtros.code.toString()
      );
    }

    if (filtros.codtipo !== null) {

      params = params.set(
        'codtipo',
        filtros.codtipo.toString()
      );
    }

    return this.http.get<DigitalPagina>(

      `${this.apiUrl}/buscar`,

      { params }

    );
  }

  // ==========================================
  // B-20: OBTENER CATALOGOS
  // ==========================================

  obtenerCatalogos():
    Observable<DigitalCatalogos> {

    return this.http.get<DigitalCatalogos>(

      `${this.apiUrl}/catalogos`

    );
  }

  // ==========================================
  // B-20.1: OBTENER DOCUMENTO
  // ==========================================

  obtenerDocumento(

    codt: number,
    codtipo: number

  ): Observable<Blob> {

    return this.http.get(

      `${this.apiUrl}/documento/${codt}/${codtipo}`,

      {
        responseType: 'blob'
      }

    );
  }

}