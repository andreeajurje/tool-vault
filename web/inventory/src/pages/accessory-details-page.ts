import { Component, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageService } from '@tool-vault/shared';
import { compatibleTools } from '../compatibility';
import { ConfirmDialog } from '../components/confirm-dialog';
import { Icon } from '../components/icon';
import { ItemImage } from '../components/item-image';
import { ItemNotFound } from '../components/item-not-found';
import { StockBadge } from '../components/stock-badge';
import { InventoryService } from '../data/inventory.service';
import { nameOf } from '../known-values';
import { isLowStock, type Tool } from '../types';

const RESTOCK_QUANTITY = 10;

@Component({
  selector: 'app-accessory-details-page',
  imports: [
    ConfirmDialog,
    Icon,
    ItemImage,
    ItemNotFound,
    RouterLink,
    StockBadge,
    TranslocoDirective,
  ],
  templateUrl: './accessory-details-page.html',
  styleUrls: ['../components/ui.css', './details-page.css'],
})
export class AccessoryDetailsPage {
  readonly #inventory = inject(InventoryService);
  protected readonly language = inject(LanguageService);
  protected readonly restockQuantity = RESTOCK_QUANTITY;

  /** The `:id` route parameter. */
  readonly id = input.required<string>();

  protected readonly isConfirmOpen = signal(false);
  protected readonly accessory = computed(() =>
    this.#inventory.accessories().find((item) => item.id === this.id()),
  );
  protected readonly isLow = computed(() => {
    const accessory = this.accessory();
    return !!accessory && isLowStock(accessory);
  });
  protected readonly matchingTools = computed(() => {
    const accessory = this.accessory();
    return accessory ? compatibleTools(accessory, this.#inventory.tools()) : [];
  });

  protected nameOf(value: string): string {
    return nameOf(value, this.language.current());
  }

  protected subtitle(tool: Tool): string {
    return [this.nameOf(tool.brand), tool.code].filter(Boolean).join(' • ');
  }

  protected adjustStock(change: number): void {
    void this.#inventory.adjustStock(this.id(), change);
  }

  protected finishRestock(isConfirmed: boolean): void {
    this.isConfirmOpen.set(false);
    if (isConfirmed) this.adjustStock(RESTOCK_QUANTITY);
  }
}
