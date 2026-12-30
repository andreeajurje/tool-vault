import { toolTypeOptions } from './tool-types';

describe('toolTypeOptions', () => {
  it('sorts by name in the current language, with "other" last', () => {
    const names = toolTypeOptions('ro', '').map((type) => type.name);
    expect(names.at(-1)).toBe('Altceva');
    expect(names.slice(0, -1)).toEqual(
      names.slice(0, -1).sort((a, b) => a.localeCompare(b, 'ro')),
    );
  });

  it('keeps a type it does not know, so editing a tool does not lose it', () => {
    expect(toolTypeOptions('en', 'torqueWrench')).toContainEqual({
      code: 'torqueWrench',
      name: 'torqueWrench',
    });
  });
});
