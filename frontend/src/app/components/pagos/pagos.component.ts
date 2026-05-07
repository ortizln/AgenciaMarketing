import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PagoService } from '../../services/pago.service';
import { UsuarioService } from '../../services/usuario.service';
import { Pago } from '../../models/pago.model';
import { Usuario } from '../../models/usuario.model';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-pagos',
  standalone: true,
  imports: [RouterLink, FormsModule],
  template: `
    <div class="container">
      <div class="header">
        <h1>Gestión de Pagos</h1>
        <a routerLink="/pagos/nuevo" class="btn-primary">Nuevo Pago</a>
      </div>
      <table>
        <thead>
          <tr>
            <th>Usuario</th>
            <th>Monto</th>
            <th>Fecha Pago</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          @for (pago of pagos; track pago.id) {
            <tr>
              <td>{{ pago.usuarioNombre }}</td>
              <td>{{ pago.monto }}</td>
              <td>{{ pago.fechaPago }}</td>
              <td>{{ pago.estado }}</td>
              <td>
                <a [routerLink]="['/pagos/editar', pago.id]" class="btn-edit">Editar</a>
                <button (click)="delete(pago.id!)" class="btn-delete">Eliminar</button>
              </td>
            </tr>
          }
        </tbody>
      </table>
      <div class="generar-pago">
        <h3>Generar Pago Automático</h3>
        <select [(ngModel)]="selectedUsuario" class="form-control">
          <option [value]="0">Seleccione un usuario...</option>
          @for (usuario of usuarios; track usuario.id) {
            <option [value]="usuario.id">{{ usuario.nombre }}</option>
          }
        </select>
        <button (click)="generarPago()" class="btn-primary">Generar</button>
      </div>
    </div>
  `,
  styles: [`
    .container { padding: 20px; }
    .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
    table { width: 100%; border-collapse: collapse; background: white; margin-bottom: 30px; }
    th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
    th { background: #f8f9fa; }
    .btn-primary { background: #007bff; color: white; padding: 8px 16px; border-radius: 4px; text-decoration: none; margin-left: 10px; }
    .btn-edit { color: #007bff; text-decoration: none; margin-right: 10px; }
    .btn-delete { color: #dc3545; border: none; background: none; cursor: pointer; }
    .generar-pago { background: white; padding: 20px; border-radius: 8px; }
    .generar-pago select { padding: 8px; margin-right: 10px; }
  `]
})
export class PagosComponent implements OnInit {
  pagos: Pago[] = [];
  usuarios: Usuario[] = [];
  selectedUsuario = 0;

  constructor(private pagoService: PagoService, private usuarioService: UsuarioService) {}

  ngOnInit(): void {
    this.loadPagos();
    this.usuarioService.getAll().subscribe(data => this.usuarios = data);
  }

  loadPagos(): void {
    this.pagoService.getAll().subscribe(data => this.pagos = data);
  }

  delete(id: number): void {
    if (confirm('¿Está seguro?')) {
      this.pagoService.delete(id).subscribe(() => this.loadPagos());
    }
  }

  generarPago(): void {
    if (this.selectedUsuario > 0) {
      this.pagoService.generarPago(this.selectedUsuario).subscribe(() => this.loadPagos());
    }
  }
}
