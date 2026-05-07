import { Component, OnInit, ElementRef, ViewChild, AfterViewInit } from '@angular/core';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterModule],
  template: `
    <nav class="navbar">
      <div class="navbar-left">
        <button class="btn-menu" (click)="onMenuToggle()">
          <i class="bi bi-list"></i>
        </button>
        <div class="breadcrumb">
          <span class="breadcrumb-item">{{ currentRoute }}</span>
        </div>
      </div>

      <div class="navbar-right">
        <div class="navbar-actions">
          <div class="notification-wrapper">
            <button class="btn-icon" (click)="toggleNotifications($event)">
              <i class="bi bi-bell"></i>
              @if (notificationCount > 0) {
                <span class="notification-badge">{{ notificationCount }}</span>
              }
            </button>
            
            <!-- Notifications Dropdown -->
            @if (showNotifications) {
              <div class="dropdown-menu notifications-menu">
                <div class="dropdown-header">
                  <strong>Notificaciones</strong>
                </div>
                @for (n of notifications; track n.message) {
                  <div class="dropdown-item">
                    <i class="bi bi-info-circle me-2"></i>
                    <span>{{ n.message }}</span>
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

          <div class="user-wrapper" #userWrapper>
            <div class="user-dropdown" (click)="toggleUserMenu()">
              <div class="user-avatar">
                <i class="bi bi-person-circle"></i>
              </div>
              @if (!isMobile()) {
                <div class="user-info">
                  <span class="user-name">{{ getUserName() }}</span>
                  <span class="user-role badge badge-info">{{ getUserRole() }}</span>
                </div>
              }
              <i class="bi" [class]="showUserMenu ? 'bi-chevron-up' : 'bi-chevron-down'"></i>
            </div>
            
            <!-- User Dropdown Menu -->
            @if (showUserMenu) {
              <div class="dropdown-menu user-menu">
                <div class="dropdown-header">
                  <strong>{{ getUserName() }}</strong>
                  <small>{{ getUserRole() }}</small>
                </div>
                <a class="dropdown-item" (click)="logout()">
                  <i class="bi bi-box-arrow-right me-2"></i> Cerrar sesión
                </a>
              </div>
            }
          </div>
        </div>
      </div>
    </nav>

    <!-- Mobile Sidebar Overlay -->
    @if (showMobileMenu) {
      <div class="sidebar-overlay" (click)="onMenuToggle()"></div>
    }
  `,
  styles: [`
    .navbar {
      height: var(--navbar-height);
      background: var(--color-white);
      border-bottom: 1px solid #E5E7EB;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 1.5rem;
      position: fixed;
      top: 0;
      right: 0;
      left: var(--sidebar-width);
      z-index: 999;
      transition: left 0.3s ease;
      box-shadow: var(--shadow-sm);
    }

    :host.sidebar-collapsed + .main-content .navbar {
      left: var(--sidebar-collapsed-width);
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

      .navbar {
        left: 0;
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

    .btn-icon {
      background: none;
      border: none;
      font-size: 1.25rem;
      cursor: pointer;
      color: var(--color-dark);
      position: relative;
      padding: 0.5rem;
      border-radius: 8px;
      transition: background 0.2s ease;
    }

    .btn-icon:hover {
      background: var(--color-bg);
    }

    .notification-badge {
      position: absolute;
      top: 0;
      right: 0;
      background: var(--color-danger);
      color: white;
      font-size: 0.625rem;
      width: 18px;
      height: 18px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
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
      border-radius: 8px;
      transition: background 0.2s ease;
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

    .dropdown-menu {
      position: absolute;
      top: 100%;
      right: 0;
      background: var(--color-white);
      border-radius: var(--border-radius);
      box-shadow: var(--shadow-md);
      min-width: 200px;
      padding: 0.5rem 0;
      margin-top: 0.5rem;
      z-index: 1000;
    }

    .notifications-menu {
      min-width: 300px;
    }

    .dropdown-header {
      padding: 0.75rem 1rem;
      border-bottom: 1px solid #E5E7EB;
      display: flex;
      flex-direction: column;
    }

    .dropdown-header strong {
      font-size: 0.875rem;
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
    }

    .dropdown-item:hover {
      background: var(--color-bg);
    }

    .dropdown-footer {
      padding: 0.75rem 1rem;
      text-align: center;
      border-top: 1px solid #E5E7EB;
    }

    .me-2 {
      margin-right: 0.5rem;
    }

    .sidebar-overlay {
      position: fixed;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: rgba(0,0,0,0.5);
      z-index: 998;
    }
  `]
})
export class NavbarComponent implements OnInit, AfterViewInit {
  @ViewChild('userWrapper') userWrapper!: ElementRef;
  
  showUserMenu = false;
  showMobileMenu = false;
  showNotifications = false;
  notificationCount = 3;
  currentRoute = 'Dashboard';
  
  notifications = [
    { message: 'Nueva tarea asignada', read: false },
    { message: 'Pago procesado', read: false },
    { message: 'Proyecto actualizado', read: false }
  ];

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit() {}

  ngAfterViewInit() {
    // Close dropdowns when clicking outside
    document.addEventListener('click', (event) => {
      if (this.userWrapper && !this.userWrapper.nativeElement.contains(event.target)) {
        this.showUserMenu = false;
      }
    });
  }

  onMenuToggle() {
    this.showMobileMenu = !this.showMobileMenu;
    const sidebar = document.querySelector('.sidebar');
    if (sidebar) {
      sidebar.classList.toggle('mobile-open');
    }
  }

  toggleNotifications(event: Event) {
    event.stopPropagation();
    this.showNotifications = !this.showNotifications;
    this.showUserMenu = false;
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

  isMobile(): boolean {
    return window.innerWidth <= 768;
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
