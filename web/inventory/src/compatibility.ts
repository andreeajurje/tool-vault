import { allNamesOf } from './known-values';
import type { Accessory, Tool } from './types';

/** Tools of the same brand, or whose platform or category is in the "compatible with" text. */
export function compatibleTools(accessory: Accessory, tools: Tool[]): Tool[] {
  const fits = (accessory.compatibleWith ?? '').toLowerCase();
  const isMentioned = (value: string | null) =>
    !!value && allNamesOf(value).some((name) => fits.includes(name.toLowerCase()));
  return tools.filter(
    (tool) =>
      tool.brand === accessory.brand ||
      isMentioned(tool.batteryPlatform) ||
      isMentioned(tool.category),
  );
}
