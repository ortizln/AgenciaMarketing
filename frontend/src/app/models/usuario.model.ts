export interface Usuario {
  id?: number;
  nombre: string;
  email: string;
  password?: string;
  rol: 'ADMIN' | 'MANAGER' | 'EMPLEADO';
  tipoPago: 'FIJO' | 'POR_TAREA';
  salarioFijo?: number;
  estado: 'ACTIVO' | 'INACTIVO';
}

export interface AuthRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  nombre: string;
  rol: string;
}
