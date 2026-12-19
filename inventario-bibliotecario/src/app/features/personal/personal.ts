
import { Component, OnInit, inject } from '@angular/core';
import { PersonaService } from '../../core/services/persona';
import { Persona } from '../../core/models/persona.model';
import { PersonaDetalle } from '../../core/models/persona-detalle.model';
import { Usuario } from '../../core/services/usuario';

@Component({
  selector: 'app-personal',
  imports: [],
  templateUrl: './personal.html',
  styleUrl: './personal.css',
})
export class Personal implements OnInit {

  // 1. Servicios
  private personaService = inject(PersonaService);

  // 2. Listado de personas B-4
  personas: Persona[] = [];

  // 3. Control del formulario B-4.1
  mostrarFormulario = false;
  guardandoPersona = false;

  
  // B-4.2 Datos de modificación
  personaSeleccionada: PersonaDetalle | null = null;
  mostrarModificarPersona = false;
  cargandoDetallePersona = false;

  // Formulario editable
  personaEditar = {
    ci: '',
    nombre: '',
    ap: '',
    am: '',
    genero: '',
    tipoper: ''
  };

  // Fotografía de modificación
  fotoEditar: File | null = null;
  nombreFotoEditar = '';

  // Teléfonos de modificación
  telefonosEditar: string[] = [''];


  // 4. Datos de la nueva persona
  nuevaPersona = {
    ci: '',
    nombre: '',
    ap: '',
    am: '',
    genero: '',
    tipoper: ''
  };

  // 5. Fotografía
  nombreFotoSeleccionada = '';
  fotoSeleccionada: File | null = null;

  // 6. Números telefónicos
  telefonos: string[] = [''];

  // 7. Ventana de mensajes
  mostrarMensaje = false;
  tituloMensaje = '';
  textoMensaje = '';

  // 8. Ventana de confirmación B-5
  mostrarConfirmacion = false;

  // Confirmación para modificar persona
  mostrarConfirmacionEditar = false;
  guardandoModificacion = false;
  
  // Filtro por estado de la persona
  estadoSeleccionado: string = '1';
  
  // B-4.3 Control de eliminación lógica
  mostrarConfirmacionEliminar = false;
  personaEliminar: Persona | null = null;
  eliminandoPersona = false;
  
  // B-4.4 Control de habilitación
  mostrarConfirmacionHabilitar = false;
  personaHabilitar: Persona | null = null;
  habilitandoPersona = false;
  
  // B-4.5 Datos de acceso
  mostrarDatosAcceso = false;
  personaAcceso: Persona | null = null;

  // B-4.6 Modificar datos de acceso
  mostrarModificarAcceso = false;
  personaModificarAcceso: Persona | null = null;
  loginModificarAcceso = '';
  passwordModificarAcceso = '';
  repetirPasswordModificarAcceso = '';
  cargandoModificarAcceso = false;

  datosAcceso = {
    login: '',
    password: '',
    repetirPassword: ''
  };

  mostrarConfirmacionModificarAcceso = false;

  private usuarioService = inject(Usuario);
  // B-4.5 Confirmación y cuentas existentes
  mostrarConfirmacionAcceso = false;
  guardandoAcceso = false;
  codigosConAcceso = new Set<number>();
  guardandoModificarAcceso = false;

  // 9. Inicialización del componente
  ngOnInit(): void {
    this.cargarPersonas();
    this.cargarPersonasConAcceso();
  }

