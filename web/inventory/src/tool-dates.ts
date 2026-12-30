import { addMonths, daysBetween } from './dates';
import type { Tool } from './types';

/** The last day of the warranty, or null if it isn't known. */
export const warrantyEnd = ({ purchaseDate, warrantyMonths }: Tool): string | null =>
  purchaseDate && warrantyMonths ? addMonths(purchaseDate, warrantyMonths) : null;

export interface EndingWarranty {
  tool: Tool;
  daysLeft: number;
}

/** Warranties that end today or within one month, the first to end first. */
export function endingWarranties(tools: Tool[], today: string): EndingWarranty[] {
  const limit = addMonths(today, 1);
  return tools
    .flatMap((tool) => {
      const end = warrantyEnd(tool);
      return end && end >= today && end <= limit
        ? [{ tool, daysLeft: daysBetween(today, end) }]
        : [];
    })
    .sort((a, b) => a.daysLeft - b.daysLeft);
}

export const isInMaintenance = (tool: Tool): boolean => tool.maintenance.status === 'inMaintenance';

export const isMaintenancePlanned = (tool: Tool): boolean =>
  !isInMaintenance(tool) && tool.maintenance.dropOffDate !== null;

export interface MaintenanceDate {
  tool: Tool;
  type: 'dropOff' | 'pickUp';
  date: string;
  isOverdue: boolean;
}

/**
 * What to do next for each tool with a date, the most urgent first: take it to service, or pick it
 * up. Dates in the past stay in the list until the user does it.
 */
export function maintenanceDates(tools: Tool[], today: string): MaintenanceDate[] {
  return tools
    .flatMap((tool) => {
      const type = isInMaintenance(tool) ? ('pickUp' as const) : ('dropOff' as const);
      const date = type === 'pickUp' ? tool.maintenance.pickUpDate : tool.maintenance.dropOffDate;
      return date ? [{ tool, type, date, isOverdue: date < today }] : [];
    })
    .sort((a, b) => a.date.localeCompare(b.date));
}
