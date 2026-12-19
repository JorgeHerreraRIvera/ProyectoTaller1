import { Component, HostListener, OnInit, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';

import { UserMenu } from '../../shared/components/user-menu/user-menu';

import { AuthService } from '../../features/auth/auth.service';
import { RolService } from '../../core/services/rol';
import { Rol } from '../../core/models/rol.model';

import { MenuService } from '../../core/services/menu';
import { Menu } from '../../core/models/menu.model';

import { ProcesoService } from '../../core/services/proceso';
import { Proceso } from '../../core/models/proceso.model';

@Component({
  selector: 'app-main-layout',
  imports: [UserMenu, RouterOutlet],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.css',
})

export class MainLayout implements OnInit {

  private authService = inject(AuthService);
  private rolService = inject(RolService);
  private menuService = inject(MenuService);
  private procesoService = inject(ProcesoService);
  private router = inject(Router);



  roles: Rol[] = [];
  rolSeleccionado: Rol | null = null;

  menus: Menu[] = [];
  menuSeleccionado: Menu | null = null;

  procesos: Proceso[] = [];
  procesoSeleccionado: Proceso | null = null;

  menuLateralAbierto = true;

  
  fechaActual = new Date();


  ngOnInit(): void {
    // Ajusta el menú lateral según
    // el tamaño actual de la pantalla.

    this.ajustarMenuSegunPantalla();
    console.log(
      'MainLayout - Inicializando.'
    );
    // Si ya existe una sesión guardada,
    // recuperamos los roles del usuario.
    if (this.authService.conectado()) {
      console.log(
        'MainLayout - Sesión existente detectada.'
      );
      this.cargarRoles();
    } else {
      console.log(
        'MainLayout - No existe sesión activa.'
      );
    }
  }

  private ajustarMenuSegunPantalla(): void {
    this.menuLateralAbierto =
      window.innerWidth > 768;
  }

  @HostListener('window:resize')
  alCambiarTamanoVentana(): void {

    this.ajustarMenuSegunPantalla();
  }

  estadoSesionCambiado( conectado: boolean ): void {

    console.log(
      'MainLayout - Estado de sesión:',
      conectado
    );

    if (conectado) {

      // Si el usuario inicia sesión,
      // cargamos sus roles.
      this.cargarRoles();

    } else {

      // Si el usuario cierra sesión,
      // limpiamos toda la información correspondiente a la sesión anterior.

      this.roles = [];
      this.rolSeleccionado = null;

      this.menus = [];
      this.menuSeleccionado = null;

      this.procesos = [];
      this.procesoSeleccionado = null;
      this.router.navigateByUrl('/');

      console.log(
        'MainLayout - Roles, menús y procesos limpiados.'
      );
    }
  }


  cargarRoles(): void {

    const login =
      this.authService.getLogin();

    if (!login) {

      console.warn(
        'MainLayout - No existe login.'
      );

      this.roles = [];
      this.rolSeleccionado = null;

      return;
    }

    console.log(
      'MainLayout - Consultando roles de:',
      login
    );

    this.rolService
      .obtenerRoles(login)
      .subscribe({

        next: (roles) => {

          this.roles = roles;

          console.log(
            'MainLayout - Roles recibidos:',
            roles
          );

          if (roles.length > 0) {

            this.rolSeleccionado =
              roles[0];

            console.log(
              'MainLayout - Rol inicial:',
              this.rolSeleccionado.nombre
            );

            this.cargarMenus(
              this.rolSeleccionado.codr
            );

          } else {

            this.rolSeleccionado = null;
            this.menus = [];
            this.menuSeleccionado = null;
            this.procesos = [];

            console.log(
              'MainLayout - Usuario sin roles.'
            );
          }
        },

        error: (error) => {

          console.error(
            'MainLayout - Error al obtener roles:',
            error
          );

          this.roles = [];
          this.rolSeleccionado = null;
          this.menus = [];
          this.menuSeleccionado = null;
          this.procesos = [];
        }
      });
  }


  cambiarRol(event: Event): void {

    const select =
      event.target as HTMLSelectElement;

    const codr =
      Number(select.value);

    const rol =
      this.roles.find(
        r => r.codr === codr
      );

    if (!rol) {
      return;
    }

    this.rolSeleccionado = rol;

    console.log(
      'MainLayout - Rol seleccionado:',
      rol.nombre,
      '- Código:',
      rol.codr
    );

    // Limpiamos datos del rol anterior
    this.menuSeleccionado = null;
    this.procesos = [];

    // Cargamos los menús del nuevo rol
    this.cargarMenus(
      rol.codr
    );
  }

  cargarMenus(codr: number): void {

    console.log(
      'MainLayout - Consultando menús del rol:',
      codr
    );

    // Limpiamos cualquier menú/proceso anterior
    // antes de realizar la nueva consulta.
    this.menus = [];
    this.menuSeleccionado = null;
    this.procesos = [];

    this.menuService
      .obtenerMenus(codr)
      .subscribe({

        next: (menus) => {
          this.menus = menus;
          console.log(
            'MainLayout - Menús recibidos:',
            menus
          );
          this.reconstruirMenuDesdeUrl();
        },

        error: (error) => {

          console.error(
            'MainLayout - Error al obtener menús:',
            error
          );

          // Si ocurre un error, no dejamos
          // información del rol anterior.
          this.menus = [];
          this.menuSeleccionado = null;
          this.procesos = [];
        }
      });
  }

  private reconstruirMenuDesdeUrl(): void {
      const urlActual = this.router.url;
      console.log(
        'MainLayout - Reconstruyendo menú desde URL:',
        urlActual
      );
      if (
        !urlActual ||
        urlActual === '/'
      ) {
        return;
      }
      this.buscarProcesoEnMenu(
        0,
        urlActual
      );
    }

    private buscarProcesoEnMenu(
    indice: number,
    urlActual: string
  ): void {
    // Ya revisamos todos los menús
    // y no encontramos la URL.
    if (indice >= this.menus.length) {
      console.log(
        'MainLayout - No se encontró un proceso para:',
        urlActual
      );
      return;
    }
    const menu = this.menus[indice];
    console.log(
      'MainLayout - Revisando menú:',
      menu.nombre
    );

    this.procesoService
      .obtenerProcesos(menu.codm)
      .subscribe({
        next: (procesos) => {

          const procesoEncontrado =
            procesos.find(
              proceso =>
                proceso.enlace === urlActual
            );
          if (procesoEncontrado) {

            this.menuSeleccionado = menu;

            this.procesos = procesos;

            this.procesoSeleccionado =
              procesoEncontrado;
            console.log(
              'MainLayout - Menú reconstruido:',
              menu.nombre
            );
            console.log(
              'MainLayout - Proceso reconstruido:',
              procesoEncontrado.nombre
            );

            return;
          }
          // No pertenece a este menú.
          // Probamos con el siguiente.
          this.buscarProcesoEnMenu(
            indice + 1,
            urlActual
          );
        },
        error: (error) => {
          console.error(
            'MainLayout - Error revisando procesos del menú:',
            menu.nombre,
            error
          );
          // Aunque falle un menú,
          // intentamos revisar el siguiente.
          this.buscarProcesoEnMenu(
            indice + 1,
            urlActual
          );
        }
      });
  }

  seleccionarMenu(menu: Menu): void {

    this.menuSeleccionado = menu;

    this.procesos = [];
    this.procesoSeleccionado = null;

    console.log(
      'MainLayout - Menú seleccionado:',
      menu.nombre,
      '- Código:',
      menu.codm
    );

    this.cargarProcesos(
      menu.codm
    );
  }

  cargarProcesos(codm: number): void {

    console.log(
      'MainLayout - Consultando procesos del menú:',
      codm
    );

    this.procesoService
      .obtenerProcesos(codm)
      .subscribe({

        next: (procesos) => {

          this.procesos = procesos;

          console.log(
            'MainLayout - Procesos recibidos:',
            procesos
          );
        },

        error: (error) => {

          console.error(
            'MainLayout - Error al obtener procesos:',
            error
          );

          this.procesos = [];
        }
      });
  }

  seleccionarProceso(proceso: Proceso): void {

    this.procesoSeleccionado = proceso;

    console.log(
      'MainLayout - Proceso seleccionado:',
      proceso.nombre,
      '- Código:',
      proceso.codp,
      '- Enlace:',
      proceso.enlace
    );

    if (!proceso.enlace) {

      console.warn(
        'MainLayout - El proceso no tiene enlace.'
      );

      return;
    }

    this.router.navigateByUrl(
      proceso.enlace
    );
  }

  procesoEstaActivo(proceso: Proceso): boolean {
    if (!proceso.enlace) {
      return false;
    }
    return this.router.url === proceso.enlace;
  }

  alternarMenuLateral(): void {

    this.menuLateralAbierto = !this.menuLateralAbierto;

    console.log(
      'MainLayout - Menú lateral:',
      this.menuLateralAbierto
        ? 'abierto'
        : 'cerrado'
    );
  }
}