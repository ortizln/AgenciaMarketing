import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { PagoService } from '../../services/pago.service';
import { UsuarioService } from '../../services/usuario.service';
import { Pago } from '../../models/pago.model';
import { Usuario } from '../../models/usuario.model';

@Component({
  selector: 'app-pago-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="container">
      <h1>{{ isEdit ? 'Editar' : 'Nuevo' }} Pago</h1>
      <form (ngSubmit)="save()">
        <div class="form-group">
          <label>Usuario</label>
          <select [(ngModel)]="pago.usuarioId" name="usuarioId" required>
            @for (usuario of usuarios; track usuario.id) {
              <option [value]="usuario.id">{{ usuario.nombre }}</option>
            }
          </select>
        </div>
        <div class="form-group">
          <label>Monto</label>
          <input [(ngModel)]="pago.monto" name="monto" type="number" step="0.01" required />
        </div>
        <div class="form-group">
          <label>Fecha Pago</label>
          <input [(ngModel)]="pago.fechaPago" name="fechaPago" type="date" required />
        </div>
        <div class="form-group">
          <label>Estado</label>
          <select [(ngModel)]="pago.estado" name="estado">
            <option value="PENDIENTE">Pendiente</option>
            <option value="PAGADO">Pagado</option>
          </select>
        </div>
        <div class="form-group">
          <label>Notas</label>
          <textarea [(ngModel)]="pago.notas" name="notas"></textarea>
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
export class PagoFormComponent implements OnInit {
  pago: Pago = {
    usuarioId: 0,
    monto: 0,
    fechaPago: '',
    estado: 'PENDIENTE'
  };
  usuarios: Usuario[] = [];
  isEdit = false;

  constructor(
    private pagoService: PagoService,
    private usuarioService: UsuarioService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.usuarioService.getAll().subscribe(data => this.usuarios = data);

    const id = this.route.snapshot.params['id'];
    if (id) {
      this.isEdit = true;
      this.pagoService.getById(id).subscribe(data => this.pago = data);
    }
  }

  save(): void {
    if (this.isEdit) {
      this.pagoService.update(this.pago.id!, this.pago).subscribe(() => this.router.navigate(['/pagos']));
    } else {
      this.pagoService.create(this.pago).subscribe(() => this.router.navigate(['/pagos']));
    }
  }

  cancel(): void {
    this.router.navigate(['/pagos']);
  }
}
