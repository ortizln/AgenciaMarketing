export interface TareaDependencia {
  id?: number;
  tareaId: number;
  tareaNombre?: string;
  tareaDependienteId: number;
  tareaDependienteNombre?: string;
}