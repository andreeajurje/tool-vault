import { Component, input, output } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';
import { Icon } from './icon';
import { Modal } from './modal';

export interface FilterGroup {
  title: string;
  options: { value: string | null; label: string }[];
  selected: string | null;
  select: (value: string | null) => void;
}

@Component({
  selector: 'app-filter-dialog',
  imports: [Icon, Modal, TranslocoDirective],
  templateUrl: './filter-dialog.html',
  styleUrls: ['./ui.css', './filter-dialog.css'],
})
export class FilterDialog {
  readonly heading = input.required<string>();
  readonly groups = input.required<FilterGroup[]>();
  readonly resultsLabel = input.required<string>();
  readonly resetAll = output();
  readonly closed = output();

  /** The content fills the dialog, so only clicks on the backdrop hit the element itself. */
  protected closeOnBackdrop(event: Event): void {
    if (event.target === event.currentTarget) (event.currentTarget as HTMLDialogElement).close();
  }
}
