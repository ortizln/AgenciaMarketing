import { Component, OnInit, OnDestroy, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, Router, RouterModule, NavigationEnd } from '@angular/router';
import { AuthService } from './services/auth.service';
import { NotificacionService } from './services/notificacion.service';
import { GlobalToastComponent } from './shared/global-toast.component';
import { Notificacion } from './models/notificacion.model';
import { filter } from 'rxjs/operators';
import { Subscription, interval } from 'rxjs';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterModule, GlobalToastComponent, CommonModule],
  template: `
    <app-global-toast></app-global-toast>
    @if (isLoginPage) {
      <router-outlet></router-outlet>
    } @else {
      <div class="app-container">
        <!-- Sidebar -->
        <div class="sidebar" [class.collapsed]="isCollapsed" [class.mobile-open]="isMobileOpen">
          <!-- Sidebar Header -->
          <div class="sidebar-header">
            <div class="logo">
              <i class="bi bi-bar-chart-line-fill"></i>
              @if (!isCollapsed) {
                <span class="logo-text">AgenciaPro</span>
              }
            </div>
            <button class="btn-collapse" (click)="toggleCollapse()">
              <i class="bi" [class]="isCollapsed ? 'bi-chevron-right' : 'bi-chevron-left'"></i>
            </button>
          </div>

          <!-- Sidebar Navigation -->
          <nav class="sidebar-nav">
            <div class="nav-section">
              @if (!isCollapsed) {
                <div class="nav-section-title">PRINCIPAL</div>
              }
              @if (!isCliente()) {
                <a routerLink="/dashboard" routerLinkActive="active" class="nav-item">
                  <i class="bi bi-speedometer2"></i>
                  @if (!isCollapsed) {
                    <span>Dashboard</span>
                  }
                </a>
              }
              @if (isCliente()) {
                <a routerLink="/portal" routerLinkActive="active" class="nav-item">
                  <i class="bi bi-person-vcard-fill"></i>
                  @if (!isCollapsed) {
                    <span>Portal del Cliente</span>
                  }
                </a>
              }
            </div>

            @if (!isCliente()) {
            <div class="nav-section">
              @if (!isCollapsed) {
                <div class="nav-section-title">GESTIÓN</div>
              }
              <a routerLink="/clientes" routerLinkActive="active" class="nav-item">
                <i class="bi bi-people-fill"></i>
                @if (!isCollapsed) {
                  <span>Clientes</span>
                }
              </a>
              <a routerLink="/proyectos" routerLinkActive="active" class="nav-item">
                <i class="bi bi-kanban-fill"></i>
                @if (!isCollapsed) {
                  <span>Proyectos</span>
                }
              </a>
              <a routerLink="/servicios" routerLinkActive="active" class="nav-item">
                <i class="bi bi-grid-1x2-fill"></i>
                @if (!isCollapsed) {
                  <span>Servicios</span>
                }
              </a>
              <a routerLink="/plantillas" routerLinkActive="active" class="nav-item">
                <i class="bi bi-collection-fill"></i>
                @if (!isCollapsed) {
                  <span>Plantillas</span>
                }
              </a>
              <a routerLink="/tareas" routerLinkActive="active" class="nav-item">
                <i class="bi bi-check2-square"></i>
                @if (!isCollapsed) {
                  <span>Tareas</span>
                }
              </a>
              <a routerLink="/comercial" routerLinkActive="active" class="nav-item">
                <i class="bi bi-briefcase"></i>
                @if (!isCollapsed) {
                  <span>Comercial</span>
                }
              </a>
              <a routerLink="/calendario" routerLinkActive="active" class="nav-item">
                <i class="bi bi-calendar-week"></i>
                @if (!isCollapsed) {
                  <span>Calendario</span>
                }
              </a>
            </div>
            }

            @if (!isCliente()) {
            <div class="nav-section">
              @if (!isCollapsed) {
                <div class="nav-section-title">ADMINISTRACIÓN</div>
              }
              @if (isAdminOrManager()) {
                <a routerLink="/pagos" routerLinkActive="active" class="nav-item">
                  <i class="bi bi-cash-stack"></i>
                  @if (!isCollapsed) {
                    <span>Pagos</span>
                  }
                </a>
              }
              @if (isAdmin()) {
                <a routerLink="/usuarios" routerLinkActive="active" class="nav-item">
                  <i class="bi bi-person-gear"></i>
                  @if (!isCollapsed) {
                    <span>Usuarios</span>
                  }
                </a>
              }
              <a routerLink="/reportes" routerLinkActive="active" class="nav-item">
                <i class="bi bi-graph-up"></i>
                @if (!isCollapsed) {
                  <span>Reportes</span>
                }
              </a>
            </div>
            }
          </nav>

          <!-- Sidebar Footer -->
            @if (!isCollapsed) {
              <div class="sidebar-footer">
                <div class="user-mini">
                  <i class="bi bi-person-circle"></i>
                  <div>
                    <small>{{ getUserName() }}</small>
                    <span class="badge badge-info">{{ getUserRole() }}</span>
                  </div>
                </div>
              </div>
            }
        </div>

        <!-- Main Content -->
        <div class="main-content" [class.sidebar-collapsed]="isCollapsed">
          <!-- Navbar -->
          <nav class="navbar">
            <div class="navbar-left">
              <button class="btn-menu" (click)="toggleMobileMenu()">
                <i class="bi bi-list"></i>
              </button>
              <div class="breadcrumb">
                <span class="breadcrumb-item">{{ currentRoute }}</span>
              </div>
            </div>

            <div class="navbar-right">
              <!-- Notifications -->
              <div class="notification-wrapper">
                <button class="btn-icon" (click)="toggleNotifications($event)">
                  <i class="bi bi-bell"></i>
                  @if (notificationCount > 0) {
                    <span class="notification-badge">{{ notificationCount }}</span>
                  }
                </button>
                
                @if (showNotifications) {
                  <div class="dropdown-menu notifications-menu">
                    <div class="dropdown-header">
                      <strong>Notificaciones</strong>
                      @if (notifications.length > 0) {
                        <button class="btn btn-sm btn-link p-0 text-primary align-self-end" (click)="marcarTodasLeidas()">
                          Marcar todas leídas
                        </button>
                      }
                    </div>
                    @for (n of notifications; track n.id) {
                      <div class="dropdown-item">
                        <i class="bi bi-bell-fill me-2"></i>
                        <div class="flex-grow-1">
                          <strong class="d-block">{{ n.titulo || 'Notificación' }}</strong>
                          <span class="d-block">{{ n.mensaje }}</span>
                          <small class="text-muted">{{ n.fecha | date:'short' }}</small>
                        </div>
                        <button class="btn btn-sm btn-link p-0 text-success ms-2" (click)="marcarLeida(n.id!)" title="Marcar leída">
                          ✓
                        </button>
                      </div>
                    }
                    @if (notifications.length === 0) {
                      <div class="dropdown-footer">
                        <span class="text-muted">No tienes notificaciones nuevas</span>
                      </div>
                    }
                  </div>
                }
              </div>

              <!-- User Menu -->
              <div class="user-wrapper">
                <div class="user-dropdown" (click)="toggleUserMenu()">
                  <div class="user-avatar">
                    <i class="bi bi-person-circle"></i>
                  </div>
                  <div class="user-info">
                    <span class="user-name">{{ getUserName() }}</span>
                    <span class="user-role">{{ getUserRole() }}</span>
                  </div>
                  <i class="bi" [class]="showUserMenu ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
                </div>
              
                @if (showUserMenu) {
                  <div class="dropdown-menu">
                    <div class="dropdown-header">
                      <strong>{{ getUserName() }}</strong>
                      <small>{{ getUserRole() }}</small>
                    </div>
                    <button class="dropdown-item" (click)="logout()">
                      <i class="bi bi-box-arrow-right me-2"></i> Cerrar sesión
                    </button>
                  </div>
                }
              </div>
            </div>
          </nav>

          <!-- Content -->
          <div class="content-wrapper">
            <router-outlet></router-outlet>
          </div>
        </div>

         <!-- Mobile Overlay -->
         @if (isMobileOpen) {
           <div class="sidebar-overlay" (click)="toggleMobileMenu()"></div>
         }
      </div>
    }
  `,
  styles: [`
    /* App Container */
    .app-container {
      display: flex;
      min-height: 100vh;
      background-color: var(--color-bg);
    }

    /* === SIDEBAR === */
    .sidebar {
      width: var(--sidebar-width);
      height: 100vh;
      position: fixed;
      left: 0;
      top: 0;
      background: linear-gradient(180deg, #1E293B 0%, #0F172A 100%);
      color: white;
      display: flex;
      flex-direction: column;
      z-index: 1000;
      transition: width 0.3s ease, transform 0.3s ease;
      overflow: hidden;
      box-shadow: 4px 0 12px rgba(0,0,0,0.1);
    }

    .sidebar.collapsed {
      width: var(--sidebar-collapsed-width);
    }

    @media (max-width: 768px) {
      .sidebar {
        transform: translateX(-100%);
        width: var(--sidebar-width) !important;
      }

      .sidebar.mobile-open {
        transform: translateX(0);
      }
    }

    /* Sidebar Header */
    .sidebar-header {
      padding: 1rem 1.25rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-bottom: 1px solid rgba(255,255,255,0.1);
      min-height: var(--navbar-height);
      flex-shrink: 0;
    }

    .logo {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      font-size: 1.35rem;
      font-weight: 600;
      white-space: nowrap;
      overflow: hidden;
    }

    .logo i {
      font-size: 1.6rem;
      min-width: 24px;
    }

    .logo-text {
      white-space: nowrap;
      opacity: 1;
      transition: opacity 0.2s ease;
    }

    .sidebar.collapsed .logo-text {
      opacity: 0;
      width: 0;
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
      transform: scale(1.05);
    }

    /* Sidebar Navigation */
    .sidebar-nav {
      flex: 1;
      padding: 1rem 0.5rem;
      overflow-y: auto;
      overflow-x: hidden;
    }

    .sidebar-nav::-webkit-scrollbar {
      width: 4px;
    }

    .sidebar-nav::-webkit-scrollbar-thumb {
      background: rgba(255,255,255,0.2);
      border-radius: 2px;
    }

    .nav-section {
      margin-bottom: 1.5rem;
    }

    .nav-section-title {
      padding: 0.5rem 1rem;
      font-size: 0.7rem;
      text-transform: uppercase;
      letter-spacing: 0.5px;
      color: rgba(255,255,255,0.5);
      white-space: nowrap;
      overflow: hidden;
      opacity: 1;
      transition: opacity 0.2s ease;
    }

    .sidebar.collapsed .nav-section-title {
      opacity: 0;
      height: 0;
      margin: 0;
      padding: 0;
      overflow: hidden;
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
      position: relative;
      overflow: hidden;
    }

    .nav-item:hover {
      background: rgba(255,255,255,0.1);
      color: white;
      transform: translateX(2px);
    }

    .nav-item.active {
      background: rgba(255,255,255,0.15);
      color: white;
      font-weight: 500;
    }

    .nav-item.active::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 3px;
      height: 60%;
      background: var(--color-secondary);
      border-radius: 0 3px 3px 0;
    }

    .nav-item i {
      font-size: 1.25rem;
      min-width: 24px;
      text-align: center;
      flex-shrink: 0;
    }

    .nav-item span {
      white-space: nowrap;
      opacity: 1;
      transition: opacity 0.2s ease;
    }

    .sidebar.collapsed .nav-item span {
      opacity: 0;
      width: 0;
      overflow: hidden;
    }

    /* Sidebar Footer */
    .sidebar-footer {
      padding: 1rem;
      border-top: 1px solid rgba(255,255,255,0.1);
      flex-shrink: 0;
      overflow: hidden;
      opacity: 1;
      transition: opacity 0.2s ease;
    }

    .sidebar.collapsed .sidebar-footer {
      opacity: 0;
      height: 0;
      padding: 0;
      overflow: hidden;
    }

    .user-mini {
      display: flex;
      align-items: center;
      gap: 0.75rem;
    }

    .user-mini i {
      font-size: 2rem;
      flex-shrink: 0;
    }

    .user-mini div {
      overflow: hidden;
      white-space: nowrap;
    }

    .user-mini small {
      display: block;
      font-size: 0.875rem;
    }

    .user-mini .badge {
      font-size: 0.7rem;
      padding: 2px 8px;
    }

    /* === MAIN CONTENT === */
    .main-content {
      flex: 1;
      margin-left: var(--sidebar-width);
      transition: margin-left 0.3s ease;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
    }

    .main-content.sidebar-collapsed {
      margin-left: var(--sidebar-collapsed-width);
    }

    @media (max-width: 768px) {
      .main-content {
        margin-left: 0 !important;
      }
    }

    /* === NAVBAR === */
    .navbar {
      height: var(--navbar-height);
      background: var(--color-white);
      border-bottom: 1px solid #E2E8F0;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 1.5rem;
      position: sticky;
      top: 0;
      z-index: 999;
      box-shadow: 0 2px 8px rgba(0,0,0,0.05);
    }

    .navbar-left {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .btn-menu {
      background: none;
      border: none;
      font-size: 1.25rem;
      cursor: pointer;
      color: var(--color-dark);
      display: none;
      padding: 0.5rem;
      border-radius: var(--border-radius-sm);
    }

    .btn-menu:hover {
      background: var(--color-bg);
    }

    @media (max-width: 768px) {
      .btn-menu {
        display: block;
      }
    }

    .breadcrumb {
      font-size: 0.875rem;
      color: #6B7280;
    }

    .breadcrumb-item {
      text-transform: capitalize;
    }

    .navbar-right {
      display: flex;
      align-items: center;
    }

    .navbar-actions {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .notification-wrapper {
      position: relative;
    }

    .btn-icon {
      background: none;
      border: none;
      font-size: 1.25rem;
      cursor: pointer;
      color: var(--color-dark);
      position: relative;
      padding: 0.5rem;
      border-radius: var(--border-radius-sm);
    }

    .btn-icon:hover {
      background: var(--color-bg);
    }

    .notification-badge {
      position: absolute;
      top: 2px;
      right: 2px;
      background: var(--color-danger);
      color: white;
      font-size: 0.625rem;
      width: 18px;
      height: 18px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: 600;
    }

    .user-wrapper {
      position: relative;
    }

    .user-dropdown {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      cursor: pointer;
      padding: 0.5rem;
      border-radius: var(--border-radius-sm);
    }

    .user-dropdown:hover {
      background: var(--color-bg);
    }

    .user-avatar i {
      font-size: 1.5rem;
      color: var(--color-dark);
    }

    .user-info {
      display: flex;
      flex-direction: column;
      line-height: 1.2;
    }

    .user-name {
      font-size: 0.875rem;
      font-weight: 500;
    }

    .user-role {
      font-size: 0.75rem;
    }

    @media (max-width: 768px) {
      .user-info {
        display: none;
      }
    }

    /* Dropdown Menus */
    .dropdown-menu {
      position: absolute;
      top: 100%;
      right: 0;
      background: var(--color-white);
      border-radius: var(--border-radius);
      box-shadow: var(--shadow-lg);
      min-width: 220px;
      padding: 0.5rem 0;
      margin-top: 0.5rem;
      z-index: 1001;
      animation: slideDown 0.2s ease;
    }

    @keyframes slideDown {
      from {
        opacity: 0;
        transform: translateY(-10px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }

    .dropdown-header {
      padding: 0.75rem 1rem;
      border-bottom: 1px solid #E2E8F0;
      display: flex;
      flex-direction: column;
      color: var(--color-dark);
    }

    .dropdown-header strong {
      font-size: 0.875rem;
      color: var(--color-dark);
    }

    .dropdown-header small {
      color: #6B7280;
      font-size: 0.75rem;
    }

    .dropdown-item {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      padding: 0.75rem 1rem;
      color: var(--color-dark);
      text-decoration: none;
      transition: background 0.2s ease;
      cursor: pointer;
      font-size: 0.875rem;
      background: transparent;
      border: none;
      width: 100%;
      text-align: left;
    }

    .dropdown-item:hover {
      background: var(--color-bg);
    }

    .dropdown-item i {
      color: var(--color-dark);
    }

    .me-2 {
      margin-right: 0.5rem;
    }

    .notifications-menu {
      min-width: 300px;
    }

    .dropdown-footer {
      padding: 0.75rem 1rem;
      text-align: center;
      border-top: 1px solid #E2E8F0;
    }

    /* === CONTENT WRAPPER === */
    .content-wrapper {
      flex: 1;
      padding: calc(var(--navbar-height) + 2rem) 2rem 2rem;
      min-height: calc(100vh - var(--navbar-height));
      background-color: var(--color-bg);
    }

    @media (max-width: 768px) {
      .content-wrapper {
        padding: calc(var(--navbar-height) + 1rem) 1rem 1rem;
      }
    }

    /* === OVERLAY === */
    .sidebar-overlay {
      position: fixed;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: rgba(0,0,0,0.5);
      z-index: 998;
      backdrop-filter: blur(2px);
    }
  `]
})
export class AppComponent implements OnInit, OnDestroy {
  isCollapsed = false;
  isMobileOpen = false;
  showNotifications = false;
  showUserMenu = false;
  notificationCount = 0;
  currentRoute = 'Dashboard';
  isLoginPage = false;

