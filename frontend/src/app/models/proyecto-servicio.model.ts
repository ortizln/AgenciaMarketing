export interface ProyectoServicio {
  id?: number;
  proyectoId?: number;
  proyectoNombre?: string;
  servicioId: number;
  servicioNombre?: string;
  precioAcordado: number;
  costoEstimado: number;
  horasEstimadas: number;
  observaciones?: string;
}