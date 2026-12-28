import { computed, Directive, inject, input } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { type IconName, ICONS } from './icons';

/** Draws an icon inside an `<svg>`. Icons are decorative, so the text next to them must be enough. */
@Directive({
  selector: 'svg[appIcon]',
  host: {
    'aria-hidden': 'true',
    viewBox: '0 0 512 512',
    fill: 'currentColor',
    stroke: 'currentColor',
    'stroke-width': '0',
    '[attr.width]': 'size()',
    '[attr.height]': 'size()',
    '[innerHTML]': 'content()',
  },
})
export class Icon {
  readonly #sanitizer = inject(DomSanitizer);

  readonly name = input.required<IconName>({ alias: 'appIcon' });
  readonly size = input<number | string>('1em');

  // Safe because the markup is a constant of this app.
  protected readonly content = computed(() =>
    this.#sanitizer.bypassSecurityTrustHtml(ICONS[this.name()]),
  );
}
