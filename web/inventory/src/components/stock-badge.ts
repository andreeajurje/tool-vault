import { Component, computed, inject, input } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageService } from '@tool-vault/shared';
import { type Accessory, isLowStock } from '../types';
import { Icon } from './icon';

@Component({
  selector: 'app-stock-badge',
  imports: [Icon, TranslocoDirective],
  template: `
    <ng-container *transloco="let t; prefix: 'inventory.stock'">
      <svg [appIcon]="isLow() ? 'warning' : 'checkmarkCircle'"></svg>
      {{ t(isLow() ? 'low' : 'inStock', { count: language.number(accessory().stock) }) }}
    </ng-container>
  `,
  styles: `
    :host {
      position: absolute;
      top: 8px;
      right: 8px;
      display: flex;
      align-items: center;
      gap: 4px;
      padding: 3px 8px;
      border: 1px solid #bbf7d0;
      border-radius: 12px;
      background: #f0fdf4;
      color: #166534;
      font-size: 11px;
      font-weight: 700;
    }

    :host(.low) {
      border-color: #fca5a5;
      background: #fef2f2;
      color: #991b1b;
    }
  `,
  host: { '[class.low]': 'isLow()' },
})
export class StockBadge {
  protected readonly language = inject(LanguageService);

  readonly accessory = input.required<Accessory>();
  protected readonly isLow = computed(() => isLowStock(this.accessory()));
}
