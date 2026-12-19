import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  Rol,
  RolDatos,
  RolPagina,
  RolFiltros,
  RolRespuesta
} from '../models/rol.model';

@Injectable({
  providedIn: 'root'
})
export class RolService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/usuarios';

  private readonly apiGestion =
    'http://localhost:8081/api/roles';

  // METODO EXISTENTE

  obtenerRoles(login: string): Observable<Rol[]> {

    console.log(
      'Consultando roles del usuario:',
      login
    );

    return this.http.get<Rol[]>(
      `${this.apiUrl}/${login}/roles`
    );
  }

  // B-15: LISTAR ROLES

  listarRoles(
    filtros: RolFiltros
  ): Observable<RolPagina> {

    let params = new HttpParams()
      .set('pagina', filtros.pagina.toString())
      .set('filtro', filtros.filtro.trim());

    if (filtros.estado !== null) {

      params = params.set(
        'estado',
        filtros.estado.toString()
      );
    }

    return this.http.get<RolPagina>(
      this.apiGestion,
      { params }
    );
  }

  // B-15.1: ADICIONAR

  guardarRol(
    datos: RolDatos
  ): Observable<RolRespuesta> {

    return this.http.post<RolRespuesta>(
      this.apiGestion,
      datos
    );
  }

  // B-15.2: MODIFICAR

  modificarRol(
    codr: number,
    datos: RolDatos
  ): Observable<RolRespuesta> {

    return this.http.put<RolRespuesta>(
      `${this.apiGestion}/${codr}`,
      datos
    );
  }

  // B-15.3: ELIMINAR

  eliminarRol(
    codr: number
  ): Observable<{ mensaje: string }> {

    return this.http.delete<{ mensaje: string }>(
      `${this.apiGestion}/${codr}`
    );
  }

  // B-15.4: HABILITAR

  habilitarRol(
    codr: number
  ): Observable<{ mensaje: string }> {

    return this.http.put<{ mensaje: string }>(
      `${this.apiGestion}/${codr}/habilitar`,
      {}
    );
  }
}