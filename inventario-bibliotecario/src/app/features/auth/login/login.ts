import { Component, inject, output} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {

  private authService = inject(AuthService);
  cerrarLogin = output<void>();

  login = '';
  password = '';

  error = '';

  iniciarSesion(): void {

    this.error = '';

    if (!this.login.trim() || !this.password.trim()) {

      this.error = 'Debe ingresar usuario y contraseña.';
      console.warn('Login incompleto.');
      return;
    }

    this.authService.login({
      login: this.login,
      password: this.password
    }).subscribe({

      next: (respuesta) => {

        console.log('Respuesta procesada correctamente.');
//////
      if (respuesta.status) {

        console.log(
          'Usuario autenticado correctamente:',
          respuesta.login
        );

        this.cerrarLogin.emit();
      } else {

          this.error = respuesta.message;
          console.error('Error de autenticación:', respuesta.message);
        }
      },

      error: (error) => {

        console.error('Error recibido del Backend:', error);

        if (error.status === 404) {

          this.error = 'Usuario no encontrado.';
          console.error(
            'Excepción: el usuario no existe en la BBDD.'
          );

        } else if (error.status === 401) {

          this.error = 'Usuario o contraseña incorrectos.';
          console.error(
            'Excepción de autenticación: contraseña incorrecta.'
          );

        } else {

          this.error = 'No se pudo conectar con el servidor.';
          console.error(
            'Error inesperado:',
            error
          );
        }
      }
    });
  }

  cancelar(): void {

    this.error = '';
    this.login = '';
    this.password = '';

    console.log('Cancelando inicio de sesión.');

    this.cerrarLogin.emit();
  }
}