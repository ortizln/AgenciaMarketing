import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ErrorService } from '../../services/error.service';
import { ServicioService } from '../../services/servicio.service';
import { Servicio } from '../../models/servicio.model';

@Component({
  selector: 'app-servicios',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './servicios.component.html',
  styleUrls: ['./servicios.component.css']
})
export class ServiciosComponent implements OnInit {
  servicios: Servicio[] = [];
  totalServicios = 0;
  activosServicios = 0;

  loading = false;
  errorMessage = '';
  searchTerm = '';

  showModal = false;
  showDeleteConfirm = false;
  saving = false;
  isEditing = false;
  selectedServicio: any = {};
  servicioToToggle: any = null;

  constructor(
    private authService: AuthService,
    private errorService: ErrorService,
    private servicioService: ServicioService
  ) {}

  ngOnInit() {
    this.loadServicios();
  }

  loadServicios() {
    this.loading = true;
    this.errorMessage = '';
    this.servicioService.getAll().subscribe({
      next: (data) => {
        this.servicios = data;
        this.calculateStats();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading servicios:', err);
        this.errorMessage = 'No se pudieron cargar los servicios. Verifica la conexión con el servidor.';
        this.loading = false;
      }
    });
  }

  calculateStats() {
    this.totalServicios = this.servicios.length;
    this.activosServicios = this.servicios.filter(s => s.activo).length;
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  openNewServicioModal() {
    this.isEditing = false;
    this.selectedServicio = {
      nombre: '',
      descripcion: '',
      precioBase: 0,
      costoEstimado: 0,
      horasEstimadas: 0,
      activo: true
    };
    this.showModal = true;
  }

  editServicio(servicio: any) {
    this.isEditing = true;
    this.selectedServicio = { ...servicio };
    this.showModal = true;
  }

  saveServicio() {
    if (!this.selectedServicio.nombre) {
      return;
    }
    this.saving = true;
    if (this.isEditing) {
      this.servicioService.update(this.selectedServicio.id, this.selectedServicio).subscribe({
        next: () => {
          this.saving = false;
          this.showModal = false;
          this.selectedServicio = {};
          this.errorService.success('Servicio actualizado correctamente');
          this.loadServicios();
        },
        error: (err) => {
          console.error('Error updating servicio:', err);
          this.errorService.error(this.extractErrorMessage(err, 'No se pudo actualizar el servicio.'));
          this.saving = false;
        }
      });
    } else {
      this.servicioService.create(this.selectedServicio).subscribe({
        next: () => {
          this.saving = false;
          this.showModal = false;
          this.selectedServicio = {};
          this.errorService.success('Servicio creado correctamente');
          this.loadServicios();
        },
        error: (err) => {
          console.error('Error creating servicio:', err);
          this.errorService.error(this.extractErrorMessage(err, 'No se pudo crear el servicio.'));
          this.saving = false;
        }
      });
    }
  }

  confirmToggle(servicio: any) {
    this.servicioToToggle = servicio;
    this.showDeleteConfirm = true;
  }

  toggleServicio() {
    if (this.servicioToToggle?.id) {
      const desactivando = this.servicioToToggle.activo;
      this.servicioService.toggleActivo(this.servicioToToggle.id).subscribe({
        next: () => {
          this.showDeleteConfirm = false;
          this.servicioToToggle = null;
          this.errorService.success(desactivando ? 'Servicio desactivado' : 'Servicio activado');
          this.loadServicios();
        },
        error: (err) => {
          console.error('Error toggling servicio:', err);
          this.errorService.error('No se pudo cambiar el estado del servicio.');
        }
      });
    }
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.selectedServicio = {};
    this.servicioToToggle = null;
  }

  private extractErrorMessage(err: any, fallback: string): string {
    const details = err?.error?.detalles;
    if (Array.isArray(details) && details.length > 0) {
      return details.join('. ');
    }
    return err?.error?.message || fallback;
  }
}