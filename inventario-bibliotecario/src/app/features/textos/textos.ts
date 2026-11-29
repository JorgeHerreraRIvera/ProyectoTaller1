import {
  Component,
  OnInit,
  OnDestroy,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, Subscription } from 'rxjs';

import { TextoService } from '../../core/services/texto';
import { AutorService } from '../../core/services/autor';
import { AreaService } from '../../core/services/area';
import { EditorialService } from '../../core/services/editorial';
import { TipoService } from '../../core/services/tipo';

import {
  Texto,
  TextoFiltros,
  TextoDatos
} from '../../core/models/texto.model';

import { Area } from '../../core/models/area.model';
import { Editorial } from '../../core/models/editorial.model';
import { Tipo } from '../../core/models/tipo.model';
import { Autor } from '../../core/models/autor.model';

type FiltroEstado = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-textos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './textos.html',
  styleUrl: './textos.css'
})
export class Textos implements OnInit, OnDestroy {

  private textoService = inject(TextoService);
  private areaService = inject(AreaService);
  private editorialService = inject(EditorialService);
  private tipoService = inject(TipoService);
  private autorService = inject(AutorService);

  // Suscripciones
  private consultaTextos?: Subscription;
  private consultaCatalogos?: Subscription;

  // Registros
  textos: Texto[] = [];

  // Catálogos para los filtros
  areas: Area[] = [];
  editoriales: Editorial[] = [];
  tipos: Tipo[] = [];

  // Estados de carga
  cargando = false;
  cargandoCatalogos = false;

  mensajeError = '';
  mensajeErrorCatalogos = '';

  // =====================================
  // B-10: FILTROS
  // =====================================

  textoBusqueda = '';
  busquedaAplicada = '';

  filtroArea: number | null = null;
  filtroEditorial: number | null = null;
  filtroTipo: number | null = null;

  filtroEstado: FiltroEstado = 'activos';

  // =====================================
  // B-10: PAGINACIÓN
  // =====================================

  paginaActual = 1;
  totalPaginas = 0;
  totalElementos = 0;

  registrosPorPagina = 15;

  // =====================================
  // B-10.1: FORMULARIO DE ADICIÓN
  // =====================================

  mostrarFormulario = false;
  mostrarConfirmacion = false;

  // B-10.2: Modificación

  modoFormulario: 'adicionar' | 'modificar' = 'adicionar';

  codigoTextoModificar: number | null = null;

  cargandoTexto = false;

  private consultaDetalle?: Subscription;

  // B-10.3: Eliminación lógica

  textoEliminar: Texto | null = null;

  // B-10.4: Habilitación
  textoHabilitar: Texto | null = null;

  // Documento digital existente

  documentoExistente = '';

  tipoDocumentoExistente: number | null = null;

  procesando = false;

  mensajeErrorFormulario = '';
  mensajeExito = '';

  private consultaGuardado?: Subscription;

  tituloFormulario = '';
  isbnFormulario = '';
  edicionFormulario: number | null = null;
  fechaPubFormulario = '';
  areaFormulario: number | null = null;
  editorialFormulario: number | null = null;
  tipoFormulario: number | null = null;
  resumenFormulario = '';

  // Autores del texto
  autores: Autor[] = [];
  autoresSeleccionados: Autor[] = [];
  mostrarSelectorAutores = false;
  busquedaAutor = '';

  // Documento digital
  archivoDocumento: File | null = null;

  archivoDocumentoTemporal: File | null = null;

  mostrarSelectorDocumento = false;

  mensajeErrorDocumento = '';

  tipoPendiente: number | null = null;

  readonly tamanioMaximoDocumento =  50 * 1024 * 1024;

  // =====================================
  // INICIALIZACIÓN
  // =====================================

  ngOnInit(): void {
    this.cargarCatalogos();
    this.cargarTextos();
  }

  ngOnDestroy(): void {
    this.consultaTextos?.unsubscribe();
    this.consultaCatalogos?.unsubscribe();
    this.consultaGuardado?.unsubscribe();
    this.consultaDetalle?.unsubscribe();
  }

  // =====================================
  // CARGAR CATÁLOGOS
  // =====================================

