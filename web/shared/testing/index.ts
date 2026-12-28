import type { Language } from '../src/i18n';

/** A translation file: nested texts. */
export interface Translations {
  [key: string]: string | Translations;
}

const PLURAL_FORMS: Record<Language, string[]> = { ro: ['one', 'few', 'other'], en: ['one', 'other'] };
const ALL_FORMS = ['zero', 'one', 'two', 'few', 'many', 'other'];

/**
 * Compares the translation files of both languages. Returns one line per problem: a key that only
 * one language has, an empty text, or plural forms that don't fit the language. Every micro
 * frontend has a test that expects an empty list.
 */
export function findTranslationProblems(files: Record<Language, Translations>): string[] {
  const keys = { ro: textKeys(files.ro, 'ro'), en: textKeys(files.en, 'en') };
  const missing = (from: Language, other: Language) =>
    [...keys[other].keys()].filter((key) => !keys[from].has(key)).map((key) => `${from}: ${key} is missing`);
  const invalid = (language: Language) =>
    [...keys[language]].flatMap(([key, problem]) => (problem ? [`${language}: ${key} ${problem}`] : []));
  return [...missing('ro', 'en'), ...missing('en', 'ro'), ...invalid('ro'), ...invalid('en')];
}

/** Every key with its problem, if any. A set of plural forms counts as one key. */
function textKeys(
  translations: Translations,
  language: Language,
  prefix = '',
): Map<string, string | undefined> {
  const result = new Map<string, string | undefined>();
  for (const [name, value] of Object.entries(translations)) {
    const key = prefix + name;
    if (typeof value === 'string') {
      result.set(key, value.trim() ? undefined : 'is empty');
    } else if ('other' in value && Object.keys(value).every((form) => ALL_FORMS.includes(form))) {
      const forms = PLURAL_FORMS[language];
      const isComplete =
        Object.keys(value).length === forms.length && forms.every((form) => !!value[form]);
      result.set(key, isComplete ? undefined : `needs the plural forms ${forms.join(', ')}`);
    } else {
      for (const entry of textKeys(value, language, `${key}.`)) result.set(...entry);
    }
  }
  return result;
}
