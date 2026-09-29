import { Routes } from '@angular/router';

export const comercialRoutes: Routes = [
  {
    path: '',
    loadComponent: () => import('./comercial.component').then(m => m.ComercialComponent)
  },
  {
    path: '',
    redirectTo: '',
    pathMatch: 'full'
  }
];