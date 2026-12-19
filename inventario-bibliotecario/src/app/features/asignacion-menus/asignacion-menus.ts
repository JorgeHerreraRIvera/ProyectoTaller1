import { Component } from '@angular/core';

import {
  AsignacionListas
} from '../../shared/components/asignacion-listas/asignacion-listas';

@Component({
  selector: 'app-asignacion-menus',
  standalone: true,
  imports: [
    AsignacionListas
  ],
  templateUrl: './asignacion-menus.html',
  styleUrl: './asignacion-menus.css'
})
export class AsignacionMenus {

}