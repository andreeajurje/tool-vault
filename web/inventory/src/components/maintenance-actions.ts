import { Component, computed, inject, input, signal } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';
import { ErrorTexts } from '@tool-vault/shared';
import { InventoryService } from '../data/inventory.service';
import { isInMaintenance, isMaintenancePlanned } from '../tool-dates';
import type { Tool } from '../types';
import { ConfirmDialog } from './confirm-dialog';
import { MaintenanceDialog } from './maintenance-dialog';

/** What the user can do about the maintenance of a tool, depending on where it is. */
@Component({
  selector: 'app-maintenance-actions',
  imports: [ConfirmDialog, MaintenanceDialog, TranslocoDirective],
  template: `
    <ng-container *transloco="let t; prefix: 'inventory.maintenance'">
      <div class="actions">
        @if (isAway()) {
          <button type="button" class="button" (click)="isReturnOpen.set(true)">
            {{ t('bringBack') }}
          </button>
          <button type="button" class="button secondary" (click)="openDates()">
            {{ t('changeDates') }}
          </button>
        } @else if (isPlanned()) {
          <button type="button" class="button" (click)="openToday()">{{ t('sendNow') }}</button>
          <button type="button" class="button secondary" (click)="openDates()">
            {{ t('changeDates') }}
          </button>
          <button type="button" class="button secondary" (click)="makeAvailable()">
            {{ t('cancelPlan') }}
          </button>
        } @else {
          <button type="button" class="button secondary" (click)="openToday()">
            {{ t('send') }}
          </button>
        }
      </div>
      @if (error(); as error) {
        <p class="error" role="alert">{{ errorTexts.of(error, 'inventory.errors') }}</p>
      }

      @if (dialogDate(); as date) {
        <app-maintenance-dialog
          [tool]="tool()"
          [dropOffDate]="date"
          (closed)="dialogDate.set(undefined)"
        />
      }
      @if (isReturnOpen()) {
        <app-confirm-dialog
          [heading]="t('bringBack')"
          [message]="t('bringBackMessage', { tool: tool().name })"
          [confirmLabel]="t('bringBackConfirm')"
          (closed)="finishReturn($event)"
        />
      }
    </ng-container>
  `,
  styleUrl: './ui.css',
})
export class MaintenanceActions {
  readonly #inventory = inject(InventoryService);
  protected readonly errorTexts = inject(ErrorTexts);

  readonly tool = input.required<Tool>();

  protected readonly isAway = computed(() => isInMaintenance(this.tool()));
  protected readonly isPlanned = computed(() => isMaintenancePlanned(this.tool()));
  /** The drop-off date the open dialog starts with. */
  protected readonly dialogDate = signal<string | undefined>(undefined);
  protected readonly isReturnOpen = signal(false);
  protected readonly error = signal<unknown>(undefined);

  protected openToday(): void {
    this.dialogDate.set(this.#inventory.today());
  }

  protected openDates(): void {
    this.dialogDate.set(this.tool().maintenance.dropOffDate ?? this.#inventory.today());
  }

  protected finishReturn(isConfirmed: boolean): void {
    this.isReturnOpen.set(false);
    if (isConfirmed) void this.makeAvailable();
  }

  /** Brings the tool back, or cancels a plan. */
  protected async makeAvailable(): Promise<void> {
    this.error.set(undefined);
    try {
      await this.#inventory.setMaintenance(this.tool().id, {
        status: 'available',
        dropOffDate: null,
        pickUpDate: null,
      });
    } catch (error) {
      this.error.set(error);
    }
  }
}
