import { inject, Injectable } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Title } from '@angular/platform-browser';
import { type RouterStateSnapshot, TitleStrategy } from '@angular/router';
import { TranslocoService } from '@jsverse/transloco';
import { merge } from 'rxjs';

/** Route titles are translation keys. The title follows the language, also without navigating. */
@Injectable({ providedIn: 'root' })
export class TranslatedTitleStrategy extends TitleStrategy {
  readonly #title = inject(Title);
  readonly #transloco = inject(TranslocoService);
  #key: string | undefined;

  constructor() {
    super();
    merge(this.#transloco.langChanges$, this.#transloco.events$)
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.#render());
  }

  override updateTitle(snapshot: RouterStateSnapshot): void {
    this.#key = this.buildTitle(snapshot);
    this.#render();
  }

  #render(): void {
    if (!this.#key) return this.#title.setTitle('Tool Vault');
    // Until the translation file has loaded, keep the old title. A later event renders the new one.
    const text: unknown = this.#transloco.getTranslation(this.#transloco.getActiveLang())[this.#key];
    if (typeof text === 'string') this.#title.setTitle(`${text} – Tool Vault`);
  }
}
