import { compatibleTools } from './compatibility';
import { SAMPLE_ACCESSORIES } from './data/sample-accessories';
import { SAMPLE_TOOLS } from './data/sample-tools';
import { nameOf, toStoredValue } from './known-values';

describe('known values', () => {
  it('stores a known name as the same code in both languages', () => {
    expect(toStoredValue('category', ' saws ')).toBe('category.saws');
    expect(toStoredValue('category', 'Ferăstraie')).toBe('category.saws');
    expect(nameOf('category.saws', 'ro')).toBe('Ferăstraie');
    expect(nameOf('category.saws', 'en')).toBe('Saws');
  });

  it('keeps text the user typed', () => {
    expect(toStoredValue('category', ' Scări ')).toBe('Scări');
    expect(nameOf('Scări', 'en')).toBe('Scări');
  });
});

describe('compatibleTools', () => {
  const codes = (id: string) => {
    const accessory = SAMPLE_ACCESSORIES.find((item) => item.id === id);
    if (!accessory) throw new Error(`No accessory ${id}`);
    return compatibleTools({ ...accessory, brand: 'Other' }, SAMPLE_TOOLS).map((tool) => tool.code);
  };

  it('matches the category and the battery platform', () => {
    expect(codes('a2')).toEqual(['DCS570B', 'XSH06Z']);
    expect(codes('a4')).toEqual(['XPH14Z', 'XDT16Z', 'XSH06Z', 'XAG04Z']);
  });

  it('does not match tools without a platform and category', () => {
    const tool = { ...SAMPLE_TOOLS[0], category: '', batteryPlatform: '' };
    expect(compatibleTools({ ...SAMPLE_ACCESSORIES[0], brand: 'Other' }, [tool])).toEqual([]);
  });
});
