export interface Proyecto {
  id?: number;
  nombre: string;
  descripcion?: string;
  fechaInicio: string;
  fechaFin?: string;
  estado: 'PENDIENTE' | 'EN_PROGRESO' | 'FINALIZADO';
  porcentajeAvance: number;
  valorProyecto: number;
  clienteId: number;
  clienteNombre?: string;
  managerId: number;
  managerNombre?: string;
  plantillaId?: number;
  numServicios?: number;
  totalAcordado?: number;
  totalCosto?: number;
  totalHoras?: number;
}
