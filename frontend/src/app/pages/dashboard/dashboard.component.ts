import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { DashboardService } from '../../services/dashboard.service';
import { ClienteService } from '../../services/cliente.service';
import { ProyectoService } from '../../services/proyecto.service';
import { TareaService } from '../../services/tarea.service';
import { PagoService } from '../../services/pago.service';
import { DashboardProject, DashboardTask, DashboardPayment } from '../../models/dashboard.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  totalClients = 0;
  totalProjects = 0;
  pendingTasks = 0;
  monthlyPayments = 0;

  loading = false;
  errorMessage = '';

  recentProjects: DashboardProject[] = [];
  myTasks: DashboardTask[] = [];
  recentPayments: DashboardPayment[] = [];

  constructor(
    private authService: AuthService,
    private dashboardService: DashboardService,
    private clienteService: ClienteService,
    private proyectoService: ProyectoService,
    private tareaService: TareaService,
    private pagoService: PagoService
  ) {}

  ngOnInit() {
    this.loadDashboard();
  }

  loadDashboard() {
    this.loading = true;
    this.errorMessage = '';
    forkJoin({
      dashboard: this.dashboardService.getDashboard(),
      clientes: this.clienteService.getAll(),
      proyectos: this.proyectoService.getAll(),
      tareas: this.tareaService.getAll(),
      pagos: this.pagoService.getAll()
    }).subscribe({
      next: ({ dashboard, clientes, proyectos, tareas, pagos }) => {
        this.totalClients = clientes.length;
        this.totalProjects = dashboard.proyectosActivos;
        this.pendingTasks = dashboard.tareasPendientes;

        const now = new Date();
        const month = now.getMonth();
        const year = now.getFullYear();
        this.monthlyPayments = pagos
          .filter(p => p.fechaCreacion && new Date(p.fechaCreacion).getMonth() === month && new Date(p.fechaCreacion).getFullYear() === year)
          .reduce((acc, p) => acc + (p.montoTotal || 0), 0);

        this.recentProjects = proyectos
          .slice(0, 5)
          .map(p => ({
            nombre: p.nombre,
            clienteNombre: p.clienteNombre || '',
            estado: p.estado,
            porcentajeAvance: p.porcentajeAvance
          }));

        const userName = this.getUserName();
        const isEmployeeOrManager = !this.isAdmin();
        if (isEmployeeOrManager) {
          this.myTasks = tareas
            .filter(t => t.asignadoANombre === userName)
            .slice(0, 5)
            .map(t => ({
              nombre: t.nombre,
              proyectoNombre: t.proyectoNombre || '',
              estado: t.estado
            }));
        }

        this.recentPayments = pagos
          .filter(p => p.empleadoNombre)
          .slice(0, 5)
          .map(p => ({
            usuarioNombre: p.empleadoNombre!,
            monto: p.montoTotal,
            fecha: p.fechaCreacion || '',
            estado: p.estado
          }));

        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading dashboard:', err);
        this.errorMessage = 'No se pudieron cargar los datos del dashboard. Verifica la conexión con el servidor.';
        this.loading = false;
      }
    });
  }

  isAdmin(): boolean {
    return this.authService.hasRole('ADMIN');
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  isEmployee(): boolean {
    return this.authService.hasRole('EMPLEADO');
  }

  getUserName(): string {
    const user = this.authService.getCurrentUser();
    return user?.nombre || 'Usuario';
  }

  getStatusBadge(estado: string): string {
    const statusMap: { [key: string]: string } = {
      'ACTIVO': 'badge-success',
      'EN_PROGRESO': 'badge-warning',
      'PENDIENTE': 'badge-warning',
      'COMPLETADO': 'badge-success',
      'APROBADO': 'badge-success',
      'ENTREGADO': 'badge-info',
      'EN_PROCESO': 'badge-warning',
      'PAGADO': 'badge-success',
      'CANCELADO': 'badge-danger'
    };
    return statusMap[estado] || 'badge-info';
  }

  getProgressBarClass(value: number): string {
    if (value < 30) return 'bg-progress-low';
    if (value < 70) return 'bg-progress-mid';
    return 'bg-progress-high';
  }

  getTaskStatusClass(estado: string): string {
    const classMap: { [key: string]: string } = {
      'ENTREGADO': 'completed',
      'APROBADO': 'completed',
      'EN_PROCESO': 'in-progress',
      'PENDIENTE': 'pending'
    };
    return classMap[estado] || 'pending';
  }
}