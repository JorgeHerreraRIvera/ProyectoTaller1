import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Texto,
  TextoDatos,
  TextoPagina,
  TextoFiltros,
  TextoOperacionRespuesta
} from '../models/texto.model';

@Injectable({
  providedIn: 'root'
})
export class TextoService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/api/textos';

  // =====================================
  // B-10: LISTAR, FILTRAR Y PAGINAR
  // =====================================

  obtenerTextos(
    filtros: TextoFiltros
  ): Observable<TextoPagina> {

    let params = new HttpParams()
      .set('filtro', filtros.filtro.trim())
      .set('pagina', filtros.pagina.toString());

    // Filtrar por área
    if (filtros.coda !== null) {
      params = params.set(
        'coda',
        filtros.coda.toString()
      );
    }

    // Filtrar por editorial
    if (filtros.code !== null) {
      params = params.set(
        'code',
        filtros.code.toString()
      );
    }

    // Filtrar por tipo
    if (filtros.codtipo !== null) {
      params = params.set(
        'codtipo',
        filtros.codtipo.toString()
      );
    }

    // Filtrar por estado
    if (filtros.estado !== null) {
      params = params.set(
        'estado',
        filtros.estado.toString()
      );
    }

    return this.http.get<TextoPagina>(
      this.apiUrl,
      { params }
    );

  }

  // =====================================
  // BUSCAR TEXTO POR CÓDIGO
  // =====================================

  obtenerTexto(codt: number): Observable<Texto> {

    return this.http.get<Texto>(
      `${this.apiUrl}/${codt}`
    );

  }

  // =====================================
  // B-10.1: ADICIONAR TEXTO
  // =====================================

  // =====================================
  // B-10.1: ADICIONAR TEXTO
  // =====================================

  // =====================================
// B-10.1: ADICIONAR TEXTO
// =====================================

  guardarTexto(
    datos: TextoDatos,
    archivo: File | null = null
  ): Observable<TextoOperacionRespuesta> {

    if (archivo === null) {

      return this.http.post<TextoOperacionRespuesta>(
        this.apiUrl,
        datos
      );

    }

    const formulario = new FormData();

    formulario.append(
      'datos',
      new Blob(
        [JSON.stringify(datos)],
        { type: 'application/json' }
      )
    );

    formulario.append('archivo', archivo);

    return this.http.post<TextoOperacionRespuesta>(
      this.apiUrl,
      formulario
    );

  }

  // =====================================
  // B-10.2: MODIFICAR TEXTO
  // =====================================

    // =====================================
  // B-10.2: MODIFICAR TEXTO
  // =====================================

  modificarTexto(
    codt: number,
    datos: TextoDatos,
    archivo: File | null = null
  ): Observable<TextoOperacionRespuesta> {

    const url = `${this.apiUrl}/${codt}`;

    if (archivo === null) {

      return this.http.put<TextoOperacionRespuesta>(
        url,
        datos
      );

    }

    const formulario = new FormData();

    formulario.append(
      'datos',
      new Blob(
        [JSON.stringify(datos)],
        { type: 'application/json' }
      )
    );

    formulario.append('archivo', archivo);

    return this.http.put<TextoOperacionRespuesta>(
      url,
      formulario
    );

  }

  // =====================================
  // B-10.3: DAR DE BAJA
  // =====================================

  eliminarTexto(
    codt: number
  ): Observable<{ mensaje: string }> {

    return this.http.delete<{ mensaje: string }>(
      `${this.apiUrl}/${codt}`
    );

  }

  // =====================================
  // B-10.4: HABILITAR TEXTO
  // =====================================

  habilitarTexto(
    codt: number
  ): Observable<{ mensaje: string }> {

    return this.http.put<{ mensaje: string }>(
      `${this.apiUrl}/${codt}/habilitar`,
      {}
    );

  }

}