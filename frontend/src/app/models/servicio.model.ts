export interface Servicio {
  id?: number;
  nombre: string;
  descripcion?: string;
  precioBase: number;
  costoEstimado: number;
  horasEstimadas: number;
  activo: boolean;
  createdAt?: string;
  updatedAt?: string;
}