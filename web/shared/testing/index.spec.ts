import { findTranslationProblems } from './index';

describe('findTranslationProblems', () => {
  it('accepts files with the same keys and the plural forms of each language', () => {
    const ro = { a: 'Da', tools: { one: '1 unealtă', few: '2 unelte', other: '20 de unelte' } };
    const en = { a: 'Yes', tools: { one: '1 tool', other: '2 tools' } };
    expect(findTranslationProblems({ ro, en })).toEqual([]);
  });

  it('reports a key that exists in only one language', () => {
    const ro = { form: { name: 'Nume' } };
    const en = { form: { name: 'Name', save: 'Save' }, close: 'Close' };
    expect(findTranslationProblems({ ro, en })).toEqual([
      'ro: form.save is missing',
      'ro: close is missing',
    ]);
    expect(findTranslationProblems({ ro: en, en: ro })).toEqual([
      'en: form.save is missing',
      'en: close is missing',
    ]);
  });

  it('reports a missing Romanian plural form and an empty text', () => {
    const ro = { tools: { one: '1 unealtă', other: '20 de unelte' }, a: ' ' };
    const en = { tools: { one: '1 tool', other: '2 tools' }, a: 'Yes' };
    expect(findTranslationProblems({ ro, en })).toEqual([
      'ro: tools needs the plural forms one, few, other',
      'ro: a is empty',
    ]);
  });
});
