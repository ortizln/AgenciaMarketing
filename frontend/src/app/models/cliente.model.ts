export interface Cliente {
  id?: number;
  nombreEmpresa: string;
  contactoNombre?: string;
  contactoEmail?: string;
  contactoTelefono?: string;
  direccion?: string;
  estado: 'ACTIVO' | 'INACTIVO';
}