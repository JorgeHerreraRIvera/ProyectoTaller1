export interface Menu {
  codm: number;
  nombre: string;
  estado: number;
}

export interface MenuDatos {
  nombre: string;
}

export interface MenuRespuesta extends Menu {
  mensaje: string;
}

export interface MenuPagina {
  contenido: Menu[];
  paginaActual: number;
  totalPaginas: number;
  totalElementos: number;
  tamanioPagina: number;
}

export interface MenuFiltros {
  filtro: string;
  estado: number | null;
  pagina: number;
}