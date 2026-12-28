import { TestBed } from '@angular/core/testing';
import { TranslocoTestingModule } from '@jsverse/transloco';
import { initialLanguage, LANGUAGE_KEY } from './i18n';
import { LanguageService } from './language.service';

describe('initialLanguage', () => {
  const browserLanguage = (language: string) =>
    vi.spyOn(navigator, 'language', 'get').mockReturnValue(language);

  beforeEach(() => localStorage.clear());
  afterEach(() => vi.restoreAllMocks());

  it.each([
    ['en-GB', 'en'],
    ['en', 'en'],
    ['ro-RO', 'ro'],
    ['de-DE', 'ro'],
  ])('uses %s from the browser as %s on the first visit', (browser, expected) => {
    browserLanguage(browser);
    expect(initialLanguage()).toBe(expected);
  });

  it('prefers the remembered choice', () => {
    browserLanguage('en-GB');
    localStorage.setItem(LANGUAGE_KEY, 'ro');
    expect(initialLanguage()).toBe('ro');
  });

  it('ignores a remembered value it does not know', () => {
    browserLanguage('en-GB');
    localStorage.setItem(LANGUAGE_KEY, 'fr');
    expect(initialLanguage()).toBe('en');
  });
});

describe('LanguageService', () => {
  let service: LanguageService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [
        TranslocoTestingModule.forRoot({
          langs: { ro: {}, en: {} },
          translocoConfig: { availableLangs: ['ro', 'en'], defaultLang: 'ro' },
        }),
      ],
    });
    service = TestBed.inject(LanguageService);
  });

  // Intl separates numbers and currencies with a no-break space.
  const plain = (text: string) => text.replace(/\u00a0/g, ' ');

  it('switches, remembers the choice and sets the page language', () => {
    service.use('en');
    TestBed.tick();
    expect(service.current()).toBe('en');
    expect(localStorage.getItem(LANGUAGE_KEY)).toBe('en');
    expect(document.documentElement.lang).toBe('en');
  });

  it.each([
    [0, 'few'],
    [1, 'one'],
    [2, 'few'],
    [19, 'few'],
    [20, 'other'],
    [100, 'other'],
    [101, 'few'],
    [120, 'other'],
  ])('uses the right Romanian plural for %i', (count, form) => {
    expect(service.plural('tools', count)).toBe(`tools.${form}`);
  });

  it('formats numbers, prices, dates and times in the current language', () => {
    expect(service.number(1234.5)).toBe('1.234,5');
    expect(plain(service.price(1234.5))).toBe('1.234,50 RON');
    expect(service.date('2026-09-12')).toBe('12 sept. 2026');
    expect(service.hoursAgo(2)).toBe('acum 2 ore');

    service.use('en');
    expect(service.number(1234.5)).toBe('1,234.5');
    expect(plain(service.price(1234.5))).toBe('RON 1,234.50');
    expect(service.date('2026-09-12')).toBe('Sep 12, 2026');
    expect(service.hoursAgo(2)).toBe('2 hours ago');
  });
});
