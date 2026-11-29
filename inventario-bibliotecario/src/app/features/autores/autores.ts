
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { AutorService, AutorDatos } from '../../core/services/autor';
import { Autor } from '../../core/models/autor.model';

type FiltroEstado = 'activos' | 'bajas' | 'todos';
type AccionConfirmacion = 'guardar' | 'eliminar' | 'habilitar';

@Component({
  selector: 'app-autores',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './autores.html',
  styleUrl: './autores.css'
})
export class Autores implements OnInit {

  private autorService = inject(AutorService);

  autores: Autor[] = [];

  cargando = false;
  procesando = false;
  mensajeError = '';

  // B-9: Búsqueda y filtros
  textoBusqueda = '';
  busquedaAplicada = '';
  filtroEstado: FiltroEstado = 'activos';

  // B-9: 15 registros por página
  paginaActual = 1;
  readonly registrosPorPagina = 15;

  // B-9.1 y B-9.2: Formulario
  mostrarFormulario = false;
  codigoEdicion: number | null = null;

  nombreFormulario = '';
  apFormulario = '';
  amFormulario = '';
  generoFormulario = '';

  // B-5: Confirmaciones
  mostrarConfirmacion = false;
  accionPendiente: AccionConfirmacion | null = null;
  autorSeleccionado: Autor | null = null;

  // B-9: Visualizar / imprimir
  mostrarDetalle = false;
  autorDetalle: Autor | null = null;

  ngOnInit(): void {
    this.cargarAutores();
  }

  // =====================================
  // LISTAR AUTORES
  // =====================================

  cargarAutores(): void {
    this.cargando = true;
    this.mensajeError = '';

    this.autorService.obtenerAutores().subscribe({
      next: (respuesta) => {
        this.autores = respuesta;
        this.cargando = false;
        this.ajustarPagina();
      },
      error: (error) => {
        console.error(error);
        this.mensajeError = 'No se pudo obtener la lista de autores.';
        this.cargando = false;
      }
    });
  }

  // =====================================
  // BÚSQUEDA POR NOMBRE Y APELLIDOS
  // =====================================

  buscar(): void {
    this.busquedaAplicada = this.normalizar(this.textoBusqueda);
    this.paginaActual = 1;
  }

  cambiarFiltro(): void {
    this.paginaActual = 1;
  }

  private normalizar(texto: string): string {
    return texto
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim()
      .replace(/\s+/g, ' ');
  }

  get autoresFiltrados(): Autor[] {
    return this.autores.filter(autor => {

      const nombreCompleto = this.normalizar(
        [
          autor.nombre,
          autor.ap ?? '',
          autor.am ?? ''
        ].join(' ')
      );

      const coincideNombre =
        nombreCompleto.includes(this.busquedaAplicada);

      const coincideEstado =
        this.filtroEstado === 'todos' ||
        (this.filtroEstado === 'activos' && autor.estado === 1) ||
        (this.filtroEstado === 'bajas' && autor.estado === 0);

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
        this.autoresFiltrados.length / this.registrosPorPagina
      )
    );
  }

  get autoresPaginados(): Autor[] {
    const inicio =
      (this.paginaActual - 1) * this.registrosPorPagina;

    return this.autoresFiltrados.slice(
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

  irAPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas) {
      this.paginaActual = pagina;
    }
  }

  get paginasVisibles(): number[] {
    const total = this.totalPaginas;
    const inicio = Math.max(
      1,
      Math.min(this.paginaActual - 2, total - 4)
    );
    const fin = Math.min(total, inicio + 4);

    return Array.from(
      { length: fin - inicio + 1 },
      (_, i) => inicio + i
    );
  }

  private ajustarPagina(): void {
    if (this.paginaActual > this.totalPaginas) {
      this.paginaActual = this.totalPaginas;
    }
  }

  // =====================================
  // B-9.1: ADICIONAR AUTOR
  // =====================================

  nuevoAutor(): void {
    this.codigoEdicion = null;
    this.nombreFormulario = '';
    this.apFormulario = '';
    this.amFormulario = '';
    this.generoFormulario = '';
    this.mensajeError = '';
    this.mostrarFormulario = true;
  }

  // =====================================
  // B-9.2: MODIFICAR AUTOR
  // =====================================

  editarAutor(autor: Autor): void {
    if (autor.estado !== 1) {
      return;
    }

    this.codigoEdicion = autor.coda;
    this.nombreFormulario = autor.nombre;
    this.apFormulario = autor.ap ?? '';
    this.amFormulario = autor.am ?? '';
    this.generoFormulario = autor.genero ?? '';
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
    this.apFormulario = '';
    this.amFormulario = '';
    this.generoFormulario = '';
    this.mensajeError = '';
  }

  private obtenerDatosFormulario(): AutorDatos {
    return {
      nombre: this.nombreFormulario.trim(),
      ap: this.apFormulario.trim() || null,
      am: this.amFormulario.trim() || null,
      genero: this.generoFormulario || null
    };
  }

  // =====================================
  // CONFIRMACIÓN DE GUARDADO
  // =====================================

