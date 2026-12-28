import { Component, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageService } from '@tool-vault/shared';
import { Icon } from '../components/icon';
import type { IconName } from '../components/icons';
import { ItemImage } from '../components/item-image';
import { ItemNotFound } from '../components/item-not-found';
import { InventoryService } from '../data/inventory.service';
import { nameOf } from '../known-values';
import type { ToolDetails } from '../types';

const HISTORY_ICONS: Record<ToolDetails['history'][number]['type'], IconName> = {
  checkout: 'swap',
  service: 'build',
  warranty: 'checkmark',
  purchase: 'checkmark',
};

@Component({
  selector: 'app-tool-details-page',
  imports: [Icon, ItemImage, ItemNotFound, RouterLink, TranslocoDirective],
  templateUrl: './tool-details-page.html',
  styleUrls: ['../components/ui.css', './details-page.css'],
})
export class ToolDetailsPage {
  readonly #inventory = inject(InventoryService);
  protected readonly language = inject(LanguageService);
  protected readonly historyIcons = HISTORY_ICONS;

  /** The `:id` route parameter. */
  readonly id = input.required<string>();

  protected readonly tab = signal<'overview' | 'history'>('overview');
  protected readonly tool = computed(() =>
    this.#inventory.tools().find((tool) => tool.id === this.id()),
  );
  protected readonly details = computed(() => this.#inventory.toolDetails(this.id()));

  protected nameOf(value: string): string {
    return nameOf(value, this.language.current());
  }
}
