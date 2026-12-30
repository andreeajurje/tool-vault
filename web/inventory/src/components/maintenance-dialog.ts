import {
  Component,
  computed,
  type ElementRef,
  inject,
  input,
  type OnInit,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { form, FormField, FormRoot, required, validate } from '@angular/forms/signals';
import { TranslocoDirective } from '@jsverse/transloco';
import { ErrorTexts } from '@tool-vault/shared';
import { InventoryService } from '../data/inventory.service';
import { isInMaintenance } from '../tool-dates';
import type { Tool } from '../types';
import { Modal } from './modal';

/** Asks for the drop-off and pick-up dates, and sends the tool to maintenance or plans it. */
@Component({
  selector: 'app-maintenance-dialog',
  imports: [FormField, FormRoot, Modal, TranslocoDirective],
  templateUrl: './maintenance-dialog.html',
  styleUrls: ['./ui.css', './filter-dialog.css'],
  styles: `
    .dialog {
      padding: 20px;
    }
  `,
})
export class MaintenanceDialog implements OnInit {
  readonly #inventory = inject(InventoryService);
  protected readonly errorTexts = inject(ErrorTexts);
  private readonly dialog = viewChild<ElementRef<HTMLDialogElement>>('dialog');

  readonly tool = input.required<Tool>();
  /** The date to start with. Today when the user is taking the tool to service now. */
  readonly dropOffDate = input.required<string>();
  readonly closed = output();

  protected readonly error = signal<unknown>(undefined);

  readonly #model = signal({ dropOffDate: '', pickUpDate: '' });
  /** A drop-off date in the future doesn't make the tool unavailable yet. */
  protected readonly isOnlyPlanned = computed(
    () => this.#model().dropOffDate > this.#inventory.today(),
  );
  protected readonly form = form(
    this.#model,
    (path) => {
      required(path.dropOffDate);
      validate(path.dropOffDate, ({ value }) =>
        isInMaintenance(this.tool()) && value() > this.#inventory.today()
          ? { kind: 'inFuture' }
          : undefined,
      );
      validate(path.pickUpDate, ({ value, valueOf }) =>
        value() && value() < valueOf(path.dropOffDate) ? { kind: 'beforeDropOff' } : undefined,
      );
    },
    {
      submission: {
        action: () => this.#save(),
        onInvalid: (field) => field().errorSummary()[0]?.fieldTree().focusBoundControl(),
      },
    },
  );

  ngOnInit(): void {
    const dropOffDate = this.dropOffDate();
    const pickUpDate = this.tool().maintenance.pickUpDate ?? '';
    // A planned pick-up date that is before the real drop-off is no longer useful.
    this.#model.set({ dropOffDate, pickUpDate: pickUpDate < dropOffDate ? '' : pickUpDate });
  }

  async #save(): Promise<undefined> {
    this.error.set(undefined);
    const { dropOffDate, pickUpDate } = this.#model();
    try {
      await this.#inventory.setMaintenance(this.tool().id, {
        status: this.isOnlyPlanned() ? 'available' : 'inMaintenance',
        dropOffDate,
        pickUpDate: pickUpDate || null,
      });
      this.dialog()?.nativeElement.close();
    } catch (error) {
      this.error.set(error);
    }
  }
}
