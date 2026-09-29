import { Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { RoleGuard } from './guards/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: '',
    canActivate: [AuthGuard],
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./pages/dashboard/dashboard.component').then(m => m.DashboardComponent)
      },
      {
        path: 'clientes',
        canActivate: [RoleGuard],
        data: { roles: ['ADMIN', 'MANAGER', 'EMPLEADO'] },
        loadComponent: () => import('./pages/clientes/clientes.component').then(m => m.ClientesComponent)
      },
      {
        path: 'proyectos',
        canActivate: [RoleGuard],
        data: { roles: ['ADMIN', 'MANAGER', 'EMPLEADO'] },
        loadComponent: () => import('./pages/proyectos/proyectos.component').then(m => m.ProyectosComponent)
      },
      {
        path: 'servicios',
        canActivate: [RoleGuard],
        data: { roles: ['ADMIN', 'MANAGER', 'EMPLEADO'] },
        loadComponent: () => import('./pages/servicios/servicios.component').then(m => m.ServiciosComponent)
      },
      {
        path: 'plantillas',
        canActivate: [RoleGuard],
        data: { roles: ['ADMIN', 'MANAGER', 'EMPLEADO'] },
        loadComponent: () => import('./pages/plantillas/plantillas.component').then(m => m.PlantillasComponent)
      },
      {
        path: 'tareas',
        canActivate: [RoleGuard],
        data: { roles: ['ADMIN', 'MANAGER', 'EMPLEADO'] },
        loadComponent: () => import('./pages/tareas/tareas.component').then(m => m.TareasComponent)
      },
      {
        path: 'pagos',
        canActivate: [RoleGuard],
        data: { roles: ['ADMIN', 'MANAGER'] },
        loadComponent: () => import('./pages/pagos/pagos.component').then(m => m.PagosComponent)
      },
      {
        path: 'usuarios',
        canActivate: [RoleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () => import('./pages/usuarios/usuarios.component').then(m => m.UsuariosComponent)
      },
      {
        path: 'reportes',
        canActivate: [RoleGuard],
        data: { roles: ['ADMIN', 'MANAGER', 'EMPLEADO'] },
        loadComponent: () => import('./pages/reportes/reportes.component').then(m => m.ReportesComponent)
      },
      {
        path: 'comercial',
        loadChildren: () => import('./pages/comercial/comercial.routes').then(m => m.comercialRoutes)
      },
      {
        path: 'calendario',
        loadChildren: () => import('./pages/calendario/calendario.routes').then(m => m.calendarioRoutes)
      },
      {
        path: 'portal',
        loadChildren: () => import('./pages/portal/portal.routes').then(m => m.portalRoutes)
      },
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      }
    ]
  },
  {
    path: '**',
    redirectTo: 'dashboard'
  }
];
