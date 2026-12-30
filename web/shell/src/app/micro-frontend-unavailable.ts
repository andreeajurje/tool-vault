import { Component, DOCUMENT, inject, input } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';

@Component({
  selector: 'app-micro-frontend-unavailable',
  imports: [TranslocoDirective],
  template: `
    <div *transloco="let t; prefix: texts()" role="alert">
      <h1>{{ t('title') }}</h1>
      <p>{{ t('message') }}</p>
      <button type="button" (click)="reload()">{{ t('retry') }}</button>
    </div>
  `,
  styles: `
    div {
      display: grid;
      justify-items: center;
      gap: 12px;
      padding: 48px 16px;
      color: #64748b;
      text-align: center;
    }

    h1 {
      color: #374151;
      font-size: 20px;
    }

    button {
      min-height: 44px;
      padding: 0 18px;
      border: 0;
      border-radius: 8px;
      background: #2563eb;
      color: #fff;
      font-weight: 600;
    }

    button:hover {
      background: #1d4ed8;
    }
  `,
})
export class MicroFrontendUnavailable {
  /** Which texts to show: `offline` when the gateway can't be reached. Comes from the route. */
  readonly texts = input('unavailable', {
    transform: (value: 'unavailable' | 'offline' | undefined) => value ?? 'unavailable',
  });

  readonly #document = inject(DOCUMENT);

  protected reload(): void {
    this.#document.location.reload();
  }
}
