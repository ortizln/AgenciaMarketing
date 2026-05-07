import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ProyectoService } from '../../services/proyecto.service';
import { ClienteService } from '../../services/cliente.service';
import { UsuarioService } from '../../services/usuario.service';
import { Proyecto } from '../../models/proyecto.model';
import { Cliente } from '../../models/cliente.model';
import { Usuario } from '../../models/usuario.model';

@Component({
  selector: 'app-proyecto-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="container">
      <h1>{{ isEdit ? 'Editar' : 'Nuevo' }} Proyecto</h1>
      <form (ngSubmit)="save()">
        <div class="form-group">
          <label>Nombre</label>
          <input [(ngModel)]="proyecto.nombre" name="nombre" required />
        </div>
        <div class="form-group">
          <label>Descripción</label>
          <textarea [(ngModel)]="proyecto.descripcion" name="descripcion"></textarea>
        </div>
        <div class="form-group">
          <label>Cliente</label>
          <select [(ngModel)]="proyecto.clienteId" name="clienteId" required>
            @for (cliente of clientes; track cliente.id) {
              <option [value]="cliente.id">{{ cliente.nombreEmpresa }}</option>
            }
          </select>
        </div>
        <div class="form-group">
          <label>Manager</label>
          <select [(ngModel)]="proyecto.managerId" name="managerId" required>
            @for (usuario of managers; track usuario.id) {
              <option [value]="usuario.id">{{ usuario.nombre }} ({{ usuario.rol }})</option>
            }
          </select>
        </div>
        <div class="form-group">
          <label>Fecha Inicio</label>
          <input [(ngModel)]="proyecto.fechaInicio" name="fechaInicio" type="date" required />
        </div>
        <div class="form-group">
          <label>Fecha Fin</label>
          <input [(ngModel)]="proyecto.fechaFin" name="fechaFin" type="date" />
        </div>
        <div class="form-group">
          <label>Estado</label>
          <select [(ngModel)]="proyecto.estado" name="estado">
            <option value="PENDIENTE">Pendiente</option>
            <option value="EN_PROGRESO">En Progreso</option>
            <option value="FINALIZADO">Finalizado</option>
          </select>
        </div>
        <div class="form-group">
          <label>Porcentaje Avance</label>
          <input [(ngModel)]="proyecto.porcentajeAvance" name="porcentajeAvance" type="number" min="0" max="100" />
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
export class ProyectoFormComponent implements OnInit {
  proyecto: Proyecto = {
    nombre: '',
    descripcion: '',
    fechaInicio: '',
    estado: 'PENDIENTE',
    porcentajeAvance: 0,
    clienteId: 0,
    managerId: 0
  };
  clientes: Cliente[] = [];
  managers: Usuario[] = [];
  isEdit = false;

  constructor(
    private proyectoService: ProyectoService,
    private clienteService: ClienteService,
    private usuarioService: UsuarioService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.clienteService.getAll().subscribe(data => this.clientes = data);
    this.usuarioService.getAll().subscribe(data => this.managers = data.filter(u => u.rol === 'MANAGER' || u.rol === 'ADMIN'));

    const id = this.route.snapshot.params['id'];
    if (id) {
      this.isEdit = true;
      this.proyectoService.getById(id).subscribe(data => this.proyecto = data);
    }
  }

  save(): void {
    if (this.isEdit) {
      this.proyectoService.update(this.proyecto.id!, this.proyecto).subscribe(() => this.router.navigate(['/proyectos']));
    } else {
      this.proyectoService.create(this.proyecto).subscribe(() => this.router.navigate(['/proyectos']));
    }
  }

  cancel(): void {
    this.router.navigate(['/proyectos']);
  }
}
