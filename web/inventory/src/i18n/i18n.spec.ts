import { findTranslationProblems } from '@tool-vault/shared/testing';
import en from './en.json';
import ro from './ro.json';

it('has every inventory text in both languages', () => {
  expect(findTranslationProblems({ ro, en })).toEqual([]);
});
