
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { TipoService } from '../../core/services/tipo';
import { Tipo } from '../../core/models/tipo.model';

type FiltroEstado = 'activos' | 'bajas' | 'todos';
type AccionConfirmacion = 'guardar' | 'eliminar' | 'habilitar';

@Component({
  selector: 'app-tipos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './tipos.html',
  styleUrl: './tipos.css'
})
export class Tipos implements OnInit {

  private tipoService = inject(TipoService);

  tipos: Tipo[] = [];

  cargando = false;
  procesando = false;
  mensajeError = '';

  // B-8: Búsqueda y filtros
  textoBusqueda = '';
  busquedaAplicada = '';
  filtroEstado: FiltroEstado = 'activos';

  // B-8: Paginación
  paginaActual = 1;
  readonly registrosPorPagina = 10;

  // B-8.1 / B-8.2: Formulario
  mostrarFormulario = false;
  codigoEdicion: number | null = null;
  nombreFormulario = '';
  conDocumento = false;

  // B-5: Confirmaciones
  mostrarConfirmacion = false;
  accionPendiente: AccionConfirmacion | null = null;
  tipoSeleccionado: Tipo | null = null;

  ngOnInit(): void {
    this.cargarTipos();
  }

  // =====================================
  // LISTAR
  // =====================================

  cargarTipos(): void {
    this.cargando = true;
    this.mensajeError = '';

    this.tipoService.obtenerTipos().subscribe({
      next: (respuesta) => {
        this.tipos = respuesta;
        this.cargando = false;
        this.ajustarPagina();
      },
      error: (error) => {
        console.error(error);
        this.mensajeError = 'No se pudo obtener la lista de tipos.';
        this.cargando = false;
      }
    });
  }

  // =====================================
  // BÚSQUEDA Y FILTROS
  // =====================================

  buscar(): void {
    this.busquedaAplicada =
      this.textoBusqueda.trim().toLowerCase();
    this.paginaActual = 1;
  }

  cambiarFiltro(): void {
    this.paginaActual = 1;
  }

  get tiposFiltrados(): Tipo[] {
    return this.tipos.filter(tipo => {

      const coincideNombre = tipo.nombre
        .toLowerCase()
        .includes(this.busquedaAplicada);

      const coincideEstado =
        this.filtroEstado === 'todos' ||
        (this.filtroEstado === 'activos' && tipo.estado === 1) ||
        (this.filtroEstado === 'bajas' && tipo.estado === 0);

      return coincideNombre && coincideEstado;
    });
  }

  // =====================================
  // PAGINACIÓN
  // =====================================

  get totalPaginas(): number {
    return Math.max(
      1,
      Math.ceil(
        this.tiposFiltrados.length / this.registrosPorPagina
      )
    );
  }

  get tiposPaginados(): Tipo[] {
    const inicio =
      (this.paginaActual - 1) * this.registrosPorPagina;

    return this.tiposFiltrados.slice(
      inicio,
      inicio + this.registrosPorPagina
    );
  }

  paginaAnterior(): void {
    if (this.paginaActual > 1) {
      this.paginaActual--;
    }
  }

  paginaSiguiente(): void {
    if (this.paginaActual < this.totalPaginas) {
      this.paginaActual++;
    }
  }

  private ajustarPagina(): void {
    if (this.paginaActual > this.totalPaginas) {
      this.paginaActual = this.totalPaginas;
    }
  }

  // =====================================
  // B-8.1: ADICIONAR
  // =====================================

  nuevoTipo(): void {
    this.codigoEdicion = null;
    this.nombreFormulario = '';
    this.conDocumento = false;
    this.mensajeError = '';
    this.mostrarFormulario = true;
  }

  // =====================================
  // B-8.2: MODIFICAR
  // =====================================

  editarTipo(tipo: Tipo): void {
    if (tipo.estado !== 1) {
      return;
    }

    this.codigoEdicion = tipo.codtipo;
    this.nombreFormulario = tipo.nombre;
    this.conDocumento = tipo.sw === 1;
    this.mensajeError = '';
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    if (this.procesando) {
      return;
    }

    this.mostrarFormulario = false;
    this.codigoEdicion = null;
    this.nombreFormulario = '';
    this.conDocumento = false;
    this.mensajeError = '';
  }