  solicitarGuardar(): void {
    const datos = this.obtenerDatosFormulario();

    if (!datos.nombre) {
      this.mensajeError = 'Debe ingresar el nombre del autor.';
      return;
    }

    if (!datos.ap && !datos.am) {
      this.mensajeError = 'Debe ingresar al menos un apellido del autor.';
      return;
    }

    if (datos.nombre.length > 60) {
      this.mensajeError = 'El nombre no puede superar 60 caracteres.';
      return;
    }

    if ((datos.ap?.length ?? 0) > 40) {
      this.mensajeError =
        'El apellido paterno no puede superar 40 caracteres.';
      return;
    }

    if ((datos.am?.length ?? 0) > 40) {
      this.mensajeError =
        'El apellido materno no puede superar 40 caracteres.';
      return;
    }

    if (datos.genero !== null &&
        datos.genero !== 'M' &&
        datos.genero !== 'F') {
      this.mensajeError = 'Seleccione un género válido.';
      return;
    }

    this.mensajeError = '';
    this.accionPendiente = 'guardar';
    this.autorSeleccionado = null;
    this.mostrarConfirmacion = true;
  }

  // =====================================
  // B-9.3: DAR DE BAJA
  // =====================================

  solicitarEliminar(autor: Autor): void {
    if (autor.estado !== 1) {
      return;
    }

    this.autorSeleccionado = autor;
    this.accionPendiente = 'eliminar';
    this.mensajeError = '';
    this.mostrarConfirmacion = true;
  }

  // =====================================
  // B-9.4: HABILITAR
  // =====================================

  solicitarHabilitar(autor: Autor): void {
    if (autor.estado !== 0) {
      return;
    }

    this.autorSeleccionado = autor;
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
    this.autorSeleccionado = null;
  }

  nombreCompleto(autor: Autor): string {
    return [
      autor.nombre,
      autor.ap ?? '',
      autor.am ?? ''
    ].filter(Boolean).join(' ');
  }

  get mensajeConfirmacion(): string {
    switch (this.accionPendiente) {

      case 'guardar':
        return this.codigoEdicion === null
          ? '¿Está seguro de adicionar este autor?'
          : '¿Está seguro de modificar los datos de este autor?';

      case 'eliminar':
        return this.autorSeleccionado
          ? `¿Está seguro de dar de baja al autor "${this.nombreCompleto(this.autorSeleccionado)}"?`
          : '';

      case 'habilitar':
        return this.autorSeleccionado
          ? `¿Está seguro de habilitar al autor "${this.nombreCompleto(this.autorSeleccionado)}"?`
          : '';

      default:
        return '';
    }
  }

  // =====================================
  // EJECUTAR OPERACIÓN CONFIRMADA
  // =====================================

  confirmarAccion(): void {
    if (this.procesando) {
      return;
    }

    const accion = this.accionPendiente;
    const autor = this.autorSeleccionado;

    this.mensajeError = '';

    if (accion === 'guardar') {
      const datos = this.obtenerDatosFormulario();
   
      if (!datos.nombre || datos.nombre.length > 60 ||
          (!datos.ap && !datos.am) ||
          (datos.ap?.length ?? 0) > 40 ||
          (datos.am?.length ?? 0) > 40 ||
          (datos.genero !== null &&
           datos.genero !== 'M' &&
           datos.genero !== 'F')) {
        this.mostrarConfirmacion = false;
        this.mensajeError = 'Verifique los datos del autor.';
        return;
      }

      this.procesando = true;

      const solicitud = this.codigoEdicion === null
        ? this.autorService.guardarAutor(datos)
        : this.autorService.modificarAutor(
            this.codigoEdicion,
            datos
          );

      solicitud.subscribe({
        next: () => {
          this.finalizarAccion();
          this.cancelarFormulario();
          this.cargarAutores();
        },
        error: (error) => this.manejarError(error)
      });

      return;
    }

    if (!autor) {
      return;
    }

    if (accion === 'eliminar' || accion === 'habilitar') {
      this.procesando = true;

      const solicitud = accion === 'eliminar'
        ? this.autorService.eliminarAutor(autor.coda)
        : this.autorService.habilitarAutor(autor.coda);

      solicitud.subscribe({
        next: () => {
          this.finalizarAccion();
          this.cargarAutores();
        },
        error: (error) => this.manejarError(error)
      });
    }
  }

  private finalizarAccion(): void {
    this.procesando = false;
    this.mostrarConfirmacion = false;
    this.accionPendiente = null;
    this.autorSeleccionado = null;
  }

  private manejarError(error: any): void {
    console.error(error);
    this.procesando = false;
    this.mostrarConfirmacion = false;

    this.mensajeError =
      error.error?.mensaje ||
      'No se pudo completar la operación.';
  }

  // =====================================
  // VER DATOS COMPLETOS DEL AUTOR
  // =====================================

  verDetalle(autor: Autor): void {
    this.autorDetalle = autor;
    this.mostrarDetalle = true;
  }

  cerrarDetalle(): void {
    this.mostrarDetalle = false;
    this.autorDetalle = null;
  }

  textoGenero(genero: string | null): string {
    if (genero === 'M') return 'Masculino';
    if (genero === 'F') return 'Femenino';
    return 'No especificado';
  }

  // =====================================
  // IMPRIMIR DATOS DEL AUTOR
  // =====================================

  imprimirDetalle(): void {
    window.print();
  }
}
