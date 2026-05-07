export interface Comunicacion {
  id?: number;
  tipo: 'CORREO' | 'COMENTARIO';
  contenido: string;
  tareaId?: number;
  proyectoId?: number;
  usuarioId: number;
  usuarioNombre?: string;
  fecha?: string;
}
