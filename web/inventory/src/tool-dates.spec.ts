import { createTool } from '../testing/fixtures';
import { endingWarranties, maintenanceDates, warrantyEnd } from './tool-dates';
import type { Maintenance } from './types';

const bought = (purchaseDate: string | null, warrantyMonths: number | null) =>
  createTool({ purchaseDate, warrantyMonths });

describe('warrantyEnd', () => {
  it('is the last day of a shorter month', () => {
    expect(warrantyEnd(bought('2024-08-31', 18))).toBe('2026-02-28');
    expect(warrantyEnd(bought('2026-08-31', 18))).toBe('2028-02-29');
  });

  it('needs the purchase date and the length of the warranty', () => {
    expect(warrantyEnd(bought(null, 24))).toBeNull();
    expect(warrantyEnd(bought('2026-01-01', null))).toBeNull();
    expect(warrantyEnd(bought('2026-01-01', 0))).toBeNull();
  });
});

describe('endingWarranties', () => {
  const daysLeft = (end: string, today: string) =>
    endingWarranties([bought(end, 0), { ...bought(end, 12), purchaseDate: yearBefore(end) }], today)
      .map((ending) => ending.daysLeft);
  const yearBefore = (date: string) => `${Number(date.slice(0, 4)) - 1}${date.slice(4)}`;

  it.each([
    // today, last day of the warranty, days left
    ['2026-03-15', '2026-03-14', []],
    ['2026-03-15', '2026-03-15', [0]],
    ['2026-03-15', '2026-04-15', [31]],
    ['2026-03-15', '2026-04-16', []],
    // One month from the end of January is the end of February
    ['2026-01-31', '2026-02-28', [28]],
    ['2026-01-31', '2026-03-01', []],
    ['2028-01-31', '2028-02-28', [28]],
    ['2026-02-28', '2026-03-28', [28]],
    ['2026-02-28', '2026-03-29', []],
    ['2026-12-31', '2027-01-31', [31]],
  ])('on %s, a warranty that ends on %s has %j days left', (today, end, expected) => {
    expect(daysLeft(end, today)).toEqual(expected);
  });

  it('starts with the first one to end', () => {
    const tools = [
      createTool({ id: 'later', purchaseDate: '2025-04-10', warrantyMonths: 12 }),
      createTool({ id: 'sooner', purchaseDate: '2024-03-20', warrantyMonths: 24 }),
    ];
    expect(endingWarranties(tools, '2026-03-15').map(({ tool }) => tool.id)).toEqual([
      'sooner',
      'later',
    ]);
  });
});

describe('maintenanceDates', () => {
  const at = (
    id: string,
    status: Maintenance['status'],
    dropOffDate: string | null,
    pickUpDate: string | null,
  ) => createTool({ id, maintenance: { status, dropOffDate, pickUpDate } });

  it('has the next step of each tool, the most urgent first', () => {
    const tools = [
      at('none', 'available', null, null),
      at('planned', 'available', '2026-03-01', '2026-03-09'),
      at('away', 'inMaintenance', '2026-02-01', '2026-02-28'),
      at('awayWithoutDate', 'inMaintenance', '2026-02-01', null),
      at('late', 'inMaintenance', '2026-02-01', '2026-02-27'),
    ];
    const next = maintenanceDates(tools, '2026-02-28');
    expect(next.map(({ tool, type, date, isOverdue }) => [tool.id, type, date, isOverdue])).toEqual([
      ['late', 'pickUp', '2026-02-27', true],
      ['away', 'pickUp', '2026-02-28', false],
      ['planned', 'dropOff', '2026-03-01', false],
    ]);
  });
});
