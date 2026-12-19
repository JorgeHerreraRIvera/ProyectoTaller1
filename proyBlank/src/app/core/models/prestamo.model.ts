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