import type { Language, LocalizedText } from '@tool-vault/shared';

/**
 * The kinds of tools a job can ask for. The catalogue uses the same codes, which is how a quote
 * knows whether a needed tool is available.
 */
const TOOL_TYPES: Readonly<Record<string, LocalizedText>> = {
  hammerDrill: { en: 'Hammer drill', ro: 'Mașină de găurit cu percuție' },
  rotaryHammer: { en: 'Rotary hammer', ro: 'Ciocan rotopercutor' },
  impactDriver: { en: 'Impact driver', ro: 'Mașină de înșurubat cu impact' },
  screwdriver: { en: 'Screwdriver set', ro: 'Set de șurubelnițe' },
  angleGrinder: { en: 'Angle grinder', ro: 'Polizor unghiular' },
  wallChaser: { en: 'Wall chaser', ro: 'Mașină de canelat' },
  circularSaw: { en: 'Circular saw', ro: 'Ferăstrău circular' },
  multiTool: { en: 'Oscillating multi-tool', ro: 'Unealtă multifuncțională oscilantă' },
  crimpingTool: { en: 'Crimping tool', ro: 'Clește de sertizat' },
  wireStripper: { en: 'Wire stripper', ro: 'Clește de dezizolat' },
  multimeter: { en: 'Multimeter', ro: 'Multimetru' },
  voltageTester: { en: 'Voltage tester', ro: 'Tester de tensiune' },
  insulationTester: { en: 'Insulation tester', ro: 'Tester de izolație' },
  earthTester: { en: 'Earth resistance tester', ro: 'Aparat de măsurat priza de pământ' },
  laserLevel: { en: 'Laser level', ro: 'Nivelă laser' },
  ladder: { en: 'Ladder', ro: 'Scară' },
  vacuum: { en: 'Vacuum cleaner', ro: 'Aspirator' },
  other: { en: 'Other', ro: 'Altceva' },
};

/** A code this version of the app doesn't know is shown as it is. */
export const toolTypeName = (code: string, language: Language): string =>
  Object.hasOwn(TOOL_TYPES, code) ? TOOL_TYPES[code][language] : code;

/** Choices for a form, sorted by name. `current` is always one of them, even if it isn't known. */
export function toolTypeOptions(
  language: Language,
  current: string,
): { code: string; name: string }[] {
  return [...new Set([...Object.keys(TOOL_TYPES), current])]
    .filter(Boolean)
    .map((code) => ({ code, name: toolTypeName(code, language) }))
    .sort((a, b) =>
      a.code === 'other' ? 1 : b.code === 'other' ? -1 : a.name.localeCompare(b.name, language),
    );
}
