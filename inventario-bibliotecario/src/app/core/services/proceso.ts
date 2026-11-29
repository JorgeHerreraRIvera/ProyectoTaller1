import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Proceso } from '../models/proceso.model';

@Injectable({
  providedIn: 'root'
})
export class ProcesoService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/menus';

  obtenerProcesos(codm: number): Observable<Proceso[]> {

    console.log(
      'Consultando procesos del menú:',
      codm
    );

    return this.http.get<Proceso[]>(
      `${this.apiUrl}/${codm}/procesos`
    );
  }
}