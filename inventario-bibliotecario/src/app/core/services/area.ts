
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Area } from '../models/area.model';

@Injectable({
  providedIn: 'root'
})
export class AreaService {

  private http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:8081/areas';

  // B-6: Listar todas las áreas
  obtenerAreas(): Observable<Area[]> {

    return this.http.get<Area[]>(
      this.apiUrl
    );
  }

  // B-6: Buscar área por código
  obtenerArea(coda: number): Observable<Area> {

    return this.http.get<Area>(
      `${this.apiUrl}/${coda}`
    );
  }

  // B-6.1: Adicionar nueva área
  guardarArea(nombre: string): Observable<Area> {

    return this.http.post<Area>(
      this.apiUrl,
      { nombre }
    );
  }

  // B-6.2: Modificar área
  modificarArea(coda: number, nombre: string): Observable<Area> {

    return this.http.put<Area>(
      `${this.apiUrl}/${coda}`,
      { nombre }
    );
  }

  // B-6: Eliminar lógicamente un área
  eliminarArea(coda: number): Observable<Area> {

    return this.http.put<Area>(
      `${this.apiUrl}/${coda}/eliminar`,
      {}
    );
  }

  // B-6: Habilitar área dada de baja
  habilitarArea(coda: number): Observable<Area> {

    return this.http.put<Area>(
      `${this.apiUrl}/${coda}/habilitar`,
      {}
    );
  }

}