  private notifPolling?: Subscription;
  notifications: Notificacion[] = [];

  constructor(
    private router: Router,
    private authService: AuthService,
    private notificacionService: NotificacionService
  ) {}

  ngOnInit() {
    this.updateCurrentRoute();
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe(event => {
      this.isMobileOpen = false;
      const navEnd = event as NavigationEnd;
      this.isLoginPage = navEnd.urlAfterRedirects.includes('/login');
      this.updateCurrentRoute();
    });
    this.initNotificaciones();
  }

  initNotificaciones() {
    this.refreshNotificationCount();
    this.notifPolling = interval(30000).subscribe(() => this.refreshNotificationCount());
  }

  refreshNotificationCount() {
    if (!this.authService.isAuthenticated()) {
      this.notificationCount = 0;
      return;
    }
    this.notificacionService.countNoLeidas().subscribe({
      next: (count) => this.notificationCount = count,
      error: (err) => {
        console.error('Error loading notification count:', err);
        this.notificationCount = 0;
      }
    });
  }

  loadNoLeidas() {
    if (!this.authService.isAuthenticated()) {
      this.notifications = [];
      return;
    }
    this.notificacionService.noLeidas().subscribe({
      next: (data) => this.notifications = data,
      error: (err) => {
        console.error('Error loading notifications:', err);
        this.notifications = [];
      }
    });
  }

