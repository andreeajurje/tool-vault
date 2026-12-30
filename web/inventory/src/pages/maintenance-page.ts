import { NgTemplateOutlet } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { Icon } from '../components/icon';
import { ItemImage } from '../components/item-image';
import { LoadStatus } from '../components/load-status';
import { MaintenanceActions } from '../components/maintenance-actions';
import { MaintenanceDates } from '../components/maintenance-dates';
import { InventoryService } from '../data/inventory.service';
import { isInMaintenance, isMaintenancePlanned } from '../tool-dates';

/** Tools at the service shop, and those that must be taken there. */
@Component({
  selector: 'app-maintenance-page',
  imports: [
    Icon,
    ItemImage,
    LoadStatus,
    MaintenanceActions,
    MaintenanceDates,
    NgTemplateOutlet,
    RouterLink,
    TranslocoDirective,
  ],
  templateUrl: './maintenance-page.html',
  styleUrls: ['../components/ui.css', './maintenance-page.css'],
})
export class MaintenancePage {
  protected readonly inventory = inject(InventoryService);

  protected readonly away = computed(() => this.inventory.tools.items().filter(isInMaintenance));
  protected readonly planned = computed(() =>
    this.inventory.tools.items().filter(isMaintenancePlanned),
  );

  constructor() {
    this.inventory.refresh();
  }
}
