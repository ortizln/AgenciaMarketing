export type CotizacionEstado = 'BORRADOR' | 'ENVIADA' | 'ACEPTADA' | 'RECHAZADA' | 'VENCIDA' | 'CANCELADA';

export interface DetalleCotizacion {
  id?: number;
  cotizacionId?: number;
  servicioId?: number;
  servicioNombre?: string;
  descripcion?: string;
  cantidad: number;
  precioUnitario: number;
  total: number;
}

export interface DetalleCotizacionRequest {
  id?: number;
  servicioId?: number;
  descripcion?: string;
  cantidad: number;
  precioUnitario: number;
  total: number;
}

export interface Cotizacion {
  id: number;
  numero: string;
  proyectoId?: number;
  proyectoNombre?: string;
  clienteId?: number;
  clienteNombre?: string;
  prospectoId?: number;
  prospectoNombre?: string;
  total: number;
  validezDias?: number;
  estado: CotizacionEstado;
  notas?: string;
  creadoPorId?: number;
  creadoPorNombre?: string;
  fechaEmision?: string; // YYYY-MM-DD
  fechaVencimiento?: string; // YYYY-MM-DD
  fechaCreacion?: string; // ISO
  items?: DetalleCotizacion[];
}

export interface CotizacionRequest {
  proyectoId: number;
  clienteId: number;
  prospectoId?: number;
  validezDias?: number;
  notas?: string;
  items: DetalleCotizacionRequest[];
}