  // =====================================
  // CONFIRMAR GUARDADO
  // =====================================

  solicitarGuardar(): void {
    const nombre = this.nombreFormulario.trim();

    if (!nombre) {
      this.mensajeError = 'Debe ingresar el nombre del tipo.';
      return;
    }

    if (nombre.length > 40) {
      this.mensajeError =
        'El nombre no puede superar 40 caracteres.';
      return;
    }

    this.mensajeError = '';
    this.accionPendiente = 'guardar';
    this.tipoSeleccionado = null;
    this.mostrarConfirmacion = true;
  }

  // =====================================
  // DAR DE BAJA / HABILITAR
  // =====================================

  solicitarEliminar(tipo: Tipo): void {
    this.tipoSeleccionado = tipo;
    this.accionPendiente = 'eliminar';
    this.mensajeError = '';
    this.mostrarConfirmacion = true;
  }

  solicitarHabilitar(tipo: Tipo): void {
    this.tipoSeleccionado = tipo;
    this.accionPendiente = 'habilitar';
    this.mensajeError = '';
    this.mostrarConfirmacion = true;
  }

  cancelarConfirmacion(): void {
    if (this.procesando) {
      return;
    }

    this.mostrarConfirmacion = false;
    this.accionPendiente = null;
    this.tipoSeleccionado = null;
  }

  get mensajeConfirmacion(): string {
    switch (this.accionPendiente) {
      case 'guardar':
        return this.codigoEdicion === null
          ? '¿Está seguro de adicionar este tipo?'
          : '¿Está seguro de modificar este tipo?';

      case 'eliminar':
        return `¿Está seguro de dar de baja el tipo "${this.tipoSeleccionado?.nombre}"?`;

      case 'habilitar':
        return `¿Está seguro de habilitar el tipo "${this.tipoSeleccionado?.nombre}"?`;

      default:
        return '';
    }
  }

  // =====================================
  // EJECUTAR OPERACIÓN
  // =====================================

  confirmarAccion(): void {
    if (this.procesando) {
      return;
    }

    const accion = this.accionPendiente;
    const tipo = this.tipoSeleccionado;

    this.mensajeError = '';

    if (accion === 'guardar') {

      const nombre = this.nombreFormulario.trim();
      const sw = this.conDocumento ? 1 : 0;

      if (!nombre || nombre.length > 40) {
        this.mostrarConfirmacion = false;
        this.mensajeError = 'Verifique el nombre del tipo.';
        return;
      }

      this.procesando = true;

      const solicitud =
        this.codigoEdicion === null
          ? this.tipoService.guardarTipo(nombre, sw)
          : this.tipoService.modificarTipo(
              this.codigoEdicion,
              nombre,
              sw
            );

      solicitud.subscribe({
        next: () => {
          this.finalizarAccion();
          this.cancelarFormulario();
          this.cargarTipos();
        },
        error: (error) => {
          this.manejarError(error);
        }
      });

      return;
    }

    if (!tipo) {
      return;
    }

    if (accion === 'eliminar' || accion === 'habilitar') {
      this.procesando = true;

      const solicitud =
        accion === 'eliminar'
          ? this.tipoService.eliminarTipo(tipo.codtipo)
          : this.tipoService.habilitarTipo(tipo.codtipo);

      solicitud.subscribe({
        next: () => {
          this.finalizarAccion();
          this.cargarTipos();
        },
        error: (error) => {
          this.manejarError(error);
        }
      });
    }
  }

  private finalizarAccion(): void {
    this.procesando = false;
    this.mostrarConfirmacion = false;
    this.accionPendiente = null;
    this.tipoSeleccionado = null;
  }

  private manejarError(error: any): void {
    console.error(error);
    this.procesando = false;
    this.mostrarConfirmacion = false;

    this.mensajeError =
      error.error?.mensaje ||
      'No se pudo completar la operación.';
  }
}
