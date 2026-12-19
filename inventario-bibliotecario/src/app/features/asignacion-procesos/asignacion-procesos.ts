
import {
  Component,
  OnInit,
  OnDestroy,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';

import { Menu } from '../../core/models/menu.model';

import {
  ProcesoAsignacion
} from '../../core/models/proceso.model';

import {
  MenuService
} from '../../core/services/menu';

import {
  ProcesoService
} from '../../core/services/proceso';

@Component({
  selector: 'app-asignacion-procesos',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './asignacion-procesos.html',
  styleUrl: './asignacion-procesos.css'
})
export class AsignacionProcesos
  implements OnInit, OnDestroy {

  private menuService = inject(MenuService);
  private procesoService = inject(ProcesoService);

  menus: Menu[] = [];
  procesos: ProcesoAsignacion[] = [];

  menuSeleccionado: Menu | null = null;

  // FILTROS

  filtroMenu = '';
  filtroMenuAplicado = '';

  filtroProceso = '';
  filtroProcesoAplicado = '';

  // 0 = No asignados
  // 1 = Si asignados
  // 2 = Todos

  tipoAsignacion = 2;

  // PAGINACION INDEPENDIENTE

  paginaMenu = 1;
  totalPaginasMenu = 0;
  totalMenus = 0;

  paginaProceso = 1;
  totalPaginasProceso = 0;
  totalProcesos = 0;

  // ESTADOS

  cargandoMenus = false;
  cargandoProcesos = false;
  procesando = false;

  mensajeError = '';
  mensajeExito = '';

  private consultaMenus?: Subscription;
  private consultaProcesos?: Subscription;
  private operacion?: Subscription;

  ngOnInit(): void {

    this.cargarMenus();
  }

  ngOnDestroy(): void {

    this.consultaMenus?.unsubscribe();
    this.consultaProcesos?.unsubscribe();
    this.operacion?.unsubscribe();
  }

  // ==========================================
  // LISTA DE MENUS
  // ==========================================

  cargarMenus(): void {

    this.consultaMenus?.unsubscribe();

    this.cargandoMenus = true;

    this.consultaMenus =
      this.menuService.listarMenus({

        filtro: this.filtroMenuAplicado,
        estado: 1,
        pagina: this.paginaMenu - 1

      }).subscribe({

        next: respuesta => {

          this.menus = respuesta.contenido;

          this.totalMenus =
            respuesta.totalElementos;

          this.totalPaginasMenu =
            respuesta.totalPaginas;

          this.cargandoMenus = false;

          if (
            this.paginaMenu >
            Math.max(1, this.totalPaginasMenu)
          ) {

            this.paginaMenu =
              Math.max(1, this.totalPaginasMenu);

            this.cargarMenus();
          }
        },

        error: error => {

          this.menus = [];
          this.totalMenus = 0;
          this.totalPaginasMenu = 0;

          this.cargandoMenus = false;

          this.mensajeError =
            this.obtenerMensajeError(
              error,
              'No se pudieron cargar los menús.'
            );
        }
      });
  }

  buscarMenus(): void {

    if (this.procesando) {
      return;
    }

    this.limpiarSeleccion();

    this.filtroMenuAplicado =
      this.filtroMenu.trim();

    this.paginaMenu = 1;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.cargarMenus();
  }

  seleccionarMenu(menu: Menu): void {

    if (this.procesando) {
      return;
    }

    this.menuSeleccionado = menu;

    this.paginaProceso = 1;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.cargarProcesos();
  }

  private limpiarSeleccion(): void {

    this.consultaProcesos?.unsubscribe();

    this.menuSeleccionado = null;

    this.procesos = [];

    this.paginaProceso = 1;

    this.totalProcesos = 0;

    this.totalPaginasProceso = 0;

    this.cargandoProcesos = false;
  }

  // ==========================================
  // LISTA DE PROCESOS
  // ==========================================

  cargarProcesos(): void {

    this.consultaProcesos?.unsubscribe();

    if (!this.menuSeleccionado) {
      return;
    }

    this.cargandoProcesos = true;

    this.consultaProcesos =
      this.procesoService.listarParaAsignacion(

        this.menuSeleccionado.codm,

        {
          filtro: this.filtroProcesoAplicado,
          tipo: this.tipoAsignacion,
          pagina: this.paginaProceso - 1
        }

      ).subscribe({

        next: respuesta => {

          this.procesos = respuesta.contenido;

          this.totalProcesos =
            respuesta.totalElementos;

          this.totalPaginasProceso =
            respuesta.totalPaginas;

          this.cargandoProcesos = false;

          if (
            this.paginaProceso >
            Math.max(1, this.totalPaginasProceso)
          ) {

            this.paginaProceso =
              Math.max(1, this.totalPaginasProceso);

            this.cargarProcesos();
          }
        },

        error: error => {

          this.procesos = [];

          this.totalProcesos = 0;

          this.totalPaginasProceso = 0;

          this.cargandoProcesos = false;

          this.mensajeError =
            this.obtenerMensajeError(
              error,
              'No se pudieron cargar los procesos.'
            );
        }
      });
  }

  buscarProcesos(): void {

    if (this.procesando) {
      return;
    }

    this.filtroProcesoAplicado =
      this.filtroProceso.trim();

    this.paginaProceso = 1;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.cargarProcesos();
  }

  cambiarTipoAsignacion(): void {

    if (this.procesando) {
      return;
    }

    this.paginaProceso = 1;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.cargarProcesos();
  }

  // ==========================================
  // ASIGNAR O QUITAR PROCESO
  // ==========================================

  cambiarAsignacion(
    proceso: ProcesoAsignacion,
    evento: Event
  ): void {

    const checkbox =
      evento.target as HTMLInputElement;

    const nuevoEstado = checkbox.checked;

    if (
      !this.menuSeleccionado ||
      this.procesando ||
      this.cargandoProcesos
    ) {

      checkbox.checked = proceso.asignado;

      return;
    }

    const codm = this.menuSeleccionado.codm;

    const estadoAnterior = proceso.asignado;

    this.procesando = true;

    this.mensajeError = '';
    this.mensajeExito = '';

    const solicitud = nuevoEstado

      ? this.procesoService.asignarProceso(
          codm,
          proceso.codp
        )

      : this.procesoService.quitarProceso(
          codm,
          proceso.codp
        );

    this.operacion = solicitud.subscribe({

      next: respuesta => {

        proceso.asignado = nuevoEstado;

        this.procesando = false;

        this.mensajeExito = respuesta.mensaje;

        this.cargarProcesos();
      },

      error: error => {

        checkbox.checked = estadoAnterior;

        proceso.asignado = estadoAnterior;

        this.procesando = false;

        this.mensajeError =
          this.obtenerMensajeError(
            error,
            'No se pudo modificar la asignación.'
          );

        this.cargarProcesos();
      }
    });
  }

  // ==========================================
  // PAGINACION DE MENUS
  // ==========================================

  get paginasMenu(): number[] {

    return this.generarPaginas(
      this.paginaMenu,
      this.totalPaginasMenu
    );
  }

  irPaginaMenu(pagina: number): void {

    if (
      pagina < 1 ||
      pagina > this.totalPaginasMenu ||
      pagina === this.paginaMenu ||
      this.cargandoMenus ||
      this.procesando
    ) {
      return;
    }

    this.limpiarSeleccion();

    this.paginaMenu = pagina;

    this.cargarMenus();
  }

  // ==========================================
  // PAGINACION DE PROCESOS
  // ==========================================

  get paginasProceso(): number[] {

    return this.generarPaginas(
      this.paginaProceso,
      this.totalPaginasProceso
    );
  }

  irPaginaProceso(pagina: number): void {

    if (
      pagina < 1 ||
      pagina > this.totalPaginasProceso ||
      pagina === this.paginaProceso ||
      this.cargandoProcesos ||
      this.procesando
    ) {
      return;
    }

    this.paginaProceso = pagina;

    this.cargarProcesos();
  }

  private generarPaginas(
    actual: number,
    total: number
  ): number[] {

    if (total === 0) {
      return [];
    }

    const inicio = Math.max(
      1,
      Math.min(actual - 2, total - 4)
    );

    const fin = Math.min(
      total,
      inicio + 4
    );

    return Array.from(
      { length: fin - inicio + 1 },
      (_, i) => inicio + i
    );
  }

  private obtenerMensajeError(
    error: any,
    mensaje: string
  ): string {

    const mensajeBackend = error?.error?.mensaje;

    if (
      typeof mensajeBackend === 'string' &&
      mensajeBackend.trim() !== ''
    ) {
      return mensajeBackend;
    }

    if (error?.status === 0) {
      return 'No se pudo establecer conexión con el servidor.';
    }

    if (
      error?.status === 401 ||
      error?.status === 403
    ) {
      return 'No tiene autorización para realizar esta operación.';
    }

    return mensaje;
  }
}
