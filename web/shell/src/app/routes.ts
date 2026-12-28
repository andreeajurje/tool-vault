import type { Routes } from '@angular/router';
import { microFrontend } from './micro-frontends';
import { PageNotFound } from './page-not-found';

// Each micro frontend owns every route below its path. Titles are translation keys.
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'inventory' },
  { path: 'inventory', loadChildren: microFrontend('inventory') },
  { path: '**', component: PageNotFound, title: 'pageNotFound.title' },
];
