export interface PlantillaTarea {
  id?: number;
  nombre: string;
  descripcion?: string;
  orden: number;
  diasDuracion: number;
  valorEconomico: number;
}

export interface PlantillaProyecto {
  id?: number;
  nombre: string;
  descripcion?: string;
  activo: boolean;
  createdAt?: string;
  updatedAt?: string;
  tareas: PlantillaTarea[];
}