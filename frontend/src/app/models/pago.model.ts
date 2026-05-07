export interface Pago {
  id?: number;
  tipoMovimiento: 'COBRO_CLIENTE' | 'PAGO_EMPLEADO' | 'ANTICIPO_EMPLEADO';
  clienteId?: number;
  clienteNombre?: string;
  empleadoId?: number;
  empleadoNombre?: string;
  proyectoId?: number;
  proyectoNombre?: string;
  montoTotal: number;
  montoPagado: number;
  saldoPendiente: number;
  estado: 'PENDIENTE' | 'PARCIAL' | 'PAGADO' | 'CANCELADO';
  tipoPagoEmpleado?: 'HOURLY' | 'MONTHLY' | 'BIWEEKLY' | 'PER_PROJECT';
  descripcion?: string;
  fechaCreacion?: string;
  fechaUltimoAbono?: string;
}

export interface Abono {
  id?: number;
  pagoId: number;
  monto: number;
  fecha: string;
  notas?: string;
  metodoPago: 'EFECTIVO' | 'TRANSFERENCIA' | 'TARJETA_CREDITO' | 'TARJETA_DEBITO' | 'CHEQUE';
}
