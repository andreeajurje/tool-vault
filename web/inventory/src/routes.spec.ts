import { provideHttpClient, withInterceptors } from '@angular/common/http';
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
import { FakeApi } from '../testing/fake-api';
import { SAMPLE_TOOL_ID } from '../testing/fixtures';
import { addMonths, todayOf } from './dates';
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
  let api: FakeApi;
  const today = todayOf(new Date());

  // Translation files are loaded with dynamic imports, which the test bed does not wait for.
  const settle = () => new Promise((resolve) => setTimeout(resolve, 50));
  const open = async (url: string, language: Language) => {
    localStorage.setItem('language', language);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'inventory', children: routes }], withComponentInputBinding()),
        provideHttpClient(withInterceptors([api.interceptor])),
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
  const choose = (selector: string, value: string) => {
    const field = page.querySelector<HTMLSelectElement>(selector);
    if (!field) throw new Error(`No field ${selector}`);
    field.value = value;
    field.dispatchEvent(new Event('input'));
    field.dispatchEvent(new Event('change'));
  };
  const text = (selector: string) =>
    page.querySelector(selector)?.textContent?.replace(/\s+/g, ' ').trim();

  beforeEach(() => {
    api = new FakeApi();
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
    expect(page.querySelectorAll('.grid li')).toHaveLength(1);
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
    const stock = () => text('[aria-live]');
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
    expect(page.textContent).toContain('Scrie un număr întreg, între 0 și 1.000.000.');

    type('#name', 'Bandă izolatoare');
    type('#stock', '3');
    await click('Salvează accesoriul');
    expect(page.querySelector('li')?.textContent).toContain('Bandă izolatoare');
  });

  it('has a text for every key on the other pages', async () => {
    await open(`/inventory/tools/${SAMPLE_TOOL_ID}`, 'ro');
    expect(page.textContent).toContain('36 de luni');
    await click('Istoric');
    expect(page.textContent).toContain('12 sept. 2026');
  });

  it('explains why there is no data, and tries again', async () => {
    api.failure = { status: 503, code: 'service.unavailable' };
    await open('/inventory', 'ro');
    expect(text('[role=alert]')).toContain('Serviciul nu este disponibil acum');
    expect(page.querySelector('.grid')).toBeNull();
    TestBed.inject(LanguageService).use('en');
    await settle();
    expect(text('[role=alert]')).toContain("The service isn't available right now");

    api.failure = undefined;
    await click('Try again');
    expect(page.querySelector('[role=alert]')).toBeNull();
    expect(page.querySelectorAll('.grid li')).toHaveLength(10);
  });

  it('explains a stock change that is refused, and shows the real stock', async () => {
    await open('/inventory/accessories/a5', 'en');
    api.accessories[4].stock = 0; // Taken on another device
    await click('Remove one');
    expect(text('[role=alert]')).toBe("There aren't enough units in stock.");
    expect(text('[aria-live]')).toBe('0 units in shop');
  });

  it('adds a tool, and keeps the form when saving fails', async () => {
    await open('/inventory/tools/new', 'ro');
    type('#name', 'Ruletă');
    await click('Salvează unealta');
    expect(page.textContent).toContain('Alege tipul uneltei.');
    expect(api.changes).toEqual([]);

    choose('#tool-type', 'other');
    type('#purchase-date', '2026-01-31');
    type('#warranty', '24');
    api.failure = { status: 0 };
    await click('Salvează unealta');
    expect(text('[role=alert]')).toContain('Nu există conexiune la server');

    api.failure = undefined;
    await click('Salvează unealta');
    expect(text('.grid li')).toContain('Ruletă');
    expect(api.changes.at(-1)?.body).toMatchObject({
      name: 'Ruletă',
      brand: 'brand.generic',
      toolType: 'other',
      serialNumber: null,
      purchaseDate: '2026-01-31',
      warrantyMonths: 24,
    });
  });

  it('edits a tool without losing what the form does not show', async () => {
    await open(`/inventory/tools/${SAMPLE_TOOL_ID}/edit`, 'ro');
    expect(page.querySelector<HTMLSelectElement>('#tool-type')?.value).toBe('hammerDrill');
    expect(page.querySelector<HTMLInputElement>('#purchase-date')?.value).toBe('2024-03-15');
    type('#warranty', '12');
    await click('Salvează unealta');
    expect(text('.stats')).toContain('Garanție expirată la 15 mar. 2025');
    expect(api.tools[0]).toMatchObject({
      category: 'category.drills',
      serialNumber: 'DW-1',
      warrantyMonths: 12,
      description: 'Compact',
      compatibleAccessories: [{ name: '20V MAX Charger', code: 'DCB115' }],
    });
  });

  it('sends a tool to maintenance and brings it back', async () => {
    await open('/inventory/tools/HR2470', 'ro');
    expect(text('.status')).toBe('Disponibilă');
    await click('Trimite la service');
    expect(page.querySelector<HTMLInputElement>('#drop-off')?.value).toBe(today);
    type('#pick-up', '2020-01-01');
    await click('Salvează');
    expect(page.textContent).toContain('nu poate fi înainte de data predării');
    type('#pick-up', addMonths(today, 1));
    await click('Salvează');
    expect(page.querySelector('dialog')).toBeNull();
    expect(text('.status')).toBe('La service');
    expect(api.tools[9].maintenance).toEqual({
      status: 'inMaintenance',
      dropOffDate: today,
      pickUpDate: addMonths(today, 1),
    });

    await click('Adu înapoi de la service');
    await click('Am ridicat-o');
    expect(text('.status')).toBe('Disponibilă');
    expect(api.tools[9].maintenance.dropOffDate).toBeNull();
  });

  it('only plans maintenance when the drop-off date is in the future', async () => {
    await open('/inventory/tools/HR2470', 'en');
    await click('Send to maintenance');
    type('#drop-off', addMonths(today, 1));
    await settle();
    expect(page.textContent).toContain('stays available until you drop it off');
    await click('Plan');
    expect(text('.status')).toBe('Available');
    expect(api.tools[9].maintenance.status).toBe('available');

    await click('Dropped off');
    await click('Save');
    expect(api.tools[9].maintenance).toMatchObject({ status: 'inMaintenance', dropOffDate: today });
    await click('Change dates');
    type('#drop-off', addMonths(today, 1));
    await click('Save');
    expect(page.textContent).toContain('already in maintenance');
  });

  it('shows maintenance and ending warranties on the main page', async () => {
    api.tools[1].maintenance = {
      status: 'inMaintenance',
      dropOffDate: '2020-01-01',
      pickUpDate: '2020-01-31',
    };
    api.tools[2].purchaseDate = today;
    api.tools[2].warrantyMonths = 1;
    await open('/inventory', 'ro');
    expect(text('.alert')).toMatch(/^Garanția pentru DeWalt Circular Saw expiră în \d+ (de )?zile!$/);
    expect(text('.upcoming')).toContain('De ridicat: 31 ian. 2020');
    expect(text('.upcoming')).toContain('Termen depășit');
    expect(page.querySelectorAll('.item-card.away')).toHaveLength(1);
    expect(page.textContent).toContain('Mentenanță (1)');
  });

  it('lists tools in maintenance and planned ones separately', async () => {
    api.tools[1].maintenance.status = 'inMaintenance';
    api.tools[2].maintenance.dropOffDate = '2030-01-31';
    await open('/inventory/maintenance', 'ro');
    const sections = [...page.querySelectorAll('section')].map((item) => item.textContent);
    expect(sections[0]).toContain('La service (1)');
    expect(sections[0]).toContain('Fără dată de ridicare');
    expect(sections[1]).toContain('De dus la service (1)');
    expect(sections[1]).toContain('31 ian. 2030');
    await click('Anulează programarea');
    expect(page.textContent).toContain('Nicio unealtă nu este programată la service.');
  });

  it.each([
    '/inventory/tools/nope',
    '/inventory/tools/nope/edit',
    '/inventory/accessories/nope',
    '/inventory/tools/new',
    '/inventory/maintenance',
  ])(
    'has a text for every key on %s',
    async (url) => {
      await open(url, 'ro');
      expect(page.querySelector('h1')?.textContent).toBeTruthy();
    },
  );
});
