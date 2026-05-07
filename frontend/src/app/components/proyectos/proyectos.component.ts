import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProyectoService } from '../../services/proyecto.service';
import { ClienteService } from '../../services/cliente.service';
import { UsuarioService } from '../../services/usuario.service';
import { Proyecto } from '../../models/proyecto.model';
import { Cliente } from '../../models/cliente.model';
import { Usuario } from '../../models/usuario.model';

@Component({
  selector: 'app-proyectos',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="container">
      <div class="header">
        <h1>Gestión de Proyectos</h1>
        <a routerLink="/proyectos/nuevo" class="btn-primary">Nuevo Proyecto</a>
      </div>
      <table>
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Cliente</th>
            <th>Manager</th>
            <th>Estado</th>
            <th>Avance</th>
            <th>Fecha Inicio</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          @for (proyecto of proyectos; track proyecto.id) {
            <tr>
              <td>{{ proyecto.nombre }}</td>
              <td>{{ proyecto.clienteNombre }}</td>
              <td>{{ proyecto.managerNombre }}</td>
              <td>{{ proyecto.estado }}</td>
              <td>{{ proyecto.porcentajeAvance }}%</td>
              <td>{{ proyecto.fechaInicio }}</td>
              <td>
                <a [routerLink]="['/proyectos/editar', proyecto.id]" class="btn-edit">Editar</a>
                <button (click)="delete(proyecto.id!)" class="btn-delete">Eliminar</button>
              </td>
            </tr>
          }
        </tbody>
      </table>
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
export class ProyectosComponent implements OnInit {
  proyectos: Proyecto[] = [];

  constructor(private proyectoService: ProyectoService) {}

  ngOnInit(): void {
    this.loadProyectos();
  }

  loadProyectos(): void {
    this.proyectoService.getAll().subscribe(data => this.proyectos = data);
  }

  delete(id: number): void {
    if (confirm('¿Está seguro?')) {
      this.proyectoService.delete(id).subscribe(() => this.loadProyectos());
    }
  }
}
