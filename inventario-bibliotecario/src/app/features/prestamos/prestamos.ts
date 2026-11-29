import {
  Component,
  OnInit,
  OnDestroy,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  forkJoin,
  Subscription
} from 'rxjs';

import {
  Prestamo,
  PrestamoDatos,
  PrestamoDetalle,
  EstudiantePrestamo,
  EjemplarDisponible
} from '../../core/models/prestamo.model';

import {
  PrestamoService
} from '../../core/services/prestamo';

@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './prestamos.html',
  styleUrl: './prestamos.css'
})
export class Prestamos
  implements OnInit, OnDestroy {

  private prestamoService =
    inject(PrestamoService);

  // ==========================================
  // B-12: TABLA PRINCIPAL
  // ==========================================

  prestamos: Prestamo[] = [];

  prestamoSeleccionado: Prestamo | null = null;

  detalles: PrestamoDetalle[] = [];

  filtroDesde = '';
  filtroHasta = '';
  filtroEstudiante = '';
  filtroEstado = 1;

  paginaActual = 1;
  totalPaginas = 0;
  totalElementos = 0;

  readonly tamanioPagina = 15;

  cargando = false;
  cargandoDetalle = false;
  cargandoCatalogos = false;
  cargandoComprobante = false;
  procesando = false;

  mensajeError = '';
  mensajeExito = '';
  errorFormulario = '';

  private consultaPrestamos?: Subscription;
  private consultaDetalle?: Subscription;
  private consultaCatalogos?: Subscription;
  private consultaComprobante?: Subscription;
  private operacion?: Subscription;

  // ==========================================
  // B-12.1: NUEVO PRESTAMO
  // ==========================================

  mostrarFormulario = false;
  mostrarConfirmacionGuardar = false;

  fecha = '';
  fini = '';
  ffin = '';

  tipopres = 1;
  ci: number | null = null;

  estudiantes: EstudiantePrestamo[] = [];

  ejemplaresDisponibles:
    EjemplarDisponible[] = [];

  filasEjemplares: {
    id: number;
    codinv: number | null;
  }[] = [];

  private siguienteFila = 1;

  // ==========================================
  // B-12.2: ELIMINAR PRESTAMO
  // ==========================================

  prestamoEliminar: Prestamo | null = null;

  // ==========================================
  // B-12: VISUALIZAR COMPROBANTE
  // ==========================================

  comprobante: Prestamo | null = null;

  ngOnInit(): void {
    this.cargarPrestamos();
  }

  ngOnDestroy(): void {

    this.consultaPrestamos?.unsubscribe();
    this.consultaDetalle?.unsubscribe();
    this.consultaCatalogos?.unsubscribe();
    this.consultaComprobante?.unsubscribe();
    this.operacion?.unsubscribe();
  }

  // ==========================================
  // LISTAR Y FILTRAR PRESTAMOS
  // ==========================================

  cargarPrestamos(): void {

    this.consultaPrestamos?.unsubscribe();

    this.limpiarSeleccion();

    this.cargando = true;
    this.mensajeError = '';

    this.consultaPrestamos =
      this.prestamoService.obtenerPrestamos({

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

    if (
      this.filtroDesde &&
      this.filtroHasta &&
      this.filtroHasta < this.filtroDesde
    ) {

      this.consultaPrestamos?.unsubscribe();
      this.limpiarSeleccion();

      this.cargando = false;
      this.prestamos = [];
      this.totalPaginas = 0;
      this.totalElementos = 0;

      this.mensajeError =
        'La fecha final no puede ser anterior a la inicial.';

      return;
    }

    this.paginaActual = 1;
    this.mensajeExito = '';

    this.cargarPrestamos();
  }

  buscar(): void {
    this.filtroEstudiante =
      this.filtroEstudiante.trim();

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
    this.cargarPrestamos();
  }

  // ==========================================
  // DETALLE DEL PRESTAMO
  // ==========================================

  seleccionarPrestamo(prestamo: Prestamo): void {

    this.consultaDetalle?.unsubscribe();

    this.prestamoSeleccionado = prestamo;

    this.detalles = [];
    this.cargandoDetalle = true;
    this.mensajeError = '';

    this.consultaDetalle =
      this.prestamoService
        .obtenerDetalle(prestamo.codp)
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
    this.cargandoDetalle = false;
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

  nombreEstadoDetalle(
    detalle: PrestamoDetalle,
    estadoPrestamo: number
  ): string {

    if (estadoPrestamo === 0) {
      return 'Anulado';
    }

    return detalle.estado === 1
      ? 'Prestado'
      : 'Devuelto';
  }

  // ==========================================
  // B-12.1: ABRIR NUEVO PRESTAMO
  // ==========================================

  abrirNuevo(): void {

    if (
      this.procesando ||
      this.cargandoCatalogos
    ) {
      return;
    }

    this.limpiarFormulario();

    this.mensajeError = '';
    this.mensajeExito = '';

    this.cargandoCatalogos = true;

    this.consultaCatalogos?.unsubscribe();

    this.consultaCatalogos = forkJoin({

      estudiantes:
        this.prestamoService
          .obtenerEstudiantes(),

      ejemplares:
        this.prestamoService
          .obtenerEjemplaresDisponibles()

    }).subscribe({

      next: respuesta => {

        this.estudiantes =
          respuesta.estudiantes;

        this.ejemplaresDisponibles =
          respuesta.ejemplares;

        this.cargandoCatalogos = false;

        this.agregarFila();

        this.mostrarFormulario = true;
      },

      error: error => {

        this.cargandoCatalogos = false;

        this.mensajeError =
          this.obtenerMensajeError(
            error,
            'No se pudieron cargar los datos del préstamo.'
          );
      }
    });
  }

  private fechaActual(): string {

    const hoy = new Date();

    const anio = hoy.getFullYear();

    const mes = String(
      hoy.getMonth() + 1
    ).padStart(2, '0');

    const dia = String(
      hoy.getDate()
    ).padStart(2, '0');

    return `${anio}-${mes}-${dia}`;
  }

  private limpiarFormulario(): void {

    this.fecha = this.fechaActual();
    this.fini = this.fecha;
    this.ffin = this.fecha;

    this.tipopres = 1;
    this.ci = null;

    this.filasEjemplares = [];
    this.siguienteFila = 1;

    this.estudiantes = [];
    this.ejemplaresDisponibles = [];

    this.errorFormulario = '';

    this.mostrarConfirmacionGuardar = false;
  }

  // ==========================================
  // FILAS DE EJEMPLARES
  // ==========================================

  agregarFila(): void {

    if (
      this.filasEjemplares.length > 0 &&
      this.filasEjemplares.length >=
        this.ejemplaresDisponibles.length
    ) {
      return;
    }

    this.filasEjemplares.push({
      id: this.siguienteFila++,
      codinv: null
    });
  }

  quitarFila(id: number): void {

    if (this.filasEjemplares.length === 1) {

      this.filasEjemplares[0].codinv = null;

    } else {

      this.filasEjemplares =
        this.filasEjemplares.filter(
          fila => fila.id !== id
        );
    }
  }

  opcionesEjemplares(
    idFila: number
  ): EjemplarDisponible[] {

    const seleccionados =
      this.filasEjemplares
        .filter(fila => fila.id !== idFila)
        .map(fila => fila.codinv);

    return this.ejemplaresDisponibles.filter(
      ejemplar =>
        !seleccionados.includes(
          ejemplar.codinv
        )
    );
  }

  // ==========================================
  // VALIDAR FORMULARIO
  // ==========================================

  private validarFormulario(): boolean {

    this.errorFormulario = '';

    if (!this.fecha || !this.fini || !this.ffin) {

      this.errorFormulario =
        'Debe ingresar todas las fechas.';

      return false;
    }

    if (this.ffin < this.fini) {

      this.errorFormulario =
        'La fecha fin no puede ser anterior a la fecha inicio.';

      return false;
    }

    if (![1, 2].includes(this.tipopres)) {

      this.errorFormulario =
        'Debe seleccionar un tipo de préstamo.';

      return false;
    }

    if (
      this.ci === null ||
      !this.estudiantes.some(
        estudiante => estudiante.ci === this.ci
      )
    ) {

      this.errorFormulario =
        'Debe seleccionar un estudiante.';

      return false;
    }

    if (
      this.filasEjemplares.length === 0 ||
      this.filasEjemplares.some(
        fila => fila.codinv === null
      )
    ) {

      this.errorFormulario =
        'Debe seleccionar los ejemplares del préstamo.';

      return false;
    }

    const codigos = this.filasEjemplares.map(
      fila => fila.codinv
    );

    if (
      new Set(codigos).size !== codigos.length
    ) {

      this.errorFormulario =
        'No se permite repetir ejemplares.';

      return false;
    }

    if (
      codigos.some(codigo =>
        !this.ejemplaresDisponibles.some(
          ejemplar => ejemplar.codinv === codigo
        )
      )
    ) {

      this.errorFormulario =
        'Uno de los ejemplares no está disponible.';

      return false;
    }

    return true;
  }

  // ==========================================
  // GUARDAR PRESTAMO
  // ==========================================

  solicitarGuardar(): void {

    if (
      this.procesando ||
      !this.validarFormulario()
    ) {
      return;
    }

    this.mostrarConfirmacionGuardar = true;
  }

  cancelarConfirmacionGuardar(): void {

    if (!this.procesando) {

      this.mostrarConfirmacionGuardar = false;
    }
  }

  confirmarGuardar(): void {

    if (this.procesando) {
      return;
    }

    if (
      !this.validarFormulario() ||
      this.ci === null
    ) {

      this.mostrarConfirmacionGuardar = false;

      return;
    }

    const datos: PrestamoDatos = {

      fecha: this.fecha,
      fini: this.fini,
      ffin: this.ffin,

      tipopres: this.tipopres,
      ci: this.ci,

      ejemplares: this.filasEjemplares
        .map(fila => fila.codinv!)
    };

    this.procesando = true;

    this.operacion =
      this.prestamoService
        .guardarPrestamo(datos)
        .subscribe({

          next: () => {

            this.procesando = false;

            this.mostrarFormulario = false;

            this.limpiarFormulario();

            this.mensajeExito =
              'Préstamo registrado correctamente.';

            this.filtroEstado = 1;
            this.paginaActual = 1;

            this.cargarPrestamos();
          },

          error: error => {

            this.procesando = false;

            this.mostrarConfirmacionGuardar =
              false;

            this.errorFormulario =
              this.obtenerMensajeError(
                error,
                'No se pudo registrar el préstamo.'
              );
          }
        });
  }

  cancelarFormulario(): void {

    if (this.procesando) {
      return;
    }

    this.mostrarFormulario = false;
    this.limpiarFormulario();
  }

  // ==========================================
  // B-12.2: ELIMINAR PRESTAMO
  // ==========================================

  solicitarEliminar(prestamo: Prestamo): void {

    if (
      prestamo.estado !== 1 ||
      this.procesando
    ) {
      return;
    }

    this.mensajeError = '';
    this.mensajeExito = '';

    this.prestamoEliminar = prestamo;
  }

  cancelarEliminar(): void {

    if (!this.procesando) {
      this.prestamoEliminar = null;
    }
  }

  confirmarEliminar(): void {

    if (
      !this.prestamoEliminar ||
      this.procesando
    ) {
      return;
    }

    const codp = this.prestamoEliminar.codp;

    this.procesando = true;

    this.operacion =
      this.prestamoService
        .eliminarPrestamo(codp)
        .subscribe({

          next: respuesta => {

            this.procesando = false;
            this.prestamoEliminar = null;

            this.mensajeExito =
              respuesta.mensaje;

            this.cargarPrestamos();
          },

          error: error => {

            this.procesando = false;
            this.prestamoEliminar = null;

            this.mensajeError =
              this.obtenerMensajeError(
                error,
                'No se pudo eliminar el préstamo.'
              );
          }
        });
  }

  // ==========================================
  // VISUALIZAR E IMPRIMIR COMPROBANTE
  // ==========================================

  visualizarPrestamo(prestamo: Prestamo): void {

    if (this.cargandoComprobante) {
      return;
    }

    this.mensajeError = '';
    this.cargandoComprobante = true;

    this.consultaComprobante?.unsubscribe();

    this.consultaComprobante =
      this.prestamoService
        .obtenerPrestamo(prestamo.codp)
        .subscribe({

          next: respuesta => {

            this.comprobante = respuesta;
            this.cargandoComprobante = false;
          },

          error: error => {

            this.cargandoComprobante = false;

            this.mensajeError =
              this.obtenerMensajeError(
                error,
                'No se pudo obtener el comprobante.'
              );
          }
        });
  }

  cerrarComprobante(): void {
    this.comprobante = null;
  }

  imprimirComprobante(): void {

    if (!this.comprobante) {
      return;
    }

    window.print();
  }

  // ==========================================
  // MANEJO DE ERRORES
  // ==========================================

  private obtenerMensajeError(
    error: any,
    mensaje: string
  ): string {

    return typeof error?.error?.mensaje === 'string'
      ? error.error.mensaje
      : mensaje;
  }
}