import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  Menu,
  MenuDatos,
  MenuPagina,
  MenuFiltros,
  MenuRespuesta
} from '../models/menu.model';

@Injectable({
  providedIn: 'root'
})
export class MenuService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/roles';

  private readonly apiGestion =
    'http://localhost:8081/api/menus';

  // METODO EXISTENTE

  obtenerMenus(codr: number): Observable<Menu[]> {

    console.log(
      'Consultando menús del rol:',
      codr
    );

    return this.http.get<Menu[]>(
      `${this.apiUrl}/${codr}/menus`
    );
  }

  // B-16: LISTAR

  listarMenus(
    filtros: MenuFiltros
  ): Observable<MenuPagina> {

    let params = new HttpParams()
      .set('pagina', filtros.pagina.toString())
      .set('filtro', filtros.filtro.trim());

    if (filtros.estado !== null) {

      params = params.set(
        'estado',
        filtros.estado.toString()
      );
    }

    return this.http.get<MenuPagina>(
      this.apiGestion,
      { params }
    );
  }

  // B-16.1: ADICIONAR

  guardarMenu(
    datos: MenuDatos
  ): Observable<MenuRespuesta> {

    return this.http.post<MenuRespuesta>(
      this.apiGestion,
      datos
    );
  }

  // B-16.2: MODIFICAR

  modificarMenu(
    codm: number,
    datos: MenuDatos
  ): Observable<MenuRespuesta> {

    return this.http.put<MenuRespuesta>(
      `${this.apiGestion}/${codm}`,
      datos
    );
  }

  // B-16.3: ELIMINAR

  eliminarMenu(
    codm: number
  ): Observable<{ mensaje: string }> {

    return this.http.delete<{ mensaje: string }>(
      `${this.apiGestion}/${codm}`
    );
  }

  // B-16.4: HABILITAR

  habilitarMenu(
    codm: number
  ): Observable<{ mensaje: string }> {

    return this.http.put<{ mensaje: string }>(
      `${this.apiGestion}/${codm}/habilitar`,
      {}
    );
  }
}