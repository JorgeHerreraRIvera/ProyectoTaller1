import {
  Component,
  Input,
  OnInit,
  OnDestroy,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';

import {
  AsignacionItem,
  TipoAsignacion
} from '../../../core/models/asignacion.model';

import {
  AsignacionService
} from '../../../core/services/asignacion';

@Component({
  selector: 'app-asignacion-listas',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './asignacion-listas.html',
  styleUrl: './asignacion-listas.css'
})
export class AsignacionListas
  implements OnInit, OnDestroy {

  @Input({ required: true })
  modo!: TipoAsignacion;

  private servicio = inject(AsignacionService);

  listaIzquierda: AsignacionItem[] = [];
  listaDerecha: AsignacionItem[] = [];

  seleccionado: AsignacionItem | null = null;

  // FILTROS

  filtroIzquierda = '';
  filtroIzquierdaAplicado = '';

  filtroDerecha = '';
  filtroDerechaAplicado = '';

  // 0 = No asignados
  // 1 = Si asignados
  // 2 = Todos

  tipoAsignacion = 2;

  // PAGINACION

  readonly tamanioPagina = 10;

  paginaIzquierda = 1;
  paginaDerecha = 1;

  // ESTADOS

  cargandoIzquierda = false;
  cargandoDerecha = false;
  procesando = false;

  mensajeError = '';
  mensajeExito = '';

  private consultaIzquierda?: Subscription;
  private consultaDerecha?: Subscription;
  private operacion?: Subscription;

  // ==========================================
  // TITULOS SEGUN EL MODULO
  // ==========================================

  get titulo(): string {

    return this.modo === 'menus'
      ? 'Asignación de Menús a Rol'
      : 'Asignación de Roles a Usuario';
  }

  get tituloIzquierda(): string {

    return this.modo === 'menus'
      ? 'Lista de Roles'
      : 'Lista de Usuarios';
  }

  get tituloDerecha(): string {

    return this.modo === 'menus'
      ? 'Lista de Menús'
      : 'Lista de Roles';
  }

  get placeholderIzquierda(): string {

    return this.modo === 'menus'
      ? 'Nombre del rol'
      : 'Nombre o apellidos';
  }

  get placeholderDerecha(): string {

    return this.modo === 'menus'
      ? 'Nombre del menú'
      : 'Nombre del rol';
  }

  get mensajeSeleccion(): string {

    return this.modo === 'menus'
      ? 'Seleccione un rol.'
      : 'Seleccione un usuario.';
  }

  // ==========================================
  // INICIALIZACION
  // ==========================================

  ngOnInit(): void {

    this.cargarIzquierda();
  }

  ngOnDestroy(): void {

    this.consultaIzquierda?.unsubscribe();
    this.consultaDerecha?.unsubscribe();
    this.operacion?.unsubscribe();
  }

  // ==========================================
  // CARGAR LISTA IZQUIERDA
  // ==========================================

  cargarIzquierda(): void {

    this.consultaIzquierda?.unsubscribe();

    this.cargandoIzquierda = true;

    const solicitud = this.modo === 'menus'

      ? this.servicio.listarRoles()

      : this.servicio.listarUsuarios();

    this.consultaIzquierda =
      solicitud.subscribe({

        next: respuesta => {

          this.listaIzquierda = respuesta;

          this.cargandoIzquierda = false;

          this.paginaIzquierda = Math.min(
            this.paginaIzquierda,
            Math.max(1, this.totalPaginasIzquierda)
          );
        },

        error: error => {

          this.listaIzquierda = [];

          this.cargandoIzquierda = false;

          this.mensajeError =
            this.obtenerMensajeError(
              error,
              'No se pudo cargar la lista.'
            );
        }
      });
  }

  seleccionar(item: AsignacionItem): void {

    if (this.procesando) {
      return;
    }

    this.seleccionado = item;

    this.paginaDerecha = 1;

    this.mensajeError = '';
    this.mensajeExito = '';

    this.cargarDerecha();
  }

  private limpiarSeleccion(): void {

    this.consultaDerecha?.unsubscribe();

    this.seleccionado = null;

    this.listaDerecha = [];

    this.paginaDerecha = 1;

    this.cargandoDerecha = false;
  }

  // ==========================================
  // CARGAR LISTA DERECHA
  // ==========================================

  cargarDerecha(): void {

    this.consultaDerecha?.unsubscribe();

    if (!this.seleccionado) {
      return;
    }

    this.cargandoDerecha = true;

    this.listaDerecha = [];

    const codigo = this.seleccionado.codigo;

    const solicitud = this.modo === 'menus'

      ? this.servicio.listarMenus(codigo)

      : this.servicio.listarRolesUsuario(codigo);

    this.consultaDerecha =
      solicitud.subscribe({

        next: respuesta => {

          this.listaDerecha = respuesta;

          this.cargandoDerecha = false;

          this.paginaDerecha = Math.min(
            this.paginaDerecha,
            Math.max(1, this.totalPaginasDerecha)
          );
        },

        error: error => {

          this.listaDerecha = [];

          this.cargandoDerecha = false;

          this.mensajeError =
            this.obtenerMensajeError(
              error,
              'No se pudieron cargar las asignaciones.'
            );
        }
      });
  }

  // ==========================================
  // FILTROS
  // ==========================================

  buscarIzquierda(): void {

    if (this.procesando) {
      return;
    }

    this.filtroIzquierdaAplicado =
      this.filtroIzquierda.trim();

    this.paginaIzquierda = 1;

    this.limpiarSeleccion();

    this.mensajeError = '';
    this.mensajeExito = '';
  }

  buscarDerecha(): void {

    if (this.procesando) {
      return;
    }

    this.filtroDerechaAplicado =
      this.filtroDerecha.trim();

    this.paginaDerecha = 1;
  }

  cambiarTipoAsignacion(): void {

    this.paginaDerecha = 1;
  }

  private normalizar(valor: string): string {

    return valor
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
  }

  get izquierdaFiltrada(): AsignacionItem[] {

    const filtro = this.normalizar(
      this.filtroIzquierdaAplicado
    );

    return this.listaIzquierda.filter(item =>

      this.normalizar(item.nombre)
        .includes(filtro)

    );
  }

  get derechaFiltrada(): AsignacionItem[] {

    const filtro = this.normalizar(
      this.filtroDerechaAplicado
    );

    return this.listaDerecha.filter(item => {

      const coincideNombre =
        this.normalizar(item.nombre)
          .includes(filtro);

      const coincideAsignacion =

        this.tipoAsignacion === 2 ||

        (
          this.tipoAsignacion === 1 &&
          item.asignado
        ) ||

        (
          this.tipoAsignacion === 0 &&
          !item.asignado
        );

      return coincideNombre &&
             coincideAsignacion;
    });
  }

  // ==========================================
  // ASIGNAR O QUITAR
  // ==========================================

  cambiarAsignacion(
    item: AsignacionItem,
    evento: Event
  ): void {

    const checkbox =
      evento.target as HTMLInputElement;

    const nuevoEstado = checkbox.checked;

    if (
      !this.seleccionado ||
      this.procesando ||
      this.cargandoDerecha
    ) {

      checkbox.checked = item.asignado;

      return;
    }

    const codigoPrincipal =
      this.seleccionado.codigo;

    const estadoAnterior = item.asignado;

    this.procesando = true;

    this.mensajeError = '';
    this.mensajeExito = '';

    const solicitud = this.modo === 'menus'

      ? this.servicio.cambiarMenu(
          codigoPrincipal,
          item.codigo,
          nuevoEstado
        )

      : this.servicio.cambiarRol(
          codigoPrincipal,
          item.codigo,
          nuevoEstado
        );

    this.operacion = solicitud.subscribe({

      next: respuesta => {

        item.asignado = nuevoEstado;

        this.procesando = false;

        this.mensajeExito = respuesta.mensaje;

        this.cargarDerecha();
      },

      error: error => {

        item.asignado = estadoAnterior;

        checkbox.checked = estadoAnterior;

        this.procesando = false;

        this.mensajeError =
          this.obtenerMensajeError(
            error,
            'No se pudo modificar la asignación.'
          );

        this.cargarDerecha();
      }
    });
  }

  // ==========================================
  // PAGINACION IZQUIERDA
  // ==========================================

  get totalPaginasIzquierda(): number {

    return Math.ceil(
      this.izquierdaFiltrada.length /
      this.tamanioPagina
    );
  }

  get izquierdaVisible(): AsignacionItem[] {

    const inicio =
      (this.paginaIzquierda - 1) *
      this.tamanioPagina;

    return this.izquierdaFiltrada.slice(
      inicio,
      inicio + this.tamanioPagina
    );
  }

  get paginasIzquierda(): number[] {

    return this.generarPaginas(
      this.paginaIzquierda,
      this.totalPaginasIzquierda
    );
  }

  irPaginaIzquierda(pagina: number): void {

    if (
      pagina < 1 ||
      pagina > this.totalPaginasIzquierda ||
      pagina === this.paginaIzquierda ||
      this.procesando ||
      this.cargandoIzquierda
    ) {
      return;
    }

    this.paginaIzquierda = pagina;

    this.limpiarSeleccion();
  }

  // ==========================================
  // PAGINACION DERECHA
  // ==========================================

  get totalPaginasDerecha(): number {

    return Math.ceil(
      this.derechaFiltrada.length /
      this.tamanioPagina
    );
  }

  get derechaVisible(): AsignacionItem[] {

    const inicio =
      (this.paginaDerecha - 1) *
      this.tamanioPagina;

    return this.derechaFiltrada.slice(
      inicio,
      inicio + this.tamanioPagina
    );
  }

  get paginasDerecha(): number[] {

    return this.generarPaginas(
      this.paginaDerecha,
      this.totalPaginasDerecha
    );
  }

  irPaginaDerecha(pagina: number): void {

    if (
      pagina < 1 ||
      pagina > this.totalPaginasDerecha ||
      pagina === this.paginaDerecha ||
      this.procesando ||
      this.cargandoDerecha
    ) {
      return;
    }

    this.paginaDerecha = pagina;
  }

  private generarPaginas(
    actual: number,
    total: number
  ): number[] {

    if (total === 0) {
      return [];
    }

    const inicio = Math.max(
      1,
      Math.min(actual - 2, total - 4)
    );

    const fin = Math.min(
      total,
      inicio + 4
    );

    return Array.from(
      { length: fin - inicio + 1 },
      (_, i) => inicio + i
    );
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