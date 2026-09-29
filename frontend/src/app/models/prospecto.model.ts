export type ProspectoFuente = 'SITIO_WEB' | 'REFERIDO' | 'LLAMADA' | 'REDES_SOCIALES' | 'EVENTO' | 'COLD_CALL' | 'OTRO';
export type ProspectoEstado = 'NUEVO' | 'CONTACTADO' | 'EN_NEGOCIACION' | 'GANADO' | 'PERDIDO' | 'INACTIVO';

export interface Prospecto {
  id: number;
  nombre: string;
  empresa?: string;
  email?: string;
  telefono?: string;
  sector?: string;
  fuente: ProspectoFuente;
  estado: ProspectoEstado;
  valorEstimado?: number;
  probabilidad?: number;
  notas?: string;
  asignadoAId?: number;
  asignadoANombre?: string;
  fechaProximoContacto?: string; // YYYY-MM-DD
  fechaCreacion?: string; // ISO
}

export interface ProspectoKpis {
  total?: number;
  nuevo?: number;
  contactado?: number;
  enNegociacion?: number;
  ganado?: number;
  perdido?: number;
  inactivo?: number;
  tasaConversion?: number; // %
  valorPipeline?: number;
}