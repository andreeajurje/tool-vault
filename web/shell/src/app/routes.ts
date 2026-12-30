import type { Routes } from '@angular/router';
import { LoginPage } from './login-page';
import { MicroFrontendUnavailable } from './micro-frontend-unavailable';
import { microFrontend } from './micro-frontends';
import { PageNotFound } from './page-not-found';
import { requiresLogin, requiresLogout } from './session';

// Each micro frontend owns every route below its path. Titles are translation keys.
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'inventory' },
  { path: 'login', component: LoginPage, canActivate: [requiresLogout], title: 'login.title' },
  { path: 'offline', component: MicroFrontendUnavailable, title: 'offline.title', data: { texts: 'offline' } },
  { path: 'inventory', canMatch: [requiresLogin], loadChildren: microFrontend('inventory') },
  { path: '**', component: PageNotFound, title: 'pageNotFound.title' },
];
