import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ClienteService } from '../../services/cliente.service';
import { Cliente } from '../../models/cliente.model';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="container">
      <div class="header">
        <h1>Gestión de Clientes</h1>
        <a routerLink="/clientes/nuevo" class="btn-primary">Nuevo Cliente</a>
      </div>
      <table>
        <thead>
          <tr>
            <th>Empresa</th>
            <th>Contacto</th>
            <th>Email</th>
            <th>Teléfono</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          @for (cliente of clientes; track cliente.id) {
            <tr>
              <td>{{ cliente.nombreEmpresa }}</td>
              <td>{{ cliente.contactoNombre }}</td>
              <td>{{ cliente.contactoEmail }}</td>
              <td>{{ cliente.contactoTelefono }}</td>
              <td>{{ cliente.estado }}</td>
              <td>
                <a [routerLink]="['/clientes/editar', cliente.id]" class="btn-edit">Editar</a>
                <button (click)="delete(cliente.id!)" class="btn-delete">Eliminar</button>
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
export class ClientesComponent implements OnInit {
  clientes: Cliente[] = [];

  constructor(private clienteService: ClienteService) {}

  ngOnInit(): void {
    this.loadClientes();
  }

  loadClientes(): void {
    this.clienteService.getAll().subscribe(data => this.clientes = data);
  }

  delete(id: number): void {
    if (confirm('¿Está seguro?')) {
      this.clienteService.delete(id).subscribe(() => this.loadClientes());
    }
  }
}
