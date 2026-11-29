import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Rol } from '../models/rol.model';

@Injectable({
  providedIn: 'root'
})
export class RolService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/usuarios';

  obtenerRoles(login: string): Observable<Rol[]> {

    console.log(
      'Consultando roles del usuario:',
      login
    );

    return this.http.get<Rol[]>(
      `${this.apiUrl}/${login}/roles`
    );
  }
}