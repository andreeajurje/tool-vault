import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { Icon } from '../components/icon';
import { ItemNotFound } from '../components/item-not-found';
import { LoadStatus } from '../components/load-status';
import { InventoryService } from '../data/inventory.service';
import { ToolForm } from './tool-form';

/** Adds a tool, or edits the one in the address. */
@Component({
  selector: 'app-tool-form-page',
  imports: [Icon, ItemNotFound, LoadStatus, RouterLink, ToolForm, TranslocoDirective],
  template: `
    <div *transloco="let t; prefix: 'inventory'" class="page">
      @if (!id()) {
        <a routerLink="/inventory" class="back-link">
          <svg appIcon="chevronBack"></svg> {{ t('tools') }}
        </a>
        <app-tool-form />
      } @else {
        <app-load-status [collections]="[inventory.tools]" />
        @if (tool(); as tool) {
          <a [routerLink]="['/inventory/tools', tool.id]" class="back-link">
            <svg appIcon="chevronBack"></svg> {{ t('toolForm.backToTool') }}
          </a>
          <app-tool-form [tool]="tool" />
        } @else if (inventory.tools.isLoaded()) {
          <app-item-not-found [message]="t('toolDetails.notFound')" />
        }
      }
    </div>
  `,
  styleUrl: '../components/ui.css',
})
export class ToolFormPage {
  protected readonly inventory = inject(InventoryService);

  /** The `:id` route parameter. */
  readonly id = input<string>();
  protected readonly tool = computed(() =>
    this.inventory.tools.items().find((tool) => tool.id === this.id()),
  );

  constructor() {
    this.inventory.refresh();
  }
}
