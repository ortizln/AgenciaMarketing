import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { UsuarioService } from '../../services/usuario.service';
import { Usuario } from '../../models/usuario.model';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="container">
      <div class="header">
        <h1>Gestión de Personal</h1>
        <a routerLink="/usuarios/nuevo" class="btn-primary">Nuevo Empleado</a>
      </div>
      <table>
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Email</th>
            <th>Rol</th>
            <th>Tipo Pago</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          @for (usuario of usuarios; track usuario.id) {
            <tr>
              <td>{{ usuario.nombre }}</td>
              <td>{{ usuario.email }}</td>
              <td>{{ usuario.rol }}</td>
              <td>{{ usuario.tipoPago }}</td>
              <td>{{ usuario.estado }}</td>
              <td>
                <a [routerLink]="['/usuarios/editar', usuario.id]" class="btn-edit">Editar</a>
                <button (click)="delete(usuario.id!)" class="btn-delete">Eliminar</button>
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
    table { width:100%; border-collapse: collapse; background: white; }
    th, td { padding: 12px; text-align: left; border-bottom:1px solid #ddd; }
    th { background: #f8f9fa; }
    .btn-primary { background: #007bff; color: white; padding: 8px 16px; border-radius: 4px; text-decoration: none; }
    .btn-edit { color: #007bff; text-decoration: none; margin-right: 10px; }
    .btn-delete { color: #dc3545; border: none; background: none; cursor: pointer; }
  `]
})
export class UsuariosComponent implements OnInit {
  usuarios: Usuario[] = [];

  constructor(private usuarioService: UsuarioService) {}

  ngOnInit(): void {
    this.loadUsuarios();
  }

  loadUsuarios(): void {
    this.usuarioService.getAll().subscribe(data => this.usuarios = data);
  }

  delete(id: number): void {
    if (confirm('¿Está seguro?')) {
      this.usuarioService.delete(id).subscribe(() => this.loadUsuarios());
    }
  }
}
