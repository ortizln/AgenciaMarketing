export type ContratoEstado = 'BORRADOR' | 'ACTIVO' | 'COMPLETADO' | 'CANCELADO';

export interface Contrato {
  id: number;
  numero: string;
  proyectoId?: number;
  proyectoNombre?: string;
  clienteId?: number;
  clienteNombre?: string;
  cotizacionId?: number;
  cotizacionNumero?: string;
  monto: number;
  estado: ContratoEstado;
  condiciones?: string;
  fechaInicio?: string; // YYYY-MM-DD
  fechaFin?: string; // YYYY-MM-DD
  fechaFirma?: string; // YYYY-MM-DD
  creadoPorId?: number;
  creadoPorNombre?: string;
  fechaCreacion?: string; // ISO
}

export interface ContratoRequest {
  proyectoId: number;
  clienteId: number;
  cotizacionId?: number;
  monto: number;
  condiciones?: string;
  fechaInicio?: string;
  fechaFin?: string;
}