import {
  Component,
  OnInit,
  OnDestroy,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { Subscription } from 'rxjs';

import {
  Digital,
  DigitalCatalogo,
  DigitalFiltros
} from '../../core/models/digital.model';

import {
  DigitalService
} from '../../core/services/digital';

@Component({
  selector: 'app-busqueda-digital',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './busqueda-digital.html',
  styleUrl: './busqueda-digital.css'
})
export class BusquedaDigital
  implements OnInit, OnDestroy {

  private digitalService =
    inject(DigitalService);

  private router = inject(Router);

  // ==========================================
  // CATALOGOS
  // ==========================================

  areas: DigitalCatalogo[] = [];

  editoriales: DigitalCatalogo[] = [];

  tipos: DigitalCatalogo[] = [];

  // ==========================================
  // FILTROS
  // ==========================================

  titulo = '';

  autor = '';

  coda: number | null = null;

  code: number | null = null;

  codtipo: number | null = null;

  private filtrosAplicados: DigitalFiltros = {

    titulo: '',
    autor: '',
    coda: null,
    code: null,
    codtipo: null,
    pagina: 0

  };

  // ==========================================
  // RESULTADOS
  // ==========================================

  resultados: Digital[] = [];

  paginaActual = 1;

  totalPaginas = 0;

  totalElementos = 0;

  tamanioPagina = 10;

  cargando = false;

  mensajeError = '';

  mensajeCatalogos = '';

  private consulta?: Subscription;

  private consultaCatalogos?: Subscription;

  // ==========================================
  // INICIALIZACION
  // ==========================================

  ngOnInit(): void {

    this.cargarCatalogos();

    this.buscar();
  }

  ngOnDestroy(): void {

    this.consulta?.unsubscribe();

    this.consultaCatalogos?.unsubscribe();
  }

  // ==========================================
  // CARGAR CATALOGOS
  // ==========================================

  cargarCatalogos(): void {

    this.consultaCatalogos?.unsubscribe();

    this.mensajeCatalogos = '';

    this.consultaCatalogos =
      this.digitalService
        .obtenerCatalogos()
        .subscribe({

          next: respuesta => {

            this.areas = respuesta.areas;

            this.editoriales = respuesta.editoriales;

            this.tipos = respuesta.tipos;

          },

          error: error => {

            this.mensajeCatalogos =
              this.obtenerMensajeError(
                error,
                'No se pudieron cargar los catálogos.'
              );

          }

        });
  }

  // ==========================================
  // APLICAR FILTROS
  // ==========================================

  buscar(): void {

    this.paginaActual = 1;

    this.filtrosAplicados = {

      titulo: this.titulo.trim(),

      autor: this.autor.trim(),

      coda: this.coda,

      code: this.code,

      codtipo: this.codtipo,

      pagina: 0

    };

    this.cargarResultados();
  }

  // ==========================================
  // CARGAR RESULTADOS
  // ==========================================

  cargarResultados(): void {

    this.consulta?.unsubscribe();
    this.cargando = true;
    this.mensajeError = '';

    this.consulta =
      this.digitalService.buscarDigitales({

        ...this.filtrosAplicados,

        pagina: this.paginaActual - 1

      }).subscribe({

        next: respuesta => {

          this.resultados = respuesta.contenido;

          this.totalPaginas = respuesta.totalPaginas;

          this.totalElementos = respuesta.totalElementos;

          this.tamanioPagina = respuesta.tamanioPagina;

          this.cargando = false;

          if (
            this.paginaActual >
            Math.max(1, this.totalPaginas)
          ) {

            this.paginaActual =
              Math.max(1, this.totalPaginas);

            this.cargarResultados();
          }

        },

        error: error => {

          this.resultados = [];

          this.totalPaginas = 0;

          this.totalElementos = 0;

          this.cargando = false;

          this.mensajeError =
            this.obtenerMensajeError(
              error,
              'No se pudo realizar la búsqueda.'
            );

        }

      });
  }

  // ==========================================
  // LIMPIAR FILTROS
  // ==========================================

  limpiarFiltros(): void {

    this.titulo = '';

    this.autor = '';

    this.coda = null;

    this.code = null;

    this.codtipo = null;

    this.buscar();
  }

  // ==========================================
  // B-20.1: VISUALIZAR DOCUMENTO
  // ==========================================

  visualizar(documento: Digital): void {

    this.router.navigate([

      '/visor-digital',

      documento.codt,

      documento.codtipo

    ]);
  }

  // ==========================================
  // PAGINACION
  // ==========================================

  get paginas(): number[] {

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

      this.cargando

    ) {

      return;
    }

    this.paginaActual = pagina;

    this.cargarResultados();
  }

  private obtenerMensajeError(
    error: any,
    mensaje: string
  ): string {

    const mensajeBackend = error?.error?.mensaje;

    if (
      typeof mensajeBackend === 'string' &&
      mensajeBackend.trim() !== ''
    ) {
      return mensajeBackend;
    }

    if (error?.status === 0) {
      return 'No se pudo establecer conexión con el servidor.';
    }

    if (
      error?.status === 401 ||
      error?.status === 403
    ) {
      return 'No tiene autorización para realizar esta operación.';
    }

    return mensaje;
  }

}