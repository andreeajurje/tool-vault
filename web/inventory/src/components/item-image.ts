import { Component, computed, input, signal } from '@angular/core';
import { Icon } from './icon';

/** Product image that falls back to an icon when it is missing or fails to load. */
@Component({
  selector: 'app-item-image',
  imports: [Icon],
  template: `
    @if (isShown()) {
      <img [src]="src()" alt="" loading="lazy" (error)="failedSrc.set(src())" />
    } @else {
      <div class="fallback"><svg appIcon="construct"></svg></div>
    }
  `,
  styles: `
    :host {
      display: block;
      object-fit: contain;
    }

    img,
    .fallback {
      width: 100%;
      height: 100%;
      border-radius: inherit;
    }

    img {
      object-fit: inherit;
      background: #fff;
    }

    .fallback {
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f1f5f9;
      color: #94a3b8;
      font-size: 28px;
    }
  `,
})
export class ItemImage {
  readonly src = input<string | null>();

  protected readonly failedSrc = signal<string | null | undefined>(undefined);
  protected readonly isShown = computed(() => !!this.src() && this.src() !== this.failedSrc());
}
