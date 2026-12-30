import { addMonths, daysBetween, todayOf } from './dates';

describe('dates', () => {
  it('uses the date on the clock of the user, not the UTC one', () => {
    expect(todayOf(new Date(2027, 0, 5, 0, 30))).toBe('2027-01-05');
    expect(todayOf(new Date(2027, 0, 5, 23, 30))).toBe('2027-01-05');
  });

  it.each([
    ['2026-03-15', 1, '2026-04-15'],
    ['2026-01-31', 1, '2026-02-28'],
    ['2028-01-31', 1, '2028-02-29'],
    ['2026-03-31', 1, '2026-04-30'],
    ['2026-02-28', 1, '2026-03-28'],
    ['2026-12-31', 1, '2027-01-31'],
    ['2026-12-31', 2, '2027-02-28'],
    ['2024-02-29', 12, '2025-02-28'],
    ['2024-02-29', 48, '2028-02-29'],
    ['2024-08-31', 30, '2027-02-28'],
  ])('adds to %s %i months', (date, months, expected) => {
    expect(addMonths(date, months)).toBe(expected);
  });

  it('counts days across months and clock changes', () => {
    expect(daysBetween('2026-02-28', '2026-03-01')).toBe(1);
    expect(daysBetween('2028-02-28', '2028-03-01')).toBe(2);
    expect(daysBetween('2026-03-28', '2026-03-30')).toBe(2);
    expect(daysBetween('2026-03-02', '2026-03-01')).toBe(-1);
  });
});
