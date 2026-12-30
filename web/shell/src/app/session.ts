import { HttpClient, HttpErrorResponse, type HttpInterceptorFn } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { type CanActivateFn, type CanMatchFn, RedirectCommand, Router } from '@angular/router';
import { errorCodeOf } from '@tool-vault/shared';
import { firstValueFrom, tap } from 'rxjs';

const AUTH_API = '/api/auth';

export interface User {
  email: string;
}

/** Who is logged in. The login itself is a cookie that only the browser and the gateway can read. */
@Injectable({ providedIn: 'root' })
export class Session {
  readonly #http = inject(HttpClient);
  readonly #router = inject(Router);

  readonly #user = signal<User | null>(null);
  readonly user = this.#user.asReadonly();

  /** Asks the gateway unless the user is known. Fails if the gateway can't answer. */
  async isLoggedIn(): Promise<boolean> {
    if (this.#user()) return true;
    try {
      this.#user.set(await firstValueFrom(this.#http.get<User>(`${AUTH_API}/me`)));
      return true;
    } catch (error) {
      if (errorCodeOf(error) === 'auth.required') return false;
      throw error;
    }
  }

  async logIn(email: string, password: string): Promise<void> {
    const login = this.#http.post<User>(`${AUTH_API}/login`, { email, password });
    this.#user.set(await firstValueFrom(login));
  }

  async logOut(): Promise<void> {
    await firstValueFrom(this.#http.post(`${AUTH_API}/logout`, null));
    this.#user.set(null);
  }

  /** Sends the user to the login page, and back to the current page after that. */
  expire(): void {
    // Several requests can fail together, but only the first one needs to do this.
    if (!this.#user()) return;
    this.#user.set(null);
    void this.#router.navigate(['/login'], {
      queryParams: { returnUrl: this.#router.url, expired: true },
    });
  }
}

/** Notices the end of the session in any request, including those of the micro frontends. */
export const sessionInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(Session);
  return next(request).pipe(
    tap({
      error: (error: unknown) => {
        const isAuthRequest = request.url.startsWith(`${AUTH_API}/`);
        if (error instanceof HttpErrorResponse && error.status === 401 && !isAuthRequest) {
          session.expire();
        }
      },
    }),
  );
};

/** Runs before a micro frontend is loaded, so nothing is loaded for users who must log in first. */
export const requiresLogin: CanMatchFn = async () => {
  const session = inject(Session);
  const router = inject(Router);
  const returnUrl = router.currentNavigation()?.extractedUrl.toString();
  try {
    return (
      (await session.isLoggedIn()) || router.createUrlTree(['/login'], { queryParams: { returnUrl } })
    );
  } catch (error) {
    console.error('Failed to check the session:', error);
    // Keeps the address, so trying again opens the page the user wanted.
    return new RedirectCommand(router.createUrlTree(['/offline']), { skipLocationChange: true });
  }
};

export const requiresLogout: CanActivateFn = async () => {
  const session = inject(Session);
  const router = inject(Router);
  try {
    return (await session.isLoggedIn()) ? router.createUrlTree(['/']) : true;
  } catch {
    return true; // The login page explains the problem when the user tries to log in
  }
};
