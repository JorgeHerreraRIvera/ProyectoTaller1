export interface PrestamoDatos {

  fecha: string;
  fini: string;
  ffin: string;

  tipopres: number;

  ci: number | null;

  ejemplares: (number | null)[];

}

export interface PrestamoDetalle {
  codinv: number;
  titulo: string;
  estado: number;
}

export interface Prestamo {
  codp: number;
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  estado: number;
  ci: number;
  estudiante: string;
  login: string;
  detalles: PrestamoDetalle[];
}

export interface PrestamoPagina {
  contenido: Prestamo[];
  paginaActual: number;
  totalPaginas: number;
  totalElementos: number;
  tamanioPagina: number;
}

export interface EstudiantePrestamo {
  ci: number;
  codper: number;
  nombre: string;
  ap: string | null;
  am: string | null;
  nombreCompleto: string;
}

export interface EjemplarDisponible {
  codinv: number;
  codt: number;
  titulo: string;
  disponible: number;
}

export interface PrestamoFiltros {
  desde: string;
  hasta: string;
  estudiante: string;
  estado: number | null;
  pagina: number;
}

// ==========================================
// RESPUESTA DE REGISTRO DE PRESTAMO
// ==========================================

export interface PrestamoOperacionRespuesta {

  mensaje: string;

  prestamo: Prestamo;

}