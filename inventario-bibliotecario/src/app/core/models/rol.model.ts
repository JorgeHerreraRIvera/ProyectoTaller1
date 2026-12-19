export interface Rol {
  codr: number;
  nombre: string;
  estado: number;
}

export interface RolDatos {
  nombre: string;
}

export interface RolRespuesta extends Rol {
  mensaje: string;
}

export interface RolPagina {
  contenido: Rol[];
  paginaActual: number;
  totalPaginas: number;
  totalElementos: number;
  tamanioPagina: number;
}

export interface RolFiltros {
  filtro: string;
  estado: number | null;
  pagina: number;
}