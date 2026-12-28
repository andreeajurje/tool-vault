import type { Language, LocalizedText } from '@tool-vault/shared';

/**
 * Brands, categories and platforms the app itself provides. They are stored as codes and shown in
 * the current language. Any other value is text the user typed and is shown as it is.
 */
const KNOWN_VALUES: Readonly<Record<string, LocalizedText>> = {
  'brand.generic': { en: 'Generic', ro: 'Fără marcă' },
  'category.general': { en: 'General', ro: 'Diverse' },
  'category.powerTools': { en: 'Power Tools', ro: 'Scule electrice' },
  'category.drills': { en: 'Drills & Drivers', ro: 'Mașini de găurit și înșurubat' },
  'category.saws': { en: 'Saws', ro: 'Ferăstraie' },
  'category.grinders': { en: 'Grinders', ro: 'Polizoare' },
  'category.rotary': { en: 'Rotary & Multi-Tools', ro: 'Rotopercutoare și multifuncționale' },
  'category.batteries': { en: 'Batteries & Chargers', ro: 'Acumulatori și încărcătoare' },
  'category.blades': { en: 'Blades & Bits', ro: 'Discuri, pânze și biți' },
  'category.storage': { en: 'Safety & Storage', ro: 'Protecție și depozitare' },
  'platform.corded': { en: 'Corded', ro: 'Cu fir' },
};

const find = (value: string): LocalizedText | undefined =>
  Object.hasOwn(KNOWN_VALUES, value) ? KNOWN_VALUES[value] : undefined;

/** The text to show for a stored value. */
export const nameOf = (value: string, language: Language): string =>
  find(value)?.[language] ?? value;

/** Every name of a stored value, for matching it against free text. */
export const allNamesOf = (value: string): string[] => {
  const known = find(value);
  return known ? [known.en, known.ro] : [value];
};

/** The value to store for text from a form: a code if it names a known value in any language. */
export function toStoredValue(kind: 'brand' | 'category' | 'platform', text: string): string {
  const typed = text.trim().toLowerCase();
  const code = Object.keys(KNOWN_VALUES).find(
    (key) =>
      key.startsWith(`${kind}.`) && allNamesOf(key).some((name) => name.toLowerCase() === typed),
  );
  return code ?? text.trim();
}
