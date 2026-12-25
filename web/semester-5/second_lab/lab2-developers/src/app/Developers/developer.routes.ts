import { Routes } from '@angular/router';
import { DeveloperCenter } from './developer-center/developer-center';
import { DeveloperList } from './developer-list/developer-list';
import { DeveloperDetails } from './developer-details/developer-details';
import { DeveloperForm } from './developer-form/developer-form';

export const developerRoutes: Routes = [
  {
    path: 'developers',
    component: DeveloperCenter,
    children: [
      { path: '', component: DeveloperList },
      { path: 'new', component: DeveloperForm },          
      { path: ':id', component: DeveloperDetails },
      { path: ':id/edit', component: DeveloperForm }      
    ]
  }
];