  marcarTodasLeidas() {
    if (!this.authService.isAuthenticated()) return;
    this.notificacionService.marcarTodasLeidas().subscribe({
      next: () => {
        this.loadNoLeidas();
        this.refreshNotificationCount();
      },
      error: (err) => console.error('Error marking all as read:', err)
    });
  }

  marcarLeida(id: number) {
    if (!this.authService.isAuthenticated()) return;
    this.notificacionService.marcarLeida(id).subscribe({
      next: () => {
        this.loadNoLeidas();
        this.refreshNotificationCount();
      },
      error: (err) => console.error('Error marking notification as read:', err)
    });
  }

  updateCurrentRoute() {
    const url = this.router.url;
    const routeMap: {[key: string]: string} = {
      '/dashboard': 'Dashboard',
      '/clientes': 'Clientes',
'/proyectos': 'Proyectos',
          '/servicios': 'Servicios',
          '/plantillas': 'Plantillas',
          '/tareas': 'Tareas',
      '/pagos': 'Pagos',
       '/usuarios': 'Usuarios',
       '/reportes': 'Reportes',
       '/comercial': 'Comercial',
       '/calendario': 'Calendario',
      '/portal': 'Portal del Cliente'
     };
     this.currentRoute = routeMap[url] || 'Dashboard';
  }

