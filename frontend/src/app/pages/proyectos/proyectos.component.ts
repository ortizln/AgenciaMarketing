import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ProyectoService } from '../../services/proyecto.service';
import { AuthService } from '../../services/auth.service';
import { Proyecto } from '../../models/proyecto.model';
import { Cliente } from '../../models/cliente.model';
import { Usuario } from '../../models/usuario.model';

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

  totalProjects = 0;
  inProgressProjects = 0;
  completedProjects = 0;
  totalValue = 0;

  showModal = false;
  showDeleteConfirm = false;
  editingProject = false;
  projectToDelete: Proyecto | null = null;

  newProject: Partial<Proyecto> = {
    nombre: '',
    descripcion: '',
    fechaInicio: new Date().toISOString().split('T')[0],
    porcentajeAvance: 0,
    valorProyecto: 0
  };

  constructor(
    private proyectoService: ProyectoService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.loadProyectos();
    if (this.isAdminOrManager()) {
      this.loadClientes();
      this.loadManagers();
    }
  }

  loadProyectos() {
    this.proyectoService.getAll().subscribe({
      next: (data) => {
        this.proyectos = data;
        this.calculateStats();
      },
      error: (err) => console.error('Error loading proyectos:', err)
    });
  }

  loadClientes() {
    // TODO: cargar desde ClienteService
  }

  loadManagers() {
    // TODO: cargar desde UsuarioService (solo managers/admins)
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
    if (this.editingProject && this.newProject.id) {
      this.proyectoService.update(this.newProject.id, this.newProject as Proyecto).subscribe({
        next: () => {
          this.closeModal();
          this.loadProyectos();
        },
        error: (err) => console.error('Error updating project:', err)
      });
    } else {
      this.proyectoService.create(this.newProject as Proyecto).subscribe({
        next: () => {
          this.closeModal();
          this.loadProyectos();
        },
        error: (err) => console.error('Error creating project:', err)
      });
    }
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
    this.editingProject = false;
    this.projectToDelete = null;
    this.newProject = {
      nombre: '',
      descripcion: '',
      fechaInicio: new Date().toISOString().split('T')[0],
      porcentajeAvance: 0,
      valorProyecto: 0
    };
  }
}
