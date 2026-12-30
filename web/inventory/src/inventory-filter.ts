import type { Accessory, Tool } from './types';

/** Selected filter values. `null` means any value. */
export interface Filters {
  brand: string | null;
  category: string | null;
  battery: string | null;
}

export const NO_FILTERS: Filters = { brand: null, category: null, battery: null };

/** Ignores case and diacritics, so "masina" finds "Mașină". */
const normalize = (text: string) =>
  text
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLowerCase()
    .trim();

const matches = (selected: string | null, value: string | null) =>
  selected === null || value === selected;

const matchesSearch = (search: string, values: (string | null)[]) => {
  const query = normalize(search);
  return !query || values.some((value) => value && normalize(value).includes(query));
};

export const filterTools = (tools: Tool[], search: string, filters: Partial<Filters>): Tool[] =>
  tools.filter(
    (tool) =>
      matches(filters.brand ?? null, tool.brand) &&
      matches(filters.category ?? null, tool.category) &&
      matches(filters.battery ?? null, tool.batteryPlatform) &&
      matchesSearch(search, [tool.name, tool.code]),
  );

export const filterAccessories = (
  accessories: Accessory[],
  search: string,
  filters: Partial<Omit<Filters, 'battery'>>,
): Accessory[] =>
  accessories.filter(
    (item) =>
      matches(filters.brand ?? null, item.brand) &&
      matches(filters.category ?? null, item.category) &&
      matchesSearch(search, [item.name, item.code, item.compatibleWith]),
  );
