import type { Routes } from '@angular/router';
import { provideTranslocoScope } from '@jsverse/transloco';
import { InventoryService } from './data/inventory.service';
import { AccessoryDetailsPage } from './pages/accessory-details-page';
import { AddAccessoryPage } from './pages/add-accessory-page';
import { DashboardPage } from './pages/dashboard-page';
import { MaintenancePage } from './pages/maintenance-page';
import { ToolDetailsPage } from './pages/tool-details-page';
import { ToolFormPage } from './pages/tool-form-page';

/** Everything below /inventory. The shell loads this module. Titles are translation keys. */
export const routes: Routes = [
  {
    path: '',
    providers: [
      InventoryService,
      provideTranslocoScope({
        scope: 'inventory',
        loader: {
          en: () => import('./i18n/en.json').then((file) => file.default),
          ro: () => import('./i18n/ro.json').then((file) => file.default),
        },
      }),
    ],
    children: [
      { path: '', pathMatch: 'full', component: DashboardPage, title: 'inventory.titles.dashboard' },
      { path: 'tools/new', component: ToolFormPage, title: 'inventory.titles.addTool' },
      { path: 'tools/:id', component: ToolDetailsPage, title: 'inventory.titles.tool' },
      { path: 'tools/:id/edit', component: ToolFormPage, title: 'inventory.titles.editTool' },
      { path: 'maintenance', component: MaintenancePage, title: 'inventory.titles.maintenance' },
      {
        path: 'accessories/new',
        component: AddAccessoryPage,
        title: 'inventory.titles.addAccessory',
      },
      {
        path: 'accessories/:id',
        component: AccessoryDetailsPage,
        title: 'inventory.titles.accessory',
      },
    ],
  },
];
