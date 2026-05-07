import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { DashboardService } from '../../services/dashboard.service';
import { AuthService } from '../../services/auth.service';
import { Dashboard } from '../../models/dashboard.model';
import { SidebarComponent } from '../sidebar/sidebar.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [SidebarComponent],
  template: `
    <div class="dashboard">
      <app-sidebar></app-sidebar>
      <div class="content">
        <h1>Dashboard</h1>
        <div class="cards">
          <div class="card">
            <h3>Tareas Pendientes</h3>
            <p class="number">{{ dashboard?.tareasPendientes || 0 }}</p>
          </div>
          <div class="card">
            <h3>Proyectos Activos</h3>
            <p class="number">{{ dashboard?.proyectosActivos || 0 }}</p>
          </div>
          <div class="card">
            <h3>Pagos Pendientes</h3>
            <p class="number">{{ dashboard?.pagosPendientes || 0 }}</p>
          </div>
        </div>
        @if (productividad.length > 0) {
          <div class="productividad">
            <h2>Productividad por Usuario</h2>
            @for (item of productividad; track item.usuario) {
              <div class="prod-item">
                <span>{{ item.usuario }}</span>
                <span>{{ item.tareasAprobadas }} tareas</span>
              </div>
            }
          </div>
        }
      </div>
    </div>
  `,
  styles: [`
    .dashboard { display: flex; }
    .content { flex: 1; padding: 20px; }
    .cards { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; margin-bottom: 30px; }
    .card { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
    .number { font-size: 36px; font-weight: bold; color: #007bff; }
    .productividad { background: white; padding: 20px; border-radius: 8px; }
    .prod-item { display: flex; justify-content: space-between; padding: 10px; border-bottom: 1px solid #eee; }
  `]
})
export class DashboardComponent implements OnInit {
  dashboard?: Dashboard;
  productividad: any[] = [];

  constructor(private dashboardService: DashboardService, private authService: AuthService, private router: Router) {}

  ngOnInit(): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }
    this.dashboardService.getDashboard().subscribe({
      next: (data) => {
        this.dashboard = data;
        this.productividad = data.productividadPorUsuario || [];
      }
    });
  }
}
