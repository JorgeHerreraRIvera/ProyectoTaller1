
import { Routes } from '@angular/router';

// Estructura principal del sistema
import { MainLayout } from './layout/main-layout/main-layout';

// Autenticación
import { Login } from './features/auth/login/login';

// Módulos del sistema
import { Personal } from './features/personal/personal';
import { Roles } from './features/roles/roles';
import { Menus } from './features/menus/menus';
import { Libros } from './features/libros/libros';
import { Prestamos } from './features/prestamos/prestamos';

// Módulos de Biblioteca
import { Areas } from './features/areas/areas';
import { Editoriales } from './features/editoriales/editoriales';
import { Tipos } from './features/tipos/tipos';
import { Autores } from './features/autores/autores';
import { Textos } from './features/textos/textos';
import { Ejemplares } from './features/ejemplares/ejemplares';

export const routes: Routes = [

  {
    path: '',
    component: MainLayout,
    children: [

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
