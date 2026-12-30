// Calendar dates are ISO strings such as 2026-09-12. They have no time zone, and compare and sort
// correctly as text.

const DAY_MS = 24 * 60 * 60 * 1000;

/** The date on the user's clock. */
export function todayOf(now: Date): string {
  const pad = (value: number, length = 2) => String(value).padStart(length, '0');
  return `${pad(now.getFullYear(), 4)}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
}

/** The same day some months later, or the last day of that month if it is shorter. */
export function addMonths(date: string, months: number): string {
  const [year, month, day] = date.split('-').map(Number);
  const lastDay = new Date(Date.UTC(year, month + months, 0)).getUTCDate();
  return new Date(Date.UTC(year, month - 1 + months, Math.min(day, lastDay)))
    .toISOString()
    .slice(0, 10);
}

/** Negative if `to` is before `from`. */
export const daysBetween = (from: string, to: string): number =>
  (Date.parse(to) - Date.parse(from)) / DAY_MS;
