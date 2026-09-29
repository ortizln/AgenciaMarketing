export interface Gasto {
  id?: number;
  categoria: string;
  descripcion?: string;
  monto: number;
  fecha: string;
  proveedor?: string;
  formaPago: 'EFECTIVO' | 'TRANSFERENCIA' | 'TARJETA_CREDITO' | 'TARJETA_DEBITO' | 'CHEQUE';
  proyectoId?: number;
  proyectoNombre?: string;
  usuarioId?: number;
  usuarioNombre?: string;
  fechaCreacion?: string;
}

export interface GastoRequest {
  categoria: string;
  descripcion?: string;
  monto: number;
  fecha: string;
  proveedor?: string;
  formaPago: string;
  proyectoId?: number;
}

export interface FinanzaResumen {
  proyectoId: number;
  proyectoNombre: string;
  ingresoTotal: number;
  costoTotal: number;
  rentabilidad: number;
  margenPorcentaje: number;
  gastosPorCategoria: { [key: string]: number };
}

export interface CuentaPorCobrar {
  clienteId: number;
  clienteNombre: string;
  totalPendiente: number;
}