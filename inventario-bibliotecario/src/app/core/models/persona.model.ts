export interface Persona {

  codper: number;

  nombre: string;

  ap: string | null;

  am: string | null;

  genero: string;

  estado: number;

  tipoper: string;

  foto: string | null;
}

// Respuesta de las operaciones B-4.1 a B-4.4
export interface PersonaRespuesta {

  persona: Persona;

  mensaje: string;
}