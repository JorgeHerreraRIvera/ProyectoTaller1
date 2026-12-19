export interface Ejemplar {

  codinv: number;

  disponible: number;

  estado: number;

  codt: number;

  titulo: string;

  perResp: string;

  perAnula: string | null;
}

export interface EjemplarDatos {

  codinv: number | null;

  codt?: number;
}

export interface EjemplarPagina {

  contenido: Ejemplar[];

  paginaActual: number;

  totalPaginas: number;

  totalElementos: number;

  tamanioPagina: number;
}

export interface EjemplarMensaje {

  mensaje: string;
}

// =====================================
// RESPUESTA DE ADICIÓN Y MODIFICACIÓN
// =====================================

export interface EjemplarOperacionRespuesta {

  mensaje: string;

  ejemplar: Ejemplar;

}