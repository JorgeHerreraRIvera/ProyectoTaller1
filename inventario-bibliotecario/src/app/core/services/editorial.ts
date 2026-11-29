
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Editorial } from '../models/editorial.model';

@Injectable({
  providedIn: 'root'
})
export class EditorialService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8081/editoriales';

  // B-7: LISTAR
  obtenerEditoriales(): Observable<Editorial[]> {
    return this.http.get<Editorial[]>(this.apiUrl);
  }

  // B-7: BUSCAR POR CÓDIGO
  obtenerEditorial(code: number): Observable<Editorial> {
    return this.http.get<Editorial>(
      `${this.apiUrl}/${code}`
    );
  }

  // B-7.1: ADICIONAR  
  guardarEditorial(nombre: string): Observable<Editorial> {
    return this.http.post<Editorial>(
      this.apiUrl,
      { nombre }
    );
  }

  // B-7.2: MODIFICAR
  modificarEditorial(
    code: number,
    nombre: string
  ): Observable<Editorial> {

    return this.http.put<Editorial>(
      `${this.apiUrl}/${code}`,
      { nombre }
    );
  }

  // B-7: DAR DE BAJA
  eliminarEditorial(code: number): Observable<Editorial> {
    return this.http.put<Editorial>(
      `${this.apiUrl}/${code}/eliminar`,
      {}
    );
  }

  // B-7: HABILITAR
  habilitarEditorial(code: number): Observable<Editorial> {
    return this.http.put<Editorial>(
      `${this.apiUrl}/${code}/habilitar`,
      {}
    );
  }
}
