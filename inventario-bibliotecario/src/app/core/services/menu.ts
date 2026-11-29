import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Menu } from '../models/menu.model';

@Injectable({
  providedIn: 'root'
})
export class MenuService {

  private http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8081/roles';

  obtenerMenus(codr: number): Observable<Menu[]> {

    console.log(
      'Consultando menús del rol:',
      codr
    );

    return this.http.get<Menu[]>(
      `${this.apiUrl}/${codr}/menus`
    );
  }
}