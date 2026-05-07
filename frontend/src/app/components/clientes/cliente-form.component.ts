import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ClienteService } from '../../services/cliente.service';
import { Cliente } from '../../models/cliente.model';

@Component({
  selector: 'app-cliente-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="container">
      <h1>{{ isEdit ? 'Editar' : 'Nuevo' }} Cliente</h1>
      <form (ngSubmit)="save()">
        <div class="form-group">
          <label>Nombre Empresa</label>
          <input [(ngModel)]="cliente.nombreEmpresa" name="nombreEmpresa" required />
        </div>
        <div class="form-group">
          <label>Nombre Contacto</label>
          <input [(ngModel)]="cliente.contactoNombre" name="contactoNombre" />
        </div>
        <div class="form-group">
          <label>Email Contacto</label>
          <input [(ngModel)]="cliente.contactoEmail" name="contactoEmail" type="email" />
        </div>
        <div class="form-group">
          <label>Teléfono</label>
          <input [(ngModel)]="cliente.contactoTelefono" name="contactoTelefono" />
        </div>
        <div class="form-group">
          <label>Dirección</label>
          <textarea [(ngModel)]="cliente.direccion" name="direccion"></textarea>
        </div>
        <div class="form-group">
          <label>Estado</label>
          <select [(ngModel)]="cliente.estado" name="estado">
            <option value="ACTIVO">Activo</option>
            <option value="INACTIVO">Inactivo</option>
          </select>
        </div>
        <button type="submit" class="btn-primary">Guardar</button>
        <button type="button" (click)="cancel()" class="btn-secondary">Cancelar</button>
      </form>
    </div>
  `,
  styles: [`
    .container { padding: 20px; max-width: 600px; }
    .form-group { margin-bottom: 15px; }
    label { display: block; margin-bottom: 5px; font-weight: bold; }
    input, select, textarea { width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px; }
    .btn-primary { background: #007bff; color: white; padding: 10px 20px; border: none; border-radius: 4px; margin-right: 10px; cursor: pointer; }
    .btn-secondary { background: #6c757d; color: white; padding: 10px 20px; border: none; border-radius: 4px; cursor: pointer; }
  `]
})
export class ClienteFormComponent implements OnInit {
  cliente: Cliente = {
    nombreEmpresa: '',
    contactoNombre: '',
    contactoEmail: '',
    contactoTelefono: '',
    direccion: '',
    estado: 'ACTIVO'
  };
  isEdit = false;

  constructor(
    private clienteService: ClienteService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.params['id'];
    if (id) {
      this.isEdit = true;
      this.clienteService.getById(id).subscribe(data => this.cliente = data);
    }
  }

  save(): void {
    if (this.isEdit) {
      this.clienteService.update(this.cliente.id!, this.cliente).subscribe(() => this.router.navigate(['/clientes']));
    } else {
      this.clienteService.create(this.cliente).subscribe(() => this.router.navigate(['/clientes']));
    }
  }

  cancel(): void {
    this.router.navigate(['/clientes']);
  }
}
