import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { TareaService } from '../../services/tarea.service';
import { ProyectoService } from '../../services/proyecto.service';
import { AuthService } from '../../services/auth.service';
import { Tarea } from '../../models/tarea.model';
import { Proyecto } from '../../models/proyecto.model';

@Component({
  selector: 'app-tareas',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './tareas.component.html',
  styleUrls: ['./tareas.component.css']
})
export class TareasComponent implements OnInit {
  tasks: Tarea[] = [];
  filteredTasks: Tarea[] = [];
  proyectos: Proyecto[] = [];
  paymentHistory: any[] = [];

  showModal = false;
  showDeleteConfirm = false;
  isEditing = false;
  selectedTask: any = {};
  taskToDelete: any = null;

  filterEstado = '';
  filterProyecto = '';
  filterCumplida = '';

  accumulatedPayments = 1450;
  completedTasks = 12;
  pendingTasksCount = 5;

  constructor(
    private tareaService: TareaService,
    private proyectoService: ProyectoService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.loadTasks();
    this.loadProyectos();
    if (this.isEmployee()) {
      this.loadPaymentHistory();
    }
  }

  loadTasks() {
    this.tareaService.getAll().subscribe({
      next: (data) => {
        this.tasks = data;
        if (this.isEmployee()) {
          const currentUser = this.authService.getCurrentUser();
          this.tasks = this.tasks.filter(t => t.asignadoAId === currentUser?.id);
        }
        this.filteredTasks = [...this.tasks];
        this.calculateTaskStats();
      },
      error: (err) => console.error('Error loading tasks:', err)
    });
  }

  loadProyectos() {
    this.proyectoService.getAll().subscribe({
      next: (data) => this.proyectos = data,
      error: (err) => console.error('Error loading proyectos:', err)
    });
  }

  loadPaymentHistory() {
    this.paymentHistory = [
      { id: 1, fecha: new Date('2026-05-16'), monto: 500, estado: 'PAGADO', notas: 'Pago por tarea aprobada' },
      { id: 2, fecha: new Date('2026-04-15'), monto: 600, estado: 'PAGADO', notas: 'Pago mensual abril' }
    ];
  }

  calculateTaskStats() {
    this.completedTasks = this.tasks.filter(t => t.estado === 'APROBADO').length;
    this.pendingTasksCount = this.tasks.filter(t => t.estado === 'PENDIENTE' || t.estado === 'EN_PROCESO').length;
  }

  applyFilters() {
    this.filteredTasks = this.tasks.filter(task => {
      if (this.filterEstado && task.estado !== this.filterEstado) return false;
      if (this.filterProyecto && task.proyectoId !== +this.filterProyecto) return false;
      if (this.filterCumplida !== '' && task.cumplida?.toString() !== this.filterCumplida) return false;
      return true;
    });
  }

  getStatusBadge(estado: string): string {
    const statusMap: { [key: string]: string } = {
      'EN_PROCESO': 'badge-warning',
      'FINALIZADO': 'badge-success',
      'PENDIENTE': 'badge-warning',
      'COMPLETADO': 'badge-success',
      'APROBADO': 'badge-success',
      'ENTREGADO': 'badge-info',
      'PAGADO': 'badge-success'
    };
    return statusMap[estado] || 'badge-info';
  }

  isOverdue(fecha: string): boolean {
    return new Date(fecha) < new Date();
  }

  viewTask(task: Tarea) {
    this.isEditing = true;
    this.selectedTask = { ...task };
    this.showModal = true;
  }

  saveTask() {
    if (this.isEditing && this.selectedTask.id) {
      this.tareaService.update(this.selectedTask.id, this.selectedTask).subscribe({
        next: () => {
          this.loadTasks();
          this.showModal = false;
        },
        error: (err) => console.error('Error updating task:', err)
      });
    }
  }

  confirmDeleteTask(task: Tarea) {
    this.taskToDelete = task;
    this.showDeleteConfirm = true;
  }

  deleteTask() {
    if (this.taskToDelete?.id) {
      this.tareaService.delete(this.taskToDelete.id).subscribe({
        next: () => {
          this.loadTasks();
          this.showDeleteConfirm = false;
          this.taskToDelete = null;
        },
        error: (err) => console.error('Error deleting task:', err)
      });
    }
  }

  markAsDelivered(task: Tarea) {
    if (task.id) {
      this.tareaService.update(task.id, { ...task, estado: 'ENTREGADO' }).subscribe({
        next: () => this.loadTasks(),
        error: (err) => console.error('Error updating task:', err)
      });
    }
  }

  approveTask(task: Tarea) {
    if (task.id) {
      this.tareaService.update(task.id, {
        ...task,
        estado: 'APROBADO',
        cumplida: true,
        fechaCumplimiento: new Date().toISOString().split('T')[0]
      }).subscribe({
        next: () => this.loadTasks(),
        error: (err) => console.error('Error approving task:', err)
      });
    }
  }

  toggleCumplimiento(task: Tarea) {
    if (task.id) {
      const nuevoEstado = !task.cumplida;
      this.tareaService.update(task.id, {
        ...task,
        cumplida: nuevoEstado,
        fechaCumplimiento: nuevoEstado ? new Date().toISOString().split('T')[0] : undefined
      }).subscribe({
        next: () => this.loadTasks(),
        error: (err) => console.error('Error updating cumplimiento:', err)
      });
    }
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.selectedTask = {};
    this.taskToDelete = null;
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
}
