import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { TareaService } from '../../services/tarea.service';
import { ProyectoService } from '../../services/proyecto.service';
import { UsuarioService } from '../../services/usuario.service';
import { Tarea } from '../../models/tarea.model';
import { Proyecto } from '../../models/proyecto.model';
import { Usuario } from '../../models/usuario.model';

@Component({
  selector: 'app-tarea-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="container">
      <h1>{{ isEdit ? 'Editar' : 'Nueva' }} Tarea</h1>
      <form (ngSubmit)="save()">
        <div class="form-group">
          <label>Nombre</label>
          <input [(ngModel)]="tarea.nombre" name="nombre" required />
        </div>
        <div class="form-group">
          <label>Descripción</label>
          <textarea [(ngModel)]="tarea.descripcion" name="descripcion"></textarea>
        </div>
        <div class="form-group">
          <label>Proyecto</label>
          <select [(ngModel)]="tarea.proyectoId" name="proyectoId" required>
            @for (proyecto of proyectos; track proyecto.id) {
              <option [value]="proyecto.id">{{ proyecto.nombre }}</option>
            }
          </select>
        </div>
        <div class="form-group">
          <label>Asignado a</label>
          <select [(ngModel)]="tarea.asignadoAId" name="asignadoAId" required>
            @for (usuario of usuarios; track usuario.id) {
              <option [value]="usuario.id">{{ usuario.nombre }} ({{ usuario.rol }})</option>
            }
          </select>
        </div>
        <div class="form-group">
          <label>Fecha Límite</label>
          <input [(ngModel)]="tarea.fechaLimite" name="fechaLimite" type="date" required />
        </div>
        <div class="form-group">
          <label>Valor Económico</label>
          <input [(ngModel)]="tarea.valorEconomico" name="valorEconomico" type="number" step="0.01" />
        </div>
        <div class="form-group">
          <label>Estado</label>
          <select [(ngModel)]="tarea.estado" name="estado">
            <option value="PENDIENTE">Pendiente</option>
            <option value="EN_PROCESO">En Proceso</option>
            <option value="ENTREGADO">Entregado</option>
            <option value="APROBADO">Aprobado</option>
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
export class TareaFormComponent implements OnInit {
  tarea: Tarea = {
    nombre: '',
    descripcion: '',
    fechaLimite: '',
    estado: 'PENDIENTE',
    valorEconomico: 0,
    proyectoId: 0,
    asignadoAId: 0
  };
  proyectos: Proyecto[] = [];
  usuarios: Usuario[] = [];
  isEdit = false;

  constructor(
    private tareaService: TareaService,
    private proyectoService: ProyectoService,
    private usuarioService: UsuarioService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.proyectoService.getAll().subscribe(data => this.proyectos = data);
    this.usuarioService.getAll().subscribe(data => this.usuarios = data);

    const id = this.route.snapshot.params['id'];
    if (id) {
      this.isEdit = true;
      this.tareaService.getById(id).subscribe(data => this.tarea = data);
    }
  }

  save(): void {
    if (this.isEdit) {
      this.tareaService.update(this.tarea.id!, this.tarea).subscribe(() => this.router.navigate(['/tareas']));
    } else {
      this.tareaService.create(this.tarea).subscribe(() => this.router.navigate(['/tareas']));
    }
  }

  cancel(): void {
    this.router.navigate(['/tareas']);
  }
}
