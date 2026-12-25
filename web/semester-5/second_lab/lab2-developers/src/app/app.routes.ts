import { Routes } from '@angular/router';
import { developerRoutes } from './Developers/developer.routes';

export const routes: Routes = [
  { path: '', redirectTo: '/developers', pathMatch: 'full' },
  ...developerRoutes
];