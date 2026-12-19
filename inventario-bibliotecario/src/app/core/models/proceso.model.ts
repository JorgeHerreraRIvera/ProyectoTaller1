export interface Proceso {
  codp: number;
  nombre: string;
  enlace: string;
  estado: number;
}

export interface ProcesoAsignacion {
  codp: number;
  nombre: string;
  asignado: boolean;
}

export interface ProcesoPagina {
  contenido: ProcesoAsignacion[];
  paginaActual: number;
  totalPaginas: number;
  totalElementos: number;
  tamanioPagina: number;
}

export interface ProcesoFiltros {
  filtro: string;
  tipo: number;
  pagina: number;
}