import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { TareaService } from '../../services/tarea.service';
import { ProyectoService } from '../../services/proyecto.service';
import { AuthService } from '../../services/auth.service';
import { ErrorService } from '../../services/error.service';
import { EntregableService } from '../../services/entregable.service';
import { TiempoService } from '../../services/tiempo.service';
import { TareaDependenciaService } from '../../services/tarea-dependencia.service';
import { Tarea } from '../../models/tarea.model';
import { Proyecto } from '../../models/proyecto.model';
import { Entregable, RevisionAccion } from '../../models/entregable.model';
import { RegistroTiempo } from '../../models/registro-tiempo.model';
import { TareaDependencia } from '../../models/tarea-dependencia.model';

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

  showEntregablesModal = false;
  entregables: Entregable[] = [];
  selectedTarea: any = null;
  uploading = false;
  archivoSubir: File | null = null;
  comentarioSubir = '';
  versioneandoId: number | null = null;
  archivoVersion: File | null = null;
  comentarioVersion = '';

  showTiempoModal = false;
  tiempoActivo: RegistroTiempo | null = null;
  historialTiempo: RegistroTiempo[] = [];
  dependencias: TareaDependencia[] = [];
  tareasDelProyecto: Tarea[] = [];
  tareaDependienteSeleccionada = '';

  filterEstado = '';
  filterProyecto = '';
  filterCumplida = '';

  accumulatedPayments = 1450;
  completedTasks = 12;
  pendingTasksCount = 5;

  constructor(
    private tareaService: TareaService,
    private proyectoService: ProyectoService,
    private authService: AuthService,
    private errorService: ErrorService,
    private entregableService: EntregableService,
    private tiempoService: TiempoService,
    private tareaDependenciaService: TareaDependenciaService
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

  openEntregables(task: any) {
    this.selectedTarea = task;
    this.entregables = [];
    this.archivoSubir = null;
    this.comentarioSubir = '';
    this.versioneandoId = null;
    this.archivoVersion = null;
    this.comentarioVersion = '';
    this.loadEntregables();
    this.showEntregablesModal = true;
  }

  loadEntregables() {
    if (!this.selectedTarea?.id) return;
    this.entregableService.getByTarea(this.selectedTarea.id).subscribe({
      next: (data) => this.entregables = data,
      error: (err) => {
        console.error('Error loading entregables:', err);
        this.errorService.error('No se pudieron cargar los entregables.');
      }
    });
  }

  onArchivoSeleccionado(event: any) {
    this.archivoSubir = event.target.files?.[0] ?? null;
  }

  onArchivoVersionSeleccionado(event: any) {
    this.archivoVersion = event.target.files?.[0] ?? null;
  }

  subirEntregable() {
    if (!this.selectedTarea?.id || !this.archivoSubir) return;
    this.uploading = true;
    this.entregableService.subir(this.selectedTarea.id, this.archivoSubir, this.comentarioSubir).subscribe({
      next: () => {
        this.uploading = false;
        this.errorService.success('Entregable subido');
        this.archivoSubir = null;
        this.comentarioSubir = '';
        this.loadEntregables();
      },
      error: (err) => {
        console.error('Error uploading entregable:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo subir el entregable.'));
        this.uploading = false;
      }
    });
  }

  subirVersion(entregableId: number) {
    if (!this.archivoVersion) return;
    this.uploading = true;
    this.entregableService.agregarVersion(entregableId, this.archivoVersion, this.comentarioVersion).subscribe({
      next: () => {
        this.uploading = false;
        this.errorService.success('Nueva versión subida');
        this.versioneandoId = null;
        this.archivoVersion = null;
        this.comentarioVersion = '';
        this.loadEntregables();
      },
      error: (err) => {
        console.error('Error adding version:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo subir la versión.'));
        this.uploading = false;
      }
    });
  }

  iniciarVersion(id: number) {
    this.versioneandoId = id;
    this.archivoVersion = null;
    this.comentarioVersion = '';
  }

  cancelarVersion() {
    this.versioneandoId = null;
    this.archivoVersion = null;
    this.comentarioVersion = '';
  }

  revisar(id: number, accion: RevisionAccion, comentario?: string) {
    this.entregableService.revisar(id, accion, comentario || undefined).subscribe({
      next: () => {
        this.errorService.success(this.mensajeRevision(accion));
        this.loadEntregables();
      },
      error: (err) => {
        console.error('Error revising entregable:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo realizar la revisión.'));
      }
    });
  }

  eliminarEntregable(id: number) {
    this.entregableService.eliminar(id).subscribe({
      next: () => {
        this.errorService.success('Entregable eliminado');
        this.loadEntregables();
      },
      error: (err) => {
        console.error('Error deleting entregable:', err);
        this.errorService.error('No se pudo eliminar el entregable.');
      }
    });
  }

  descargarEntregable(id: number, version?: number) {
    const url = this.entregableService.descargarUrl(id, version);
    const authToken = localStorage.getItem('token') || '';
    fetch(url, { headers: { Authorization: `Bearer ${authToken}` } }).then(res => {
      if (!res.ok) throw new Error('Error al descargar');
      return res.blob();
    }).then(blob => {
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob);
      a.download = this.nombreDescarga(id, version);
      a.click();
      URL.revokeObjectURL(a.href);
    }).catch(err => {
      console.error('Error downloading:', err);
      this.errorService.error('No se pudo descargar el archivo.');
    });
  }

  private nombreDescarga(id: number, version?: number): string {
    const ent = this.entregables.find(e => e.id === id);
    if (!ent) return 'entregable';
    if (version !== undefined) {
      const v = ent.versiones?.find(x => x.version === version);
      return v?.nombreArchivo || ent.nombreArchivo;
    }
    return ent.nombreArchivo;
  }

  private mensajeRevision(accion: RevisionAccion): string {
    switch (accion) {
      case 'ENVIAR_REVISION': return 'Enviado a revisión';
      case 'SOLICITAR_CAMBIOS': return 'Cambios solicitados';
      case 'APROBAR': return 'Entregable aprobado';
      case 'RECHAZAR': return 'Entregable rechazado';
    }
  }

  getEstadoEntregableBadge(estado?: string): string {
    const map: { [k: string]: string } = {
      'BORRADOR': 'badge-info',
      'EN_REVISION': 'badge-warning',
      'CAMBIOS_SOLICITADOS': 'badge-danger',
      'APROBADO': 'badge-success',
      'RECHAZADO': 'badge-danger'
    };
    return map[estado || ''] || 'badge-info';
  }

  openTiempo(task: any) {
    this.selectedTarea = task;
    this.showTiempoModal = true;
    this.tiempoActivo = null;
    this.historialTiempo = [];
    this.dependencias = [];
    this.tareaDependienteSeleccionada = '';
    this.refrescarPanelTiempo();
    this.loadDependencias();
  }

  refrescarPanelTiempo() {
    this.loadTiempoActivo();
    this.loadHistorialTiempo();
  }

  loadTiempoActivo() {
    this.tiempoService.getActivo().subscribe({
      next: (data) => {
        this.tiempoActivo = (data && data.id) ? data : null;
      },
      error: (err) => {
        console.error('Error loading active time:', err);
        this.tiempoActivo = null;
      }
    });
  }

  loadHistorialTiempo() {
    if (!this.selectedTarea?.id) return;
    this.tiempoService.getPorTarea(this.selectedTarea.id).subscribe({
      next: (data) => this.historialTiempo = data,
      error: (err) => {
        console.error('Error loading time history:', err);
        this.errorService.error('No se pudo cargar el historial de tiempo.');
      }
    });
  }

  iniciarTiempo() {
    if (!this.selectedTarea?.id) return;
    this.tiempoService.iniciar(this.selectedTarea.id).subscribe({
      next: () => {
        this.errorService.success('Tiempo iniciado');
        this.refrescarPanelTiempo();
      },
      error: (err) => {
        console.error('Error starting time:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo iniciar el tiempo.'));
      }
    });
  }

  finalizarTiempo() {
    if (!this.tiempoActivo?.id) return;
    this.tiempoService.finalizar(this.tiempoActivo.id).subscribe({
      next: () => {
        this.errorService.success('Tiempo finalizado');
        this.refrescarPanelTiempo();
      },
      error: (err) => {
        console.error('Error finishing time:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo finalizar el tiempo.'));
      }
    });
  }

  cancelarTiempo() {
    if (!this.tiempoActivo?.id) return;
    this.tiempoService.cancelar(this.tiempoActivo.id).subscribe({
      next: () => {
        this.errorService.error('Tiempo cancelado');
        this.refrescarPanelTiempo();
      },
      error: (err) => {
        console.error('Error canceling time:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo cancelar el tiempo.'));
      }
    });
  }

  loadDependencias() {
    if (!this.selectedTarea?.id) return;
    this.tareaDependenciaService.getDeTarea(this.selectedTarea.id).subscribe({
      next: (data) => {
        this.dependencias = data;
        this.buildTareasDelProyecto();
      },
      error: (err) => {
        console.error('Error loading dependencias:', err);
        this.errorService.error('No se pudieron cargar las dependencias.');
      }
    });
  }

  buildTareasDelProyecto() {
    const tareaId = this.selectedTarea?.id;
    const proyectoId = this.selectedTarea?.proyectoId;
    const yaAgregadas = new Set(this.dependencias.map(d => d.tareaDependienteId));
    this.tareasDelProyecto = this.tasks.filter(t =>
      t.id !== tareaId && t.proyectoId === proyectoId && !yaAgregadas.has(t.id!)
    );
  }

  agregarDependencia() {
    if (!this.selectedTarea?.id || !this.tareaDependienteSeleccionada) return;
    this.tareaDependenciaService.agregar(this.selectedTarea.id, +this.tareaDependienteSeleccionada).subscribe({
      next: () => {
        this.errorService.success('Dependencia agregada');
        this.tareaDependienteSeleccionada = '';
        this.loadDependencias();
      },
      error: (err) => {
        console.error('Error adding dependencia:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo agregar la dependencia.'));
      }
    });
  }

  quitarDependencia(id: number) {
    this.tareaDependenciaService.eliminar(id).subscribe({
      next: () => {
        this.errorService.success('Dependencia eliminada');
        this.loadDependencias();
      },
      error: (err) => {
        console.error('Error deleting dependencia:', err);
        this.errorService.error('No se pudo eliminar la dependencia.');
      }
    });
  }

  getEstadoTiempoBadge(estado?: string): string {
    const map: { [k: string]: string } = {
      'EN_PROGRESO': 'badge-warning',
      'FINALIZADO': 'badge-success',
      'CANCELADO': 'badge-danger'
    };
    return map[estado || ''] || 'badge-info';
  }

  private extractErrorMessage(err: any, fallback: string): string {
    const details = err?.error?.detalles;
    if (Array.isArray(details) && details.length > 0) {
      return details.join('. ');
    }
    return err?.error?.message || fallback;
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.showTiempoModal = false;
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
