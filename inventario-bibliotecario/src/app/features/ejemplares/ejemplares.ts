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
  Observable,
  Subscription
} from 'rxjs';

import { Texto } from '../../core/models/texto.model';
import { Area } from '../../core/models/area.model';
import { Editorial } from '../../core/models/editorial.model';
import { Tipo } from '../../core/models/tipo.model';
import { Ejemplar } from '../../core/models/ejemplar.model';

import { TextoService } from '../../core/services/texto';
import { AreaService } from '../../core/services/area';
import { EditorialService } from '../../core/services/editorial';
import { TipoService } from '../../core/services/tipo';
import { EjemplarService } from '../../core/services/ejemplar';

type AccionEjemplar =
  'adicionar' |
  'modificar' |
  'eliminar' |
  'habilitar';

@Component({
  selector: 'app-ejemplares',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './ejemplares.html',
  styleUrl: './ejemplares.css'
})
export class Ejemplares implements OnInit, OnDestroy {

  private textoService = inject(TextoService);
  private areaService = inject(AreaService);
  private editorialService = inject(EditorialService);
  private tipoService = inject(TipoService);
  private ejemplarService = inject(EjemplarService);

  private consultaTextos?: Subscription;
  private consultaEjemplares?: Subscription;
  private consultaCatalogos?: Subscription;
  private consultaOperacion?: Subscription;

  // ==========================================
  // CATÁLOGOS
  // ==========================================

  areas: Area[] = [];
  editoriales: Editorial[] = [];
  tipos: Tipo[] = [];

  // ==========================================
  // TABLA SUPERIOR: TEXTOS
  // ==========================================

  textos: Texto[] = [];

  textoSeleccionado: Texto | null = null;

  filtro = '';
  filtroAplicado = '';

  editorialSeleccionada: number | null = null;
  areaSeleccionada: number | null = null;
  tipoSeleccionado: number | null = null;

  estadoTexto: number | null = 1;

  paginaTextos = 1;
  totalPaginasTextos = 0;
  totalTextos = 0;

  cargandoTextos = false;

  // ==========================================
  // TABLA INFERIOR: EJEMPLARES
  // ==========================================

  ejemplares: Ejemplar[] = [];

  estadoEjemplar = 1;

  paginaEjemplares = 1;
  totalPaginasEjemplares = 0;
  totalEjemplares = 0;

  cargandoEjemplares = false;

  // ==========================================
  // MENSAJES
  // ==========================================

  mensajeError = '';
  mensajeExito = '';

  errorCatalogos = '';
  errorTextos = '';
  errorEjemplares = '';
  errorFormulario = '';

  // ==========================================
  // FORMULARIOS Y CONFIRMACIONES
  // ==========================================

  mostrarFormulario = false;
  mostrarConfirmacion = false;

  procesando = false;

  accion: AccionEjemplar = 'adicionar';

  ejemplarSeleccionado: Ejemplar | null = null;

  numeroInventario: number | null = null;

  // ==========================================
  // INICIALIZACIÓN
  // ==========================================

  ngOnInit(): void {

    this.cargarCatalogos();

    this.cargarTextos();
  }

  ngOnDestroy(): void {

    this.consultaTextos?.unsubscribe();
    this.consultaEjemplares?.unsubscribe();
    this.consultaCatalogos?.unsubscribe();
    this.consultaOperacion?.unsubscribe();
  }

  // ==========================================
  // CARGAR CATÁLOGOS
  // ==========================================

  cargarCatalogos(): void {

    this.consultaCatalogos?.unsubscribe();

    this.errorCatalogos = '';

    this.consultaCatalogos = forkJoin({

      areas: this.areaService.obtenerAreas(),

      editoriales:
        this.editorialService.obtenerEditoriales(),

      tipos: this.tipoService.obtenerTipos()

    }).subscribe({

      next: (resultado) => {

        this.areas = resultado.areas;

        this.editoriales = resultado.editoriales;

        this.tipos = resultado.tipos;
      },

      error: (error) => {

        this.errorCatalogos = this.obtenerError(
          error,
          'No se pudieron cargar los filtros.'
        );
      }
    });
  }

  // ==========================================
  // CARGAR TEXTOS
  // ==========================================

