export interface DashboardDTO {
  tareasPendientes: number;
  proyectosActivos: number;
  pagosPendientes: number;
  productividadPorUsuario: unknown;
}

export interface DashboardProject {
  nombre: string;
  clienteNombre: string;
  estado: string;
  porcentajeAvance: number;
}

export interface DashboardTask {
  nombre: string;
  proyectoNombre: string;
  estado: string;
}

export interface DashboardPayment {
  usuarioNombre: string;
  monto: number;
  fecha: string;
  estado: string;
}