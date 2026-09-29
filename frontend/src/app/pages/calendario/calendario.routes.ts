import { Routes } from '@angular/router';
import { RoleGuard } from '../../guards/role.guard';

export const calendarioRoutes: Routes = [
  {
    path: '',
    canActivate: [RoleGuard],
    data: { roles: ['ADMIN', 'MANAGER', 'EMPLEADO'] },
    loadComponent: () => import('./calendario.component').then(m => m.CalendarioComponent)
  }
];