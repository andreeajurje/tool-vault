import { Component, input, output } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';
import { Modal } from './modal';

/** Replaces `window.confirm`, whose buttons follow the browser language instead of the app's. */
@Component({
  selector: 'app-confirm-dialog',
  imports: [Modal, TranslocoDirective],
  template: `
    <ng-container *transloco="let t; prefix: 'inventory'">
      <dialog
        #dialog
        appModal
        class="dialog"
        aria-labelledby="confirm-title"
        aria-describedby="confirm-message"
        (close)="closed.emit(dialog.returnValue === 'confirm')"
      >
        <h2 id="confirm-title">{{ heading() }}</h2>
        <p id="confirm-message">{{ message() }}</p>
        <div class="footer">
          <button type="button" class="button secondary" (click)="dialog.close()">
            {{ t('cancel') }}
          </button>
          <button type="button" class="button" (click)="dialog.close('confirm')">
            {{ confirmLabel() }}
          </button>
        </div>
      </dialog>
    </ng-container>
  `,
  styleUrls: ['./ui.css', './filter-dialog.css'],
  styles: `
    .dialog {
      padding: 20px;
    }

    h2 {
      margin-bottom: 12px;
      font-size: 18px;
    }
  `,
})
export class ConfirmDialog {
  readonly heading = input.required<string>();
  readonly message = input.required<string>();
  readonly confirmLabel = input.required<string>();
  /** True when the user confirmed. */
  readonly closed = output<boolean>();
}