  toggleCollapse() {
    this.isCollapsed = !this.isCollapsed;
    localStorage.setItem('sidebar-collapsed', this.isCollapsed.toString());
  }

  toggleMobileMenu() {
    this.isMobileOpen = !this.isMobileOpen;
  }

  toggleNotifications(event: Event) {
    event.stopPropagation();
    this.showNotifications = !this.showNotifications;
    this.showUserMenu = false;
    if (this.showNotifications) {
      this.loadNoLeidas();
      this.refreshNotificationCount();
    }
  }

  toggleUserMenu() {
    this.showUserMenu = !this.showUserMenu;
    this.showNotifications = false;
  }

  getUserName(): string {
    const user = this.authService.getCurrentUser();
    return user?.nombre || 'Usuario';
  }

  getUserRole(): string {
    return this.authService.getUserRole() || '';
  }

  isAdmin(): boolean {
    return this.authService.hasRole('ADMIN');
  }

  isAdminOrManager(): boolean {
    return this.authService.hasRole('ADMIN') || this.authService.hasRole('MANAGER');
  }

  isCliente(): boolean {
    return this.authService.hasRole('CLIENTE');
  }

  logout() {
    this.authService.logout();
    this.notifPolling?.unsubscribe();
    this.notifPolling = undefined;
    this.notifications = [];
    this.notificationCount = 0;
    this.router.navigate(['/login']);
  }

  @HostListener('window:resize')
  onResize() {
    if (window.innerWidth > 768 && this.isMobileOpen) {
      this.isMobileOpen = false;
    }
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: Event) {
    const target = event.target as HTMLElement;
    if (!target.closest('.notification-wrapper') && !target.closest('.user-wrapper')) {
      this.showNotifications = false;
      this.showUserMenu = false;
    }
  }

  ngOnDestroy() {
    this.notifPolling?.unsubscribe();
  }
}