  cargarTextos(): void {

    this.consultaTextos?.unsubscribe();

    this.limpiarSeleccionTexto();

    this.cargandoTextos = true;

    this.errorTextos = '';

    this.textos = [];

    this.consultaTextos =
      this.textoService.obtenerTextos({

        filtro: this.filtroAplicado,

        code: this.editorialSeleccionada,

        coda: this.areaSeleccionada,

        codtipo: this.tipoSeleccionado,

        estado: this.estadoTexto,

        pagina: this.paginaTextos - 1

      }).subscribe({

        next: (resultado) => {

          this.cargandoTextos = false;

          this.totalPaginasTextos =
            resultado.totalPaginas;

          this.totalTextos =
            resultado.totalElementos;

          if (
            this.paginaTextos >
            Math.max(1, this.totalPaginasTextos)
          ) {

            this.paginaTextos =
              Math.max(1, this.totalPaginasTextos);

            this.cargarTextos();

            return;
          }

          this.textos = resultado.contenido;

          this.paginaTextos =
            resultado.paginaActual + 1;
        },

        error: (error) => {

          this.cargandoTextos = false;

          this.textos = [];

          this.totalTextos = 0;

          this.totalPaginasTextos = 0;

          this.errorTextos = this.obtenerError(
            error,
            'No se pudieron cargar los textos.'
          );
        }
      });
  }

  // ==========================================
  // FILTROS DE TEXTOS
  // ==========================================

  buscarTextos(): void {

    this.filtroAplicado = this.filtro.trim();

    this.cambiarFiltroTexto();
  }

  cambiarFiltroTexto(): void {

    this.paginaTextos = 1;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.cargarTextos();
  }

  nombresTipos(texto: Texto): string {

    return texto.tipos
      .map(tipo => tipo.nombre)
      .join(', ');
  }

  // ==========================================
  // SELECCIONAR TEXTO
  // ==========================================

  seleccionarTexto(texto: Texto): void {

    if (
      this.procesando ||
      this.mostrarFormulario ||
      this.mostrarConfirmacion
    ) {
      return;
    }

    this.textoSeleccionado = texto;

    this.estadoEjemplar = 1;

    this.paginaEjemplares = 1;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.cargarEjemplares();
  }

  private limpiarSeleccionTexto(): void {

    this.consultaEjemplares?.unsubscribe();

    this.textoSeleccionado = null;

    this.ejemplares = [];

    this.paginaEjemplares = 1;

    this.totalPaginasEjemplares = 0;

    this.totalEjemplares = 0;

    this.cargandoEjemplares = false;

    this.errorEjemplares = '';
  }

  // ==========================================
  // CARGAR EJEMPLARES
  // ==========================================

  cargarEjemplares(): void {

    if (!this.textoSeleccionado) {
      return;
    }

    this.consultaEjemplares?.unsubscribe();

    this.cargandoEjemplares = true;

    this.errorEjemplares = '';

    this.ejemplares = [];

    this.consultaEjemplares =
      this.ejemplarService.obtenerEjemplares(

        this.textoSeleccionado.codt,

        this.estadoEjemplar,

        this.paginaEjemplares - 1

      ).subscribe({

        next: (resultado) => {

          this.cargandoEjemplares = false;

          this.totalPaginasEjemplares =
            resultado.totalPaginas;

          this.totalEjemplares =
            resultado.totalElementos;

          if (
            this.paginaEjemplares >
            Math.max(1, this.totalPaginasEjemplares)
          ) {

            this.paginaEjemplares =
              Math.max(1, this.totalPaginasEjemplares);

            this.cargarEjemplares();

            return;
          }

          this.ejemplares = resultado.contenido;

          this.paginaEjemplares =
            resultado.paginaActual + 1;
        },

        error: (error) => {

          this.cargandoEjemplares = false;

          this.ejemplares = [];

          this.totalEjemplares = 0;

          this.totalPaginasEjemplares = 0;

          this.errorEjemplares = this.obtenerError(
            error,
            'No se pudieron cargar los ejemplares.'
          );
        }
      });
  }

  cambiarEstadoEjemplar(): void {

    this.paginaEjemplares = 1;

    this.cargarEjemplares();
  }

  // ==========================================
  // PAGINACIÓN
  // ==========================================

  get paginasTextos(): number[] {

    return this.generarPaginas(
      this.paginaTextos,
      this.totalPaginasTextos
    );
  }

