import {
  type EnvironmentProviders,
  inject,
  Injectable,
  InjectionToken,
  isDevMode,
  type Provider,
  type Type,
} from '@angular/core';
import { provideTransloco, type Translation, type TranslocoLoader } from '@jsverse/transloco';

export const LANGUAGES = ['ro', 'en'] as const;
export type Language = (typeof LANGUAGES)[number];

/** Text that has a fixed Romanian and English version outside the translation files. */
export type LocalizedText = Readonly<Record<Language, string>>;

export const LANGUAGE_KEY = 'language';

export const isLanguage = (value: unknown): value is Language =>
  LANGUAGES.includes(value as Language);

/** The remembered choice, otherwise the browser language, otherwise Romanian. */
export function initialLanguage(): Language {
  try {
    const stored = localStorage.getItem(LANGUAGE_KEY);
    if (isLanguage(stored)) return stored;
  } catch (error) {
    console.error('Failed to read the language from localStorage:', error);
  }
  return navigator.language.toLowerCase().split('-')[0] === 'en' ? 'en' : 'ro';
}

const SHARED_TEXTS: Record<Language, () => Promise<{ default: Translation }>> = {
  en: () => import('./i18n/en.json'),
  ro: () => import('./i18n/ro.json'),
};

const APP_LOADER = new InjectionToken<TranslocoLoader>('Loader of the texts of the app');

/** Adds the texts that every part of the app needs, below the key `shared`. */
@Injectable()
class LoaderWithSharedTexts implements TranslocoLoader {
  readonly #app = inject(APP_LOADER);

  async getTranslation(language: string): Promise<Translation> {
    const [app, shared] = await Promise.all([
      this.#app.getTranslation(language) as Promise<Translation>,
      SHARED_TEXTS[language as Language](),
    ]);
    return { ...app, shared: shared.default };
  }
}

/**
 * The one Transloco setup of the app, provided by the shell. Micro frontends add their own
 * translation files with `provideTranslocoScope`.
 */
export const provideI18n = (
  loader: Type<TranslocoLoader>,
): (EnvironmentProviders | Provider)[] => [
  { provide: APP_LOADER, useClass: loader },
  provideTransloco({
    config: {
      availableLangs: [...LANGUAGES],
      defaultLang: initialLanguage(),
      reRenderOnLangChange: true,
      prodMode: !isDevMode(),
    },
    loader: LoaderWithSharedTexts,
  }),
];
