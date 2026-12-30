import {
  HttpClient,
  HttpErrorResponse,
  type HttpInterceptorFn,
  HttpResponse,
  provideHttpClient,
  withInterceptors,
} from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import {
  provideRouter,
  Router,
  type Routes,
  TitleStrategy,
  withComponentInputBinding,
} from '@angular/router';
import { provideI18n } from '@tool-vault/shared';
import { of, throwError } from 'rxjs';
import { App } from './app';
import { FEDERATION } from './micro-frontends';
import { routes } from './routes';
import { sessionInterceptor } from './session';
import { TranslatedTitleStrategy } from './translated-title-strategy';
import { TranslationLoader } from './translation-loader';

@Component({
  template: '<h1>Inventory page</h1><button type="button" (click)="load()">Load</button>',
})
class InventoryPage {
  readonly #http = inject(HttpClient);

  protected load(): void {
    // Like a page that sends several requests
    for (const url of ['/api/inventory/tools', '/api/inventory/accessories']) {
      this.#http.get(url).subscribe({ error: () => {} });
    }
  }
}

describe('App', () => {
  let loadRoutes: () => Promise<{ routes: Routes }>;
  /** What the gateway knows: whether the cookie is valid, or an error for every request. */
  let gateway: { isLoggedIn: boolean; failure?: { status: number; code?: string } };
  let requests: string[];

  const fail = (status: number, code?: string) =>
    throwError(() => new HttpErrorResponse({ status, error: code ? { code } : null }));
  const fakeGateway: HttpInterceptorFn = (request) => {
    requests.push(`${request.method} ${request.url}`);
    if (gateway.failure) return fail(gateway.failure.status, gateway.failure.code);
    if (request.url === '/api/auth/login') {
      const { password } = request.body as { password: string };
      if (password !== 'right') return fail(401, 'login.invalidCredentials');
      gateway.isLoggedIn = true;
    } else if (request.url === '/api/auth/logout') {
      gateway.isLoggedIn = false;
    } else if (!gateway.isLoggedIn) {
      return fail(401, 'auth.required');
    }
    return of(new HttpResponse({ status: 200, body: { email: 'user@example.com' } }));
  };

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
  const logIn = async (element: HTMLElement, password: string) => {
    for (const [id, value] of [['email', 'user@example.com'], ['password', password]]) {
      const field = element.querySelector<HTMLInputElement>(`#${id}`);
      if (!field) throw new Error(`No field ${id}`);
      field.value = value;
      field.dispatchEvent(new Event('input'));
    }
    button(element, 'Conectează-te')?.click();
    await settle();
  };

  beforeEach(() => {
    localStorage.setItem('language', 'ro');
    gateway = { isLoggedIn: true };
    requests = [];
    vi.spyOn(console, 'error').mockImplementation(() => {});
    vi.stubGlobal('fetch', async () => Response.json({ inventory: '/remoteEntry.json' }));
    loadRoutes = async () => ({ routes: [{ path: '', component: InventoryPage }] });
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes, withComponentInputBinding()),
        provideHttpClient(withInterceptors([sessionInterceptor, fakeGateway])),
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

  it('asks for the login first, and then opens the page the user wanted', async () => {
    gateway.isLoggedIn = false;
    const load = vi.fn(loadRoutes);
    loadRoutes = load;
    const element = await open('/inventory?tab=accessories');
    expect(document.title).toBe('Conectare – Tool Vault');
    expect(element.querySelector('nav')).toBeNull();
    expect(button(element, 'Deconectare')).toBeUndefined();
    expect(load).not.toHaveBeenCalled();

    await logIn(element, 'right');
    expect(element.querySelector('main')?.textContent).toContain('Inventory page');
    expect(TestBed.inject(Router).url).toBe('/inventory?tab=accessories');
    expect(button(element, 'Deconectare')).toBeTruthy();
  });

  it('explains why a login failed, in both languages', async () => {
    gateway.isLoggedIn = false;
    const element = await open('/login');
    await logIn(element, '');
    expect(element.textContent).toContain('Scrie parola.');
    expect(requests).not.toContain('POST /api/auth/login');

    const message = () => element.querySelector('[role=alert]')?.textContent;
    await logIn(element, 'wrong');
    expect(message()).toBe('Emailul sau parola nu este corectă.');
    button(element, 'EN')?.click();
    await settle();
    expect(message()).toBe('The email or password is wrong.');
    button(element, 'RO')?.click();
    await settle();

    gateway.failure = { status: 429, code: 'login.tooManyAttempts' };
    await logIn(element, 'right');
    expect(message()).toContain('Prea multe încercări');
    gateway.failure = { status: 502 };
    await logIn(element, 'right');
    expect(message()).toContain('Serviciul nu este disponibil');
  });

  it('sends the user to login when the session ends, and back afterwards', async () => {
    const element = await open('/inventory?tab=accessories');
    gateway.isLoggedIn = false;
    button(element, 'Load')?.click();
    await settle();
    expect(element.textContent).toContain('Sesiunea a expirat.');
    expect(element.querySelector('nav')).toBeNull();

    await logIn(element, 'right');
    expect(TestBed.inject(Router).url).toBe('/inventory?tab=accessories');
  });

  it('does not show the login page to a user who is logged in', async () => {
    await open('/login');
    expect(TestBed.inject(Router).url).toBe('/inventory');
  });

  it('logs out, or explains why it could not', async () => {
    const element = await open('/inventory');
    gateway.failure = { status: 0 };
    button(element, 'Deconectare')?.click();
    await settle();
    expect(element.querySelector('[role=alert]')?.textContent).toContain('Nu există conexiune');
    expect(button(element, 'Deconectare')).toBeTruthy();

    gateway.failure = undefined;
    button(element, 'Deconectare')?.click();
    await settle();
    expect(requests.at(-1)).toBe('POST /api/auth/logout');
    expect(button(element, 'Deconectare')).toBeUndefined();
  });

  it('says that the server is not responding, and keeps the address', async () => {
    gateway.failure = { status: 503, code: 'service.unavailable' };
    const element = await open('/inventory/maintenance');
    expect(element.querySelector('[role=alert]')?.textContent).toContain('Serverul nu răspunde');
    expect(TestBed.inject(Router).url).not.toContain('login');
  });

  it('switches the texts and the page title without reloading, and remembers it', async () => {
    const element = await open('/inventory');
    await TestBed.inject(Router).navigateByUrl('/nope');
    await settle();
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
