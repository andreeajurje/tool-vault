import { computed, DOCUMENT, effect, inject, Injectable } from '@angular/core';
import { TranslocoService } from '@jsverse/transloco';
import { LANGUAGE_KEY, type Language } from './i18n';

/** The current language, and formatting that depends on it. */
@Injectable({ providedIn: 'root' })
export class LanguageService {
  readonly #transloco = inject(TranslocoService);
  readonly #document = inject(DOCUMENT);

  readonly current = computed(() => this.#transloco.activeLang() as Language);

  readonly #plurals = computed(() => new Intl.PluralRules(this.current()));
  readonly #numbers = computed(() => new Intl.NumberFormat(this.current()));
  readonly #prices = computed(
    () => new Intl.NumberFormat(this.current(), { style: 'currency', currency: 'RON' }),
  );
  // Dates without a time are read as UTC, so they must also be shown as UTC.
  readonly #dates = computed(
    () => new Intl.DateTimeFormat(this.current(), { dateStyle: 'medium', timeZone: 'UTC' }),
  );
  readonly #relativeTimes = computed(() => new Intl.RelativeTimeFormat(this.current()));

  constructor() {
    effect(() => {
      this.#document.documentElement.lang = this.current();
    });
  }

  use(language: Language): void {
    this.#transloco.setActiveLang(language);
    try {
      localStorage.setItem(LANGUAGE_KEY, language);
    } catch (error) {
      console.error('Failed to save the language to localStorage:', error);
    }
  }

  /**
   * The key of the plural form for a count. Romanian has three: `one` (1 unealtă), `few`
   * (2 unelte) and `other` (20 de unelte).
   */
  plural(key: string, count: number): string {
    return `${key}.${this.#plurals().select(count)}`;
  }

  number(value: number): string {
    return this.#numbers().format(value);
  }

  /** Prices are always in RON. */
  price(value: number): string {
    return this.#prices().format(value);
  }

  /** Formats an ISO date such as 2026-09-12. */
  date(isoDate: string): string {
    return this.#dates().format(new Date(isoDate));
  }

  hoursAgo(hours: number): string {
    return this.#relativeTimes().format(-hours, 'hour');
  }
}
