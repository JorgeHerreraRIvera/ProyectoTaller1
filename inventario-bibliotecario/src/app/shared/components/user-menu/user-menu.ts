import { Component, inject, output, OnInit, OnDestroy } from '@angular/core';

import { Login } from '../../../features/auth/login/login';
import { AuthService } from '../../../features/auth/auth.service';

import { PersonaService } from '../../../core/services/persona';

@Component({
  selector: 'app-user-menu',
  imports: [Login],
  templateUrl: './user-menu.html',
  styleUrl: './user-menu.css'
})

export class UserMenu implements OnInit, OnDestroy {

  private authService = inject(AuthService);
  private personaService = inject(PersonaService);

  estadoSesionCambiado = output<boolean>();

  mostrarVentana = false;
  mostrarLogin = false;
  mostrarModificarFoto = false;

  
  // B-3.2: Fotografía seleccionada
  archivoFoto: File | null = null;
  nombreArchivoFoto = '';

  mostrarMensajeFoto = false;
  tituloMensajeFoto = '';
  textoMensajeFoto = '';
  guardandoFoto = false;

    
  fotoUsuarioUrl: string | null = null;

  ngOnInit(): void {
    this.cargarFotoUsuario();
  }

  ngOnDestroy(): void {
    this.liberarFotoUsuario();
  }

  liberarFotoUsuario(): void {
    if (this.fotoUsuarioUrl) {
      URL.revokeObjectURL(this.fotoUsuarioUrl);
      this.fotoUsuarioUrl = null;
    }
  }

  cargarFotoUsuario(): void {

    this.liberarFotoUsuario();

    const ruta = this.authService.getFoto();

    if (!this.conectado || !ruta) {
      return;
    }

    this.personaService.obtenerFoto(ruta).subscribe({
      next: (imagen) => {
        this.fotoUsuarioUrl = URL.createObjectURL(imagen);
      },
      error: () => {
        this.fotoUsuarioUrl = null;
      }
    });
  }

  
  seleccionarFoto(event: Event): void {

    const input = event.target as HTMLInputElement;
    const archivo = input.files?.[0];

    if (!archivo) {
      return;
    }

    this.archivoFoto = archivo;
    this.nombreArchivoFoto = archivo.name;
  }

  get conectado(): boolean {
    return this.authService.conectado();
  }


  get nombreUsuario(): string {
    return this.authService.getUser()
      ?? this.authService.getLogin()
      ?? '';
  }


  get foto(): string | null {
    return this.authService.getFoto();
  }


  abrirVentana(): void {

    if (this.mostrarLogin) {

      this.mostrarLogin = false;

      console.log(
        'Ventana de conexión cerrada.'
      );

      return;
    }

    this.mostrarVentana =
      !this.mostrarVentana;
  }


  cambiarConexion(): void {
    /*
    USUARIO CONECTADO
    Desconectar.
    */
    if (this.conectado) {

      this.authService.logout();
      this.liberarFotoUsuario();

      this.mostrarVentana = false;
      this.mostrarLogin = false;

      this.estadoSesionCambiado.emit(false);

      console.log(
        'Usuario desconectado.'
      );

      return;
    }


    /*
     USUARIO NO CONECTADO
     Abrir login.
     */

    this.mostrarVentana = false;
    this.mostrarLogin = true;

    console.log(
      'Abriendo ventana de conexión.'
    );
  }


  cerrarVentanaUsuario(): void {

    this.mostrarVentana = false;

    console.log(
      'Ventana de usuario cerrada.'
    );
  }

  abrirModificarFoto(): void {
    // Cerramos la ventana B-3.
    this.mostrarVentana = false;
    // Abrimos B-3.2.
    this.mostrarModificarFoto = true;
    console.log(
      'Abriendo ventana B-3.2 Modificar Foto.'
    );
  }

  cerrarModificarFoto(): void {
    this.mostrarModificarFoto = false;
    console.log(
      'Ventana B-3.2 Modificar Foto cerrada.'
    );
  }


  cerrarVentanaPorFondo(
    event: MouseEvent
  ): void {

    if (
      event.target ===
      event.currentTarget
    ) {

      this.cerrarVentanaUsuario();
    }
  }


  
  cerrarLogin(): void {
    this.mostrarLogin = false;
    if (this.conectado) {
      // Cargar la fotografía después de iniciar sesión
      this.cargarFotoUsuario();
      // Informar al MainLayout
      this.estadoSesionCambiado.emit(true);
    }

  }



  cerrarLoginPorFondo(
    event: MouseEvent
  ): void {

    if (
      event.target ===
      event.currentTarget
    ) {

      this.cerrarLogin();
    }
  }

  mostrarMensaje(titulo: string, mensaje: string): void {
    this.tituloMensajeFoto = titulo;
    this.textoMensajeFoto = mensaje;
    this.mostrarMensajeFoto = true;
  }

  cerrarMensajeFoto(): void {
    this.mostrarMensajeFoto = false;
  }

  modificarFoto(): void {

    if (!this.archivoFoto) {
      this.mostrarMensaje(
        'Fotografía requerida',
        'Seleccione una fotografía antes de modificar.'
      );
      return;
    }
    
    // Validar la extensión al pulsar Modificar
    const extensionValida =
      /\.(jpg|jpeg|png)$/i.test(this.archivoFoto.name);

    if (!extensionValida) {
      this.mostrarMensaje(
        'Formato no permitido',
        'Solo se permiten fotografías JPG, JPEG o PNG.'
      );
      return;
    }

    if (this.guardandoFoto) {
      return;
    }

    this.guardandoFoto = true;

    this.personaService.modificarFoto(this.archivoFoto)
      .subscribe({
        
        next: (persona) => {
          this.guardandoFoto = false;
          // Actualizar la ruta de la fotografía en la sesión
          if (persona.foto) {
            this.authService.actualizarFoto(persona.foto);
            this.cargarFotoUsuario();
          }
          this.archivoFoto = null;
          this.nombreArchivoFoto = '';
          this.mostrarModificarFoto = false;

          this.mostrarMensaje(
            'Operación correcta',
            'La fotografía se modificó correctamente.'
          );
        },
        error: () => {
          this.guardandoFoto = false;

          this.mostrarMensaje(
            'Error al modificar',
            'No se pudo modificar la fotografía. Intente nuevamente.'
          );
        }
      });
  }

}