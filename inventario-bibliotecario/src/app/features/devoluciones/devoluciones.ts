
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
  Prestamo,
  PrestamoDetalle
} from '../../core/models/prestamo.model';

import {
  DevolucionDatos
} from '../../core/models/devolucion.model';

import {
  DevolucionService
} from '../../core/services/devolucion';

@Component({
  selector: 'app-devoluciones',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './devoluciones.html',
  styleUrls: [
    '../prestamos/prestamos.css',
    './devoluciones.css'
  ]
})
export class Devoluciones
  implements OnInit, OnDestroy {

  private devolucionService =
    inject(DevolucionService);

  prestamos: Prestamo[] = [];

  prestamoSeleccionado: Prestamo | null = null;

  detalles: PrestamoDetalle[] = [];

  ejemplaresSeleccionados: number[] = [];

  // FILTROS

  filtroDesde = '';
  filtroHasta = '';
  filtroEstudiante = '';
  filtroCodinv: number | null = null;

  // 1 = Prestados
  // 0 = Devueltos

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

  mostrarConfirmacion = false;

  private consultaPrestamos?: Subscription;
  private consultaDetalle?: Subscription;
  private operacion?: Subscription;

  ngOnInit(): void {
    this.cargarPrestamos();
  }

  ngOnDestroy(): void {

    this.consultaPrestamos?.unsubscribe();
    this.consultaDetalle?.unsubscribe();
    this.operacion?.unsubscribe();
  }

  // ==========================================
  // LISTAR PRESTAMOS
  // ==========================================

  cargarPrestamos(): void {

    this.consultaPrestamos?.unsubscribe();

    this.limpiarSeleccion();

    this.cargando = true;
    this.mensajeError = '';

    this.consultaPrestamos =
      this.devolucionService.obtenerPrestamos({

        desde: this.filtroDesde,
        hasta: this.filtroHasta,

        estudiante:
          this.filtroEstudiante.trim(),

        codinv: this.filtroCodinv,

        estadoDetalle: this.filtroEstado,

        pagina: this.paginaActual - 1

      }).subscribe({

        next: respuesta => {

          this.prestamos = respuesta.contenido;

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

            this.cargarPrestamos();
          }
        },

        error: error => {

          this.prestamos = [];
          this.totalPaginas = 0;
          this.totalElementos = 0;

          this.cargando = false;

          this.mensajeError =
            this.obtenerMensajeError(
              error,
              'No se pudieron cargar los préstamos.'
            );
        }
      });
  }

  cambiarFiltro(): void {

    if (this.procesando) {
      return;
    }

    this.mensajeExito = '';

    if (
      this.filtroCodinv !== null &&
      (
        !Number.isInteger(this.filtroCodinv) ||
        this.filtroCodinv < -2147483648 ||
        this.filtroCodinv > 2147483647
      )
    ) {

      this.limpiarResultados();

      this.mensajeError =
        'El número de inventario debe ser un entero válido.';

      return;
    }

    this.paginaActual = 1;

    this.cargarPrestamos();
  }

  buscar(): void {
    this.cambiarFiltro();
  }

  private limpiarResultados(): void {

    this.consultaPrestamos?.unsubscribe();

    this.limpiarSeleccion();

    this.prestamos = [];
    this.totalPaginas = 0;
    this.totalElementos = 0;
    this.paginaActual = 1;

    this.cargando = false;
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

    this.cargarPrestamos();
  }

  // ==========================================
  // SELECCIONAR PRESTAMO
  // ==========================================

  seleccionarPrestamo(
    prestamo: Prestamo
  ): void {

    if (this.procesando) {
      return;
    }

    this.consultaDetalle?.unsubscribe();

    this.prestamoSeleccionado = prestamo;

    this.detalles = [];
    this.ejemplaresSeleccionados = [];

    this.cargandoDetalle = true;
    this.mensajeError = '';
    this.mensajeExito = '';

    this.consultaDetalle =
      this.devolucionService
        .obtenerDetallePrestamo(prestamo.codp)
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

    this.prestamoSeleccionado = null;

    this.detalles = [];

    this.ejemplaresSeleccionados = [];

    this.cargandoDetalle = false;

    this.mostrarConfirmacion = false;
  }

  nombreTipo(tipo: number): string {

    if (tipo === 1) {
      return 'En Sala';
    }

    if (tipo === 2) {
      return 'Domicilio';
    }

    return 'Desconocido';
  }

  // ==========================================
  // SELECCIONAR EJEMPLARES PARA DEVOLVER
  // ==========================================

  estaMarcado(
    detalle: PrestamoDetalle
  ): boolean {

    return detalle.estado === 0 ||
      this.ejemplaresSeleccionados.includes(
        detalle.codinv
      );
  }

  cambiarSeleccion(
    detalle: PrestamoDetalle,
    marcado: boolean
  ): void {

    if (
      detalle.estado !== 1 ||
      this.filtroEstado !== 1 ||
      this.procesando
    ) {
      return;
    }

    if (marcado) {

      if (
        !this.ejemplaresSeleccionados.includes(
          detalle.codinv
        )
      ) {

        this.ejemplaresSeleccionados.push(
          detalle.codinv
        );
      }

    } else {

      this.ejemplaresSeleccionados =
        this.ejemplaresSeleccionados.filter(
          codigo => codigo !== detalle.codinv
        );
    }
  }

  get puedeGuardar(): boolean {

    return this.prestamoSeleccionado !== null &&
      this.prestamoSeleccionado.estado === 1 &&
      this.filtroEstado === 1 &&
      !this.cargando &&
      !this.cargandoDetalle &&
      !this.procesando;
  }

  // ==========================================
  // B-5: CONFIRMACION
  // ==========================================

  solicitarGuardar(): void {

    if (!this.puedeGuardar) {
      return;
    }

    this.mensajeError = '';
    this.mensajeExito = '';

    this.mostrarConfirmacion = true;
  }

  cancelarConfirmacion(): void {

    if (!this.procesando) {
      this.mostrarConfirmacion = false;
    }
  }

  confirmarGuardar(): void {
    if (
      !this.mostrarConfirmacion ||
      !this.puedeGuardar ||
      !this.prestamoSeleccionado
    ) {
      return;
    }

    const datos: DevolucionDatos = {

      codp: this.prestamoSeleccionado.codp,

      ejemplares: [
        ...this.ejemplaresSeleccionados
      ]
    };
    this.procesando = true;
    this.operacion =
      this.devolucionService
        .guardarDevolucion(datos)
        .subscribe({

          next: respuesta => {

            this.procesando = false;
            this.mostrarConfirmacion = false;
            this.mensajeExito =
              respuesta.mensaje;

            this.cargarPrestamos();
          },

          error: error => {

            this.procesando = false;

            this.mostrarConfirmacion = false;

            this.mensajeError =
              this.obtenerMensajeError(
                error,
                'No se pudo registrar la devolución.'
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
      error.error.mensaje.trim() !== ''
    ) {

      return error.error.mensaje;
    }

    if (error?.status === 0) {

      return 'No se pudo establecer conexión con el servidor.';
    }

    if (error?.status === 401) {

      return 'Debe conectarse nuevamente al sistema.';
    }

    if (error?.status === 403) {

      return 'No tiene permisos para realizar esta operación.';
    }

    return mensaje;
  }
}