  cargarCatalogos(): void {

    this.consultaCatalogos?.unsubscribe();

    this.cargandoCatalogos = true;
    this.mensajeErrorCatalogos = '';

    this.consultaCatalogos = forkJoin({

      areas: this.areaService.obtenerAreas(),

      editoriales:
        this.editorialService.obtenerEditoriales(),

      tipos: this.tipoService.obtenerTipos(),

      autores: this.autorService.obtenerAutores()

    }).subscribe({

      next: (respuesta) => {

        this.areas = respuesta.areas;
        this.editoriales = respuesta.editoriales;
        this.tipos = respuesta.tipos;

        this.cargandoCatalogos = false;
        this.autores = respuesta.autores;

      },

      error: (error) => {

        console.error(error);

        this.mensajeErrorCatalogos =
          'No se pudieron cargar los catálogos.';

        this.cargandoCatalogos = false;

      }

    });

  }

  // =====================================
  // CONSTRUIR FILTROS
  // =====================================

  private obtenerFiltros(): TextoFiltros {

    let estado: number | null = null;

    if (this.filtroEstado === 'activos') {
      estado = 1;
    }

    if (this.filtroEstado === 'bajas') {
      estado = 0;
    }

    return {

      filtro: this.busquedaAplicada,

      coda: this.filtroArea,

      code: this.filtroEditorial,

      codtipo: this.filtroTipo,

      estado: estado,

      pagina: this.paginaActual - 1

    };

  }

  // =====================================
  // LISTAR TEXTOS
  // =====================================

  cargarTextos(): void {

    this.consultaTextos?.unsubscribe();

    this.cargando = true;
    this.mensajeError = '';

    const filtros = this.obtenerFiltros();

    this.consultaTextos =
      this.textoService.obtenerTextos(filtros)
        .subscribe({

          next: (respuesta) => {

            this.totalPaginas =
              respuesta.totalPaginas;

            this.totalElementos =
              respuesta.totalElementos;

            this.registrosPorPagina =
              respuesta.tamanioPagina;

            // Ajustar página si deja de existir
            const ultimaPagina = Math.max(
              1,
              this.totalPaginas
            );

            if (this.paginaActual > ultimaPagina) {

              this.paginaActual = ultimaPagina;
              this.cargarTextos();
              return;

            }

            this.textos = respuesta.contenido;

            this.paginaActual =
              respuesta.paginaActual + 1;

            this.cargando = false;

          },

          error: (error) => {

            console.error(error);

            this.textos = [];
            this.totalElementos = 0;
            this.totalPaginas = 0;
            this.paginaActual = 1;

            this.mensajeError =
              error.error?.mensaje ||
              'No se pudo obtener la lista de textos.';

            this.cargando = false;

          }

        });

  }

  // =====================================
  // BÚSQUEDA Y FILTROS
  // =====================================

  buscar(): void {

    this.busquedaAplicada =
      this.textoBusqueda.trim();

    this.paginaActual = 1;

    this.cargarTextos();

  }

  cambiarFiltro(): void {

    this.paginaActual = 1;

    this.cargarTextos();

  }

  // =====================================
  // CONTROLES DE PAGINACIÓN
  // =====================================

  paginaAnterior(): void {

    if (this.paginaActual > 1) {

      this.paginaActual--;

      this.cargarTextos();

    }

  }

  paginaSiguiente(): void {

    if (this.paginaActual < this.totalPaginas) {

      this.paginaActual++;

      this.cargarTextos();

    }

  }

  irAPagina(pagina: number): void {

    if (
      pagina >= 1 &&
      pagina <= this.totalPaginas &&
      pagina !== this.paginaActual
    ) {

      this.paginaActual = pagina;

      this.cargarTextos();

    }

  }

