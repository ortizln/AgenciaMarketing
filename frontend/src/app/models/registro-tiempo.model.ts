export type RegistroTiempoEstado = 'EN_PROGRESO' | 'FINALIZADO' | 'CANCELADO';

export interface RegistroTiempo {
  id?: number;
  tareaId: number;
  tareaNombre?: string;
  usuarioId?: number;
  usuarioNombre?: string;
  inicio?: string;
  fin?: string;
  minutos?: number;
  descripcion?: string;
  estado?: RegistroTiempoEstado;
  activo?: boolean;
}