import { Injectable, inject } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  AsignacionItem,
  AsignacionMensaje
} from '../models/asignacion.model';

@Injectable({
  providedIn: 'root'
})
export class AsignacionService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/api/asignaciones';

  // ==========================================
  // B-18: ASIGNAR MENUS A ROL
  // ==========================================

  listarRoles(): Observable<AsignacionItem[]> {

    return this.http.get<AsignacionItem[]>(
      `${this.apiUrl}/roles`
    );
  }

  listarMenus(
    codr: string
  ): Observable<AsignacionItem[]> {

    return this.http.get<AsignacionItem[]>(
      `${this.apiUrl}/roles/${codr}/menus`
    );
  }

  cambiarMenu(
    codr: string,
    codm: string,
    asignado: boolean
  ): Observable<AsignacionMensaje> {

    const url =
      `${this.apiUrl}/roles/${codr}/menus/${codm}`;

    return asignado

      ? this.http.put<AsignacionMensaje>(
          url,
          {}
        )

      : this.http.delete<AsignacionMensaje>(
          url
        );
  }

  // ==========================================
  // B-19: ASIGNAR ROLES A USUARIO
  // ==========================================

  listarUsuarios(): Observable<AsignacionItem[]> {

    return this.http.get<AsignacionItem[]>(
      `${this.apiUrl}/usuarios`
    );
  }

  listarRolesUsuario(
    login: string
  ): Observable<AsignacionItem[]> {

    const usuario = encodeURIComponent(login);

    return this.http.get<AsignacionItem[]>(
      `${this.apiUrl}/usuarios/${usuario}/roles`
    );
  }

  cambiarRol(
    login: string,
    codr: string,
    asignado: boolean
  ): Observable<AsignacionMensaje> {

    const usuario = encodeURIComponent(login);

    const url =
      `${this.apiUrl}/usuarios/${usuario}/roles/${codr}`;

    return asignado

      ? this.http.put<AsignacionMensaje>(
          url,
          {}
        )

      : this.http.delete<AsignacionMensaje>(
          url
        );
  }
}