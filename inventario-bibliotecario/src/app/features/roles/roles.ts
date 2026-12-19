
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
  Rol,
  RolDatos
} from '../../core/models/rol.model';

import {
  RolService
} from '../../core/services/rol';

type OperacionRol =
  'adicionar' |
  'modificar' |
  'eliminar' |
  'habilitar';

@Component({
  selector: 'app-roles',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './roles.html',
  styleUrl: './roles.css'
})
export class Roles
  implements OnInit, OnDestroy {

  private rolService = inject(RolService);

  roles: Rol[] = [];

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

  readonly tamanioPagina = 15;

  // FORMULARIO

  mostrarFormulario = false;

  modoFormulario:
    'adicionar' | 'modificar' = 'adicionar';

  rolSeleccionado: Rol | null = null;

  nombreRol = '';

  // CONFIRMACION B-5

  operacionPendiente: OperacionRol | null = null;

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
    this.cargarRoles();
  }

  ngOnDestroy(): void {

    this.consulta?.unsubscribe();
    this.operacion?.unsubscribe();
  }

  // ==========================================
  // B-15: LISTAR ROLES
  // ==========================================

  cargarRoles(): void {

    this.consulta?.unsubscribe();

    this.cargando = true;
    this.mensajeError = '';

    this.consulta =
      this.rolService.listarRoles({

        filtro: this.filtroAplicado,

        estado: this.filtroEstado === 2
          ? null
          : this.filtroEstado,

        pagina: this.paginaActual - 1

      }).subscribe({

        next: respuesta => {

          this.roles = respuesta.contenido;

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

            this.cargarRoles();
          }
        },

        error: error => {

          this.roles = [];
          this.totalPaginas = 0;
          this.totalElementos = 0;

          this.cargando = false;

          this.mensajeError =
            this.obtenerMensajeError(
              error,
              'No se pudieron cargar los roles.'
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

    this.cargarRoles();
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

    this.cargarRoles();
  }

  // ==========================================
  // B-15.1: ADICIONAR
  // ==========================================

  abrirAdicionar(): void {

    this.modoFormulario = 'adicionar';

    this.rolSeleccionado = null;

    this.nombreRol = '';

    this.errorFormulario = '';
    this.mensajeError = '';
    this.mensajeExito = '';

    this.mostrarFormulario = true;
  }

  // ==========================================
  // B-15.2: MODIFICAR
  // ==========================================

  abrirModificar(rol: Rol): void {

    if (this.procesando || this.mostrarConfirmacion) {
      return;
    }

    this.modoFormulario = 'modificar';

    this.rolSeleccionado = rol;

    this.nombreRol = rol.nombre;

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

    this.rolSeleccionado = null;

    this.nombreRol = '';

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

  solicitarEliminar(rol: Rol): void {
    if (
      this.procesando ||
      this.mostrarConfirmacion
    ) {
      return;
    }

    this.rolSeleccionado = rol;
    this.mensajeError = '';
    this.mensajeExito = '';
    this.operacionPendiente = 'eliminar';
    this.mostrarConfirmacion = true;
  }

  // ==========================================
  // B-15.4: HABILITAR
  // ==========================================

  solicitarHabilitar(rol: Rol): void {

    if (
      this.procesando ||
      this.mostrarConfirmacion
    ) {
      return;
    }

    this.rolSeleccionado = rol;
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
        return '¿Seguro de Guardar los datos del ROL?';

      case 'modificar':
        return '¿Seguro de Modificar los datos del ROL?';

      case 'eliminar':
        return '¿Seguro de Eliminar datos del ROL?';

      case 'habilitar':
        return '¿Seguro de HABILITAR datos del ROL?';

      default:
        return '';
    }
  }

  get nombreConfirmacion(): string {

    if (
      this.operacionPendiente === 'adicionar' ||
      this.operacionPendiente === 'modificar'
    ) {

      return this.nombreRol.trim();
    }

    return this.rolSeleccionado?.nombre ?? '';
  }

  cancelarConfirmacion(): void {

    if (this.procesando) {
      return;
    }

    this.mostrarConfirmacion = false;

    this.operacionPendiente = null;

    if (!this.mostrarFormulario) {

      this.rolSeleccionado = null;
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
    const datos: RolDatos = {
      nombre: this.nombreRol.trim()
    };

    let solicitud: Observable<{ mensaje: string }>;
    switch (tipo) {
      case 'adicionar':
        solicitud =
          this.rolService.guardarRol(datos);
        break;

      case 'modificar':

        if (!this.rolSeleccionado) {
          return;
        }

        solicitud =
          this.rolService.modificarRol(
            this.rolSeleccionado.codr,
            datos
          );

        break;

      case 'eliminar':

        if (!this.rolSeleccionado) {
          return;
        }

        solicitud =
          this.rolService.eliminarRol(
            this.rolSeleccionado.codr
          );

        break;

      case 'habilitar':
        if (!this.rolSeleccionado) {
          return;
        }

        solicitud =
          this.rolService.habilitarRol(
            this.rolSeleccionado.codr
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
        this.cargarRoles();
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