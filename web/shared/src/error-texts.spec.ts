import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { type Translation, type TranslocoLoader, TranslocoService } from '@jsverse/transloco';
import { firstValueFrom } from 'rxjs';
import { ErrorTexts, errorCodeOf } from './error-texts';
import { provideI18n } from './i18n';

const failure = (status: number, error: unknown = null) => new HttpErrorResponse({ status, error });

describe('errorCodeOf', () => {
  it.each([
    [failure(409, { code: 'stock.insufficient', fields: [] }), 'stock.insufficient'],
    [failure(0), 'network.unavailable'],
    [failure(504, 'Gateway timeout'), 'service.unavailable'],
    [failure(400), 'internal.error'],
    [new Error('A bug'), 'internal.error'],
  ])('reads %s', (error, code) => {
    expect(errorCodeOf(error)).toBe(code);
  });
});

describe('ErrorTexts', () => {
  class Loader implements TranslocoLoader {
    async getTranslation(): Promise<Translation> {
      return { errors: { stock: { insufficient: 'Own text' } } };
    }
  }

  it('prefers the texts of the caller, then the shared ones, in the current language', async () => {
    TestBed.configureTestingModule({ providers: [provideI18n(Loader)] });
    const transloco = TestBed.inject(TranslocoService);
    const texts = TestBed.inject(ErrorTexts);
    await firstValueFrom(transloco.load('ro'));
    await firstValueFrom(transloco.load('en'));

    transloco.setActiveLang('ro');
    expect(texts.of(failure(409, { code: 'stock.insufficient' }), 'errors')).toBe('Own text');
    expect(texts.of(failure(0), 'errors')).toContain('Nu există conexiune');
    expect(texts.of(failure(418, { code: 'not.known' }), 'errors')).toContain('eroare neașteptată');
    transloco.setActiveLang('en');
    expect(texts.of(failure(0), 'errors')).toContain("Can't reach the server");
  });
});
