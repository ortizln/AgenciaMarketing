export interface Notificacion {
  id?: number;
  usuarioId?: number;
  tipo?: string;
  titulo?: string;
  mensaje: string;
  referencia?: string;
  leida?: boolean;
  fecha?: string;
}