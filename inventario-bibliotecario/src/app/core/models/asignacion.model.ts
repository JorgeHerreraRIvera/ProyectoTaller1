export interface AsignacionItem {
  codigo: string;
  nombre: string;
  asignado: boolean;
}

export interface AsignacionMensaje {
  mensaje: string;
}

export type TipoAsignacion =
  'menus' | 'roles';