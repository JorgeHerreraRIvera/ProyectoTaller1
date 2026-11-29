
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { AreaService } from '../../core/services/area';
import { Area } from '../../core/models/area.model';

type FiltroEstado = 'activos' | 'bajas' | 'todos';
type AccionConfirmacion = 'guardar' | 'eliminar' | 'habilitar';

@Component({
  selector: 'app-areas',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './areas.html',
  styleUrl: './areas.css'
})
export class Areas implements OnInit {

  private areaService = inject(AreaService);

  areas: Area[] = [];

  cargando = false;
  procesando = false;
  mensajeError = '';

  // B-6: Búsqueda y filtros
  textoBusqueda = '';
  busquedaAplicada = '';
  filtroEstado: FiltroEstado = 'activos';

  // B-6: Paginación
  paginaActual = 1;
  readonly registrosPorPagina = 10;

  // B-6.1 y B-6.2: Formulario
  mostrarFormulario = false;
  codigoEdicion: number | null = null;
  nombreFormulario = '';

  // B-5: Confirmación
  mostrarConfirmacion = false;
  accionPendiente: AccionConfirmacion | null = null;
  areaSeleccionada: Area | null = null;

  ngOnInit(): void {
    this.cargarAreas();
  }

  cargarAreas(): void {
    this.cargando = true;
    this.mensajeError = '';

    this.areaService.obtenerAreas().subscribe({
      next: (respuesta) => {
        this.areas = respuesta;
        this.cargando = false;
        this.ajustarPagina();
      },
      error: (error) => {
        console.error('Error al cargar áreas:', error);
        this.mensajeError = 'No se pudo obtener la lista de áreas.';
        this.cargando = false;
      }
    });
  }

  // Buscar únicamente cuando se presiona Enter
  buscar(): void {
    this.busquedaAplicada = this.textoBusqueda.trim().toLowerCase();
    this.paginaActual = 1;
  }

  cambiarFiltro(): void {
    this.paginaActual = 1;
  }

  get areasFiltradas(): Area[] {
    return this.areas.filter((area) => {
      const coincideNombre = area.nombre
        .toLowerCase()
        .includes(this.busquedaAplicada);

      const coincideEstado =
        this.filtroEstado === 'todos' ||
        (this.filtroEstado === 'activos' && area.estado === 1) ||
        (this.filtroEstado === 'bajas' && area.estado === 0);

      return coincideNombre && coincideEstado;
    });
  }

  get totalPaginas(): number {
    return Math.max(
      1,
      Math.ceil(this.areasFiltradas.length / this.registrosPorPagina)
    );
  }

  get areasPaginadas(): Area[] {
    const inicio = (this.paginaActual - 1) * this.registrosPorPagina;

    return this.areasFiltradas.slice(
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

  // B-6.1: Adicionar
  nuevaArea(): void {
    this.codigoEdicion = null;
    this.nombreFormulario = '';
    this.mensajeError = '';
    this.mostrarFormulario = true;
  }

  // B-6.2: Modificar
  editarArea(area: Area): void {
    if (area.estado !== 1) {
      return;
    }

    this.codigoEdicion = area.coda;
    this.nombreFormulario = area.nombre;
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

    // Limpiar el mensaje al cerrar el formulario
    this.mensajeError = '';
  }

  solicitarGuardar(): void {
    const nombre = this.nombreFormulario.trim();

    if (!nombre) {
      this.mensajeError = 'Debe ingresar el nombre del área.';
      return;
    }

    if (nombre.length > 40) {
      this.mensajeError = 'El nombre no puede superar 40 caracteres.';
      return;
    }

    this.mensajeError = '';
    this.accionPendiente = 'guardar';
    this.areaSeleccionada = null;
    this.mostrarConfirmacion = true;
  }

  solicitarEliminar(area: Area): void {
    this.areaSeleccionada = area;
    this.accionPendiente = 'eliminar';
    this.mensajeError = '';
    this.mostrarConfirmacion = true;
  }

  solicitarHabilitar(area: Area): void {
    this.areaSeleccionada = area;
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
    this.areaSeleccionada = null;
  }

  get mensajeConfirmacion(): string {
    switch (this.accionPendiente) {
      case 'guardar':
        return this.codigoEdicion === null
          ? '¿Está seguro de adicionar esta área?'
          : '¿Está seguro de modificar esta área?';

      case 'eliminar':
        return `¿Está seguro de dar de baja el área "${this.areaSeleccionada?.nombre}"?`;

      case 'habilitar':
        return `¿Está seguro de habilitar el área "${this.areaSeleccionada?.nombre}"?`;

      default:
        return '';
    }
  }

  confirmarAccion(): void {
    if (this.procesando) {
      return;
    }

    const accion = this.accionPendiente;
    const area = this.areaSeleccionada;

    this.mensajeError = '';

    if (accion === 'guardar') {
      const nombre = this.nombreFormulario.trim();

      if (!nombre || nombre.length > 40) {
        this.mostrarConfirmacion = false;
        this.mensajeError = 'Verifique el nombre del área.';
        return;
      }

      this.procesando = true;

      const solicitud = this.codigoEdicion === null
        ? this.areaService.guardarArea(nombre)
        : this.areaService.modificarArea(this.codigoEdicion, nombre);

      solicitud.subscribe({
        next: () => {
          this.finalizarAccion();
          this.cancelarFormulario();
          this.cargarAreas();
        },
        error: (error) => this.manejarError(error)
      });

      return;
    }

    if (!area) {
      return;
    }

    if (accion === 'eliminar' || accion === 'habilitar') {
      this.procesando = true;

      const solicitud = accion === 'eliminar'
        ? this.areaService.eliminarArea(area.coda)
        : this.areaService.habilitarArea(area.coda);

      solicitud.subscribe({
        next: () => {
          this.finalizarAccion();
          this.cargarAreas();
        },
        error: (error) => this.manejarError(error)
      });
    }
  }

  private finalizarAccion(): void {
    this.procesando = false;
    this.mostrarConfirmacion = false;
    this.accionPendiente = null;
    this.areaSeleccionada = null;
  }

  private manejarError(error: any): void {
    console.error('Error al procesar área:', error);

    this.procesando = false;
    this.mostrarConfirmacion = false;

    this.mensajeError =
      error.error?.mensaje ||
      'No se pudo completar la operación.';
  }

}
