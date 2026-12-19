import { Injectable, inject } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';

import { Prestamo } from '../models/prestamo.model';

@Injectable({
  providedIn: 'root'
})
export class PrestamoService {

  private http = inject(HttpClient);

  private apiUrl =
    `${environment.apiUrl}/api/prestamos`;

  obtenerMisPrestamos(): Observable<Prestamo[]> {

    return this.http.get<Prestamo[]>(
      `${this.apiUrl}/mis-prestamos`
    );

  }

}