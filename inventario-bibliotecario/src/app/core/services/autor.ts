
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Autor } from '../models/autor.model';

export interface AutorDatos {
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class AutorService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/autores';

  // =====================================
  // B-9: LISTAR AUTORES
  // =====================================

  obtenerAutores(): Observable<Autor[]> {
    return this.http.get<Autor[]>(this.apiUrl);
  }

  // =====================================
  // BUSCAR AUTOR POR CÓDIGO
  // =====================================

  obtenerAutor(coda: number): Observable<Autor> {
    return this.http.get<Autor>(
      `${this.apiUrl}/${coda}`
    );
  }

  // =====================================
  // B-9.1: ADICIONAR AUTOR
  // =====================================

  guardarAutor(datos: AutorDatos): Observable<Autor> {
    return this.http.post<Autor>(
      this.apiUrl,
      datos
    );
  }

  // =====================================
  // B-9.2: MODIFICAR AUTOR
  // =====================================

  modificarAutor(
    coda: number,
    datos: AutorDatos
  ): Observable<Autor> {

    return this.http.put<Autor>(
      `${this.apiUrl}/${coda}`,
      datos
    );
  }

  // =====================================
  // B-9.3: DAR DE BAJA
  // =====================================

  eliminarAutor(coda: number): Observable<Autor> {
    return this.http.put<Autor>(
      `${this.apiUrl}/${coda}/eliminar`,
      {}
    );
  }

  // =====================================
  // B-9.4: HABILITAR AUTOR
  // =====================================

  habilitarAutor(coda: number): Observable<Autor> {
    return this.http.put<Autor>(
      `${this.apiUrl}/${coda}/habilitar`,
      {}
    );
  }
}
