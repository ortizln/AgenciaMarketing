import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ProyectoService } from '../../services/proyecto.service';
import { AuthService } from '../../services/auth.service';
import { ClienteService } from '../../services/cliente.service';
import { UsuarioService } from '../../services/usuario.service';
import { PlantillaService } from '../../services/plantilla.service';
import { ServicioService } from '../../services/servicio.service';
import { ErrorService } from '../../services/error.service';
import { ProyectoServicioService } from '../../services/proyecto-servicio.service';
import { Proyecto } from '../../models/proyecto.model';
import { Cliente } from '../../models/cliente.model';
import { Usuario } from '../../models/usuario.model';
import { PlantillaProyecto } from '../../models/plantilla.model';
import { Servicio } from '../../models/servicio.model';
import { ProyectoServicio } from '../../models/proyecto-servicio.model';

@Component({
  selector: 'app-proyectos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './proyectos.component.html',
  styleUrls: ['./proyectos.component.css']
})
export class ProyectosComponent implements OnInit {
  proyectos: Proyecto[] = [];
  clientes: Cliente[] = [];
  managers: Usuario[] = [];
  plantillas: PlantillaProyecto[] = [];
  servicios: Servicio[] = [];

  totalProjects = 0;
  inProgressProjects = 0;
  completedProjects = 0;
  totalValue = 0;

  loading = false;
  errorMessage = '';

  showModal = false;
  showDeleteConfirm = false;
  showServiciosModal = false;
  editingProject = false;
  projectToDelete: Proyecto | null = null;

  newProject: Partial<Proyecto> = {
    nombre: '',
    descripcion: '',
    fechaInicio: new Date().toISOString().split('T')[0],
    porcentajeAvance: 0,
    valorProyecto: 0
  };

  // Asignación de servicios
  selectedProyecto: Proyecto | null = null;
  proyectoServicios: ProyectoServicio[] = [];
  rentabilidad: Proyecto | null = null;
  savingServicio = false;
  newServicioAsignacion: any = {
    servicioId: null,
    precioAcordado: null,
    costoEstimado: null,
    horasEstimadas: null,
    observaciones: ''
  };

  constructor(
    private proyectoService: ProyectoService,
    private authService: AuthService,
    private clienteService: ClienteService,
    private usuarioService: UsuarioService,
    private plantillaService: PlantillaService,
    private servicioService: ServicioService,
    private errorService: ErrorService,
    private proyectoServicioService: ProyectoServicioService
  ) {}

  ngOnInit() {
    this.loadProyectos();
    if (this.isAdminOrManager()) {
      this.loadClientes();
      this.loadManagers();
      this.loadPlantillas();
    }
    this.loadServicios();
  }

  loadProyectos() {
    this.loading = true;
    this.proyectoService.getAll().subscribe({
      next: (data) => {
        this.proyectos = data;
        this.calculateStats();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading proyectos:', err);
        this.errorMessage = 'No se pudieron cargar los proyectos.';
        this.loading = false;
      }
    });
  }

  loadClientes() {
    this.clienteService.getAll().subscribe({
      next: (data) => (this.clientes = data.filter(c => c.estado === 'ACTIVO')),
      error: (err) => console.error('Error loading clientes:', err)
    });
  }

  loadManagers() {
    this.usuarioService.getAll().subscribe({
      next: (data) => {
        this.managers = data.filter(u => u.estado === 'ACTIVO' && (u.rol === 'MANAGER' || u.rol === 'ADMIN'));
      },
      error: (err) => console.error('Error loading managers:', err)
    });
  }

  loadPlantillas() {
    this.plantillaService.getAll(true).subscribe({
      next: (data) => (this.plantillas = data),
      error: (err) => console.error('Error loading plantillas:', err)
    });
  }

  loadServicios() {
    this.servicioService.getAll(true).subscribe({
      next: (data) => (this.servicios = data),
      error: (err) => console.error('Error loading servicios:', err)
    });
  }

  onServicioSelect() {
    const servicio = this.servicios.find(s => s.id === Number(this.newServicioAsignacion.servicioId));
    if (servicio) {
      this.newServicioAsignacion.precioAcordado = servicio.precioBase;
      this.newServicioAsignacion.costoEstimado = servicio.costoEstimado;
      this.newServicioAsignacion.horasEstimadas = servicio.horasEstimadas;
    }
  }

  openServiciosModal(project: Proyecto) {
    this.selectedProyecto = project;
    this.showServiciosModal = true;
    this.proyectoServicios = [];
    this.rentabilidad = null;
    this.newServicioAsignacion = {
      servicioId: null,
      precioAcordado: null,
      costoEstimado: null,
      horasEstimadas: null,
      observaciones: ''
    };
    this.loadProyectoServicios();
  }

  loadProyectoServicios() {
    if (!this.selectedProyecto?.id) return;
    this.proyectoServicioService.getByProyecto(this.selectedProyecto.id).subscribe({
      next: (data) => (this.proyectoServicios = data),
      error: (err) => console.error('Error loading proyecto servicios:', err)
    });
    this.proyectoServicioService.getRentabilidad(this.selectedProyecto.id).subscribe({
      next: (data) => (this.rentabilidad = data),
      error: (err) => console.error('Error loading rentabilidad:', err)
    });
  }

