
import {
  Component,
  OnInit,
  OnDestroy,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  Observable,
  Subscription
} from 'rxjs';

import {
  Menu,
  MenuDatos
} from '../../core/models/menu.model';

import {
  MenuService
} from '../../core/services/menu';

type OperacionMenu =
  'adicionar' |
  'modificar' |
  'eliminar' |
  'habilitar';

@Component({
  selector: 'app-menus',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './menus.html',
  styleUrl: './menus.css'
})
export class Menus
  implements OnInit, OnDestroy {

  private menuService = inject(MenuService);

  menus: Menu[] = [];

  // FILTROS

  filtroNombre = '';
  filtroAplicado = '';

  // 1 = Activos
  // 0 = Bajas
  // 2 = Todos

  filtroEstado = 1;

  // PAGINACION

  paginaActual = 1;
  totalPaginas = 0;
  totalElementos = 0;

  readonly tamanioPagina = 10;

  // FORMULARIO

  mostrarFormulario = false;

  modoFormulario:
    'adicionar' | 'modificar' = 'adicionar';

  menuSeleccionado: Menu | null = null;

  nombreMenu = '';

  // CONFIRMACION B-5

  operacionPendiente: OperacionMenu | null = null;

  mostrarConfirmacion = false;

  // ESTADOS

  cargando = false;
  procesando = false;

  mensajeError = '';
  mensajeExito = '';
  errorFormulario = '';

  private consulta?: Subscription;
  private operacion?: Subscription;

  ngOnInit(): void {
    this.cargarMenus();
  }

  ngOnDestroy(): void {

    this.consulta?.unsubscribe();
    this.operacion?.unsubscribe();
  }

  // ==========================================
  // B-15: LISTAR MENUS
  // ==========================================

  cargarMenus(): void {

    this.consulta?.unsubscribe();

    this.cargando = true;
    this.mensajeError = '';

    this.consulta =
      this.menuService.listarMenus({

        filtro: this.filtroAplicado,

        estado: this.filtroEstado === 2
          ? null
          : this.filtroEstado,

        pagina: this.paginaActual - 1

      }).subscribe({

        next: respuesta => {

          this.menus = respuesta.contenido;

          this.totalPaginas =
            respuesta.totalPaginas;

          this.totalElementos =
            respuesta.totalElementos;

          this.cargando = false;

          if (
            this.paginaActual >
            Math.max(1, this.totalPaginas)
          ) {

            this.paginaActual =
              Math.max(1, this.totalPaginas);

            this.cargarMenus();
          }
        },

        error: error => {

          this.menus = [];
          this.totalPaginas = 0;
          this.totalElementos = 0;

          this.cargando = false;

          this.mensajeError =
            this.obtenerMensajeError(
              error,
              'No se pudieron cargar los menús.'
            );
        }
      });
  }

  buscar(): void {

    if (this.procesando) {
      return;
    }

    this.filtroAplicado =
      this.filtroNombre.trim();

    this.paginaActual = 1;

    this.mensajeExito = '';

    this.cargarMenus();
  }

  cambiarEstado(): void {

    this.buscar();
  }

  // ==========================================
  // PAGINACION
  // ==========================================

  get paginasVisibles(): number[] {

    if (this.totalPaginas === 0) {
      return [];
    }

    const inicio = Math.max(
      1,
      Math.min(
        this.paginaActual - 2,
        this.totalPaginas - 4
      )
    );

    const fin = Math.min(
      this.totalPaginas,
      inicio + 4
    );

    return Array.from(
      { length: fin - inicio + 1 },
      (_, i) => inicio + i
    );
  }

  irPagina(pagina: number): void {

    if (
      pagina < 1 ||
      pagina > this.totalPaginas ||
      pagina === this.paginaActual ||
      this.cargando ||
      this.procesando
    ) {
      return;
    }

    this.paginaActual = pagina;

    this.cargarMenus();
  }

  // ==========================================
  // B-15.1: ADICIONAR
  // ==========================================

  abrirAdicionar(): void {

    this.modoFormulario = 'adicionar';

    this.menuSeleccionado = null;

    this.nombreMenu = '';

    this.errorFormulario = '';
    this.mensajeError = '';
    this.mensajeExito = '';

    this.mostrarFormulario = true;
  }

  // ==========================================
  // B-15.2: MODIFICAR
  // ==========================================

  abrirModificar(menu: Menu): void {

    if (this.procesando || this.mostrarConfirmacion) {
      return;
    }

    this.modoFormulario = 'modificar';
    this.menuSeleccionado = menu;
    this.nombreMenu = menu.nombre;
    this.errorFormulario = '';
    this.mensajeError = '';
    this.mensajeExito = '';
    this.mostrarFormulario = true;
  }

  cerrarFormulario(): void {

    if (this.procesando) {
      return;
    }

    this.mostrarFormulario = false;

    this.menuSeleccionado = null;

    this.nombreMenu = '';

    this.errorFormulario = '';
  }

  solicitarGuardar(): void {

    if (
      this.procesando ||
      this.mostrarConfirmacion
    ) {
      return;
    }

    this.errorFormulario = '';

    this.operacionPendiente =
      this.modoFormulario;

    this.mostrarConfirmacion = true;
  }

  // ==========================================
  // B-15.3: ELIMINAR
  // ==========================================

  solicitarEliminar(menu: Menu): void {

    if (
      this.procesando ||
      this.mostrarConfirmacion
    ) {
      return;
    }

    this.menuSeleccionado = menu;

    this.mensajeError = '';
    this.mensajeExito = '';
    this.operacionPendiente = 'eliminar';
    this.mostrarConfirmacion = true;
  }

  // ==========================================
  // B-15.4: HABILITAR
  // ==========================================

  solicitarHabilitar(menu: Menu): void {

    if (
      this.procesando ||
      this.mostrarConfirmacion
    ) {
      return;
    }

    this.menuSeleccionado = menu;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.operacionPendiente = 'habilitar';

    this.mostrarConfirmacion = true;
  }
  // ==========================================
  // CONFIRMACION B-5
  // ==========================================

  get mensajeConfirmacion(): string {

    switch (this.operacionPendiente) {

      case 'adicionar':
        return '¿Seguro de Guardar los datos del MENÚ?';

      case 'modificar':
        return '¿Seguro de Modificar los datos del MENÚ?';

      case 'eliminar':
        return '¿Seguro de Eliminar datos del MENÚ?';

      case 'habilitar':
        return '¿Seguro de HABILITAR datos del MENÚ?';

      default:
        return '';
    }
  }

  get nombreConfirmacion(): string {

    if (
      this.operacionPendiente === 'adicionar' ||
      this.operacionPendiente === 'modificar'
    ) {

      return this.nombreMenu.trim();
    }

    return this.menuSeleccionado?.nombre ?? '';
  }

  cancelarConfirmacion(): void {

    if (this.procesando) {
      return;
    }

    this.mostrarConfirmacion = false;

    this.operacionPendiente = null;

    if (!this.mostrarFormulario) {

      this.menuSeleccionado = null;
    }
  }

  confirmarOperacion(): void {
    if (
      this.procesando ||
      !this.operacionPendiente ||
      !this.mostrarConfirmacion
    ) {
      return;
    }

    const tipo = this.operacionPendiente;
    const datos: MenuDatos = {
      nombre: this.nombreMenu.trim()
    };

    let solicitud: Observable<{ mensaje: string }>;
    switch (tipo) {

      case 'adicionar':

        solicitud =
          this.menuService.guardarMenu(datos);
        break;

      case 'modificar':

        if (!this.menuSeleccionado) {
          return;
        }

        solicitud =
          this.menuService.modificarMenu(
            this.menuSeleccionado.codm,
            datos
          );

        break;

      case 'eliminar':

        if (!this.menuSeleccionado) {
          return;
        }

        solicitud =
          this.menuService.eliminarMenu(
            this.menuSeleccionado.codm
          );

        break;

      case 'habilitar':

        if (!this.menuSeleccionado) {
          return;
        }

        solicitud =
          this.menuService.habilitarMenu(
            this.menuSeleccionado.codm
          );

        break;
    }

    this.procesando = true;
    this.operacion = solicitud.subscribe({

      next: respuesta => {

        this.procesando = false;
        this.mostrarConfirmacion = false;
        this.operacionPendiente = null;
        this.cerrarFormulario();
        this.mensajeExito = respuesta.mensaje;
        this.cargarMenus();
      },

      error: error => {

        this.procesando = false;
        this.mostrarConfirmacion = false;
        this.operacionPendiente = null;

        const mensajeError =
          this.obtenerMensajeError(
            error,
            'No se pudo completar la operación.'
          );

        if (this.mostrarFormulario) {
          this.errorFormulario = mensajeError;
        } else {
          this.mensajeError = mensajeError;
        }
      }
    });
  }

  private obtenerMensajeError(
    error: any,
    mensaje: string
  ): string {

    if (
      typeof error?.error?.mensaje === 'string' &&
      error.error.mensaje.trim()
    ) {
      return error.error.mensaje;
    }

    if (error?.status === 0) {
      return 'No se pudo conectar con el servidor.';
    }

    if (error?.status === 401) {
      return 'Debe conectarse nuevamente al sistema.';
    }

    if (error?.status === 403) {
      return 'No tiene permiso para realizar esta operación.';
    }

    return mensaje;
  }
}
