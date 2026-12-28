import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import {
  provideTranslocoMissingHandler,
  type Translation,
  type TranslocoLoader,
  type TranslocoMissingHandler,
} from '@jsverse/transloco';
import { type Language, LanguageService, provideI18n } from '@tool-vault/shared';
import { routes } from './routes';

class EmptyLoader implements TranslocoLoader {
  async getTranslation(): Promise<Translation> {
    return {};
  }
}

const missingKeys: string[] = [];
class RecordMissingKeys implements TranslocoMissingHandler {
  handle(key: string): string {
    missingKeys.push(key);
    return key;
  }
}

describe('inventory pages', () => {
  let page: HTMLElement;

  // Translation files are loaded with dynamic imports, which the test bed does not wait for.
  const settle = () => new Promise((resolve) => setTimeout(resolve, 30));
  const open = async (url: string, language: Language) => {
    localStorage.setItem('language', language);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'inventory', children: routes }], withComponentInputBinding()),
        provideI18n(EmptyLoader),
        provideTranslocoMissingHandler(RecordMissingKeys),
      ],
    });
    const harness = await RouterTestingHarness.create(url);
    await settle();
    page = harness.fixture.nativeElement as HTMLElement;
  };
  const button = (name: string) => {
    const found = [...page.querySelectorAll('button')].find(
      (item) => (item.getAttribute('aria-label') ?? item.textContent ?? '').trim() === name,
    );
    if (!found) throw new Error(`No button "${name}"`);
    return found;
  };
  const click = async (name: string) => {
    button(name).click();
    await settle();
  };
  const type = (selector: string, value: string) => {
    const field = page.querySelector<HTMLInputElement>(selector);
    if (!field) throw new Error(`No field ${selector}`);
    field.value = value;
    field.dispatchEvent(new Event('input'));
  };

  beforeEach(() => {
    sessionStorage.clear();
    missingKeys.length = 0;
    // jsdom does not implement modal dialogs.
    HTMLDialogElement.prototype.showModal = function () {
      this.open = true;
    };
    HTMLDialogElement.prototype.close = function (value = '') {
      if (!this.open) return;
      this.open = false;
      this.returnValue = value;
      this.dispatchEvent(new Event('close'));
    };
  });

  afterEach(() => {
    localStorage.clear();
    expect(missingKeys).toEqual([]);
  });

  it('searches, and offers to reset the filters when nothing matches', async () => {
    await open('/inventory', 'ro');
    expect(button('Unelte (10)')).toBeTruthy();
    await click('Filtre');
    await click('Makita');
    expect(button('Arată 5 unelte')).toBeTruthy();
    await click('Arată 5 unelte');

    type('input[type=search]', 'dewalt');
    await settle();
    expect(page.textContent).toContain('Nicio unealtă nu corespunde');
    await click('Resetează filtrele');
    type('input[type=search]', 'DCD796B');
    await settle();
    expect(page.querySelectorAll('li')).toHaveLength(1);
  });

  it('keeps the brand but drops the category when the tab changes', async () => {
    await open('/inventory', 'en');
    await click('Filters');
    await click('DeWalt');
    await click('Saws');
    await click('Show 1 tool');
    await click('Accessories (4)');
    expect(button('Filters (1)')).toBeTruthy();
    expect(page.querySelectorAll('li')).toHaveLength(4);
  });

  it('switches the language of an open page and keeps what was typed', async () => {
    await open('/inventory/accessories/new', 'ro');
    type('#name', 'Baterie');
    expect(page.querySelectorAll('input')[1].value).toBe('Acumulatori și încărcătoare');

    TestBed.inject(LanguageService).use('en');
    await settle();
    expect(page.querySelector('h1')?.textContent).toBe('Add New Accessory');
    expect(page.querySelector<HTMLInputElement>('#name')?.value).toBe('Baterie');
    expect(page.querySelectorAll('input')[1].value).toBe('Batteries & Chargers');
  });

  it('changes the stock, with the right Romanian plurals', async () => {
    await open('/inventory/accessories/a5', 'ro');
    const stock = () => page.querySelector('[aria-live]')?.textContent?.replace(/\s+/g, ' ').trim();
    expect(stock()).toBe('2 bucăți în atelier');
    await click('Scade o bucată');
    expect(stock()).toBe('1 bucată în atelier');
    await click('Scade o bucată');
    expect(stock()).toBe('0 bucăți în atelier');
    expect(button('Scade o bucată').disabled).toBe(true);

    await click('Trebuie comandat (+10 bucăți)');
    await click('Anulează');
    expect(stock()).toBe('0 bucăți în atelier');
    await click('Trebuie comandat (+10 bucăți)');
    await click('Comandă');
    await click('Completează stocul (+10 bucăți)');
    await click('Comandă');
    expect(stock()).toBe('20 de bucăți în atelier');
  });

  it('explains invalid fields in the current language and does not save them', async () => {
    await open('/inventory/accessories/new', 'ro');
    type('#name', '   ');
    type('#stock', '-1.5');
    await click('Salvează accesoriul');
    expect(page.textContent).toContain('Scrie numele accesoriului.');
    expect(page.textContent).toContain('Scrie un număr întreg, 0 sau mai mare.');

    type('#name', 'Bandă izolatoare');
    type('#stock', '3');
    await click('Salvează accesoriul');
    expect(page.querySelector('li')?.textContent).toContain('Bandă izolatoare');
  });

  it('has a text for every key on the other pages', async () => {
    await open('/inventory/tools/dewalt-dcd796b', 'ro');
    expect(page.textContent).toContain('36 de luni');
    await click('Istoric');
    expect(page.textContent).toContain('12 sept. 2026');
  });

  it.each(['/inventory/tools/nope', '/inventory/accessories/nope', '/inventory/tools/new'])(
    'has a text for every key on %s',
    async (url) => {
      await open(url, 'ro');
      expect(page.querySelector('h1')?.textContent).toBeTruthy();
    },
  );
});
