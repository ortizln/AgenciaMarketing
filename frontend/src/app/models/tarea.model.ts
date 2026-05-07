export interface Tarea {
  id?: number;
  nombre: string;
  descripcion?: string;
  fechaLimite: string;
  estado: 'PENDIENTE' | 'EN_PROCESO' | 'ENTREGADO' | 'APROBADO';
  valorEconomico: number;
  proyectoId: number;
  proyectoNombre?: string;
  asignadoAId: number;
  asignadoANombre?: string;
  cumplida?: boolean;
  fechaCumplimiento?: string;
}
