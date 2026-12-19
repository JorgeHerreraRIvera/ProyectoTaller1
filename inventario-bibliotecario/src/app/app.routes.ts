
import { Routes } from '@angular/router';

// Estructura principal del sistema
import { MainLayout } from './layout/main-layout/main-layout';

// Autenticación
import { Login } from './features/auth/login/login';

// Módulos del sistema
import { Personal } from './features/personal/personal';
import { Roles } from './features/roles/roles';
import { Menus } from './features/menus/menus';
import { AsignacionProcesos } from './features/asignacion-procesos/asignacion-procesos';
import { AsignacionMenus } from './features/asignacion-menus/asignacion-menus';
import { AsignacionRoles } from './features/asignacion-roles/asignacion-roles';
import { Libros } from './features/libros/libros';
import { Prestamos } from './features/prestamos/prestamos';

import { Devoluciones } from './features/devoluciones/devoluciones';
import { AnulacionDevoluciones } from './features/anulacion-devoluciones/anulacion-devoluciones';

// Módulos de Biblioteca
import { Areas } from './features/areas/areas';
import { Editoriales } from './features/editoriales/editoriales';
import { Tipos } from './features/tipos/tipos';
import { Autores } from './features/autores/autores';
import { Textos } from './features/textos/textos';
import { Ejemplares } from './features/ejemplares/ejemplares';
import { BusquedaDigital } from './features/busqueda-digital/busqueda-digital';
import { VisorDigital } from './features/visor-digital/visor-digital';

export const routes: Routes = [

  {
    path: '',
    component: MainLayout,
    children: [

      // B-20: Pantalla inicial del sistema

      {
        path: '',
        pathMatch: 'full',
        component: BusquedaDigital
      },

      {
        path: 'busqueda-digital',
        component: BusquedaDigital
      },

      // B-20.1: Visualizar documento

      {
        path: 'visor-digital/:codt/:codtipo',
        component: VisorDigital
      },

      // Gestión general
      {
        path: 'personal',
        component: Personal
      },
      {
        path: 'roles',
        component: Roles
      },
      {
        path: 'menus',
        component: Menus
      },
      {
        path: 'asignacion-procesos',
        component: AsignacionProcesos
      },
      {
        path: 'asignacion-menus',
        component: AsignacionMenus
      },
      {
        path: 'asignacion-roles',
        component: AsignacionRoles
      },

      // Biblioteca
      {
        path: 'libros',
        component: Libros
      },
      {
        path: 'prestamos',
        component: Prestamos
      },
      {
      path: 'devoluciones',
        component: Devoluciones
      },
      {
        path: 'anulacion-devoluciones',
        component: AnulacionDevoluciones
      },
      {
        path: 'areas',
        component: Areas
      },
      {
        path: 'editoriales',
        component: Editoriales
      },
      {
        path: 'tipos',
        component: Tipos
      },

      // B-9 Gestión de Autores
      {
        path: 'autores',
        component: Autores
      },
            {
        path: 'textos',
        component: Textos
      },

      // B-11 Gestión de Ejemplares
      {
        path: 'ejemplares',
        component: Ejemplares
      }

    ]
  },

  // Pantalla de conexión
  {
    path: 'login',
    component: Login
  }

];
