// ==========================================
// B-20: BUSQUEDA DE EJEMPLARES DIGITALES
// ==========================================

export interface Digital {

  codt: number;
  codtipo: number;

  titulo: string;
  autores: string;
  area: string;
  editorial: string;
  tipo: string;

  fechapub: string | null;

}

// RESPUESTA PAGINADA

export interface DigitalPagina {

  contenido: Digital[];

  paginaActual: number;
  totalPaginas: number;
  totalElementos: number;
  tamanioPagina: number;

}

// FILTROS DE BUSQUEDA

export interface DigitalFiltros {

  titulo: string;
  autor: string;

  coda: number | null;
  code: number | null;
  codtipo: number | null;

  pagina: number;

}

// OPCIONES DE LOS SELECT

export interface DigitalCatalogo {

  codigo: number;
  nombre: string;

}

// CATALOGOS DE BUSQUEDA

export interface DigitalCatalogos {

  areas: DigitalCatalogo[];
  editoriales: DigitalCatalogo[];
  tipos: DigitalCatalogo[];

}