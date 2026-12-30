import { Component, computed, inject, input } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageService } from '@tool-vault/shared';
import { InventoryService } from '../data/inventory.service';
import { maintenanceDates } from '../tool-dates';
import type { Tool } from '../types';

/** The drop-off and pick-up dates of a tool, with a warning if the next one has passed. */
@Component({
  selector: 'app-maintenance-dates',
  imports: [TranslocoDirective],
  template: `
    <ng-container *transloco="let t; prefix: 'inventory.maintenance'">
      @if (tool().maintenance.dropOffDate; as date) {
        <span>{{ t(isAway() ? 'droppedOffOn' : 'dropOffOn', { date: language.date(date) }) }}</span>
      }
      @if (tool().maintenance.pickUpDate; as date) {
        <span>{{ t('pickUpOn', { date: language.date(date) }) }}</span>
      } @else if (isAway()) {
        <span>{{ t('noPickUpDate') }}</span>
      }
      @if (isOverdue()) {
        <strong>{{ t('overdue') }}</strong>
      }
    </ng-container>
  `,
  styles: `
    :host {
      display: flex;
      flex-wrap: wrap;
      gap: 2px 12px;
      color: #475569;
    }

    strong {
      color: #b91c1c;
    }
  `,
})
export class MaintenanceDates {
  readonly #inventory = inject(InventoryService);
  protected readonly language = inject(LanguageService);

  readonly tool = input.required<Tool>();

  protected readonly isAway = computed(() => this.tool().maintenance.status === 'inMaintenance');
  protected readonly isOverdue = computed(() =>
    maintenanceDates([this.tool()], this.#inventory.today()).some((next) => next.isOverdue),
  );
}
