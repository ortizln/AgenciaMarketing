import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ComunicacionService } from '../../services/comunicacion.service';
import { TareaService } from '../../services/tarea.service';
import { ProyectoService } from '../../services/proyecto.service';
import { UsuarioService } from '../../services/usuario.service';
import { Comunicacion } from '../../models/comunicacion.model';
import { Tarea } from '../../models/tarea.model';
import { Proyecto } from '../../models/proyecto.model';

@Component({
  selector: 'app-comunicacion-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="container">
      <h1>Nueva Comunicación</h1>
      <form (ngSubmit)="save()">
        <div class="form-group">
          <label>Tipo</label>
          <select [(ngModel)]="comunicacion.tipo" name="tipo" required>
            <option value="CORREO">Correo</option>
            <option value="COMENTARIO">Comentario</option>
          </select>
        </div>
        <div class="form-group">
          <label>Contenido</label>
          <textarea [(ngModel)]="comunicacion.contenido" name="contenido" required></textarea>
        </div>
        <div class="form-group">
          <label>Tarea (opcional)</label>
          <select [(ngModel)]="comunicacion.tareaId" name="tareaId">
            <option [value]="null">- Ninguna -</option>
            @for (tarea of tareas; track tarea.id) {
              <option [value]="tarea.id">{{ tarea.nombre }}</option>
            }
          </select>
        </div>
        <div class="form-group">
          <label>Proyecto (opcional)</label>
          <select [(ngModel)]="comunicacion.proyectoId" name="proyectoId">
            <option [value]="null">- Ninguno -</option>
            @for (proyecto of proyectos; track proyecto.id) {
              <option [value]="proyecto.id">{{ proyecto.nombre }}</option>
            }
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
export class ComunicacionFormComponent implements OnInit {
  comunicacion: Comunicacion = {
    tipo: 'COMENTARIO',
    contenido: '',
    usuarioId: 0,
    tareaId: undefined,
    proyectoId: undefined
  };
  tareas: Tarea[] = [];
  proyectos: Proyecto[] = [];

  constructor(
    private comunicacionService: ComunicacionService,
    private tareaService: TareaService,
    private proyectoService: ProyectoService,
    private usuarioService: UsuarioService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.tareaService.getAll().subscribe(data => this.tareas = data);
    this.proyectoService.getAll().subscribe(data => this.proyectos = data);
    this.comunicacion.usuarioId = parseInt(localStorage.getItem('usuarioId') || '0');
  }

  save(): void {
    this.comunicacionService.create(this.comunicacion).subscribe(() => this.router.navigate(['/comunicaciones']));
  }

  cancel(): void {
    this.router.navigate(['/comunicaciones']);
  }
}
