
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Tipo } from '../models/tipo.model';

@Injectable({
  providedIn: 'root'
})
export class TipoService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/tipos';

  // =====================================
  // B-8: LISTAR TIPOS
  // =====================================

  obtenerTipos(): Observable<Tipo[]> {

    return this.http.get<Tipo[]>(this.apiUrl);
  }

  // =====================================
  // BUSCAR TIPO POR CÓDIGO
  // =====================================

  obtenerTipo(codtipo: number): Observable<Tipo> {

    return this.http.get<Tipo>(
      `${this.apiUrl}/${codtipo}`
    );
  }

  // =====================================
  // B-8.1: ADICIONAR TIPO
  // =====================================

  guardarTipo(
    nombre: string,
    sw: number
  ): Observable<Tipo> {

    return this.http.post<Tipo>(
      this.apiUrl,
      { nombre, sw }
    );
  }

  // =====================================
  // B-8.2: MODIFICAR TIPO
  // =====================================

  modificarTipo(
    codtipo: number,
    nombre: string,
    sw: number
  ): Observable<Tipo> {

    return this.http.put<Tipo>(
      `${this.apiUrl}/${codtipo}`,
      { nombre, sw }
    );
  }

  // =====================================
  // DAR DE BAJA
  // =====================================

  eliminarTipo(codtipo: number): Observable<Tipo> {

    return this.http.put<Tipo>(
      `${this.apiUrl}/${codtipo}/eliminar`,
      {}
    );
  }

  // =====================================
  // HABILITAR
  // =====================================

  habilitarTipo(codtipo: number): Observable<Tipo> {

    return this.http.put<Tipo>(
      `${this.apiUrl}/${codtipo}/habilitar`,
      {}
    );
  }

}