  get paginasVisibles(): number[] {

    const total = this.totalPaginas;

    if (total === 0) {
      return [];
    }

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

  // =====================================
  // CATÁLOGOS ACTIVOS PARA EL FORMULARIO
  // =====================================

  get areasActivas(): Area[] {

    return this.areas.filter(
      area => area.estado === 1
    );

  }

  get editorialesActivas(): Editorial[] {

    return this.editoriales.filter(
      editorial => editorial.estado === 1
    );

  }

  get tiposActivos(): Tipo[] {

    return this.tipos.filter(
      tipo => tipo.estado === 1
    );

  }

  get autoresActivos(): Autor[] {

    return this.autores.filter(
      autor => autor.estado === 1
    );

  }

  // =====================================
  // MOSTRAR TIPOS ASOCIADOS
  // =====================================

  nombresTipos(texto: Texto): string {

    return texto.tipos
      .map(tipo => tipo.nombre)
      .join(', ');

  }

  // =====================================
  // B-10.1: SELECCIÓN DE AUTORES
  // =====================================

  abrirSelectorAutores(): void {

    this.busquedaAutor = '';

    this.mostrarSelectorAutores = true;

  }

  cerrarSelectorAutores(): void {

    this.mostrarSelectorAutores = false;

    this.busquedaAutor = '';

  }

  // =====================================
  // NOMBRE COMPLETO DEL AUTOR
  // =====================================

  nombreCompletoAutor(autor: Autor): string {

    return [
      autor.nombre,
      autor.ap,
      autor.am
    ]
      .filter(valor => !!valor)
      .join(' ');

  }

  // =====================================
  // NORMALIZAR BÚSQUEDA
  // =====================================

  private normalizarAutor(texto: string): string {

    return texto
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim()
      .replace(/\s+/g, ' ');

  }

  // =====================================
  // FILTRAR AUTORES
  // =====================================

  get autoresDisponibles(): Autor[] {

    const filtro = this.normalizarAutor(
      this.busquedaAutor
    );

    return this.autoresActivos.filter(autor => {

      const nombre = this.normalizarAutor(
        this.nombreCompletoAutor(autor)
      );

      return nombre.includes(filtro);

    });

  }

  // =====================================
  // VERIFICAR AUTOR SELECCIONADO
  // =====================================

  autorYaSeleccionado(coda: number): boolean {

    return this.autoresSeleccionados.some(
      autor => autor.coda === coda
    );

  }

  // =====================================
  // ADICIONAR AUTOR AL TEXTO
  // =====================================

  adicionarAutor(autor: Autor): void {

    if (
      autor.estado !== 1 ||
      this.autorYaSeleccionado(autor.coda)
    ) {
      return;
    }

    this.autoresSeleccionados = [
      ...this.autoresSeleccionados,
      autor
    ];

    this.mensajeErrorFormulario = '';

    this.cerrarSelectorAutores();

  }

  // =====================================
  // RETIRAR AUTOR DEL TEXTO
  // =====================================

  retirarAutor(coda: number): void {

    this.autoresSeleccionados =
      this.autoresSeleccionados.filter(
        autor => autor.coda !== coda
      );

  }

  // =====================================
  // NOMBRE DEL DOCUMENTO DIGITAL
  // =====================================

  get nombreDocumentoActual(): string {

    if (this.archivoDocumento) {

      return this.archivoDocumento.name;

    }

    if (
      this.tipoFormulario ===
      this.tipoDocumentoExistente
    ) {

      return this.documentoExistente;

    }

    return '';

  }

  get nombreDocumentoTemporal(): string {

    if (this.archivoDocumentoTemporal) {

      return this.archivoDocumentoTemporal.name;

    }

    if (
      this.tipoPendiente ===
      this.tipoDocumentoExistente
    ) {

      return this.documentoExistente;

    }

    return '';

  }

  // =====================================
  // B-10.1: SELECCIONAR TIPO DE TEXTO
  // =====================================

  seleccionarTipo(tipo: Tipo): void {

    if (tipo.estado !== 1 || this.procesando) {
      return;
    }

    if (tipo.sw === 1) {

      this.tipoPendiente = tipo.codtipo;

      this.archivoDocumentoTemporal =
        this.tipoFormulario === tipo.codtipo
          ? this.archivoDocumento
          : null;

      this.mensajeErrorDocumento = '';

      this.mostrarSelectorDocumento = true;

      return;

    }

    this.tipoFormulario = tipo.codtipo;

    this.archivoDocumento = null;

    this.mensajeErrorFormulario = '';

  }

  // =====================================
  // CONSTRUIR DATOS DEL NUEVO TEXTO
  // =====================================

  private construirDatosTexto(): TextoDatos {

    if (
      this.areaFormulario === null ||
      this.editorialFormulario === null ||
      this.tipoFormulario === null
    ) {

      throw new Error(
        'Faltan datos obligatorios del texto.'
      );

    }

    return {

      titulo: this.tituloFormulario.trim(),

      isbn:
        this.isbnFormulario.trim() || null,

      edicion: this.edicionFormulario,

      fechapub:
        this.fechaPubFormulario || null,

      coda: this.areaFormulario,

      code: this.editorialFormulario,

      autores:
        this.autoresSeleccionados.map(
          autor => autor.coda
        ),

      tipos: [this.tipoFormulario],

      resumen:
        this.resumenFormulario.trim() || null

    };

  }

  // =====================================
  // VALIDAR FECHA DE PUBLICACIÓN
  // =====================================

  private fechaPublicacionValida(
    fecha: string
  ): boolean {

    if (!/^\d{4}-\d{2}-\d{2}$/.test(fecha)) {

      return false;

    }

    if (fecha.startsWith('0000-')) {

      return false;

    }

    const fechaConvertida = new Date(
      fecha + 'T00:00:00Z'
    );

    if (
      Number.isNaN(fechaConvertida.getTime())
    ) {

      return false;

    }

    return fechaConvertida
      .toISOString()
      .substring(0, 10) === fecha;

  }

  // =====================================
  // B-10.1: VALIDAR FORMULARIO
  // =====================================

  private validarFormulario(): string {

    // Validar título

    const titulo = this.tituloFormulario.trim();

    if (!titulo) {

      return 'Debe ingresar el título del texto.';

    }

    if (titulo.length > 150) {

      return 'El título no debe superar los 150 caracteres.';

    }

    // Validar ISBN

    if (this.isbnFormulario.trim().length > 20) {

      return 'El ISBN no debe superar los 20 caracteres.';

    }

    // Validar edición

    if (
      this.edicionFormulario !== null &&
      (
        !Number.isInteger(this.edicionFormulario) ||
        this.edicionFormulario <= 0 ||
        this.edicionFormulario > 2147483647
      )
    ) {

      return 'La edición debe ser un número entero positivo válido.';

    }

    // Validar fecha de publicación

    if (
      this.fechaPubFormulario &&
      !this.fechaPublicacionValida(
        this.fechaPubFormulario
      )
    ) {

      return 'La fecha de publicación no es válida.';

    }

    // Validar área

    if (this.areaFormulario === null) {

      return 'Debe seleccionar un área.';

    }

    const areaValida = this.areasActivas.some(
      area => area.coda === this.areaFormulario
    );

    if (!areaValida) {

      return 'El área seleccionada no está disponible.';

    }

    // Validar editorial

    if (this.editorialFormulario === null) {

      return 'Debe seleccionar una editorial.';

    }

    const editorialValida =
      this.editorialesActivas.some(
        editorial =>
          editorial.code === this.editorialFormulario
      );

    if (!editorialValida) {

      return 'La editorial seleccionada no está disponible.';

    }

    // Validar tipo

    if (this.tipoFormulario === null) {

      return 'Debe seleccionar un tipo de texto.';

    }

    const tipoSeleccionado = this.tiposActivos.find(
      tipo => tipo.codtipo === this.tipoFormulario
    );

    if (!tipoSeleccionado) {

      return 'El tipo seleccionado no está disponible.';

    }

    // Validar resumen

    if (this.resumenFormulario.trim().length > 1000) {

      return 'El resumen no debe superar los 1000 caracteres.';

    }

    // Validar autores

    if (this.autoresSeleccionados.length === 0) {

      return 'Debe seleccionar al menos un autor.';

    }

    const autoresValidos =
      this.autoresSeleccionados.every(
        seleccionado =>
          this.autoresActivos.some(
            autor => autor.coda === seleccionado.coda
          )
      );

    if (!autoresValidos) {

      return 'Uno o más autores seleccionados no están disponibles.';

    }

    // Validar autores duplicados

    const codigosAutores =
      this.autoresSeleccionados.map(
        autor => autor.coda
      );

    const autoresUnicos = new Set(codigosAutores);

    if (
      autoresUnicos.size !== codigosAutores.length
    ) {

      return 'No se permiten autores duplicados.';

    }

    // Validar documento digital

    if (tipoSeleccionado.sw === 1) {

      const conservarDocumento =
        this.modoFormulario === 'modificar' &&
        this.tipoFormulario ===
          this.tipoDocumentoExistente &&
        !!this.documentoExistente;

      if (
        !this.archivoDocumento &&
        !conservarDocumento
      ) {

        return 'Debe seleccionar un documento digital.';

      }

      if (this.archivoDocumento) {

        const errorDocumento =
          this.validarDocumento(
            this.archivoDocumento
          );

        if (errorDocumento) {

          return errorDocumento;

        }

      }

    } else if (this.archivoDocumento !== null) {

      return 'El tipo seleccionado no admite documentos digitales.';

    }

    // Formulario válido

    return '';

  }

  // =====================================
  // B-10.1: SOLICITAR GUARDADO
  // =====================================

  solicitarGuardar(): void {

    if (
      this.procesando ||
      this.cargandoCatalogos ||
      this.mostrarConfirmacion
    ) {

      return;

    }

    this.mensajeErrorFormulario = '';

    if (this.mensajeErrorCatalogos) {

      this.mensajeErrorFormulario =
        'No se pudieron cargar los catálogos.';

      return;

    }

    this.mensajeErrorFormulario =
      this.validarFormulario();

    if (this.mensajeErrorFormulario) {

      return;

    }

    this.mostrarConfirmacion = true;

  }

  // =====================================
  // B-5: CANCELAR CONFIRMACIÓN
  // =====================================

  cancelarConfirmacion(): void {

    if (this.procesando) {

      return;

    }

    this.mostrarConfirmacion = false;

  }

  // =====================================
  // B-10.1: CONFIRMAR Y GUARDAR TEXTO
  // =====================================

  confirmarGuardar(): void {

    if (
      this.procesando ||
      !this.mostrarConfirmacion
    ) {

      return;

    }

    this.mostrarConfirmacion = false;

    // Validar nuevamente

    this.mensajeErrorFormulario =
      this.validarFormulario();

    if (this.mensajeErrorFormulario) {

      return;

    }

    // Construir datos

    const datos = this.construirDatosTexto();

    const archivo = this.archivoDocumento;

    // Iniciar procesamiento

    this.procesando = true;

    this.mensajeErrorFormulario = '';

    this.mensajeExito = '';

    // Determinar operación

    const modificando =
      this.modoFormulario === 'modificar';

    if (
      modificando &&
      this.codigoTextoModificar === null
    ) {

      this.procesando = false;

      this.mensajeErrorFormulario =
        'No se encontró el código del texto.';

      return;

    }

    // Enviar al backend

    const solicitud = modificando

      ? this.textoService.modificarTexto(
          this.codigoTextoModificar!,
          datos,
          archivo
        )

      : this.textoService.guardarTexto(
          datos,
          archivo
        );

    this.consultaGuardado =
      solicitud.subscribe({

        next: (textoGuardado) => {

          this.procesando = false;

          this.cerrarFormulario();

          this.mensajeExito =

          (modificando
            ? 'Texto modificado correctamente: '
            : 'Texto adicionado correctamente: ')

          + textoGuardado.titulo;

          this.paginaActual = 1;

          this.cargarTextos();

        },

        error: (error) => {

          this.procesando = false;

          if (
            error.status === 413
          ) {

            this.mensajeErrorFormulario =
              'El documento no debe superar los 50 MB.';

          } else if (
            error.status === 401 ||
            error.status === 403
          ) {

            this.mensajeErrorFormulario =
              'La solicitud fue rechazada. Verifique su sesión y permisos.';

          } else if (
            error.status === 0
          ) {

            this.mensajeErrorFormulario =
              'No se pudo establecer comunicación con el servidor.';

          } else {

            this.mensajeErrorFormulario =
            error.error?.mensaje ||
            (modificando
              ? 'No se pudo modificar el texto.'
              : 'No se pudo adicionar el texto.');

          }

        }

      });

  }

  // =====================================
  // B-10.2: ABRIR FORMULARIO DE MODIFICACIÓN
  // =====================================

  abrirModificar(texto: Texto): void {

    if (
      texto.estado !== 1 ||
      this.procesando ||
      this.cargandoTexto ||
      this.cargandoCatalogos
    ) {
      return;
    }

    this.limpiarFormulario();

    this.mensajeExito = '';
    this.mensajeError = '';

    this.cargandoTexto = true;

    this.consultaDetalle?.unsubscribe();

    this.consultaDetalle = forkJoin({

      texto: this.textoService.obtenerTexto(
        texto.codt
      ),

      areas: this.areaService.obtenerAreas(),

      editoriales:
        this.editorialService.obtenerEditoriales(),

      tipos: this.tipoService.obtenerTipos(),

      autores: this.autorService.obtenerAutores()

    }).subscribe({

      next: (respuesta) => {

        this.areas = respuesta.areas;
        this.editoriales = respuesta.editoriales;
        this.tipos = respuesta.tipos;
        this.autores = respuesta.autores;

        this.cargandoTexto = false;
        this.mensajeErrorCatalogos = '';

        const datos = respuesta.texto;

        if (datos.estado !== 1) {

          this.mensajeError =
            'No se puede modificar un texto dado de baja.';

          this.cargarTextos();

          return;
        }

        this.modoFormulario = 'modificar';

        this.codigoTextoModificar = datos.codt;

        // Cargar datos generales

        this.tituloFormulario = datos.titulo;

        this.isbnFormulario = datos.isbn ?? '';

        this.edicionFormulario = datos.edicion;

        this.fechaPubFormulario =
          datos.fechapub ?? '';

        this.areaFormulario = datos.coda;

        this.editorialFormulario = datos.code;

        this.resumenFormulario =
          datos.resumen ?? '';

        // Cargar autores asociados

        this.autoresSeleccionados =
          datos.autores.map(autor => {

            return this.autores.find(
              a => a.coda === autor.coda
            ) ?? {

              coda: autor.coda,
              nombre: autor.nombre,
              ap: autor.ap,
              am: autor.am,
              genero: null,
              estado: 0

            };

          });

        // Cargar tipo asociado

        const tipo = datos.tipos[0];

        this.tipoFormulario =
          tipo?.codtipo ?? null;

        // Cargar documento existente

        if (tipo?.sw === 1 && tipo.docum) {

          this.documentoExistente = tipo.docum;

          this.tipoDocumentoExistente =
            tipo.codtipo;

        }

        this.mostrarFormulario = true;

      },

      error: (error) => {

        this.cargandoTexto = false;

        this.mensajeError =
          error.error?.mensaje ||
          'No se pudieron cargar los datos del texto.';

      }

    });

  }

  // =====================================
  // B-10.3: SOLICITAR ELIMINACIÓN
  // =====================================

  solicitarEliminar(texto: Texto): void {

    if (
      texto.estado !== 1 ||
      this.procesando ||
      this.cargandoTexto
    ) {
      return;
    }

    this.mensajeExito = '';
    this.mensajeError = '';

    this.textoEliminar = texto;

  }

  // =====================================
  // B-10.3: CANCELAR ELIMINACIÓN
  // =====================================

  cancelarEliminar(): void {

    if (this.procesando) {
      return;
    }

    this.textoEliminar = null;

  }

  // =====================================
  // B-10.3: CONFIRMAR ELIMINACIÓN
  // =====================================

  confirmarEliminar(): void {

    if (
      this.procesando ||
      this.textoEliminar === null
    ) {
      return;
    }

    const texto = this.textoEliminar;

    this.procesando = true;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.consultaGuardado =
      this.textoService.eliminarTexto(
        texto.codt
      ).subscribe({

        next: (respuesta) => {

          this.procesando = false;

          this.textoEliminar = null;

          this.mensajeExito =
            respuesta.mensaje;

          this.cargarTextos();

        },

        error: (error) => {

          this.procesando = false;

          this.textoEliminar = null;

          this.mensajeError =
            error.error?.mensaje ||
            'No se pudo dar de baja el texto.';

        }

      });

  }

  // =====================================
  // B-10.4: SOLICITAR HABILITACIÓN
  // =====================================

  solicitarHabilitar(texto: Texto): void {

    if (
      texto.estado !== 0 ||
      this.procesando ||
      this.cargandoTexto
    ) {
      return;
    }

    this.mensajeExito = '';
    this.mensajeError = '';

    this.textoHabilitar = texto;

  }

  // =====================================
  // B-10.4: CANCELAR HABILITACIÓN
  // =====================================

  cancelarHabilitar(): void {

    if (this.procesando) {
      return;
    }

    this.textoHabilitar = null;

  }

  // =====================================
  // B-10.4: CONFIRMAR HABILITACIÓN
  // =====================================

  confirmarHabilitar(): void {

    if (
      this.procesando ||
      this.textoHabilitar === null
    ) {
      return;
    }

    const texto = this.textoHabilitar;

    this.procesando = true;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.consultaGuardado =
      this.textoService.habilitarTexto(
        texto.codt
      ).subscribe({

        next: (respuesta) => {

          this.procesando = false;

          this.textoHabilitar = null;

          this.mensajeExito =
            respuesta.mensaje;

          this.cargarTextos();

        },

        error: (error) => {

          this.procesando = false;

          this.textoHabilitar = null;

          this.mensajeError =
            error.error?.mensaje ||
            'No se pudo habilitar el texto.';

        }

      });

  }

  // =====================================
  // B-10.1: ABRIR FORMULARIO
  // =====================================

  abrirFormulario(): void {

    this.mensajeExito = '';

    this.limpiarFormulario();

    this.mostrarFormulario = true;

    this.cargarCatalogos();

  }

  // =====================================
  // VALIDAR DOCUMENTO DIGITAL
  // =====================================

  private validarDocumento(archivo: File): string {

    if (archivo.size === 0) {

      return 'El documento no puede estar vacío.';

    }

    if (
      archivo.size > this.tamanioMaximoDocumento
    ) {

      return 'El documento no debe superar los 50 MB.';

    }

    const nombre = archivo.name.toLowerCase();

    const extensionPermitida =
      nombre.endsWith('.pdf') ||
      nombre.endsWith('.docx') ||
      nombre.endsWith('.txt');

    if (!extensionPermitida) {

      return 'Solo se permiten documentos PDF, DOCX y TXT.';

    }

    return '';

  }

  // =====================================
  // SELECCIONAR ARCHIVO DIGITAL
  // =====================================

  seleccionarArchivoDocumento(evento: Event): void {

    const entrada =
      evento.target as HTMLInputElement;

    const archivo =
      entrada.files?.[0] ?? null;

    if (!archivo) {
      return;
    }

    this.mensajeErrorDocumento =
      this.validarDocumento(archivo);

    if (this.mensajeErrorDocumento) {

      this.archivoDocumentoTemporal = null;

      entrada.value = '';

      return;

    }

    this.archivoDocumentoTemporal = archivo;

    entrada.value = '';

  }

  // =====================================
  // ACEPTAR DOCUMENTO DIGITAL
  // =====================================

  aceptarDocumento(): void {

    if (this.tipoPendiente === null) {
      return;
    }

    const conservarDocumento =
      this.modoFormulario === 'modificar' &&
      this.tipoPendiente ===
        this.tipoDocumentoExistente &&
      !!this.documentoExistente;

    // Verificar que exista un documento

    if (
      !this.archivoDocumentoTemporal &&
      !conservarDocumento
    ) {

      this.mensajeErrorDocumento =
        'Debe seleccionar un documento digital.';

      return;

    }

    // Validar nuevo archivo si corresponde

    if (this.archivoDocumentoTemporal) {

      this.mensajeErrorDocumento =
        this.validarDocumento(
          this.archivoDocumentoTemporal
        );

      if (this.mensajeErrorDocumento) {
        return;
      }

    }

    this.tipoFormulario = this.tipoPendiente;

    this.archivoDocumento =
      this.archivoDocumentoTemporal;

    this.mensajeErrorFormulario = '';

    this.cerrarSelectorDocumento();

  }

  // =====================================
  // CERRAR SELECTOR DE DOCUMENTO
  // =====================================

  cerrarSelectorDocumento(): void {

    this.mostrarSelectorDocumento = false;

    this.archivoDocumentoTemporal = null;

    this.tipoPendiente = null;

    this.mensajeErrorDocumento = '';

  }

  // =====================================
  // B-10.1: CERRAR FORMULARIO
  // =====================================

  cerrarFormulario(): void {

    if (this.procesando) {
      return;
    }

    this.mostrarFormulario = false;

    this.limpiarFormulario();

  }

  // =====================================
  // LIMPIAR FORMULARIO
  // =====================================

  private limpiarFormulario(): void {

    this.mostrarConfirmacion = false;

    this.modoFormulario = 'adicionar';
    this.codigoTextoModificar = null;
    this.documentoExistente = '';
    this.tipoDocumentoExistente = null;
    this.tituloFormulario = '';

    this.tituloFormulario = '';
    this.isbnFormulario = '';
    this.edicionFormulario = null;
    this.fechaPubFormulario = '';
    this.areaFormulario = null;
    this.editorialFormulario = null;
    this.tipoFormulario = null;
    this.resumenFormulario = '';

    this.autoresSeleccionados = [];

    this.mostrarSelectorAutores = false;
    this.busquedaAutor = '';

    this.archivoDocumento = null;

    this.cerrarSelectorDocumento();

    this.mensajeErrorFormulario = '';

  }

  
}