  get paginasEjemplares(): number[] {

    return this.generarPaginas(
      this.paginaEjemplares,
      this.totalPaginasEjemplares
    );
  }

  private generarPaginas(
    actual: number,
    total: number
  ): number[] {

    if (total <= 0) {
      return [];
    }

    const inicio = Math.max(
      1,
      Math.min(actual - 2, total - 4)
    );

    const fin = Math.min(total, inicio + 4);

    const paginas: number[] = [];

    for (let i = inicio; i <= fin; i++) {

      paginas.push(i);
    }

    return paginas;
  }

  irPaginaTextos(pagina: number): void {

    if (
      pagina < 1 ||
      pagina > this.totalPaginasTextos ||
      pagina === this.paginaTextos ||
      this.cargandoTextos ||
      this.procesando
    ) {
      return;
    }

    this.paginaTextos = pagina;

    this.cargarTextos();
  }

  irPaginaEjemplares(pagina: number): void {

    if (
      pagina < 1 ||
      pagina > this.totalPaginasEjemplares ||
      pagina === this.paginaEjemplares ||
      this.cargandoEjemplares ||
      this.procesando
    ) {
      return;
    }

    this.paginaEjemplares = pagina;

    this.cargarEjemplares();
  }

  // ==========================================
  // B-11.1: ADICIONAR EJEMPLAR
  // ==========================================

  abrirAdicionar(): void {

    if (
      !this.textoSeleccionado ||
      this.textoSeleccionado.estado !== 1 ||
      this.procesando ||
      this.cargandoEjemplares
    ) {
      return;
    }

    this.limpiarFormulario();

    this.accion = 'adicionar';

    this.mostrarFormulario = true;
  }

  // ==========================================
  // B-11.2: MODIFICAR EJEMPLAR
  // ==========================================

  abrirModificar(ejemplar: Ejemplar): void {

    if (
      !this.textoSeleccionado ||
      ejemplar.estado !== 1 ||
      this.procesando ||
      this.cargandoEjemplares
    ) {
      return;
    }

    this.limpiarFormulario();

    this.accion = 'modificar';

    this.ejemplarSeleccionado = ejemplar;

    this.mostrarFormulario = true;
  }

  get tituloFormulario(): string {

    return this.accion === 'adicionar'

      ? 'Adicionar Nuevo Ejemplar'

      : 'Modificar Datos del Ejemplar';
  }

  // ==========================================
  // VALIDACIÓN DEL FORMULARIO
  // ==========================================

  private numeroValido(): boolean {

    return (

      this.numeroInventario !== null &&

      Number.isInteger(this.numeroInventario) &&

      this.numeroInventario > 0 &&

      this.numeroInventario <= 2147483647
    );
  }

  solicitarGuardar(): void {

    if (this.procesando) {
      return;
    }

    this.errorFormulario = '';

    if (!this.textoSeleccionado) {

      this.errorFormulario =
        'Debe seleccionar un texto.';

      return;
    }

    if (!this.numeroValido()) {

      this.errorFormulario =
        'Ingrese un número de inventario entero '
        + 'y positivo, hasta 2147483647.';

      return;
    }

    this.mostrarConfirmacion = true;
  }

  // ==========================================
  // B-11.3: ELIMINAR EJEMPLAR
  // ==========================================

  solicitarEliminar(ejemplar: Ejemplar): void {

    if (
      !this.textoSeleccionado ||
      ejemplar.estado !== 1 ||
      this.procesando ||
      this.cargandoEjemplares
    ) {
      return;
    }

    this.limpiarFormulario();

    if (ejemplar.disponible !== 1) {

      this.mensajeError =
        'No se puede dar de baja un ejemplar ocupado.';

      return;
    }

    this.accion = 'eliminar';

    this.ejemplarSeleccionado = ejemplar;

    this.mostrarConfirmacion = true;
  }

  // ==========================================
  // B-11.4: HABILITAR EJEMPLAR
  // ==========================================

