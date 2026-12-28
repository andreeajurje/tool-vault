import { Injectable } from '@angular/core';
import type { Translation, TranslocoLoader } from '@jsverse/transloco';
import type { Language } from '@tool-vault/shared';

const FILES: Record<Language, () => Promise<{ default: Translation }>> = {
  en: () => import('../i18n/en.json'),
  ro: () => import('../i18n/ro.json'),
};

@Injectable({ providedIn: 'root' })
export class TranslationLoader implements TranslocoLoader {
  async getTranslation(language: string): Promise<Translation> {
    return (await FILES[language as Language]()).default;
  }
}
