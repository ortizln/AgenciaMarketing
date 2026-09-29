export type CalendarioCanal = 'INSTAGRAM' | 'FACEBOOK' | 'TIKTOK' | 'LINKEDIN' | 'X' | 'YOUTUBE' | 'GOOGLE_ADS' | 'NEWSLETTER' | 'BLOG' | 'OTRO';
export type TipoContenidoEnum = 'REEL' | 'HISTORIA' | 'POST' | 'CARRUSEL' | 'VIDEO' | 'ARTICULO' | 'NEWSLETTER' | 'ANUNCIO' | 'OTRO';
export type CalendarioEstado = 'PLANEADA' | 'EN_PREPARACION' | 'EN_REVISION' | 'APROBADA' | 'PUBLICADA' | 'CANCELADA';
export type RevisionContenidoEstado = 'APROBADO' | 'CAMBIOS_SOLICITADOS';

export interface CalendarioPublicacion {
  id?: number;
  proyectoId: number;
  proyectoNombre?: string;
  canal: CalendarioCanal;
  tipoContenido: TipoContenidoEnum;
  titulo: string;
  descripcion?: string;
  fechaPublicacion: string;
  horaPublicacion: string;
  estado: CalendarioEstado;
  asignadoAId?: number;
  asignadoANombre?: string;
  valorEconomico: number;
  fechaCreacion?: string;
  fechaPublicacionReal?: string;
  totalPiezas?: number;
  tieneRevisionAprobada?: boolean;
}

export interface CalendarioPublicacionRequest {
  proyectoId: number;
  canal: CalendarioCanal;
  tipoContenido: TipoContenidoEnum;
  titulo: string;
  descripcion?: string;
  fechaPublicacion: string;
  horaPublicacion: string;
  asignadoAId?: number;
  valorEconomico?: number;
  estado?: CalendarioEstado;
}

export interface PiezaContenido {
  id?: number;
  publicacionId: number;
  archivo: string;
  descripcion?: string;
  version: number;
  fechaCreacion?: string;
  creadorNombre?: string;
}

export interface RevisionContenido {
  id?: number;
  piezaId: number;
  revisorId?: number;
  revisorNombre?: string;
  comentario?: string;
  estado: RevisionContenidoEstado;
  fecha?: string;
}

export type CalendarioEstadoCount = Record<string, number>;