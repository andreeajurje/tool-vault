import { Component, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageService } from '@tool-vault/shared';
import { Icon } from '../components/icon';
import type { IconName } from '../components/icons';
import { ItemImage } from '../components/item-image';
import { ItemNotFound } from '../components/item-not-found';
import { LoadStatus } from '../components/load-status';
import { MaintenanceActions } from '../components/maintenance-actions';
import { MaintenanceDates } from '../components/maintenance-dates';
import { InventoryService } from '../data/inventory.service';
import { nameOf } from '../known-values';
import { isInMaintenance, isMaintenancePlanned, warrantyEnd } from '../tool-dates';
import { toolTypeName } from '../tool-types';
import type { ToolActivity } from '../types';

const HISTORY_ICONS: Record<ToolActivity['history'][number]['type'], IconName> = {
  checkout: 'swap',
  service: 'build',
  warranty: 'checkmark',
  purchase: 'checkmark',
};

@Component({
  selector: 'app-tool-details-page',
  imports: [
    Icon,
    ItemImage,
    ItemNotFound,
    LoadStatus,
    MaintenanceActions,
    MaintenanceDates,
    RouterLink,
    TranslocoDirective,
  ],
  templateUrl: './tool-details-page.html',
  styleUrls: ['../components/ui.css', './details-page.css'],
})
export class ToolDetailsPage {
  protected readonly inventory = inject(InventoryService);
  protected readonly language = inject(LanguageService);
  protected readonly historyIcons = HISTORY_ICONS;

  /** The `:id` route parameter. */
  readonly id = input.required<string>();

  protected readonly tab = signal<'overview' | 'history'>('overview');
  protected readonly tool = computed(() =>
    this.inventory.tools.items().find((tool) => tool.id === this.id()),
  );
  protected readonly activity = computed(() => this.inventory.toolActivity(this.id()));

  protected readonly isInMaintenance = isInMaintenance;
  protected readonly isMaintenancePlanned = isMaintenancePlanned;
  protected readonly warrantyEnd = warrantyEnd;

  constructor() {
    this.inventory.refresh();
  }

  protected toolTypeName(code: string): string {
    return toolTypeName(code, this.language.current());
  }

  protected nameOf(value: string): string {
    return nameOf(value, this.language.current());
  }
}
