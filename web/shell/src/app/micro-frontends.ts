import type { NativeFederationResult } from '@angular-architects/native-federation';
import { inject, InjectionToken } from '@angular/core';
import type { LoadChildrenCallback, Routes } from '@angular/router';
import { MicroFrontendUnavailable } from './micro-frontend-unavailable';

export const FEDERATION = new InjectionToken<Pick<NativeFederationResult, 'initRemoteEntry'>>(
  'Native Federation',
);

const TIMEOUT_MS = 15_000;

/** Loads the routes a micro frontend exposes, or a message when that isn't possible. */
export const microFrontend =
  (name: string): LoadChildrenCallback =>
  async () => {
    const federation = inject(FEDERATION);
    let timer: ReturnType<typeof setTimeout> | undefined;
    const timeout = new Promise<never>((_, reject) => {
      timer = setTimeout(() => reject(new Error('Timed out')), TIMEOUT_MS);
    });
    try {
      return await Promise.race([loadRoutes(federation, name), timeout]);
    } catch (error) {
      console.error(`Failed to load the ${name} micro frontend:`, error);
      return [
        { path: '**', component: MicroFrontendUnavailable, title: 'unavailable.title' },
      ] satisfies Routes;
    } finally {
      clearTimeout(timer);
    }
  };

async function loadRoutes(
  federation: Pick<NativeFederationResult, 'initRemoteEntry'>,
  name: string,
): Promise<Routes> {
  const response = await fetch('/micro-frontends.json');
  if (!response.ok) throw new Error(`micro-frontends.json: ${response.status}`);
  const urls = (await response.json()) as Record<string, string>;
  const { loadRemoteModule } = await federation.initRemoteEntry(urls[name], name);
  const { routes } = await loadRemoteModule<{ routes: Routes }>(name, './routes');
  return routes;
}
