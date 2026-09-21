import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ErrorService } from '../../services/error.service';
import { PlantillaService } from '../../services/plantilla.service';
import { PlantillaProyecto, PlantillaTarea } from '../../models/plantilla.model';

@Component({
  selector: 'app-plantillas',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './plantillas.component.html',
  styleUrls: ['./plantillas.component.css']
})
export class PlantillasComponent implements OnInit {
  plantillas: PlantillaProyecto[] = [];
  totalPlantillas = 0;
  activasPlantillas = 0;

  loading = false;
  errorMessage = '';
  searchTerm = '';

  showModal = false;
  showDeleteConfirm = false;
  saving = false;
  isEditing = false;
  selected: any = {};
  selectedIndex = 0;
  plantillaToToggle: any = null;

  constructor(
    private authService: AuthService,
    private errorService: ErrorService,
    private plantillaService: PlantillaService
  ) {}

  ngOnInit() {
    this.loadPlantillas();
  }

  loadPlantillas() {
    this.loading = true;
    this.errorMessage = '';
    this.plantillaService.getAll().subscribe({
      next: (data) => {
        this.plantillas = data;
        this.calculateStats();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading plantillas:', err);
        this.errorMessage = 'No se pudieron cargar las plantillas. Verifica la conexión con el servidor.';
        this.loading = false;
      }
    });
  }

  calculateStats() {
    this.totalPlantillas = this.plantillas.length;
    this.activasPlantillas = this.plantillas.filter(p => p.activo).length;
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  openNewModal() {
    this.isEditing = false;
    this.selected = {
      nombre: '',
      descripcion: '',
      activo: true,
      tareas: [this.newTarea()] as PlantillaTarea[]
    };
    this.selectedIndex = 0;
    this.showModal = true;
  }

  editPlantilla(plantilla: any) {
    this.isEditing = true;
    this.selected = {
      ...plantilla,
      tareas: (plantilla.tareas?.length ? plantilla.tareas : [{}]).map((t: any) => ({
        id: t.id ?? undefined,
        nombre: t.nombre ?? '',
        descripcion: t.descripcion ?? '',
        orden: t.orden ?? 0,
        diasDuracion: t.diasDuracion ?? 0,
        valorEconomico: t.valorEconomico ?? 0
      }))
    };
    this.selectedIndex = 0;
    this.showModal = true;
  }

  newTarea(): PlantillaTarea {
    return {
      nombre: '',
      descripcion: '',
      orden: this.selected?.tareas?.length ?? 0,
      diasDuracion: 0,
      valorEconomico: 0
    };
  }

  addTarea() {
    this.selected.tareas.push(this.newTarea());
  }

  removeTarea(index: number) {
    this.selected.tareas.splice(index, 1);
    if (this.selectedIndex >= this.selected.tareas.length) {
      this.selectedIndex = Math.max(0, this.selected.tareas.length - 1);
    }
  }

  selectTarea(index: number) {
    this.selectedIndex = index;
  }

  save() {
    if (!this.selected.nombre) {
      return;
    }
    const payload = {
      ...this.selected,
      tareas: this.selected.tareas.map((t: any, i: number) => ({
        nombre: t.nombre,
        descripcion: t.descripcion,
        orden: i,
        diasDuracion: t.diasDuracion,
        valorEconomico: t.valorEconomico
      }))
    };
    this.saving = true;
    const request = this.isEditing
      ? this.plantillaService.update(this.selected.id, payload)
      : this.plantillaService.create(payload);
    request.subscribe({
      next: () => {
        this.saving = false;
        this.showModal = false;
        this.selected = {};
        this.errorService.success(this.isEditing ? 'Plantilla actualizada' : 'Plantilla creada');
        this.loadPlantillas();
      },
      error: (err) => {
        console.error('Error saving plantilla:', err);
        this.errorService.error(this.extractErrorMessage(err, 'No se pudo guardar la plantilla.'));
        this.saving = false;
      }
    });
  }

  confirmToggle(plantilla: any) {
    this.plantillaToToggle = plantilla;
    this.showDeleteConfirm = true;
  }

  toggle() {
    if (this.plantillaToToggle?.id) {
      const desactivando = this.plantillaToToggle.activo;
      this.plantillaService.toggleActivo(this.plantillaToToggle.id).subscribe({
        next: () => {
          this.showDeleteConfirm = false;
          this.plantillaToToggle = null;
          this.errorService.success(desactivando ? 'Plantilla desactivada' : 'Plantilla activada');
          this.loadPlantillas();
        },
        error: (err) => {
          console.error('Error toggling plantilla:', err);
          this.errorService.error('No se pudo cambiar el estado de la plantilla.');
        }
      });
    }
  }

  closeModal() {
    this.showModal = false;
    this.showDeleteConfirm = false;
    this.selected = {};
    this.plantillaToToggle = null;
  }

  private extractErrorMessage(err: any, fallback: string): string {
    const details = err?.error?.detalles;
    if (Array.isArray(details) && details.length > 0) {
      return details.join('. ');
    }
    return err?.error?.message || fallback;
  }
}