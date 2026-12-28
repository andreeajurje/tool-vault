import {
  afterNextRender,
  Component,
  DestroyRef,
  type ElementRef,
  inject,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';
import { Icon } from './icon';
import { Modal } from './modal';

@Component({
  selector: 'app-barcode-scanner-dialog',
  imports: [Icon, Modal, TranslocoDirective],
  template: `
    <dialog
      #dialog
      appModal
      class="dialog"
      *transloco="let t; prefix: 'inventory'"
      [attr.aria-label]="t('scanner.title')"
      (close)="closed.emit()"
    >
      <button type="button" class="close" [attr.aria-label]="t('close')" (click)="dialog.close()">
        <svg appIcon="close" [size]="24"></svg>
      </button>
      @if (hasFailed()) {
        <p class="message" role="alert">{{ t('scanner.cameraError') }}</p>
      } @else {
        <video #video class="video" muted playsinline></video>
        <p class="message">{{ t('scanner.hint') }}</p>
      }
    </dialog>
  `,
  styleUrl: './barcode-scanner-dialog.css',
})
export class BarcodeScannerDialog {
  private readonly video = viewChild<ElementRef<HTMLVideoElement>>('video');

  readonly scanned = output<string>();
  readonly closed = output();

  protected readonly hasFailed = signal(false);

  // The camera may only become ready after the dialog was closed, so track that too.
  #isActive = true;
  #stop = () => {};

  constructor() {
    afterNextRender(() => void this.#start());
    inject(DestroyRef).onDestroy(() => {
      this.#isActive = false;
      this.#stop();
    });
  }

  async #start(): Promise<void> {
    try {
      // Loaded on demand because the barcode library is large.
      const { BrowserMultiFormatReader } = await import('@zxing/browser');
      if (!this.#isActive) return;
      const controls = await new BrowserMultiFormatReader().decodeFromConstraints(
        { video: { facingMode: 'environment' } },
        this.video()?.nativeElement,
        (result, _error, scanControls) => {
          if (!this.#isActive) {
            scanControls.stop();
          } else if (result) {
            this.#isActive = false;
            scanControls.stop();
            this.scanned.emit(result.getText());
          }
        },
      );
      if (this.#isActive) this.#stop = () => controls.stop();
      else controls.stop();
    } catch (error) {
      console.error('Failed to start the camera:', error);
      if (this.#isActive) this.hasFailed.set(true);
    }
  }
}
