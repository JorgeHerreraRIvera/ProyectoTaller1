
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

    this.personaService.obtenerPersonas().subscribe({

      next: (personas) => {
        this.personas = personas;
      },

      error: () => {
        this.personas = [];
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

  // 17. Validar formulario B-4.1
  validarFormulario(): void {

    const persona = this.nuevaPersona;

    if (
      persona.ci.trim() !== '' &&
      !/^\d+$/.test(persona.ci.trim())
    ) {
      this.mostrarError(
        'La cédula debe contener solamente números.'
      );
      return;
    }

    if (persona.nombre.trim() === '') {
      this.mostrarError('Ingrese el nombre.');
      return;
    }

    if (persona.genero === '') {
      this.mostrarError('Seleccione el género.');
      return;
    }

    if (persona.tipoper === '') {
      this.mostrarError('Seleccione el tipo de personal.');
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

    // Preparar teléfonos con contenido
    const telefonosValidos = this.telefonos
      .map(telefono => telefono.trim())
      .filter(telefono => telefono !== '');

    // Preparar datos para el backend
    const datosPersona = {

      ci: this.nuevaPersona.ci.trim() === ''
        ? null
        : Number(this.nuevaPersona.ci.trim()),

      nombre: this.nuevaPersona.nombre.trim(),
      ap: this.nuevaPersona.ap.trim(),
      am: this.nuevaPersona.am.trim(),
      genero: this.nuevaPersona.genero,
      tipoper: this.nuevaPersona.tipoper,
      telefonos: telefonosValidos
    };

    this.guardandoPersona = true;

    this.personaService
      .guardarPersona(datosPersona, this.fotoSeleccionada)
      .subscribe({

        next: () => {

          this.guardandoPersona = false;
          this.mostrarFormulario = false;

          this.limpiarFormulario();
          this.cargarPersonas();

          this.tituloMensaje = 'Registro exitoso';
          this.textoMensaje =
            'La persona fue registrada correctamente.';

          this.mostrarMensaje = true;
        },
        
        error: (error) => {
          this.guardandoPersona = false;
          // Obtener el mensaje enviado por el backend
          const mensaje = error.error;
          if (
            error.status === 400 &&
            mensaje === 'La cédula ya pertenece a otra persona.'
          ) {
            //this.mostrarError(mensaje);
            this.mostrarError('La cédula ya fue registrada.');
          } else {
            this.tituloMensaje = 'Error al registrar';
            this.textoMensaje =
              'No se pudo registrar la persona. Verifique los datos e intente nuevamente.';
            this.mostrarMensaje = true;
          }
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

    this.cargandoDetallePersona = true;
    this.personaSeleccionada = null;

    this.personaService.obtenerDetallePersona(codper).subscribe({

      next: (detalle) => {

        this.personaSeleccionada = detalle;

        // Cargar datos actuales
        this.personaEditar = {
          ci: detalle.ci === null ? '' : String(detalle.ci),
          nombre: detalle.nombre ?? '',
          ap: detalle.ap ?? '',
          am: detalle.am ?? '',
          genero: detalle.genero ?? '',
          tipoper: detalle.tipoper ?? ''
        };

        // Cargar fotografía actual
        this.fotoEditar = null;
        this.nombreFotoEditar = detalle.foto ?? '';

        // Cargar teléfonos actuales
        this.telefonosEditar = detalle.telefonos.length > 0
          ? [...detalle.telefonos]
          : [''];

        this.mostrarModificarPersona = true;
        this.cargandoDetallePersona = false;
      },

      error: () => {
        this.cargandoDetallePersona = false;

        this.mostrarError(
          'No se pudieron consultar los datos de la persona.'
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
    if (!this.personaSeleccionada) {
      return;
    }

    if (!this.personaEditar.nombre.trim()) {
      this.mostrarError('El nombre es obligatorio.');
      return;
    }

    if (!this.personaEditar.genero) {
      this.mostrarError('Debe seleccionar el género.');
      return;
    }

    if (!this.personaEditar.tipoper) {
      this.mostrarError('Debe seleccionar el tipo de personal.');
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
    if (!this.personaSeleccionada || this.guardandoModificacion) {
      return;
    }

    const codper = this.personaSeleccionada.codper;

    const datos = {
      ci: this.personaEditar.ci.trim()
        ? Number(this.personaEditar.ci)
        : null,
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

    formulario.append('datos', JSON.stringify(datos));

    if (this.fotoEditar) {
      formulario.append('foto', this.fotoEditar);
    }

    this.guardandoModificacion = true;
    this.mostrarConfirmacionEditar = false;

    this.personaService.modificarPersona(codper, formulario)
      .subscribe({
        next: () => {
          this.guardandoModificacion = false;
          this.cerrarModificarPersona();
          this.cargarPersonas();

          this.tituloMensaje = 'Modificación correcta';
          this.textoMensaje =
            'Los datos de la persona se modificaron correctamente.';
          this.mostrarMensaje = true;
        },        
        error: (error) => {
          this.guardandoModificacion = false;

          // Obtener el mensaje de validación del backend
          const mensaje = error.error;

          if (
            error.status === 400 &&
            mensaje === 'La cédula ya pertenece a otra persona.'
          ) {
            this.mostrarError(mensaje);
          } else {
            this.mostrarError(
              'No se pudieron modificar los datos de la persona.'
            );
          }
        }
      });
  }

  // B-4.3 Abrir confirmación de eliminación
  abrirEliminarPersona(persona: Persona): void {

    if (persona.estado !== 1) {
      this.mostrarError('La persona ya está dada de baja.');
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

    if (!this.personaEliminar || this.eliminandoPersona) {
      return;
    }

    this.eliminandoPersona = true;

    this.personaService.eliminarPersona(
      this.personaEliminar.codper
    ).subscribe({

      next: () => {

        this.eliminandoPersona = false;
        this.mostrarConfirmacionEliminar = false;
        this.personaEliminar = null;

        this.cargarPersonas();

        this.tituloMensaje = 'Baja realizada';
        this.textoMensaje =
          'La persona fue dada de baja correctamente.';
        this.mostrarMensaje = true;
      },

      error: () => {

        this.eliminandoPersona = false;
        this.mostrarConfirmacionEliminar = false;
        this.personaEliminar = null;

        this.mostrarError(
          'No se pudo dar de baja a la persona.'
        );
      }

    });
  }

  // B-4.4 Abrir confirmación para habilitar
  abrirHabilitarPersona(persona: Persona): void {

    if (persona.estado !== 0) {
      this.mostrarError('La persona ya se encuentra activa.');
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

    if (!this.personaHabilitar || this.habilitandoPersona) {
      return;
    }

    this.habilitandoPersona = true;

    this.personaService.habilitarPersona(
      this.personaHabilitar.codper
    ).subscribe({

      next: () => {

        this.habilitandoPersona = false;
        this.mostrarConfirmacionHabilitar = false;
        this.personaHabilitar = null;

        this.cargarPersonas();

        this.tituloMensaje = 'Persona habilitada';
        this.textoMensaje =
          'La persona fue habilitada correctamente.';
        this.mostrarMensaje = true;
      },

      error: () => {

        this.habilitandoPersona = false;
        this.mostrarConfirmacionHabilitar = false;
        this.personaHabilitar = null;

        this.mostrarError(
          'No se pudo habilitar a la persona.'
        );
      }

    });
  }
  
  // B-4.5 Abrir ventana de datos de acceso
  abrirDatosAcceso(persona: Persona): void {

    if (persona.estado !== 1) {
      this.mostrarError(
        'No se pueden asignar datos de acceso a una persona dada de baja.'
      );
      return;
    }

    this.personaAcceso = persona;

    if (this.tieneDatosAcceso(persona.codper)) {
      this.abrirModificarAcceso(persona);
      return;
    }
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

    if (!this.datosAcceso.login.trim()) {
      this.mostrarError('Ingrese el nombre del usuario.');
      return;
    }

    if (!this.datosAcceso.password) {
      this.mostrarError('Ingrese la contraseña.');
      return;
    }

    if (!this.datosAcceso.repetirPassword) {
      this.mostrarError('Repita la contraseña.');
      return;
    }

    if (
      this.datosAcceso.password !==
      this.datosAcceso.repetirPassword
    ) {
      this.mostrarError('Las contraseñas no coinciden.');
      return;
    }

    // La confirmación B-5 y el guardado se conectarán
    // después de comprobar el diseño.
    this.mostrarConfirmacionAcceso = true;
  }
  
  // Consultar personas que ya tienen credenciales
  cargarPersonasConAcceso(): void {

    this.usuarioService.obtenerPersonasConAcceso()
      .subscribe({
        next: (codigos) => {
          this.codigosConAcceso = new Set(codigos);
        },
        error: () => {
          this.mostrarError(
            'No se pudo consultar el estado de las cuentas de acceso.'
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

    if (!this.personaAcceso || this.guardandoAcceso) {
      return;
    }

    const codper = this.personaAcceso.codper;

    if (this.tieneDatosAcceso(codper)) {
      this.mostrarConfirmacionAcceso = false;
      this.mostrarError(
        'Esta persona ya tiene una cuenta de acceso.'
      );
      return;
    }

    this.guardandoAcceso = true;

    const datos = {
      codper,
      login: this.datosAcceso.login.trim(),
      password: this.datosAcceso.password,
      repetirPassword: this.datosAcceso.repetirPassword
    };

    this.usuarioService.asignarDatosAcceso(datos)
      .subscribe({

        next: () => {

          this.guardandoAcceso = false;
          this.mostrarConfirmacionAcceso = false;

          this.codigosConAcceso.add(codper);
          this.cerrarDatosAcceso();

          this.tituloMensaje = 'Registro exitoso';
          this.textoMensaje =
            'Los datos de acceso fueron asignados correctamente.';
          this.mostrarMensaje = true;

          this.cargarPersonasConAcceso();
        },

        error: () => {

          this.guardandoAcceso = false;
          this.mostrarConfirmacionAcceso = false;

          this.cargarPersonasConAcceso();

          this.mostrarError(
            'No se pudieron guardar los datos de acceso. ' +
            'Compruebe que el nombre de usuario no exista ' +
            'y que la persona no tenga otra cuenta.'
          );
        }

      });
  }

  // B-4.6 Abrir formulario de modificación
  abrirModificarAcceso(persona: Persona): void {

    this.cargandoModificarAcceso = true;

    this.usuarioService.obtenerUsuarioPersona(persona.codper)
      .subscribe({

        next: (datos) => {

          this.personaModificarAcceso = persona;
          this.loginModificarAcceso = datos.login;
          this.passwordModificarAcceso = '';
          this.repetirPasswordModificarAcceso = '';

          this.mostrarModificarAcceso = true;
          this.cargandoModificarAcceso = false;
        },

        error: () => {

          this.cargandoModificarAcceso = false;

          this.mostrarError(
            'No se pudo consultar el usuario de esta persona.'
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

    if (!this.passwordModificarAcceso) {
      this.mostrarError('Ingrese la nueva contraseña.');
      return;
    }

    if (!this.repetirPasswordModificarAcceso) {
      this.mostrarError('Repita la nueva contraseña.');
      return;
    }

    if (
      this.passwordModificarAcceso !==
      this.repetirPasswordModificarAcceso
    ) {
      this.mostrarError('Las contraseñas no coinciden.');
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

    const codper = this.personaModificarAcceso.codper;

    // Validar nuevamente antes de enviar
    if (
      !this.passwordModificarAcceso ||
      this.passwordModificarAcceso !==
      this.repetirPasswordModificarAcceso
    ) {

      this.mostrarConfirmacionModificarAcceso = false;

      this.mostrarError(
        'Las contraseñas no coinciden o están vacías.'
      );

      return;
    }

    this.guardandoModificarAcceso = true;

    this.usuarioService.modificarPassword(
      codper,
      this.passwordModificarAcceso,
      this.repetirPasswordModificarAcceso
    ).subscribe({

      next: () => {

        this.guardandoModificarAcceso = false;
        this.mostrarConfirmacionModificarAcceso = false;

        this.cerrarModificarAcceso();

        this.tituloMensaje = 'Modificación exitosa';

        this.textoMensaje =
          'La contraseña fue modificada correctamente.';

        this.mostrarMensaje = true;
      },

      error: () => {

        this.guardandoModificarAcceso = false;
        this.mostrarConfirmacionModificarAcceso = false;

        this.mostrarError(
          'No se pudo modificar la contraseña. ' +
          'Verifique que la cuenta exista y que ' +
          'la conexión con el servidor esté disponible.'
        );
      }

    });
  }

}
