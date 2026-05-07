import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DatePipe, SlicePipe } from '@angular/common';
import { ComunicacionService } from '../../services/comunicacion.service';
import { Comunicacion } from '../../models/comunicacion.model';

@Component({
  selector: 'app-comunicaciones',
  standalone: true,
  imports: [RouterLink, DatePipe, SlicePipe],
  template: `
    <div class="container">
      <div class="header">
        <h1>Comunicaciones</h1>
        <a routerLink="/comunicaciones/nuevo" class="btn-primary">Nueva Comunicación</a>
      </div>
      @if (comunicaciones.length > 0) {
        <table>
          <thead>
            <tr>
              <th>Tipo</th>
              <th>Contenido</th>
              <th>Usuario</th>
              <th>Tarea</th>
              <th>Proyecto</th>
              <th>Fecha</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            @for (com of comunicaciones; track com.id) {
              <tr>
                <td>{{ com.tipo }}</td>
                <td>{{ com.contenido | slice:0:50 }}{{ com.contenido && com.contenido.length > 50 ? '...' : '' }}</td>
                <td>{{ com.usuarioNombre }}</td>
                <td>{{ com.tareaId || '-' }}</td>
                <td>{{ com.proyectoId || '-' }}</td>
                <td>{{ com.fecha | date:'short' }}</td>
                <td>
                  <button (click)="delete(com.id!)" class="btn-delete">Eliminar</button>
                </td>
              </tr>
            }
          </tbody>
        </table>
      } @else {
        <p>No hay comunicaciones registradas.</p>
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
    .btn-delete { color: #dc3545; border: none; background: none; cursor: pointer; }
  `]
})
export class ComunicacionesComponent implements OnInit {
  comunicaciones: Comunicacion[] = [];

  constructor(private comunicacionService: ComunicacionService) {}

  ngOnInit(): void {
    this.loadComunicaciones();
  }

  loadComunicaciones(): void {
    this.comunicacionService.getAll().subscribe(data => this.comunicaciones = data);
  }

  delete(id: number): void {
    if (confirm('¿Está seguro?')) {
      this.comunicacionService.delete(id).subscribe(() => this.loadComunicaciones());
    }
  }
}
