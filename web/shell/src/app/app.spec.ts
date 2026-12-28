import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, type Routes, TitleStrategy } from '@angular/router';
import { provideI18n } from '@tool-vault/shared';
import { App } from './app';
import { FEDERATION } from './micro-frontends';
import { routes } from './routes';
import { TranslatedTitleStrategy } from './translated-title-strategy';
import { TranslationLoader } from './translation-loader';

@Component({ template: '<h1>Inventory page</h1>' })
class InventoryPage {}

describe('App', () => {
  let loadRoutes: () => Promise<{ routes: Routes }>;

  const open = async (url: string) => {
    const fixture = TestBed.createComponent(App);
    const element = fixture.nativeElement as HTMLElement;
    await TestBed.inject(Router).navigateByUrl(url);
    await settle();
    return element;
  };
  // Translation files are loaded with dynamic imports, which the test bed does not wait for.
  const settle = () => new Promise((resolve) => setTimeout(resolve, 50));
  const button = (element: HTMLElement, name: string) =>
    [...element.querySelectorAll('button')].find((item) => item.textContent?.trim() === name);

  beforeEach(() => {
    localStorage.setItem('language', 'ro');
    vi.spyOn(console, 'error').mockImplementation(() => {});
    vi.stubGlobal('fetch', async () => Response.json({ inventory: '/remoteEntry.json' }));
    loadRoutes = async () => ({ routes: [{ path: '', component: InventoryPage }] });
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideI18n(TranslationLoader),
        { provide: TitleStrategy, useExisting: TranslatedTitleStrategy },
        {
          provide: FEDERATION,
          useValue: { initRemoteEntry: async () => ({ loadRemoteModule: () => loadRoutes() }) },
        },
      ],
    });
  });

  afterEach(() => {
    vi.restoreAllMocks();
    vi.unstubAllGlobals();
    localStorage.clear();
  });

  it('opens the inventory micro frontend', async () => {
    const element = await open('/');
    expect(element.querySelector('main')?.textContent).toContain('Inventory page');
    expect(element.querySelector('nav a')?.getAttribute('aria-current')).toBe('page');
  });

  it('shows a message and keeps working when a micro frontend cannot be loaded', async () => {
    loadRoutes = () => Promise.reject(new Error('Offline'));
    const element = await open('/inventory/tools/new');
    expect(element.querySelector('[role=alert]')?.textContent).toContain('Nu a putut fi încărcată');

    button(element, 'EN')?.click();
    await settle();
    expect(element.querySelector('[role=alert]')?.textContent).toContain("couldn't be loaded");
  });

  it('switches the texts and the page title without reloading, and remembers it', async () => {
    const element = await open('/nope');
    expect(element.textContent).toContain('Pagina nu a fost găsită.');
    expect(document.title).toBe('Pagină negăsită – Tool Vault');
    expect(button(element, 'RO')?.getAttribute('aria-pressed')).toBe('true');

    button(element, 'EN')?.click();
    await settle();
    expect(element.textContent).toContain('Page not found.');
    expect(element.querySelector('nav')?.textContent?.trim()).toBe('Inventory');
    expect(document.title).toBe('Page not found – Tool Vault');
    expect(document.documentElement.lang).toBe('en');
    expect(button(element, 'EN')?.getAttribute('aria-pressed')).toBe('true');
    expect(localStorage.getItem('language')).toBe('en');
  });
});
