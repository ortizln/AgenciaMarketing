export interface PortalResumen {
  clienteId?: number;
  clienteNombre?: string;
  proyectosActivos: number;
  proyectosTotal: number;
  tareasPendientes: number;
  entregablesEnRevision: number;
  pagosPorCobrar: number;
  pagosRecibidos: number;
  gastos: number;
  saldo: number;
}

export interface PortalProyecto {
  id: number;
  nombre: string;
  estado: string;
  fechaInicio?: string;
  fechaFin?: string;
  porcentajeAvance?: number;
  presupuesto?: number;
  totalTareas: number;
  tareasCompletadas: number;
  ingresoTotal?: number;
  costoTotal?: number;
  rentabilidad?: number;
}

export interface PortalEntregable {
  id: number;
  nombre: string;
  descripcion?: string;
  version?: number;
  estado: string;
  fechaSubida?: string;
  proyectoId?: number;
  proyectoNombre?: string;
  tareaId?: number;
  tareaNombre?: string;
  subidoPorNombre?: string;
  urlDescarga?: string;
}

export interface PortalRevision {
  entregableId: number;
  entregableNombre: string;
  version?: number;
  estado: string;
  fechaEntrega?: string;
  proyectoId?: number;
  proyectoNombre?: string;
  tareaNombre?: string;
  ultimaRevisionAccion?: string;
  ultimaRevisionComentario?: string;
  ultimaRevisionUsuario?: string;
  ultimaRevisionFecha?: string;
  puedeAprobar?: boolean;
}

export interface PortalPago {
  id: number;
  concepto: string;
  montoTotal?: number;
  montoPagado?: number;
  saldoPendiente?: number;
  estado: string;
  proyectoId?: number;
  proyectoNombre?: string;
  fechaCreacion?: string;
  fechaUltimoAbono?: string;
}

export interface PortalCalendario {
  id: number;
  titulo: string;
  descripcion?: string;
  canal: string;
  tipoContenido: string;
  fechaPublicacion?: string;
  horaPublicacion?: string;
  estado: string;
  proyectoId?: number;
  proyectoNombre?: string;
}