  // 10. Consultar personas registradas
  cargarPersonas(): void {

    this.personaService
      .obtenerPersonas()
      .subscribe({

        next: (personas) => {

          this.personas = personas;
        },

        error: (error) => {

          this.personas = [];

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudieron consultar las personas.'
            )
          );
        }
      });
  }

  
  // Filtrar personas según su estado
  get personasFiltradas(): Persona[] {

    if (this.estadoSeleccionado === 'todos') {
      return this.personas;
    }

    const estado = Number(this.estadoSeleccionado);

    return this.personas.filter(
      persona => persona.estado === estado
    );
  }

  // 11. Abrir formulario de registro
  abrirFormulario(): void {
    this.mostrarFormulario = true;
  }

  // 12. Cerrar formulario de registro
  cerrarFormulario(): void {
    this.mostrarFormulario = false;
  }

  // Validar formatos permitidos de fotografía
  validarFoto(archivo: File): boolean {

    const extensionesPermitidas = /\.(jpg|jpeg|png)$/i;

    const tiposPermitidos = [
      'image/jpeg',
      'image/png'
    ];

    return extensionesPermitidas.test(archivo.name)
      && tiposPermitidos.includes(archivo.type);
  }

  
  // Seleccionar fotografía de nueva persona
  seleccionarFoto(evento: Event): void {

    const input = evento.target as HTMLInputElement;
    const archivo = input.files?.[0];

    if (!archivo) {
      return;
    }

    // Verificar formato permitido
    if (!this.validarFoto(archivo)) {

      this.fotoSeleccionada = null;
      this.nombreFotoSeleccionada = '';
      input.value = '';

      this.mostrarError(
        'Formato de fotografía no permitido. Solo se aceptan JPG, JPEG y PNG.'
      );

      return;
    }

    // Guardar fotografía seleccionada
    this.fotoSeleccionada = archivo;
    this.nombreFotoSeleccionada = archivo.name;
  }


  // 14. Agregar teléfono
  agregarTelefono(): void {
    this.telefonos.push('');
  }

  // 15. Eliminar teléfono
  eliminarTelefono(indice: number): void {

    if (this.telefonos.length > 1) {
      this.telefonos.splice(indice, 1);
    }
  }

  // 16. Actualizar número telefónico
  actualizarTelefono(indice: number, evento: Event): void {

    const input = evento.target as HTMLInputElement;
    this.telefonos[indice] = input.value;
  }

  validarFormulario(): void {

    if (this.guardandoPersona) {
      return;
    }

    this.abrirConfirmacion();
  }

  // 18. Mostrar mensaje de validación
  mostrarError(mensaje: string): void {

    this.tituloMensaje = 'Validación';
    this.textoMensaje = mensaje;
    this.mostrarMensaje = true;
  }

  // 19. Cerrar ventana de mensajes
  cerrarMensaje(): void {
    this.mostrarMensaje = false;
  }

  // 20. Abrir confirmación B-5
  abrirConfirmacion(): void {
    this.mostrarConfirmacion = true;
  }

  // 21. Cancelar confirmación B-5
  cancelarConfirmacion(): void {
    this.mostrarConfirmacion = false;
  }

  // 22. Aceptar confirmación y registrar persona
  aceptarConfirmacion(): void {

    if (this.guardandoPersona) {
      return;
    }

    this.mostrarConfirmacion = false;

    const datosPersona = {

      ci: this.nuevaPersona.ci.trim() === ''
        ? null
        : this.nuevaPersona.ci.trim(),

      nombre: this.nuevaPersona.nombre.trim(),
      ap: this.nuevaPersona.ap.trim(),
      am: this.nuevaPersona.am.trim(),
      genero: this.nuevaPersona.genero,
      tipoper: this.nuevaPersona.tipoper,

      telefonos: this.telefonos
        .map(telefono => telefono.trim())
        .filter(telefono => telefono !== '')
    };

    this.guardandoPersona = true;

    this.personaService
      .guardarPersona(
        datosPersona,
        this.fotoSeleccionada
      )
      .subscribe({

        next: (respuesta) => {

          this.guardandoPersona = false;
          this.mostrarFormulario = false;

          this.limpiarFormulario();
          this.cargarPersonas();

          this.mostrarExito(
            'Registro exitoso',
            respuesta.mensaje
          );
        },

        error: (error) => {

          this.guardandoPersona = false;

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudo registrar la persona.'
            )
          );
        }
      });
  }

  // 23. Limpiar datos del formulario
  limpiarFormulario(): void {

    this.nuevaPersona = {
      ci: '',
      nombre: '',
      ap: '',
      am: '',
      genero: '',
      tipoper: ''
    };

    this.telefonos = [''];

    this.fotoSeleccionada = null;
    this.nombreFotoSeleccionada = '';
  }
  
  
  // Consultar y preparar datos para modificar
  abrirModificarPersona(codper: number): void {

    if (this.cargandoDetallePersona) {
      return;
    }

    this.cargandoDetallePersona = true;
    this.personaSeleccionada = null;

    this.personaService
      .obtenerDetallePersona(codper)
      .subscribe({

        next: (detalle) => {

          this.personaSeleccionada = detalle;

          this.personaEditar = {

            ci: detalle.ci == null
              ? ''
              : String(detalle.ci),

            nombre: detalle.nombre ?? '',
            ap: detalle.ap ?? '',
            am: detalle.am ?? '',
            genero: detalle.genero ?? '',
            tipoper: detalle.tipoper ?? ''
          };

          this.fotoEditar = null;
          this.nombreFotoEditar = detalle.foto ?? '';

          this.telefonosEditar =
            detalle.telefonos.length > 0
              ? [...detalle.telefonos]
              : [''];

          this.mostrarModificarPersona = true;
          this.cargandoDetallePersona = false;
        },

        error: (error) => {

          this.cargandoDetallePersona = false;

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudieron consultar los datos de la persona.'
            )
          );
        }
      });
  }

  // Cerrar ventana de modificación
  cerrarModificarPersona(): void {
    this.mostrarModificarPersona = false;
    this.personaSeleccionada = null;
  }
  
  
  // Seleccionar fotografía para modificar persona
  seleccionarFotoEditar(evento: Event): void {

    const input = evento.target as HTMLInputElement;
    const archivo = input.files?.[0];

    if (!archivo) {
      return;
    }

    // Verificar formato permitido
    if (!this.validarFoto(archivo)) {

      this.fotoEditar = null;

      this.nombreFotoEditar =
        this.personaSeleccionada?.foto ?? '';

      input.value = '';

      this.mostrarError(
        'Formato de fotografía no permitido. Solo se aceptan JPG, JPEG y PNG.'
      );

      return;
    }

    // Guardar nueva fotografía seleccionada
    this.fotoEditar = archivo;
    this.nombreFotoEditar = archivo.name;
  }


  // Agregar teléfono al formulario
  agregarTelefonoEditar(): void {
    this.telefonosEditar.push('');
  }

  // Actualizar teléfono del formulario
  actualizarTelefonoEditar(indice: number, evento: Event): void {
    const input = evento.target as HTMLInputElement;
    this.telefonosEditar[indice] = input.value;
  }

  // Eliminar teléfono del formulario
  eliminarTelefonoEditar(indice: number): void {

    if (this.telefonosEditar.length > 1) {
      this.telefonosEditar.splice(indice, 1);
    } else {
      this.telefonosEditar[0] = '';
    }
  }
  
  // Solicitar confirmación para modificar
  confirmarModificarPersona(): void {

    if (
      !this.personaSeleccionada ||
      this.guardandoModificacion
    ) {
      return;
    }

    this.mostrarConfirmacionEditar = true;
  }

  // Cancelar confirmación de modificación
  cancelarModificarPersona(): void {
    this.mostrarConfirmacionEditar = false;
  }

  // Guardar modificaciones confirmadas
  aceptarModificarPersona(): void {

    if (
      !this.personaSeleccionada ||
      this.guardandoModificacion
    ) {
      return;
    }

    const codper =
      this.personaSeleccionada.codper;

    const datos = {

      ci: this.personaEditar.ci.trim() === ''
        ? null
        : this.personaEditar.ci.trim(),

      nombre: this.personaEditar.nombre.trim(),
      ap: this.personaEditar.ap.trim(),
      am: this.personaEditar.am.trim(),
      genero: this.personaEditar.genero,
      tipoper: this.personaEditar.tipoper,

      telefonos: this.telefonosEditar
        .map(numero => numero.trim())
        .filter(numero => numero !== '')
    };

    const formulario = new FormData();

    formulario.append(
      'datos',
      JSON.stringify(datos)
    );

    if (this.fotoEditar) {
      formulario.append(
        'foto',
        this.fotoEditar
      );
    }

    this.guardandoModificacion = true;
    this.mostrarConfirmacionEditar = false;

    this.personaService
      .modificarPersona(codper, formulario)
      .subscribe({

        next: (respuesta) => {

          this.guardandoModificacion = false;

          this.cerrarModificarPersona();
          this.cargarPersonas();

          this.mostrarExito(
            'Modificación correcta',
            respuesta.mensaje
          );
        },

        error: (error) => {

          this.guardandoModificacion = false;

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudieron modificar los datos de la persona.'
            )
          );
        }
      });
  }

  // B-4.3 Abrir confirmación de eliminación
  abrirEliminarPersona(persona: Persona): void {

    if (this.eliminandoPersona) {
      return;
    }

    this.personaEliminar = persona;
    this.mostrarConfirmacionEliminar = true;
  }

  // Cancelar eliminación
  cancelarEliminarPersona(): void {

    if (this.eliminandoPersona) {
      return;
    }

    this.mostrarConfirmacionEliminar = false;
    this.personaEliminar = null;
  }

  // Confirmar eliminación lógica
  aceptarEliminarPersona(): void {

    if (
      !this.personaEliminar ||
      this.eliminandoPersona
    ) {
      return;
    }

    this.eliminandoPersona = true;

    this.personaService
      .eliminarPersona(this.personaEliminar.codper)
      .subscribe({

        next: (respuesta) => {

          this.eliminandoPersona = false;
          this.mostrarConfirmacionEliminar = false;
          this.personaEliminar = null;

          this.cargarPersonas();

          this.mostrarExito(
            'Baja realizada',
            respuesta.mensaje
          );
        },

        error: (error) => {

          this.eliminandoPersona = false;
          this.mostrarConfirmacionEliminar = false;
          this.personaEliminar = null;

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudo dar de baja a la persona.'
            )
          );
        }
      });
  }

  // B-4.4 Abrir confirmación para habilitar
  abrirHabilitarPersona(persona: Persona): void {

    if (this.habilitandoPersona) {
      return;
    }

    this.personaHabilitar = persona;
    this.mostrarConfirmacionHabilitar = true;
  }

  // Cancelar habilitación
  cancelarHabilitarPersona(): void {

    if (this.habilitandoPersona) {
      return;
    }

    this.mostrarConfirmacionHabilitar = false;
    this.personaHabilitar = null;
  }

  // Confirmar habilitación
  aceptarHabilitarPersona(): void {

    if (
      !this.personaHabilitar ||
      this.habilitandoPersona
    ) {
      return;
    }

    this.habilitandoPersona = true;

    this.personaService
      .habilitarPersona(this.personaHabilitar.codper)
      .subscribe({

        next: (respuesta) => {

          this.habilitandoPersona = false;
          this.mostrarConfirmacionHabilitar = false;
          this.personaHabilitar = null;

          this.cargarPersonas();

          this.mostrarExito(
            'Persona habilitada',
            respuesta.mensaje
          );
        },

        error: (error) => {

          this.habilitandoPersona = false;
          this.mostrarConfirmacionHabilitar = false;
          this.personaHabilitar = null;

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudo habilitar a la persona.'
            )
          );
        }
      });
  }
  
  // B-4.5 Abrir ventana de datos de acceso
  abrirDatosAcceso(persona: Persona): void {

    if (
      this.guardandoAcceso ||
      this.cargandoModificarAcceso
    ) {
      return;
    }

    if (this.tieneDatosAcceso(persona.codper)) {

      this.abrirModificarAcceso(persona);
      return;
    }

    this.personaAcceso = persona;

    this.datosAcceso = {
      login: '',
      password: '',
      repetirPassword: ''
    };

    this.mostrarDatosAcceso = true;
  }

  // B-4.5 Cerrar ventana sin guardar
  cerrarDatosAcceso(): void {
    this.mostrarDatosAcceso = false;
    this.personaAcceso = null;

    this.datosAcceso = {
      login: '',
      password: '',
      repetirPassword: ''
    };
  }

  // B-4.5 Actualizar los campos
  actualizarCampoAcceso(
    campo: 'login' | 'password' | 'repetirPassword',
    evento: Event
  ): void {

    const input = evento.target as HTMLInputElement;
    this.datosAcceso[campo] = input.value;
  }

  // B-4.5 Validación inicial del formulario
  validarDatosAcceso(): void {

    if (
      !this.personaAcceso ||
      this.guardandoAcceso
    ) {
      return;
    }

    this.mostrarConfirmacionAcceso = true;
  }
  
  // Consultar personas que ya tienen credenciales
  cargarPersonasConAcceso(): void {

    this.usuarioService
      .obtenerPersonasConAcceso()
      .subscribe({

        next: (codigos) => {

          this.codigosConAcceso =
            new Set(codigos);
        },

        error: (error) => {

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudo consultar el estado de las cuentas de acceso.'
            )
          );
        }
      });
  }

  // Consultar si una persona ya tiene cuenta
  tieneDatosAcceso(codper: number): boolean {
    return this.codigosConAcceso.has(codper);
  }

  // Cancelar confirmación B-5
  cancelarConfirmacionAcceso(): void {
    if (this.guardandoAcceso) {
      return;
    }

    this.mostrarConfirmacionAcceso = false;
  }

  // Aceptar confirmación y guardar en PostgreSQL
  aceptarConfirmacionAcceso(): void {

    if (
      !this.personaAcceso ||
      this.guardandoAcceso
    ) {
      return;
    }

    const codper = this.personaAcceso.codper;

    this.guardandoAcceso = true;

    const datos = {

      codper,
      login: this.datosAcceso.login.trim(),
      password: this.datosAcceso.password,
      repetirPassword: this.datosAcceso.repetirPassword
    };

    this.usuarioService
      .asignarDatosAcceso(datos)
      .subscribe({

        next: (respuesta) => {

          this.guardandoAcceso = false;
          this.mostrarConfirmacionAcceso = false;

          this.codigosConAcceso.add(codper);

          this.cerrarDatosAcceso();
          this.cargarPersonasConAcceso();

          this.mostrarExito(
            'Registro exitoso',
            respuesta.mensaje
          );
        },

        error: (error) => {

          this.guardandoAcceso = false;
          this.mostrarConfirmacionAcceso = false;

          this.cargarPersonasConAcceso();

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudieron guardar los datos de acceso.'
            )
          );
        }
      });
  }

  // B-4.6 Abrir formulario de modificación
  abrirModificarAcceso(persona: Persona): void {

    if (this.cargandoModificarAcceso) {
      return;
    }

    this.cargandoModificarAcceso = true;

    this.usuarioService
      .obtenerUsuarioPersona(persona.codper)
      .subscribe({

        next: (datos) => {

          this.personaModificarAcceso = persona;
          this.loginModificarAcceso = datos.login;
          this.passwordModificarAcceso = '';
          this.repetirPasswordModificarAcceso = '';

          this.mostrarModificarAcceso = true;
          this.cargandoModificarAcceso = false;
        },

        error: (error) => {

          this.cargandoModificarAcceso = false;

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudo consultar el usuario de esta persona.'
            )
          );
        }
      });
  }

  // B-4.6 Cerrar formulario
  cerrarModificarAcceso(): void {

    this.mostrarModificarAcceso = false;
    this.personaModificarAcceso = null;
    this.loginModificarAcceso = '';
    this.passwordModificarAcceso = '';
    this.repetirPasswordModificarAcceso = '';
  }

  // B-4.6 Actualizar campos
  actualizarPasswordModificar(
    campo: 'password' | 'repetir',
    evento: Event
  ): void {

    const input = evento.target as HTMLInputElement;

    if (campo === 'password') {
      this.passwordModificarAcceso = input.value;
    } else {
      this.repetirPasswordModificarAcceso = input.value;
    }
  }

  // B-4.6 Validar formulario
  validarModificarAcceso(): void {

    if (
      !this.personaModificarAcceso ||
      this.guardandoModificarAcceso
    ) {
      return;
    }

    this.mostrarConfirmacionModificarAcceso = true;
  }

  // ==========================================
  // B-4.6 CANCELAR CONFIRMACIÓN
  // ==========================================

  cancelarConfirmacionModificarAcceso(): void {

    if (this.guardandoModificarAcceso) {
      return;
    }

    this.mostrarConfirmacionModificarAcceso = false;
  }


  // ==========================================
  // B-4.6 ACEPTAR Y GUARDAR NUEVA CONTRASEÑA
  // ==========================================

  aceptarConfirmacionModificarAcceso(): void {

    if (
      !this.personaModificarAcceso ||
      this.guardandoModificarAcceso
    ) {
      return;
    }

    const codper =
      this.personaModificarAcceso.codper;

    this.guardandoModificarAcceso = true;

    this.usuarioService
      .modificarPassword(
        codper,
        this.passwordModificarAcceso,
        this.repetirPasswordModificarAcceso
      )
      .subscribe({

        next: (respuesta) => {

          this.guardandoModificarAcceso = false;
          this.mostrarConfirmacionModificarAcceso = false;

          this.cerrarModificarAcceso();

          this.mostrarExito(
            'Modificación exitosa',
            respuesta.mensaje
          );
        },

        error: (error) => {

          this.guardandoModificarAcceso = false;
          this.mostrarConfirmacionModificarAcceso = false;

          this.mostrarError(
            this.obtenerMensajeError(
              error,
              'No se pudo modificar la contraseña.'
            )
          );
        }
      });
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

    if (
      typeof error?.error === 'string' &&
      error.error.trim() !== '' &&
      error.status === 400
    ) {
      return error.error;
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

  private mostrarExito(
    titulo: string,
    mensaje: string
  ): void {

    this.tituloMensaje = titulo;
    this.textoMensaje = mensaje;
    this.mostrarMensaje = true;
  }

}
