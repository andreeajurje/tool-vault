import { type EnvironmentProviders, isDevMode, type Type } from '@angular/core';
import { provideTransloco, type TranslocoLoader } from '@jsverse/transloco';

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

/**
 * The one Transloco setup of the app, provided by the shell. Micro frontends add their own
 * translation files with `provideTranslocoScope`.
 */
export const provideI18n = (loader: Type<TranslocoLoader>): EnvironmentProviders[] =>
  provideTransloco({
    config: {
      availableLangs: [...LANGUAGES],
      defaultLang: initialLanguage(),
      reRenderOnLangChange: true,
      prodMode: !isDevMode(),
    },
    loader,
  });
