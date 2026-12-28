import { afterNextRender, DestroyRef, Directive, ElementRef, inject } from '@angular/core';

/**
 * Opens a `<dialog>` as a modal as soon as it is rendered. Listen for the native `close` event and
 * then remove the element, so the browser returns the focus to where it was.
 */
@Directive({ selector: 'dialog[appModal]' })
export class Modal {
  constructor() {
    const dialog = inject<ElementRef<HTMLDialogElement>>(ElementRef).nativeElement;
    afterNextRender(() => dialog.showModal());
    inject(DestroyRef).onDestroy(() => dialog.close());
  }
}