  solicitarHabilitar(ejemplar: Ejemplar): void {

    if (
      !this.textoSeleccionado ||
      ejemplar.estado !== 0 ||
      this.procesando ||
      this.cargandoEjemplares
    ) {
      return;
    }

    this.limpiarFormulario();

    if (this.textoSeleccionado.estado !== 1) {

      this.mensajeError =
        'Debe habilitar primero el texto '
        + 'al que pertenece el ejemplar.';

      return;
    }

    this.accion = 'habilitar';

    this.ejemplarSeleccionado = ejemplar;

    this.mostrarConfirmacion = true;
  }

  // ==========================================
  // B-5: CONFIRMACIÓN
  // ==========================================

  get textoConfirmacion(): string {

    switch (this.accion) {

      case 'adicionar':

        return '¿Seguro de Guardar el Ejemplar?';

      case 'modificar':

        return '¿Seguro de Modificar el Ejemplar?';

      case 'eliminar':

        return '¿Seguro de Eliminar el Ejemplar?';

      case 'habilitar':

        return '¿Seguro de Habilitar el Ejemplar?';
    }
  }

  get numeroConfirmacion(): number | null {

    if (
      this.accion === 'adicionar' ||
      this.accion === 'modificar'
    ) {

      return this.numeroInventario;
    }

    return this.ejemplarSeleccionado?.codinv ?? null;
  }

  cancelarConfirmacion(): void {

    if (this.procesando) {
      return;
    }

    this.mostrarConfirmacion = false;

    if (!this.mostrarFormulario) {

      this.limpiarFormulario();
    }
  }

  confirmarAccion(): void {

    if (
      this.procesando ||
      !this.textoSeleccionado ||
      !this.mostrarConfirmacion
    ) {
      return;
    }

    let operacion: Observable<unknown>;

    let mensaje = '';

    switch (this.accion) {

      case 'adicionar':

        if (!this.numeroValido()) {
          return;
        }

        operacion =
          this.ejemplarService.guardarEjemplar({

            codinv: this.numeroInventario!,

            codt: this.textoSeleccionado.codt
          });

        mensaje =
          'Ejemplar registrado correctamente.';

        break;

      case 'modificar':

        if (
          !this.ejemplarSeleccionado ||
          !this.numeroValido()
        ) {
          return;
        }

        operacion =
          this.ejemplarService.modificarEjemplar(

            this.ejemplarSeleccionado.codinv,

            {
              codinv: this.numeroInventario!
            }
          );

        mensaje =
          'Ejemplar modificado correctamente.';

        break;

      case 'eliminar':

        if (!this.ejemplarSeleccionado) {
          return;
        }

        operacion =
          this.ejemplarService.eliminarEjemplar(
            this.ejemplarSeleccionado.codinv
          );

        mensaje =
          'Ejemplar dado de baja correctamente.';

        break;

      case 'habilitar':

        if (!this.ejemplarSeleccionado) {
          return;
        }

        operacion =
          this.ejemplarService.habilitarEjemplar(
            this.ejemplarSeleccionado.codinv
          );

        mensaje =
          'Ejemplar habilitado correctamente.';

        break;
    }

    this.procesando = true;

    this.errorFormulario = '';

    this.mensajeError = '';
    this.mensajeExito = '';

    this.consultaOperacion = operacion.subscribe({

      next: () => {

        this.procesando = false;

        this.limpiarFormulario();

        this.mensajeExito = mensaje;

        this.cargarEjemplares();
      },

      error: (error) => {

        this.procesando = false;

        this.mostrarConfirmacion = false;

        const mensajeError = this.obtenerError(

          error,

          'No se pudo realizar la operación.'
        );

        if (this.mostrarFormulario) {

          this.errorFormulario = mensajeError;

        } else {

          this.mensajeError = mensajeError;
        }
      }
    });
  }

  // ==========================================
  // CANCELAR FORMULARIO
  // ==========================================

  cancelarFormulario(): void {

    if (this.procesando) {
      return;
    }

    this.limpiarFormulario();
  }

  private limpiarFormulario(): void {

    this.mostrarFormulario = false;

    this.mostrarConfirmacion = false;

    this.ejemplarSeleccionado = null;

    this.numeroInventario = null;

    this.errorFormulario = '';

    this.mensajeError = '';
    this.mensajeExito = '';
  }

  // ==========================================
  // MANEJO DE ERRORES
  // ==========================================

  private obtenerError(
    error: any,
    mensaje: string
  ): string {

    return error?.error?.mensaje || mensaje;
  }
}