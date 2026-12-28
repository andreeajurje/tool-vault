import { Component, input } from '@angular/core';
import { type Params, RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { Icon } from './icon';

@Component({
  selector: 'app-item-not-found',
  imports: [Icon, RouterLink, TranslocoDirective],
  template: `
    <div *transloco="let t" class="empty">
      <svg appIcon="alert" [size]="56"></svg>
      <h1>{{ message() }}</h1>
      <a routerLink="/inventory" [queryParams]="backParams()" class="button">
        {{ t('inventory.back') }}
      </a>
    </div>
  `,
  styleUrl: './ui.css',
})
export class ItemNotFound {
  readonly message = input.required<string>();
  readonly backParams = input<Params>();
}
