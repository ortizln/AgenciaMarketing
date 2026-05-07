import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { UsuarioService } from '../../services/usuario.service';
import { Usuario } from '../../models/usuario.model';

@Component({
  selector: 'app-usuario-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="container">
      <h1>{{ isEdit ? 'Editar' : 'Nuevo' }} Empleado</h1>
      <form (ngSubmit)="save()">
        <div class="form-group">
          <label>Nombre</label>
          <input [(ngModel)]="usuario.nombre" name="nombre" required />
        </div>
        <div class="form-group">
          <label>Email</label>
          <input [(ngModel)]="usuario.email" name="email" type="email" required />
        </div>
        @if (!isEdit) {
          <div class="form-group">
            <label>Contraseña</label>
            <input [(ngModel)]="usuario.password" name="password" type="password" required />
          </div>
        }
        <div class="form-group">
          <label>Rol</label>
          <select [(ngModel)]="usuario.rol" name="rol">
            <option value="ADMIN">Admin</option>
            <option value="MANAGER">Manager</option>
            <option value="EMPLEADO">Empleado</option>
          </select>
        </div>
        <div class="form-group">
          <label>Tipo de Pago</label>
          <select [(ngModel)]="usuario.tipoPago" name="tipoPago">
            <option value="FIJO">Fijo</option>
            <option value="POR_TAREA">Por Tarea</option>
          </select>
        </div>
        <div class="form-group">
          <label>Salario Fijo</label>
          <input [(ngModel)]="usuario.salarioFijo" name="salarioFijo" type="number" />
        </div>
        <div class="form-group">
          <label>Estado</label>
          <select [(ngModel)]="usuario.estado" name="estado">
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
    input, select { width: 100%; padding: 8px; border:1px solid #ddd; border-radius: 4px; }
    .btn-primary { background: #007bff; color: white; padding: 10px 20px; border: none; border-radius: 4px; margin-right: 10px; cursor: pointer; }
    .btn-secondary { background: #6c757d; color: white; padding: 10px 20px; border: none; border-radius: 4px; cursor: pointer; }
  `]
})
export class UsuarioFormComponent implements OnInit {
  usuario: Usuario = {
    nombre: '',
    email: '',
    password: '',
    rol: 'EMPLEADO',
    tipoPago: 'POR_TAREA',
    estado: 'ACTIVO'
  };
  isEdit = false;

  constructor(
    private usuarioService: UsuarioService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.params['id'];
    if (id) {
      this.isEdit = true;
      this.usuarioService.getById(id).subscribe(data => this.usuario = data);
    }
  }

  save(): void {
    if (this.isEdit) {
      this.usuarioService.update(this.usuario.id!, this.usuario).subscribe(() => this.router.navigate(['/usuarios']));
    } else {
      this.usuarioService.create(this.usuario).subscribe(() => this.router.navigate(['/usuarios']));
    }
  }

  cancel(): void {
    this.router.navigate(['/usuarios']);
  }
}
