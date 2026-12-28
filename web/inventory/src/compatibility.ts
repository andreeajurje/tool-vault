import { allNamesOf } from './known-values';
import type { Accessory, Tool } from './types';

/** Tools of the same brand, or whose platform or category is in the "compatible with" text. */
export function compatibleTools(accessory: Accessory, tools: Tool[]): Tool[] {
  const fits = accessory.compatibleWith.toLowerCase();
  // Tools added by hand can have an empty platform or category, which must not match everything.
  const isMentioned = (value: string) =>
    value !== '' && allNamesOf(value).some((name) => fits.includes(name.toLowerCase()));
  return tools.filter(
    (tool) =>
      tool.brand === accessory.brand ||
      isMentioned(tool.batteryPlatform) ||
      isMentioned(tool.category),
  );
}
