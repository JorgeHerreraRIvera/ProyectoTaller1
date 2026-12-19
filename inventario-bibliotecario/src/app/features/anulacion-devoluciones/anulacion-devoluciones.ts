
import {
  Component,
  OnInit,
  OnDestroy,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';

import {
  Devolucion,
  DevolucionDetalle
} from '../../core/models/devolucion.model';

import {
  DevolucionService
} from '../../core/services/devolucion';

@Component({
  selector: 'app-anulacion-devoluciones',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './anulacion-devoluciones.html',
  styleUrls: [
    '../prestamos/prestamos.css',
    './anulacion-devoluciones.css'
  ]
})
export class AnulacionDevoluciones
  implements OnInit, OnDestroy {

  private devolucionService =
    inject(DevolucionService);

  devoluciones: Devolucion[] = [];

  devolucionSeleccionada: Devolucion | null = null;

  detalles: DevolucionDetalle[] = [];

  // FILTROS

  filtroDesde = '';
  filtroHasta = '';
  filtroEstudiante = '';

  // 1 = Activos
  // 0 = Bajas
  // 2 = Todos

  filtroEstado = 1;

  // PAGINACION

  paginaActual = 1;
  totalPaginas = 0;
  totalElementos = 0;

  readonly tamanioPagina = 15;

  // ESTADOS DE LA PANTALLA

  cargando = false;
  cargandoDetalle = false;
  procesando = false;

  mensajeError = '';
  mensajeExito = '';

  devolucionAnular: Devolucion | null = null;

  private consultaDevoluciones?: Subscription;
  private consultaDetalle?: Subscription;
  private operacion?: Subscription;

  ngOnInit(): void {
    this.cargarDevoluciones();
  }

  ngOnDestroy(): void {

    this.consultaDevoluciones?.unsubscribe();
    this.consultaDetalle?.unsubscribe();
    this.operacion?.unsubscribe();
  }

  // ==========================================
  // LISTAR DEVOLUCIONES
  // ==========================================

  cargarDevoluciones(): void {

    this.consultaDevoluciones?.unsubscribe();

    this.limpiarSeleccion();

    this.cargando = true;
    this.mensajeError = '';

    this.consultaDevoluciones =
      this.devolucionService
        .obtenerDevoluciones({

          desde: this.filtroDesde,
          hasta: this.filtroHasta,

          estudiante:
            this.filtroEstudiante.trim(),

          estado: this.filtroEstado === 2
            ? null
            : this.filtroEstado,

          pagina: this.paginaActual - 1

        }).subscribe({

          next: respuesta => {

            this.devoluciones =
              respuesta.contenido;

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

              this.cargarDevoluciones();
            }
          },

          error: error => {

            this.devoluciones = [];
            this.totalPaginas = 0;
            this.totalElementos = 0;

            this.cargando = false;

            this.mensajeError =
              this.obtenerMensajeError(
                error,
                'No se pudieron cargar las devoluciones.'
              );
          }
        });
  }

  // ==========================================
  // FILTROS
  // ==========================================

  cambiarFiltro(): void {

    if (this.procesando) {
      return;
    }

    this.mensajeExito = '';

    this.paginaActual = 1;

    this.cargarDevoluciones();
  }

  buscar(): void {
    this.cambiarFiltro();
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

    this.cargarDevoluciones();
  }

  // ==========================================
  // DETALLE DE DEVOLUCION
  // ==========================================

  seleccionarDevolucion(
    devolucion: Devolucion
  ): void {

    if (this.procesando) {
      return;
    }

    this.consultaDetalle?.unsubscribe();

    this.devolucionSeleccionada = devolucion;

    this.detalles = [];

    this.cargandoDetalle = true;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.consultaDetalle =
      this.devolucionService
        .obtenerDetalleDevolucion(
          devolucion.codd
        )
        .subscribe({

          next: respuesta => {

            this.detalles = respuesta;

            this.cargandoDetalle = false;
          },

          error: error => {

            this.cargandoDetalle = false;

            this.mensajeError =
              this.obtenerMensajeError(
                error,
                'No se pudo cargar el detalle.'
              );
          }
        });
  }

  private limpiarSeleccion(): void {

    this.consultaDetalle?.unsubscribe();

    this.devolucionSeleccionada = null;

    this.detalles = [];

    this.cargandoDetalle = false;
  }

  // ==========================================
  // SOLICITAR ANULACION
  // ==========================================

  solicitarAnular(
    devolucion: Devolucion
  ): void {

    if (
      this.procesando ||
      this.cargando
    ) {
      return;
    }

    this.mensajeError = '';
    this.mensajeExito = '';

    this.devolucionAnular = devolucion;
  }

  cancelarAnulacion(): void {

    if (!this.procesando) {

      this.devolucionAnular = null;
    }
  }

  // ==========================================
  // CONFIRMAR ANULACION
  // ==========================================

  confirmarAnulacion(): void {

    if (
      !this.devolucionAnular ||
      this.procesando
    ) {
      return;
    }

    const codd = this.devolucionAnular.codd;

    this.procesando = true;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.operacion =
      this.devolucionService
        .anularDevolucion(codd)
        .subscribe({

          next: respuesta => {

            this.procesando = false;

            this.devolucionAnular = null;

            this.mensajeExito =
              respuesta.mensaje;

            this.cargarDevoluciones();
          },

          error: error => {

            this.procesando = false;

            this.devolucionAnular = null;

            this.mensajeError =
              this.obtenerMensajeError(
                error,
                'No se pudo anular la devolución.'
              );
          }
        });
  }

  // ==========================================
  // MANEJO DE ERRORES
  // ==========================================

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

      return 'No se pudo establecer comunicación con el servidor.';
    }

    if (
      error?.status === 401 ||
      error?.status === 403
    ) {

      return 'La solicitud fue rechazada. Verifique su sesión y permisos.';
    }

    return mensaje;
  }
}