  asignarServicio() {
    if (!this.selectedProyecto?.id || !this.newServicioAsignacion.servicioId) return;
    this.savingServicio = true;
    this.proyectoServicioService.asignar(this.selectedProyecto.id, this.newServicioAsignacion).subscribe({
      next: () => {
        this.savingServicio = false;
        this.errorService.success('Servicio asignado al proyecto');
        this.newServicioAsignacion = {
          servicioId: null,
          precioAcordado: null,
          costoEstimado: null,
          horasEstimadas: null,
          observaciones: ''
        };
        this.loadProyectoServicios();
        this.loadProyectos();
      },
      error: (err) => {
        console.error('Error assigning servicio:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo asignar el servicio.'));
        this.savingServicio = false;
      }
    });
  }

  quitarServicio(item: ProyectoServicio) {
    if (!this.selectedProyecto?.id || !item.id) return;
    this.proyectoServicioService.quitar(this.selectedProyecto.id, item.id).subscribe({
      next: () => {
        this.errorService.success('Servicio retirado del proyecto');
        this.loadProyectoServicios();
        this.loadProyectos();
      },
      error: (err) => {
        console.error('Error removing servicio:', err);
        this.errorService.error('No se pudo retirar el servicio.');
      }
    });
  }

  calculateStats() {
    this.totalProjects = this.proyectos.length;
    this.inProgressProjects = this.proyectos.filter(p => p.estado === 'EN_PROGRESO').length;
    this.completedProjects = this.proyectos.filter(p => p.estado === 'FINALIZADO').length;
    this.totalValue = this.proyectos.reduce((sum, p) => sum + (p.valorProyecto || 0), 0);
  }

  getStatusBadge(estado: string): string {
    const statusMap: { [key: string]: string } = {
      'EN_PROGRESO': 'badge-warning',
      'FINALIZADO': 'badge-success',
      'PENDIENTE': 'badge-warning',
      'CANCELADO': 'badge-danger'
    };
    return statusMap[estado] || 'badge-info';
  }

  getProgressBarClass(value: number): string {
    if (value < 30) return 'bg-progress-low';
    if (value < 70) return 'bg-progress-mid';
    return 'bg-progress-high';
  }

  isAdmin(): boolean {
    return this.authService.hasRole('ADMIN');
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  openNewProjectModal() {
    this.editingProject = false;
    this.newProject = {
      nombre: '',
      descripcion: '',
      fechaInicio: new Date().toISOString().split('T')[0],
      porcentajeAvance: 0,
      valorProyecto: 0
    };
    this.showModal = true;
  }

  editProject(project: Proyecto) {
    this.editingProject = true;
    this.newProject = { ...project };
    this.showModal = true;
  }

  saveProject() {
    const payload: any = { ...this.newProject };
    if (!this.editingProject) {
      payload.plantillaId = this.newProject.plantillaId ? Number(this.newProject.plantillaId) : null;
    }
    const request = this.editingProject && this.newProject.id
      ? this.proyectoService.update(this.newProject.id, payload as Proyecto)
      : this.proyectoService.create(payload as Proyecto);
    request.subscribe({
      next: () => {
        this.closeModal();
        this.errorService.success(this.editingProject ? 'Proyecto actualizado' : 'Proyecto creado');
        this.loadProyectos();
      },
      error: (err) => {
        console.error('Error saving project:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo guardar el proyecto.'));
      }
    });
  }

  deleteProject(project: Proyecto) {
    this.projectToDelete = project;
    this.showDeleteConfirm = true;
  }

  confirmDeleteProject() {
    if (this.projectToDelete?.id) {
      this.proyectoService.delete(this.projectToDelete.id).subscribe({
        next: () => {
          this.loadProyectos();
          this.showDeleteConfirm = false;
          this.projectToDelete = null;
        },
        error: (err) => console.error('Error deleting project:', err)
      });
    }
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.showServiciosModal = false;
    this.editingProject = false;
    this.projectToDelete = null;
    this.selectedProyecto = null;
    this.proyectoServicios = [];
    this.rentabilidad = null;
    this.newProject = {
      nombre: '',
      descripcion: '',
      fechaInicio: new Date().toISOString().split('T')[0],
      porcentajeAvance: 0,
      valorProyecto: 0
    };
  }

  private extractErrorMessage(err: any, fallback: string): string {
    const details = err?.error?.detalles;
    if (Array.isArray(details) && details.length > 0) {
      return details.join('. ');
    }
    return err?.error?.message || fallback;
  }

  margen(): number {
    if (!this.rentabilidad) return 0;
    return this.rentabilidad.totalAcordado ?? 0;
  }

  costo(): number {
    if (!this.rentabilidad) return 0;
    return this.rentabilidad.totalCosto ?? 0;
  }

  rentabilidadAbsoluta(): number {
    return this.margen() - this.costo();
  }

  rentabilidadPct(): number {
    if (this.margen() <= 0) return 0;
    return Math.round((this.rentabilidadAbsoluta() / this.margen()) * 100);
  }

  formatear(valor: number | undefined | null): string {
    return (valor ?? 0).toLocaleString('es-ES', { style: 'currency', currency: 'USD', minimumFractionDigits: 2 });
  }

  getServicioNombre(id: number | undefined): string {
    const s = this.servicios.find(sv => sv.id === id);
    return s ? s.nombre : (id ? `#${id}` : '');
  }

  margenServicio(item: ProyectoServicio): number {
    return (item.precioAcordado ?? 0) - (item.costoEstimado ?? 0);
  }
}
