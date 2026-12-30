import { ACCESSORIES, TOOLS } from '../testing/fixtures';
import { filterAccessories, filterTools } from './inventory-filter';
import type { Tool } from './types';

const codes = (items: { code: string | null }[]) => items.map((item) => item.code);

describe('filterTools', () => {
  it('returns everything without a search or filters', () => {
    expect(filterTools(TOOLS, '  ', {})).toEqual(TOOLS);
  });

  it('searches names and codes, ignoring case and outer spaces', () => {
    expect(codes(filterTools(TOOLS, ' circular SAW ', {}))).toEqual(['DCS570B', 'XSH06Z']);
    expect(codes(filterTools(TOOLS, 'hr24', {}))).toEqual(['HR2470']);
  });

  it('finds Romanian names typed without diacritics, and the other way round', () => {
    const tool: Tool = { ...TOOLS[0], name: 'Mașină de găurit' };
    expect(filterTools([tool], 'masina de gaurit', {})).toEqual([tool]);
    expect(filterTools([{ ...tool, name: 'Masina' }], 'mașină', {})).toHaveLength(1);
  });

  it('combines the filters with each other and with the search', () => {
    const filters = { brand: 'Makita', category: 'category.drills' };
    expect(codes(filterTools(TOOLS, '', filters))).toEqual(['XPH14Z', 'XDT16Z']);
    expect(codes(filterTools(TOOLS, 'impact', filters))).toEqual(['XDT16Z']);
    expect(filterTools(TOOLS, '', { brand: 'DeWalt', battery: '18V LXT' })).toEqual([]);
    expect(codes(filterTools(TOOLS, '', { battery: 'platform.corded' }))).toEqual(['HR2470']);
  });
});

describe('filterAccessories', () => {
  it('also searches what an accessory is compatible with', () => {
    expect(codes(filterAccessories(ACCESSORIES, 'angle grinders', {}))).toEqual(['DW4712']);
  });

  it('filters by brand and category', () => {
    const filters = { brand: 'DeWalt', category: 'category.blades' };
    expect(codes(filterAccessories(ACCESSORIES, '', filters))).toEqual(['DWA2T30P', 'DW4712']);
  });
});
