import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TareaService } from '../../services/tarea.service';
import { ProyectoService } from '../../services/proyecto.service';
import { Tarea } from '../../models/tarea.model';
import { Proyecto } from '../../models/proyecto.model';

@Component({
  selector: 'app-tareas',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="container">
      <div class="header">
        <h1>Gestión de Tareas</h1>
        <a routerLink="/tareas/nuevo" class="btn-primary">Nueva Tarea</a>
      </div>
      @if (tareas.length > 0) {
        <table>
          <thead>
            <tr>
              <th>Nombre</th>
              <th>Proyecto</th>
              <th>Asignado a</th>
              <th>Estado</th>
              <th>Fecha Límite</th>
              <th>Valor</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            @for (tarea of tareas; track tarea.id) {
              <tr>
                <td>{{ tarea.nombre }}</td>
                <td>{{ tarea.proyectoNombre }}</td>
                <td>{{ tarea.asignadoANombre }}</td>
                <td>{{ tarea.estado }}</td>
                <td>{{ tarea.fechaLimite }}</td>
                <td>{{ tarea.valorEconomico }}</td>
                <td>
                  <a [routerLink]="['/tareas/editar', tarea.id]" class="btn-edit">Editar</a>
                  <button (click)="delete(tarea.id!)" class="btn-delete">Eliminar</button>
                </td>
              </tr>
            }
          </tbody>
        </table>
      } @else {
        <p>No hay tareas registradas.</p>
      }
    </div>
  `,
  styles: [`
    .container { padding: 20px; }
    .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
    table { width: 100%; border-collapse: collapse; background: white; }
    th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
    th { background: #f8f9fa; }
    .btn-primary { background: #007bff; color: white; padding: 8px 16px; border-radius: 4px; text-decoration: none; }
    .btn-edit { color: #007bff; text-decoration: none; margin-right: 10px; }
    .btn-delete { color: #dc3545; border: none; background: none; cursor: pointer; }
  `]
})
export class TareasComponent implements OnInit {
  tareas: Tarea[] = [];

  constructor(private tareaService: TareaService) {}

  ngOnInit(): void {
    this.loadTareas();
  }

  loadTareas(): void {
    this.tareaService.getAll().subscribe(data => this.tareas = data);
  }

  delete(id: number): void {
    if (confirm('¿Está seguro?')) {
      this.tareaService.delete(id).subscribe(() => this.loadTareas());
    }
  }
}
