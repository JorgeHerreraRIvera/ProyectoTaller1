
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { EditorialService } from '../../core/services/editorial';
import { Editorial } from '../../core/models/editorial.model';

type FiltroEstado = 'activos' | 'bajas' | 'todos';
type AccionConfirmacion = 'guardar' | 'eliminar' | 'habilitar';

@Component({
  selector: 'app-editoriales',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './editoriales.html',
  styleUrl: './editoriales.css'
})
export class Editoriales implements OnInit {

  private editorialService = inject(EditorialService);

  editoriales: Editorial[] = [];

  cargando = false;
  procesando = false;
  mensajeError = '';

  // Búsqueda y filtros
  textoBusqueda = '';
  busquedaAplicada = '';
  filtroEstado: FiltroEstado = 'activos';

  // Paginación
  paginaActual = 1;
  readonly registrosPorPagina = 10;

  // Formulario
  mostrarFormulario = false;
  codigoEdicion: number | null = null;
  nombreFormulario = '';

  // Confirmación B-5
  mostrarConfirmacion = false;
  accionPendiente: AccionConfirmacion | null = null;
  editorialSeleccionada: Editorial | null = null;

  ngOnInit(): void {
    this.cargarEditoriales();
  }

  // =====================================
  // LISTAR EDITORIALES
  // =====================================

  cargarEditoriales(): void {
    this.cargando = true;
    this.mensajeError = '';

    this.editorialService.obtenerEditoriales().subscribe({
      next: (respuesta) => {
        this.editoriales = respuesta;
        this.cargando = false;
        this.ajustarPagina();
      },
      error: (error) => {
        console.error(error);
        this.mensajeError =
          'No se pudo obtener la lista de editoriales.';
        this.cargando = false;
      }
    });
  }

  // =====================================
  // BUSCAR
  // =====================================

  buscar(): void {
    this.busquedaAplicada =
      this.textoBusqueda.trim().toLowerCase();

    this.paginaActual = 1;
  }

  cambiarFiltro(): void {
    this.paginaActual = 1;
  }

  get editorialesFiltradas(): Editorial[] {
    return this.editoriales.filter(editorial => {

      const coincideNombre =
        editorial.nombre.toLowerCase()
          .includes(this.busquedaAplicada);

      const coincideEstado =
        this.filtroEstado === 'todos' ||
        (
          this.filtroEstado === 'activos' &&
          editorial.estado === 1
        ) ||
        (
          this.filtroEstado === 'bajas' &&
          editorial.estado === 0
        );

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
        this.editorialesFiltradas.length /
        this.registrosPorPagina
      )
    );
  }

  get editorialesPaginadas(): Editorial[] {
    const inicio =
      (this.paginaActual - 1) *
      this.registrosPorPagina;

    return this.editorialesFiltradas.slice(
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
  // ADICIONAR EDITORIAL
  // =====================================

  nuevaEditorial(): void {
    this.codigoEdicion = null;
    this.nombreFormulario = '';
    this.mensajeError = '';
    this.mostrarFormulario = true;
  }

  // =====================================
  // MODIFICAR EDITORIAL
  // =====================================

  editarEditorial(editorial: Editorial): void {
    if (editorial.estado !== 1) {
      return;
    }

    this.codigoEdicion = editorial.code;
    this.nombreFormulario = editorial.nombre;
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
    this.mensajeError = '';
  }

  // =====    VALIDAR NOMBRE Y NIVEL
  private validarFormulario(): boolean {

    const nombre = this.nombreFormulario.trim();

    if (!nombre) {
      this.mensajeError =
        'Debe ingresar el nombre de la editorial.';
      return false;
    }

    if (nombre.length > 40) {
      this.mensajeError =
        'El nombre no puede superar 40 caracteres.';
      return false;
    }

    this.mensajeError = '';
    return true;
  }

  // =========    SOLICITAR GUARDADO

  solicitarGuardar(): void {
    if (!this.validarFormulario()) {
      return;
    }

    this.accionPendiente = 'guardar';
    this.editorialSeleccionada = null;
    this.mostrarConfirmacion = true;
  }

  // =======    SOLICITAR BAJA

  solicitarEliminar(editorial: Editorial): void {
    if (editorial.estado !== 1) {
      return;
    }

    this.editorialSeleccionada = editorial;
    this.accionPendiente = 'eliminar';
    this.mensajeError = '';
    this.mostrarConfirmacion = true;
  }

  // =====================================
  // SOLICITAR HABILITACIÓN
  // =====================================

  solicitarHabilitar(editorial: Editorial): void {
    if (editorial.estado !== 0) {
      return;
    }

    this.editorialSeleccionada = editorial;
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
    this.editorialSeleccionada = null;
  }

  // =====================================
  // MENSAJES B-5
  // =====================================

  get mensajeConfirmacion(): string {
    switch (this.accionPendiente) {

      case 'guardar':
        return this.codigoEdicion === null
          ? '¿Está seguro de adicionar esta editorial?'
          : '¿Está seguro de modificar esta editorial?';

      case 'eliminar':
        return `¿Está seguro de dar de baja la editorial "${this.editorialSeleccionada?.nombre}"?`;

      case 'habilitar':
        return `¿Está seguro de habilitar la editorial "${this.editorialSeleccionada?.nombre}"?`;

      default:
        return '';
    }
  }

  // =====================================
  // CONFIRMAR OPERACIÓN
  // =====================================

  confirmarAccion(): void {
    if (this.procesando) {
      return;
    }

    const accion = this.accionPendiente;
    const editorial = this.editorialSeleccionada;

    this.mensajeError = '';

    if (accion === 'guardar') {

      if (!this.validarFormulario()) {
        this.mostrarConfirmacion = false;
        return;
      }

      const nombre = this.nombreFormulario.trim();
      this.procesando = true;

      const solicitud =
        this.codigoEdicion === null
          ? this.editorialService.guardarEditorial(nombre)
          : this.editorialService.modificarEditorial(
              this.codigoEdicion,
              nombre
            );

      solicitud.subscribe({
        next: () => {
          this.finalizarAccion();
          this.cancelarFormulario();
          this.cargarEditoriales();
        },
        error: (error) => {
          this.manejarError(error);
        }
      });

      return;
    }

    if (!editorial) {
      return;
    }

    if (accion === 'eliminar' || accion === 'habilitar') {

      this.procesando = true;

      const solicitud =
        accion === 'eliminar'
          ? this.editorialService.eliminarEditorial(
              editorial.code
            )
          : this.editorialService.habilitarEditorial(
              editorial.code
            );

      solicitud.subscribe({
        next: () => {
          this.finalizarAccion();
          this.cargarEditoriales();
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
    this.editorialSeleccionada = null;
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
