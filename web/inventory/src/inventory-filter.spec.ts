import { SAMPLE_ACCESSORIES } from './data/sample-accessories';
import { SAMPLE_TOOLS } from './data/sample-tools';
import { filterAccessories, filterTools } from './inventory-filter';
import type { Tool } from './types';

const codes = (items: { code?: string }[]) => items.map((item) => item.code);

describe('filterTools', () => {
  it('returns everything without a search or filters', () => {
    expect(filterTools(SAMPLE_TOOLS, '  ', {})).toEqual(SAMPLE_TOOLS);
  });

  it('searches names and codes, ignoring case and outer spaces', () => {
    expect(codes(filterTools(SAMPLE_TOOLS, ' circular SAW ', {}))).toEqual(['DCS570B', 'XSH06Z']);
    expect(codes(filterTools(SAMPLE_TOOLS, 'hr24', {}))).toEqual(['HR2470']);
  });

  it('finds Romanian names typed without diacritics, and the other way round', () => {
    const tool: Tool = { ...SAMPLE_TOOLS[0], name: 'Mașină de găurit' };
    expect(filterTools([tool], 'masina de gaurit', {})).toEqual([tool]);
    expect(filterTools([{ ...tool, name: 'Masina' }], 'mașină', {})).toHaveLength(1);
  });

  it('combines the filters with each other and with the search', () => {
    const filters = { brand: 'Makita', category: 'category.drills' };
    expect(codes(filterTools(SAMPLE_TOOLS, '', filters))).toEqual(['XPH14Z', 'XDT16Z']);
    expect(codes(filterTools(SAMPLE_TOOLS, 'impact', filters))).toEqual(['XDT16Z']);
    expect(filterTools(SAMPLE_TOOLS, '', { brand: 'DeWalt', battery: '18V LXT' })).toEqual([]);
    expect(codes(filterTools(SAMPLE_TOOLS, '', { battery: 'platform.corded' }))).toEqual(['HR2470']);
  });
});

describe('filterAccessories', () => {
  it('also searches what an accessory is compatible with', () => {
    expect(codes(filterAccessories(SAMPLE_ACCESSORIES, 'angle grinders', {}))).toEqual(['DW4712']);
  });

  it('filters by brand and category', () => {
    const filters = { brand: 'DeWalt', category: 'category.blades' };
    expect(codes(filterAccessories(SAMPLE_ACCESSORIES, '', filters))).toEqual(['DWA2T30P', 'DW4712']);
  });
});
