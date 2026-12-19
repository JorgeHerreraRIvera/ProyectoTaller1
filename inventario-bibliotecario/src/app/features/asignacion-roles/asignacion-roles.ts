import { Component } from '@angular/core';

import {
  AsignacionListas
} from '../../shared/components/asignacion-listas/asignacion-listas';

@Component({
  selector: 'app-asignacion-roles',
  standalone: true,
  imports: [
    AsignacionListas
  ],
  templateUrl: './asignacion-roles.html',
  styleUrl: './asignacion-roles.css'
})
export class AsignacionRoles {

}