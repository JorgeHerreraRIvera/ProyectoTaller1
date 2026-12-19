import { Component, inject } from '@angular/core';

import {
  IonHeader,
  IonToolbar,
  IonTitle,
  IonContent,
  IonButton,
  IonIcon,
  IonButtons,
  IonSpinner,
  IonRefresher,
  IonRefresherContent
} from '@ionic/angular/standalone';

import { NavController } from '@ionic/angular';

import { addIcons } from 'ionicons';

import {
  libraryOutline,
  personCircleOutline,
  logOutOutline,
  bookOutline,
  chevronDownOutline,
  chevronUpOutline,
  refreshOutline,
  alertCircleOutline
} from 'ionicons/icons';

import { finalize, Subscription } from 'rxjs';

import { AuthService } from '../core/services/auth.service';

import { PrestamoService } from '../core/services/prestamo.service';

import { Prestamo } from '../core/models/prestamo.model';

@Component({
  selector: 'app-home',
  templateUrl: 'home.page.html',
  styleUrls: ['home.page.scss'],
  standalone: true,
  imports: [
    IonHeader,
    IonToolbar,
    IonTitle,
    IonContent,
    IonButton,
    IonIcon,
    IonButtons,
    IonSpinner,
    IonRefresher,
    IonRefresherContent
  ]
})
export class HomePage {

  private authService = inject(AuthService);

  private prestamoService = inject(PrestamoService);

  private navController = inject(NavController);

  private consulta?: Subscription;

  nombreCompleto: string = '';

  usuario: string = '';

  prestamos: Prestamo[] = [];

  prestamoAbierto: number | null = null;

  cargando: boolean = false;

  mensajeError: string = '';

  constructor() {

    addIcons({
      libraryOutline,
      personCircleOutline,
      logOutOutline,
      bookOutline,
      chevronDownOutline,
      chevronUpOutline,
      refreshOutline,
      alertCircleOutline
    });

  }

  ionViewWillEnter(): void {

    const sesion = this.authService.obtenerUsuario();

    if (!sesion?.jwt) {

      this.navController.navigateRoot('/login');

      return;

    }

    this.nombreCompleto =
      sesion.user || 'Usuario';

    this.usuario =
      sesion.username || sesion.login || '';

    this.prestamos = [];

    this.prestamoAbierto = null;

    this.cargarPrestamos();

  }

  cargarPrestamos(alFinalizar?: () => void): void {

    if (this.cargando) {

      alFinalizar?.();

      return;

    }

    this.cargando = true;

    this.mensajeError = '';

    this.consulta = this.prestamoService
      .obtenerMisPrestamos()
      .pipe(
        finalize(() => {

          this.cargando = false;

          alFinalizar?.();

        })
      )
      .subscribe({

        next: (respuesta) => {

          this.prestamos = respuesta;

          if (!this.prestamos.some(
            p => p.codp === this.prestamoAbierto
          )) {

            this.prestamoAbierto = null;

          }

        },

        error: (error) => {

          this.prestamos = [];

          this.prestamoAbierto = null;

          if (error.status === 401) {

            this.desconectar();

            return;

          }

          if (error.status === 0) {

            this.mensajeError =
              'No se pudo conectar con el servidor.';

          } else if (
            typeof error.error?.mensaje === 'string' &&
            error.error.mensaje.trim()
          ) {

            this.mensajeError =
              error.error.mensaje;

          } else if (
            typeof error.error?.message === 'string' &&
            error.error.message.trim()
          ) {

            this.mensajeError =
              error.error.message;

          } else if (error.status === 403) {

            this.mensajeError =
              'No tiene autorización para consultar los préstamos.';

          } else {

            this.mensajeError =
              'No se pudieron cargar los préstamos.';

          }

        }

      });

  }

  actualizar(evento: Event): void {

    const refresher = evento.target as
      HTMLIonRefresherElement;

    this.cargarPrestamos(() => {

      refresher.complete();

    });

  }

  desplegarPrestamo(codp: number): void {

    this.prestamoAbierto =
      this.prestamoAbierto === codp
        ? null
        : codp;

  }

  formatearFecha(fecha: string): string {

    if (!fecha) {

      return '-';

    }

    const partes = fecha.split('-');

    if (partes.length !== 3) {

      return fecha;

    }

    return `${partes[2]}/${partes[1]}/${partes[0]}`;

  }

  ionViewWillLeave(): void {

    this.consulta?.unsubscribe();

    this.prestamos = [];

    this.prestamoAbierto = null;

  }

  desconectar(): void {

    this.consulta?.unsubscribe();

    this.authService.logout();

    this.nombreCompleto = '';

    this.usuario = '';

    this.prestamos = [];

    this.prestamoAbierto = null;

    this.navController.navigateRoot('/login');

  }

}