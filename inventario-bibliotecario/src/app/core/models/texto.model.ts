// =====================================
// B-10: GESTIÓN DE TEXTOS
// =====================================

// Datos para adicionar y modificar textos
export interface TextoDatos {

  titulo: string;
  resumen: string | null;
  isbn: string | null;
  edicion: number | null;
  fechapub: string | null;

  coda: number | null;
  code: number | null;

  autores: number[];
  tipos: number[];

}

// Autores asociados al texto
export interface TextoAutor {

  coda: number;
  nombre: string;
  ap: string | null;
  am: string | null;

}

// Tipos asociados al texto
export interface TextoTipo {

  codtipo: number;
  nombre: string;
  sw: number;
  docum: string | null;

}

// Información completa del texto
export interface Texto {

  codt: number;
  titulo: string;
  resumen: string | null;
  isbn: string | null;
  edicion: number | null;
  fechapub: string | null;
  estado: number;

  coda: number;
  area: string;

  code: number;
  editorial: string;

  autores: TextoAutor[];
  tipos: TextoTipo[];

}

// Respuesta paginada del backend
export interface TextoPagina {

  contenido: Texto[];
  paginaActual: number;
  totalPaginas: number;
  totalElementos: number;
  tamanioPagina: number;

}

// Parámetros de búsqueda y paginación
export interface TextoFiltros {

  filtro: string;
  coda: number | null;
  code: number | null;
  codtipo: number | null;
  estado: number | null;
  pagina: number;

}

// =====================================
// RESPUESTA DE ADICIÓN Y MODIFICACIÓN
// =====================================

export interface TextoOperacionRespuesta {

  mensaje: string;

  texto: Texto;

}