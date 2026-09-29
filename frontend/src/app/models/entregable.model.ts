export type EntregableEstado = 'BORRADOR' | 'EN_REVISION' | 'CAMBIOS_SOLICITADOS' | 'APROBADO' | 'RECHAZADO';
export type RevisionAccion = 'ENVIAR_REVISION' | 'SOLICITAR_CAMBIOS' | 'APROBAR' | 'RECHAZAR';

export interface EntregableVersion {
  id?: number;
  version: number;
  archivoUrl?: string;
  nombreArchivo: string;
  comentario?: string;
  subidoPorNombre?: string;
  fecha?: string;
}

export interface RevisionEntregable {
  id?: number;
  version?: number;
  accion?: RevisionAccion;
  comentario?: string;
  usuarioNombre?: string;
  fecha?: string;
}

export interface Entregable {
  id?: number;
  tareaId: number;
  tareaNombre?: string;
  archivoUrl?: string;
  nombreArchivo: string;
  version?: number;
  estado?: EntregableEstado;
  comentario?: string;
  subidoPorNombre?: string;
  fechaEntrega?: string;
  createdAt?: string;
  updatedAt?: string;
  versiones?: EntregableVersion[];
  revisiones?: RevisionEntregable[];
}