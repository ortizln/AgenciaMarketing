import { Component, OnInit, ElementRef, ViewChild, AfterViewInit } from '@angular/core';
import { RouterModule, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="sidebar" [class.collapsed]="isCollapsed">
      <div class="sidebar-header">
        <div class="logo">
          <i class="bi bi-bar-chart-line-fill"></i>
          <span class="logo-text" *ngIf="!isCollapsed">AgenciaPro</span>
        </div>
        <button class="btn-collapse" (click)="toggleCollapse()">
          <i class="bi" [class]="isCollapsed ? 'bi-chevron-right' : 'bi-chevron-left'"></i>
        </button>
      </div>

      <nav class="sidebar-nav">
        <a routerLink="/dashboard" routerLinkActive="active" class="nav-item">
          <i class="bi bi-speedometer2"></i>
          <span *ngIf="!isCollapsed">Dashboard</span>
        </a>

        <a routerLink="/clientes" routerLinkActive="active" class="nav-item">
          <i class="bi bi-people-fill"></i>
          <span *ngIf="!isCollapsed">Clientes</span>
        </a>

        <a routerLink="/proyectos" routerLinkActive="active" class="nav-item">
          <i class="bi bi-kanban-fill"></i>
          <span *ngIf="!isCollapsed">Proyectos</span>
        </a>

        <a routerLink="/tareas" routerLinkActive="active" class="nav-item">
          <i class="bi bi-check2-square"></i>
          <span *ngIf="!isCollapsed">Tareas</span>
        </a>

        <!-- Admin/Manager Only -->
        <a *ngIf="isAdminOrManager()" routerLink="/pagos" routerLinkActive="active" class="nav-item">
          <i class="bi bi-cash-stack"></i>
          <span *ngIf="!isCollapsed">Pagos</span>
        </a>

        <!-- Admin Only -->
        <a *ngIf="isAdmin()" routerLink="/usuarios" routerLinkActive="active" class="nav-item">
          <i class="bi bi-person-gear"></i>
          <span *ngIf="!isCollapsed">Usuarios</span>
        </a>

        <a routerLink="/reportes" routerLinkActive="active" class="nav-item">
          <i class="bi bi-graph-up"></i>
          <span *ngIf="!isCollapsed">Reportes</span>
        </a>
      </nav>

      <div class="sidebar-footer" *ngIf="!isCollapsed">
        <div class="user-mini">
          <i class="bi bi-person-circle"></i>
          <div>
            <small>{{ getUserName() }}</small>
            <span class="badge badge-info">{{ getUserRole() }}</span>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    :host {
      display: block;
    }

    .sidebar {
      width: var(--sidebar-width);
      height: 100vh;
      position: fixed;
      left: 0;
      top: 0;
      background: var(--color-primary);
      color: white;
      display: flex;
      flex-direction: column;
      z-index: 1000;
      transition: width 0.3s ease;
      overflow: hidden;
    }

    .sidebar.collapsed {
      width: var(--sidebar-collapsed-width);
    }

    .sidebar-header {
      padding: 1rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-bottom: 1px solid rgba(255,255,255,0.1);
      min-height: var(--navbar-height);
    }

    .logo {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      font-size: 1.25rem;
      font-weight: 600;
      white-space: nowrap;
    }

    .logo i {
      font-size: 1.5rem;
      min-width: 24px;
    }

    .logo-text {
      white-space: nowrap;
    }

    .btn-collapse {
      background: rgba(255,255,255,0.1);
      border: none;
      color: white;
      width: 32px;
      height: 32px;
      border-radius: 6px;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.2s ease;
      flex-shrink: 0;
    }

    .btn-collapse:hover {
      background: rgba(255,255,255,0.2);
    }

    .sidebar-nav {
      flex: 1;
      padding: 1rem 0.5rem;
      overflow-y: auto;
      overflow-x: hidden;
    }

    .nav-item {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      padding: 0.75rem 1rem;
      color: rgba(255,255,255,0.7);
      text-decoration: none;
      border-radius: var(--border-radius-sm);
      margin-bottom: 0.25rem;
      transition: all 0.2s ease;
      white-space: nowrap;
    }

    .nav-item:hover {
      background: rgba(255,255,255,0.1);
      color: white;
    }

    .nav-item.active {
      background: rgba(255,255,255,0.15);
      color: white;
      font-weight: 500;
    }

    .nav-item i {
      font-size: 1.25rem;
      min-width: 24px;
      text-align: center;
    }

    .sidebar-footer {
      padding: 1rem;
      border-top: 1px solid rgba(255,255,255,0.1);
    }

    .user-mini {
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .user-mini i {
      font-size: 2rem;
    }

    .user-mini small {
      display: block;
      font-size: 0.875rem;
    }

    .user-mini .badge {
      font-size: 0.7rem;
    }

    @media (max-width: 768px) {
      .sidebar {
        transform: translateX(-100%);
      }

      .sidebar.collapsed {
        transform: translateX(-100%);
      }

      .sidebar.mobile-open {
        transform: translateX(0);
      }
    }
  `]
})
export class SidebarComponent implements OnInit {
  isCollapsed = false;

  constructor(private authService: AuthService) {}

  ngOnInit() {}

  toggleCollapse() {
    this.isCollapsed = !this.isCollapsed;
    // Emit event for parent to listen
    const event = new CustomEvent('sidebar-toggle', { 
      detail: { collapsed: this.isCollapsed },
      bubbles: true 
    });
    (this as any).element?.dispatchEvent?.(event) || 
      document.dispatchEvent(event);
  }

  isAdmin(): boolean {
    return this.authService.hasRole('ADMIN');
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  getUserName(): string {
    const user = this.authService.getCurrentUser();
    return user?.nombre || 'Usuario';
  }

  getUserRole(): string {
    return this.authService.getUserRole() || '';
  }
}
