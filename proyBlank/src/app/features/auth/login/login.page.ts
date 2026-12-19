import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

import {
  IonContent,
  IonButton,
  IonInput,
  IonIcon,
  IonSpinner
} from '@ionic/angular/standalone';

import { NavController } from '@ionic/angular';
import { addIcons } from 'ionicons';

import {
  libraryOutline,
  personOutline,
  lockClosedOutline,
  eyeOutline,
  eyeOffOutline
} from 'ionicons/icons';

import { finalize } from 'rxjs';

import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.page.html',
  styleUrls: ['./login.page.scss'],
  standalone: true,
  imports: [
    FormsModule,
    IonContent,
    IonButton,
    IonInput,
    IonIcon,
    IonSpinner
  ]
})
export class LoginPage {

  private authService = inject(AuthService);

  private navController = inject(NavController);

  login: string = '';

  password: string = '';

  mostrarPassword: boolean = false;

  cargando: boolean = false;

  mensajeError: string = '';

  constructor() {

    addIcons({
      libraryOutline,
      personOutline,
      lockClosedOutline,
      eyeOutline,
      eyeOffOutline
    });

  }

  alternarPassword(): void {

    this.mostrarPassword = !this.mostrarPassword;

  }

  conectar(): void {

    if (this.cargando) {
      return;
    }

    this.mensajeError = '';

    if (!this.login.trim() || !this.password.trim()) {

      this.mensajeError =
        'Ingrese su usuario y contraseña.';

      return;

    }

    this.cargando = true;

    this.authService.login({

      login: this.login.trim(),

      password: this.password

    }).pipe(

      finalize(() => {

        this.cargando = false;

      })

    ).subscribe({

      next: respuesta => {

        if (respuesta.status && respuesta.jwt) {

          this.password = '';

          this.navController.navigateRoot('/home');

        } else {

          this.mensajeError =
            respuesta.message || 'No se pudo iniciar sesión.';

        }

      },

      error: (error: HttpErrorResponse) => {

        if (error.status === 0) {

          this.mensajeError =
            'No se pudo establecer conexión con el servidor.';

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

        } else if (error.status === 401) {

          this.mensajeError =
            'Usuario o contraseña incorrectos.';

        } else if (error.status === 403) {

          this.mensajeError =
            'Acceso denegado.';

        } else {

          this.mensajeError =
            'Ocurrió un error al iniciar sesión.';

        }

      }

    });

  }

}