import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  totalClients = 3;
  totalProjects = 3;
  pendingTasks = 5;
  monthlyPayments = 2400;

  recentProjects = [
    { nombre: 'Campaña Redes Sociales', clienteNombre: 'Empresa ABC', estado: 'EN_PROGRESO', porcentajeAvance: 45 },
    { nombre: 'Desarrollo Web Tech', clienteNombre: 'Tech Solutions', estado: 'EN_PROGRESO', porcentajeAvance: 60 },
    { nombre: 'Branding Global', clienteNombre: 'Global Marketing', estado: 'PENDIENTE', porcentajeAvance: 0 }
  ];

  myTasks = [
    { nombre: 'Crear contenido Instagram', proyectoNombre: 'Campaña Redes', estado: 'APROBADO' },
    { nombre: 'Gestionar Facebook Ads', proyectoNombre: 'Campaña Redes', estado: 'ENTREGADO' },
    { nombre: 'Desarrollo frontend', proyectoNombre: 'Desarrollo Web', estado: 'EN_PROCESO' }
  ];

  recentPayments = [
    { usuarioNombre: 'María García', monto: 500, fecha: new Date(), estado: 'PAGADO' },
    { usuarioNombre: 'Carlos López', monto: 600, fecha: new Date(), estado: 'PENDIENTE' }
  ];

  constructor(private authService: AuthService) {}

  ngOnInit() {}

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
