export interface DevolucionDatos {
  codp: number;
  ejemplares: number[];
}

export interface DevolucionDetalle {
  codinv: number;
  titulo: string;
}

export interface Devolucion {
  codd: number;
  fecha: string;
  codp: number;
  ci: number;
  estudiante: string;
  login: string;
  estado: number;
  detalles: DevolucionDetalle[];
}

export interface DevolucionRespuesta {
  mensaje: string;
  devolucion: Devolucion;
}

export interface DevolucionMensaje {
  mensaje: string;
}

export interface DevolucionPagina {
  contenido: Devolucion[];
  paginaActual: number;
  totalPaginas: number;
  totalElementos: number;
  tamanioPagina: number;
}

export interface PrestamoDevolucionFiltros {
  desde: string;
  hasta: string;
  estudiante: string;
  codinv: number | null;
  estadoDetalle: number;
  pagina: number;
}

export interface DevolucionFiltros {
  desde: string;
  hasta: string;
  estudiante: string;
  estado: number | null;
  pagina: number;
}