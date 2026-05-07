import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-areas',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './areas.component.html',
  styleUrls: ['./areas.component.css']
})
export class TareasComponent implements OnInit {
  tasks: any[] = [];
  filteredTasks: any[] = [];
  proyectos: any[] = [];
  paymentHistory: any[] = [];
  
  filterEstado = '';
  filterProyecto = '';
  
  accumulatedPayments = 1450;
  completedTasks = 12;
  pendingTasksCount = 5;

  constructor(private authService: AuthService) {}

  ngOnInit() {
    this.loadTasks();
    this.loadPaymentHistory();
  }

  loadTasks() {
    this.tasks = [
      { 
        id: 1, 
        nombre: 'Crear contenido Instagram', 
        descripcion: 'Diseñar 15 posts para Instagram',
        proyectoNombre: 'Campaña Redes Sociales',
        estado: 'APROBADO',
        valorEconomico: 500,
        fechaLimite: new Date('2026-05-15')
      },
      { 
        id: 2, 
        nombre: 'Gestionar Facebook Ads', 
        descripcion: 'Configurar y monitorear campañas',
        proyectoNombre: 'Campaña Redes Sociales',
        estado: 'ENTREGADO',
        valorEconomico: 600,
        fechaLimite: new Date('2026-05-20')
      },
      { 
        id: 3, 
        nombre: 'Desarrollo frontend web', 
        descripcion: 'Implementar diseño responsive',
        proyectoNombre: 'Desarrollo Web Tech',
        estado: 'EN_PROCESO',
        valorEconomico: 1200,
        fechaLimite: new Date('2026-05-30')
      }
    ];
    this.filteredTasks = [...this.tasks];
    this.proyectos = [
      { id: 1, nombre: 'Campaña Redes Sociales' },
      { id: 2, nombre: 'Desarrollo Web Tech' }
    ];
  }

  loadPaymentHistory() {
    this.paymentHistory = [
      { fecha: new Date('2026-05-16'), monto: 500, estado: 'PAGADO', notas: 'Pago por tarea aprobada' },
      { fecha: new Date('2026-04-15'), monto: 600, estado: 'PAGADO', notas: 'Pago mensual abril' },
      { fecha: new Date('2026-03-15'), monto: 350, estado: 'PAGADO', notas: 'Pago mensual marzo' }
    ];
  }

  applyFilters() {
    this.filteredTasks = this.tasks.filter(task => {
      if (this.filterEstado && task.estado !== this.filterEstado) return false;
      if (this.filterProyecto && task.proyectoId !== +this.filterProyecto) return false;
      return true;
    });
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

  isOverdue(fecha: Date): boolean {
    return new Date(fecha) < new Date();
  }

  viewTask(task: any) {
    console.log('View task:', task);
  }

  updateTaskStatus(task: any) {
    console.log('Update task status:', task);
  }

  isEmployee(): boolean {
    return this.authService.hasRole('EMPLEADO');
  }
}
